package br.dev.prosopagnosia;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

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
    private static final Map<ResourceLocation, Integer> SKIN_TONES = new HashMap<>();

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

    /** Tom de pele médio das bochechas, no formato ABGR do NativeImage. */
    public static int skinTone(ResourceLocation skin) {
        return SKIN_TONES.computeIfAbsent(skin, location -> {
            RenderSystem.bindTexture(Minecraft.getInstance().getTextureManager().getTexture(location).getId());
            try (NativeImage image = new NativeImage(64, 64, false)) {
                image.downloadTexture(0, false);
                int r = 0, g = 0, b = 0;
                int[][] samples = {{9, 13}, {10, 13}, {13, 13}, {14, 13}};
                for (int[] p : samples) {
                    int c = image.getPixelRGBA(p[0], p[1]);
                    r += c & 0xFF;
                    g += (c >> 8) & 0xFF;
                    b += (c >> 16) & 0xFF;
                }
                return abgr(r / 4, g / 4, b / 4);
            }
        });
    }

    /** Textura 64x64 transparente, exceto o retângulo do rosto na posição UV pedida. */
    public static ResourceLocation texture(int variant, int tone, int u, int v, int height) {
        String key = variant + "_" + Integer.toHexString(tone) + "_" + u + "_" + v;
        return TEXTURES.computeIfAbsent(key, k -> {
            NativeImage image = new NativeImage(64, 64, true);
            draw(image, new Random(variant * 7919L + 13), tone, u, v, height);
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ProsopagnosiaMod.ID, "face/" + k);
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
            return id;
        });
    }

    private static void draw(NativeImage image, Random random, int tone, int u, int v, int height) {
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < height; y++) {
                image.setPixelRGBA(u + x, v + y, shade(tone, 0.97f + random.nextFloat() * 0.06f));
            }
        }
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
