package com.sinksea.client;

import com.sinksea.SinkSea;
import com.sinksea.entity.AbyssRay;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** 渊翼鳐渲染器：深色翼体 + 翼缘冷光。 */
public class AbyssRayRenderer extends MobRenderer<AbyssRay, AbyssRayModel> {
    private static final ResourceLocation TEXTURE = SinkSea.id("textures/entity/abyss_ray.png");
    private static final ResourceLocation GLOW = SinkSea.id("textures/entity/abyss_ray_glow.png");

    public AbyssRayRenderer(EntityRendererProvider.Context context) {
        super(context, new AbyssRayModel(context.bakeLayer(AbyssRayModel.LAYER)), 0.6F);
        this.addLayer(new GlowLayer<>(this, GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(AbyssRay entity) {
        return TEXTURE;
    }

    /** 模型本体约 2.75 格宽，放大到与判定箱（3.6 格）相称。 */
    @Override
    protected void scale(AbyssRay entity, com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTick) {
        poseStack.scale(1.3F, 1.3F, 1.3F);
    }
}
