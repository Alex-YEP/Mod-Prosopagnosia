package br.dev.prosopagnosia;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/** Cobre a frente da segunda camada da cabeça com um rosto gerado. */
public class PlayerFaceLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    public PlayerFaceLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick,
                       float age, float headYaw, float headPitch) {
        if (!ProsopagnosiaMod.enabled || player.isInvisible()) return;
        if (player == Minecraft.getInstance().player && !ProsopagnosiaMod.AFFECT_SELF.get()) return;

        int tone = Faces.skinTone(player.getSkin().texture());
        ResourceLocation face = Faces.texture(Faces.variantFor(player), tone, 40, 8, 8);

        ModelPart hat = getParentModel().hat;
        boolean visible = hat.visible;
        float x = hat.xScale, y = hat.yScale, z = hat.zScale;
        hat.visible = true;
        // Um pouco maior que o original para os dois não disputarem o mesmo plano.
        hat.xScale = x * 1.01f;
        hat.yScale = y * 1.01f;
        hat.zScale = z * 1.01f;
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(face));
        hat.render(poseStack, buffer, light, LivingEntityRenderer.getOverlayCoords(player, 0.0f));
        hat.visible = visible;
        hat.xScale = x;
        hat.yScale = y;
        hat.zScale = z;
    }
}
