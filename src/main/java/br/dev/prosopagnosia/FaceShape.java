package br.dev.prosopagnosia;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/**
 * Onde fica o rosto na textura de cada criatura, medido numa textura de 64 pixels
 * de largura. Todos começam em (8, 8).
 *
 * @param clearHat se a segunda camada da cabeça, em (40, 8), também cobre o rosto
 */
public record FaceShape(int width, int height, boolean clearHat) {
    private static final FaceShape HUMAN = new FaceShape(8, 8, true);
    private static final FaceShape LONG_HEAD = new FaceShape(8, 10, true);
    private static final FaceShape WITCH = new FaceShape(8, 10, false);
    private static final FaceShape PIGLIN = new FaceShape(10, 8, false);

    /** Devolve null para criaturas que a simulação não afeta. */
    public static FaceShape of(Entity entity) {
        EntityType<?> type = entity.getType();
        if (type == EntityType.PLAYER || type == EntityType.ZOMBIE || type == EntityType.HUSK
                || type == EntityType.DROWNED || type == EntityType.SKELETON || type == EntityType.STRAY
                || type == EntityType.BOGGED || type == EntityType.WITHER_SKELETON) {
            return HUMAN;
        }
        if (type == EntityType.VILLAGER || type == EntityType.WANDERING_TRADER
                || type == EntityType.ZOMBIE_VILLAGER || type == EntityType.PILLAGER
                || type == EntityType.VINDICATOR || type == EntityType.EVOKER
                || type == EntityType.ILLUSIONER) {
            return LONG_HEAD;
        }
        if (type == EntityType.WITCH) return WITCH;
        if (type == EntityType.PIGLIN || type == EntityType.PIGLIN_BRUTE || type == EntityType.ZOMBIFIED_PIGLIN) {
            return PIGLIN;
        }
        return null;
    }
}
