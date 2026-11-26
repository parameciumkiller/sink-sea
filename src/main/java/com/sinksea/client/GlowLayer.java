package com.sinksea.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/**
 * 自发光层：用 {@link RenderType#eyes} 把整只生物再画一遍。
 *
 * <p>配合 `_glow.png`（比本体更亮的贴图）就能在漆黑的水里只看到生物的光——
 * 亮度的差异直接由贴图明暗控制，不用改模型。</p>
 */
public class GlowLayer<T extends Mob, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final int FULL_BRIGHT = 15728880;
    private final RenderType renderType;

    public GlowLayer(RenderLayerParent<T, M> parent, ResourceLocation glowTexture) {
        super(parent);
        // 用 eyes 叠加层：在黑暗里最亮最干净（改 emissive 后反而不发光，已回退）
        this.renderType = RenderType.eyes(glowTexture);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        VertexConsumer consumer = bufferSource.getBuffer(this.renderType);
        this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
    }
}
