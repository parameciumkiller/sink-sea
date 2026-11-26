package com.sinksea.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sinksea.SinkSea;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** 魟刺矛手持渲染：与原版三叉戟分支逐行一致，只是贴图换成本模组的。 */
public final class RaySpearRenderer extends BlockEntityWithoutLevelRenderer {
    private static final net.minecraft.resources.ResourceLocation TEXTURE =
            SinkSea.id("textures/entity/ray_spear.png");

    private static RaySpearRenderer instance;

    private final TridentModel model;

    private RaySpearRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        this.model = new TridentModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.TRIDENT));
    }

    public static RaySpearRenderer get() {
        if (instance == null) {
            instance = new RaySpearRenderer();
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.scale(1.0F, -1.0F, -1.0F);
        VertexConsumer vc = ItemRenderer.getFoilBufferDirect(buffer, this.model.renderType(TEXTURE), false,
                stack.hasFoil());
        this.model.renderToBuffer(pose, vc, light, overlay);
        pose.popPose();
    }
}
