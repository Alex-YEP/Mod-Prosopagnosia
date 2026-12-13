package br.dev.prosopagnosia;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Painel de pistas: olhando para alguém por 2 segundos, o jogo lista o que
 * ajuda a identificar a pessoa sem o rosto. O nome nunca aparece.
 */
public final class CluePanel {
    private static final double RANGE = 12;
    private static final int DWELL = 40;

    private static LivingEntity target;
    private static int ticks;

    private CluePanel() {}

    static void tick(Minecraft mc) {
        LivingEntity found = ProsopagnosiaMod.enabled ? lookedAt(mc) : null;
        ticks = found != null && found == target ? Math.min(ticks + 1, DWELL) : 0;
        target = found;
    }

    private static LivingEntity lookedAt(Minecraft mc) {
        if (mc.player == null || mc.level == null) return null;
        Vec3 from = mc.player.getEyePosition();
        Vec3 to = from.add(mc.player.getViewVector(1.0f).scale(RANGE));
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity == mc.player || entity.isInvisible() || !ProsopagnosiaMod.isPerson(entity)) continue;
            var hit = entity.getBoundingBox().clip(from, to);
            if (hit.isEmpty()) continue;
            double distance = from.distanceToSqr(hit.get());
            if (distance < bestDistance && mc.player.hasLineOfSight(entity)) {
                best = (LivingEntity) entity;
                bestDistance = distance;
            }
        }
        return best;
    }

    static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (target == null || mc.options.hideGui) return;

        List<Component> lines = new ArrayList<>();
        if (ticks < DWELL) {
            lines.add(Component.translatable("prosopagnosia.looking"));
        } else {
            lines.add(Component.translatable("prosopagnosia.title"));
            item(lines, "prosopagnosia.head", EquipmentSlot.HEAD);
            item(lines, "prosopagnosia.chest", EquipmentSlot.CHEST);
            item(lines, "prosopagnosia.legs", EquipmentSlot.LEGS);
            item(lines, "prosopagnosia.feet", EquipmentSlot.FEET);
            item(lines, "prosopagnosia.hand", EquipmentSlot.MAINHAND);
            if (target instanceof Villager villager) {
                String job = villager.getVillagerData().getProfession().name();
                if (!job.equals("none")) {
                    lines.add(Component.translatable("prosopagnosia.job",
                            Component.translatable("entity.minecraft.villager." + job)));
                }
            }
            if (target.isCrouching()) lines.add(Component.translatable("prosopagnosia.sneaking"));
            if (target.isSprinting()) lines.add(Component.translatable("prosopagnosia.sprinting"));
            if (lines.size() == 1) lines.add(Component.translatable("prosopagnosia.none"));
        }

        int width = 0;
        for (Component line : lines) width = Math.max(width, mc.font.width(line));
        int x = graphics.guiWidth() - width - 10;
        int y = graphics.guiHeight() / 2 - lines.size() * 6;
        graphics.fill(x - 5, y - 5, x + width + 5, y + lines.size() * 11 + 3, 0xA0000000);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(mc.font, lines.get(i), x, y + i * 11, i == 0 ? 0xFFFFD766 : 0xFFFFFFFF);
        }
    }

    private static void item(List<Component> lines, String key, EquipmentSlot slot) {
        ItemStack stack = target.getItemBySlot(slot);
        if (!stack.isEmpty()) lines.add(Component.translatable(key, stack.getHoverName()));
    }
}
