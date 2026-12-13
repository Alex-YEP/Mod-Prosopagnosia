package br.dev.prosopagnosia;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/** Rosto gerado para aldeões e o vendedor ambulante. O nariz continua igual em todos. */
public class VillagerFaceLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final int TONE = 0xFF6B8ABD; // ABGR

    public VillagerFaceLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick,
                       float age, float headYaw, float headPitch) {
        if (!ProsopagnosiaMod.enabled || entity.isInvisible()) return;
        if (!(getParentModel() instanceof HeadedModel model)) return;

        ResourceLocation face = Faces.texture(Faces.variantFor(entity), TONE, 8, 8, 10);
        ModelPart head = model.getHead();
        float x = head.xScale, y = head.yScale, z = head.zScale;
        head.xScale = x * 1.02f;
        head.yScale = y * 1.02f;
        head.zScale = z * 1.02f;
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(face));
        head.render(poseStack, buffer, light, LivingEntityRenderer.getOverlayCoords(entity, 0.0f));
        head.xScale = x;
        head.yScale = y;
        head.zScale = z;
    }
}
