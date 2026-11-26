package com.sinksea.client;

import com.sinksea.SinkSea;
import com.sinksea.entity.Clam;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** 蛤蜊渲染器：按实体的张开度旋转上壳。 */
public class ClamRenderer extends MobRenderer<Clam, ClamModel<Clam>> {
    private static final ResourceLocation TEXTURE = SinkSea.id("textures/entity/clam.png");
    private static final ResourceLocation GLOW = SinkSea.id("textures/entity/clam_glow.png");

    public ClamRenderer(EntityRendererProvider.Context context) {
        super(context, new ClamModel<>(context.bakeLayer(ClamModel.LAYER)), 0.35F);
        this.addLayer(new GlowLayer<>(this, GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(Clam entity) {
        return TEXTURE;
    }

    @Override
    public void render(Clam entity, float yaw, float partialTick,
                       com.mojang.blaze3d.vertex.PoseStack poseStack,
                       net.minecraft.client.renderer.MultiBufferSource buffer, int packedLight) {
        this.model.setOpen(entity.getOpenAmount());
        super.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
    }
}
