package br.dev.prosopagnosia;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Gera rostos nítidos, mas que mudam a cada novo encontro. Quem tem
 * prosopagnosia costuma enxergar olhos, nariz e boca; o difícil é ligar o
 * conjunto a uma identidade. Por isso o mod troca o rosto em vez de borrá-lo.
 */
public final class Faces {
    private static final int VARIANTS = 12;
    /** Ticks sem ver a pessoa para contar como um novo encontro (5 s). */
    private static final long FORGET_AFTER = 100;
    private static final Random RANDOM = new Random();

    private static final Map<UUID, Encounter> ENCOUNTERS = new HashMap<>();
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

    private static final class Encounter {
        int variant = RANDOM.nextInt(VARIANTS);
        long lastSeen;
        long lastCheck = -1;
    }

    private Faces() {}

    public static void forgetEveryone() {
        ENCOUNTERS.clear();
    }

    public static int variantFor(LivingEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        long now = entity.level().getGameTime();
        Encounter e = ENCOUNTERS.computeIfAbsent(entity.getUUID(), id -> {
            Encounter created = new Encounter();
            created.lastSeen = now;
            return created;
        });
        // Uma verificação por tick basta.
        if (e.lastCheck != now) {
            e.lastCheck = now;
            if (mc.player != null && mc.player.hasLineOfSight(entity)) {
                if (now - e.lastSeen > FORGET_AFTER) {
                    e.variant = (e.variant + 1 + RANDOM.nextInt(VARIANTS - 1)) % VARIANTS;
                }
                e.lastSeen = now;
            }
        }
        return e.variant;
    }

    /**
     * Cópia da textura original com o rosto trocado. Como nada é desenhado por
     * cima do modelo, não há camadas disputando o mesmo plano.
     */
    public static ResourceLocation replaceFace(ResourceLocation original, LivingEntity entity, FaceShape shape) {
        int variant = variantFor(entity);
        String key = original + "|" + variant + "|" + shape;
        ResourceLocation cached = TEXTURES.get(key);
        if (cached != null) return cached;

        TextureManager textures = Minecraft.getInstance().getTextureManager();
        RenderSystem.bindTexture(textures.getTexture(original).getId());
        int width = GlStateManager._getTexLevelParameter(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int height = GlStateManager._getTexLevelParameter(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        // Skins em alta resolução usam múltiplos de 64.
        int scale = width / 64;
        if (scale < 1 || height < 32 * scale) return original;

        NativeImage image = new NativeImage(width, height, false);
        image.downloadTexture(0, false);
        paint(image, scale, shape, variant);

        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                ProsopagnosiaMod.ID, "face/" + TEXTURES.size());
        textures.register(id, new DynamicTexture(image));
        TEXTURES.put(key, id);
        return id;
    }

    private static void paint(NativeImage image, int scale, FaceShape shape, int variant) {
        int tone = skinTone(image, scale, shape);
        NativeImage face = new NativeImage(shape.width(), shape.height(), true);
        try (face) {
            draw(face, new Random(variant * 7919L + 13), tone, shape.width(), shape.height());
            // As duas linhas de cima ficam como estão: o cabelo continua sendo uma pista.
            for (int x = 0; x < shape.width() * scale; x++) {
                for (int y = 2 * scale; y < shape.height() * scale; y++) {
                    image.setPixelRGBA(8 * scale + x, 8 * scale + y, face.getPixelRGBA(x / scale, y / scale));
                    if (shape.clearHat()) image.setPixelRGBA(40 * scale + x, 8 * scale + y, 0);
                }
            }
        }
    }

    /** Cor mais comum do rosto original, no formato ABGR do NativeImage. */
    private static int skinTone(NativeImage image, int scale, FaceShape shape) {
        Map<Integer, Integer> count = new HashMap<>();
        for (int x = 8 * scale; x < (8 + shape.width()) * scale; x++) {
            for (int y = (8 + 2) * scale; y < (8 + shape.height()) * scale; y++) {
                int color = image.getPixelRGBA(x, y);
                if ((color >>> 24) == 255) count.merge(color, 1, Integer::sum);
            }
        }
        return count.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(abgr(189, 138, 107));
    }

    private static void draw(NativeImage image, Random random, int tone, int width, int height) {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                image.setPixelRGBA(x, y, shade(tone, 0.97f + random.nextFloat() * 0.06f));
            }
        }
        int u = (width - 8) / 2; // centraliza as feições em cabeças largas
        int v = 0;
        int[][] irises = {{60, 40, 30}, {50, 90, 160}, {60, 120, 70}, {90, 90, 95}, {120, 75, 30}};
        int[] iris = irises[random.nextInt(irises.length)];
        int eyeY = height / 2 - 1 + random.nextInt(2);
        int gap = random.nextInt(2);            // olhos juntos ou afastados
        int left = 2 - gap;
        int right = 5 + gap;
        int white = abgr(235, 235, 235);
        int pupil = abgr(iris[0], iris[1], iris[2]);

        image.setPixelRGBA(u + left, v + eyeY, pupil);
        image.setPixelRGBA(u + right, v + eyeY, pupil);
        image.setPixelRGBA(u + (random.nextBoolean() ? left - 1 : left + 1), v + eyeY, white);
        image.setPixelRGBA(u + (random.nextBoolean() ? right + 1 : right - 1), v + eyeY, white);

        int brow = shade(tone, 0.45f);
        int browWidth = 1 + random.nextInt(2);
        for (int i = 0; i < browWidth; i++) {
            image.setPixelRGBA(u + left - i, v + eyeY - 1, brow);
            image.setPixelRGBA(u + right + i, v + eyeY - 1, brow);
        }

        int nose = shade(tone, 0.8f);
        image.setPixelRGBA(u + 3, v + eyeY + 1, nose);
        if (random.nextBoolean()) image.setPixelRGBA(u + 4, v + eyeY + 1, nose);

        int mouth = shade(tone, 0.6f);
        int mouthY = Math.min(height - 1, eyeY + 2 + random.nextInt(2));
        int from = 2 + random.nextInt(2);
        int to = 4 + random.nextInt(2);
        for (int x = from; x <= to; x++) image.setPixelRGBA(u + x, v + mouthY, mouth);
    }

    private static int abgr(int r, int g, int b) {
        return 0xFF000000 | (b << 16) | (g << 8) | r;
    }

    private static int shade(int color, float factor) {
        int r = Math.min(255, (int) ((color & 0xFF) * factor));
        int g = Math.min(255, (int) (((color >> 8) & 0xFF) * factor));
        int b = Math.min(255, (int) (((color >> 16) & 0xFF) * factor));
        return abgr(r, g, b);
    }
}
