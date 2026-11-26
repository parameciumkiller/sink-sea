package com.sinksea.client;

import com.sinksea.SinkSea;
import com.sinksea.entity.LampAngler;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;

/** 灯眼鮟鱇渲染器：大头大嘴的模型 + 诱饵自发光层。 */
public class LampAnglerRenderer extends MobRenderer<LampAngler, LampAnglerModel> {
    private static final ResourceLocation TEXTURE = SinkSea.id("textures/entity/lamp_angler_model.png");
    private static final ResourceLocation GLOW = SinkSea.id("textures/entity/lamp_angler_model_glow.png");

    public LampAnglerRenderer(EntityRendererProvider.Context context) {
        super(context, new LampAnglerModel(context.bakeLayer(LampAnglerModel.LAYER)), 0.9F);
        this.addLayer(new GlowLayer<>(this, GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(LampAngler entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(LampAngler entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.15F, 1.15F, 1.15F);
    }
}
