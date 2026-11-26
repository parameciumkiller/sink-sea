package com.sinksea.client;

import com.sinksea.SinkSea;
import com.sinksea.entity.Shark;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** 沉沦鲨渲染器：专属模型 + 放大到"巨物"尺寸。 */
public class SharkRenderer extends MobRenderer<Shark, SharkModel> {
    private static final ResourceLocation TEXTURE = SinkSea.id("textures/entity/shark_model.png");
    private static final ResourceLocation GLOW = SinkSea.id("textures/entity/shark_model_glow.png");
    private static final float SCALE = 4.0F;

    public SharkRenderer(EntityRendererProvider.Context context) {
        super(context, new SharkModel(context.bakeLayer(SharkModel.LAYER)), 3.0F);
        this.addLayer(new GlowLayer<>(this, GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(Shark entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(Shark entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }
}
