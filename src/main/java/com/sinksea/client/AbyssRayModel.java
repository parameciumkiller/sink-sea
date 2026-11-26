package com.sinksea.client;

import com.sinksea.SinkSea;
import com.sinksea.entity.AbyssRay;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 渊翼鳐模型：扁平的菱形身躯 + 左右两片宽翼 + 一根细尾。
 *
 * <p>注意模型空间里 <b>Y 轴向下</b>，所以 y 越大越靠下。双翼绕 z 轴上下扇动，
 * 像一只在水里滑翔的魔鬼鱼。</p>
 */
public class AbyssRayModel extends EntityModel<AbyssRay> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(SinkSea.id("abyss_ray"), "main");

    private final ModelPart body;
    private final ModelPart wingLeft;
    private final ModelPart wingRight;
    private final ModelPart tail;

    public AbyssRayModel(ModelPart root) {
        this.body = root.getChild("body");
        this.wingLeft = root.getChild("wing_left");
        this.wingRight = root.getChild("wing_right");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 躯干：12 宽 × 2 厚 × 14 长（UV 占 (0,0)-(52,16)）
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, -1.0F, -7.0F, 12.0F, 2.0F, 14.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        // 左翼：向外伸展的扁平板（UV 占 (0,18)-(48,27)）
        root.addOrReplaceChild("wing_left", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-16.0F, -0.5F, -5.0F, 16.0F, 1.0F, 10.0F),
                PartPose.offset(-6.0F, 8.0F, 0.0F));

        // 右翼：镜像
        root.addOrReplaceChild("wing_right", CubeListBuilder.create()
                        .mirror().texOffs(0, 18).addBox(0.0F, -0.5F, -5.0F, 16.0F, 1.0F, 10.0F),
                PartPose.offset(6.0F, 8.0F, 0.0F));

        // 尾巴：细长（UV 占 (0,32)-(28,45)）
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-1.0F, -0.5F, 0.0F, 2.0F, 1.0F, 12.0F),
                PartPose.offset(0.0F, 8.0F, 7.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(AbyssRay entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // 双翼上下扇动（幅度收小，避免看起来像竖起来的鳍）
        float flap = Mth.sin(ageInTicks * 0.11F) * 0.20F;
        this.wingLeft.zRot = flap;
        this.wingRight.zRot = -flap;
        // 尾巴左右轻摆
        this.tail.yRot = Mth.sin(ageInTicks * 0.16F + 1.1F) * 0.22F;
        // 整体轻微俯仰
        this.body.xRot = Mth.sin(ageInTicks * 0.07F) * 0.05F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer, int packedLight,
                               int packedOverlay, int color) {
        this.body.render(poseStack, buffer, packedLight, packedOverlay, color);
        this.wingLeft.render(poseStack, buffer, packedLight, packedOverlay, color);
        this.wingRight.render(poseStack, buffer, packedLight, packedOverlay, color);
        this.tail.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
