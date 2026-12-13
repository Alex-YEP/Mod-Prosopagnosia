package br.dev.prosopagnosia.mixin;

import br.dev.prosopagnosia.FaceShape;
import br.dev.prosopagnosia.Faces;
import br.dev.prosopagnosia.ProsopagnosiaMod;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Troca a textura usada para desenhar o corpo, inclusive o seu no F5. */
@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @ModifyVariable(method = "getRenderType", at = @At("STORE"))
    private ResourceLocation prosopagnosia$replaceFace(ResourceLocation original, LivingEntity entity) {
        if (!ProsopagnosiaMod.enabled) return original;
        FaceShape shape = FaceShape.of(entity);
        return shape == null ? original : Faces.replaceFace(original, entity, shape);
    }
}
