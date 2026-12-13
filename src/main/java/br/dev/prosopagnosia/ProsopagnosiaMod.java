package br.dev.prosopagnosia;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import org.lwjgl.glfw.GLFW;

@Mod(value = ProsopagnosiaMod.ID, dist = Dist.CLIENT)
public class ProsopagnosiaMod {
    public static final String ID = "prosopagnosia";

    private static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue AFFECT_SELF;
    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        AFFECT_SELF = builder.comment("Também não reconhecer o próprio rosto").define("affectSelf", false);
        SPEC = builder.build();
    }

    private static final KeyMapping TOGGLE = new KeyMapping("key.prosopagnosia.toggle",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.prosopagnosia");

    public static boolean enabled = true;

    public ProsopagnosiaMod(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);

        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(TOGGLE));
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(ID, "clues"), CluePanel::render));
        modBus.addListener(ProsopagnosiaMod::addLayers);

        NeoForge.EVENT_BUS.addListener(ProsopagnosiaMod::onTick);
        NeoForge.EVENT_BUS.addListener(ProsopagnosiaMod::onNameTag);
        NeoForge.EVENT_BUS.addListener(ProsopagnosiaMod::onGuiLayer);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> Faces.forgetEveryone());
    }

    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new PlayerFaceLayer(renderer));
            }
        }
        addVillagerLayer(event.getRenderer(EntityType.VILLAGER));
        addVillagerLayer(event.getRenderer(EntityType.WANDERING_TRADER));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addVillagerLayer(Object renderer) {
        if (renderer instanceof LivingEntityRenderer living) {
            living.addLayer(new VillagerFaceLayer<>(living));
        }
    }

    private static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (TOGGLE.consumeClick()) {
            enabled = !enabled;
            Faces.forgetEveryone();
            if (mc.player != null) {
                mc.player.displayClientMessage(
                        Component.translatable(enabled ? "prosopagnosia.on" : "prosopagnosia.off"), true);
            }
        }
        CluePanel.tick(mc);
    }

    /** Pessoas que a simulação afeta. */
    public static boolean isPerson(Entity entity) {
        return entity instanceof Player || entity instanceof AbstractVillager;
    }

    private static void onNameTag(RenderNameTagEvent event) {
        if (enabled && isPerson(event.getEntity())) {
            event.setCanRender(TriState.FALSE);
        }
    }

    /** A lista do Tab entregaria quem está por perto. */
    private static void onGuiLayer(RenderGuiLayerEvent.Pre event) {
        if (enabled && event.getName().equals(VanillaGuiLayers.TAB_LIST)) {
            event.setCanceled(true);
        }
    }
}
