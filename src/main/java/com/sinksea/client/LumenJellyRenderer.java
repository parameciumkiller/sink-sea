package com.sinksea.client;

import com.sinksea.SinkSea;
import com.sinksea.entity.LumenJelly;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * 辉光水母渲染器：按实体当前颜色索引切换贴图（同一只会变色）。
 */
public class LumenJellyRenderer extends MobRenderer<LumenJelly, GlowJellyModel<LumenJelly>> {
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[LumenJelly.COLORS];
    private static final ResourceLocation[] GLOWS = new ResourceLocation[LumenJelly.COLORS];

    static {
        for (int i = 0; i < LumenJelly.COLORS; i++) {
            TEXTURES[i] = SinkSea.id("textures/entity/lumen_jelly_" + i + ".png");
            GLOWS[i] = SinkSea.id("textures/entity/lumen_jelly_" + i + "_glow.png");
        }
    }

    public LumenJellyRenderer(EntityRendererProvider.Context context) {
        super(context, new GlowJellyModel<>(context.bakeLayer(GlowJellyModel.LAYER)), 0.25F);
        this.addLayer(new GlowLayer<LumenJelly, GlowJellyModel<LumenJelly>>(this, TEXTURES[0]) {
            @Override
            public void render(com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffer,
                               int light, LumenJelly entity, float limbSwing, float limbSwingAmount, float partialTick,
                               float ageInTicks, float netHeadYaw, float headPitch) {
                // 每帧按当前颜色选发光贴图
                net.minecraft.client.renderer.RenderType type = RenderType.eyes(GLOWS[entity.getColorIndex()]);
                com.mojang.blaze3d.vertex.VertexConsumer consumer = buffer.getBuffer(type);
                this.getParentModel().renderToBuffer(pose, consumer, 15728880,
                        net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(LumenJelly entity) {
        return TEXTURES[entity.getColorIndex()];
    }

    @Override
    protected RenderType getRenderType(LumenJelly entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        return RenderType.entityTranslucent(TEXTURES[entity.getColorIndex()]);
    }
}
