package com.sinksea.client;

import com.sinksea.SinkSea;
import net.minecraft.client.model.CodModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/**
 * 沉沦海生物渲染器：复用原版鳕鱼模型与骨骼，换成自定义贴图。
 */
public class SinkSeaFishRenderer<T extends Mob> extends MobRenderer<T, CodModel<T>> {
    private final ResourceLocation texture;
    private final float modelScale;

    public SinkSeaFishRenderer(EntityRendererProvider.Context context, ResourceLocation texture, ResourceLocation glowTexture,
                               float shadowRadius) {
        this(context, texture, glowTexture, shadowRadius, 1.0F);
    }

    /** 带体型缩放的版本：精英个体比同类大一圈。 */
    public SinkSeaFishRenderer(EntityRendererProvider.Context context, ResourceLocation texture, ResourceLocation glowTexture,
                               float shadowRadius, float modelScale) {
        super(context, new CodModel<>(context.bakeLayer(ModelLayers.COD)), shadowRadius);
        this.texture = texture;
        this.modelScale = modelScale;
        // 自发光层：漆黑的水里只看得见生物的光
        this.addLayer(new GlowLayer<>(this, glowTexture));
    }

    @Override
    protected void scale(T entity, com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTick) {
        poseStack.scale(this.modelScale, this.modelScale, this.modelScale);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }
}
