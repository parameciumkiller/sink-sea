package com.sinksea.client;

import com.sinksea.SinkSea;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/**
 * 月华水母模型：一顶半透明的伞盖 + 四根触手。
 *
 * <p>伞盖会**脉动**（一胀一缩），触手随之下垂摆动——这是水母最标志性的动作。</p>
 */
public class GlowJellyModel<T extends Mob> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(SinkSea.id("glow_jelly"), "main");

    private final ModelPart bell;
    private final ModelPart[] tentacles;

    public GlowJellyModel(ModelPart root) {
        this.bell = root.getChild("bell");
        this.tentacles = new ModelPart[]{
                root.getChild("tentacle0"),
                root.getChild("tentacle1"),
                root.getChild("tentacle2"),
                root.getChild("tentacle3")
        };
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // 注意：模型空间里 Y 轴向下，y 越大越靠下。
        // 伞盖占 y=14..18（贴近碰撞箱：0.7 格高 = 模型 y 12.8..24），伞底 y=18、伞顶 y=14。
        root.addOrReplaceChild("bell", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 4.0F, 10.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        // 四根触手：挂在伞底（y=18），向下垂到 y=23
        float[][] corners = {{-3.0F, -3.0F}, {3.0F, -3.0F}, {-3.0F, 3.0F}, {3.0F, 3.0F}};
        for (int i = 0; i < 4; i++) {
            root.addOrReplaceChild("tentacle" + i, CubeListBuilder.create()
                            .texOffs(41, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                    PartPose.offset(corners[i][0], 18.0F, corners[i][1]));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // 伞盖脉动：一胀一缩
        float pulse = Mth.sin(ageInTicks * 0.22F);
        this.bell.xScale = 1.0F + pulse * 0.14F;
        this.bell.zScale = 1.0F + pulse * 0.14F;
        this.bell.yScale = 1.0F - pulse * 0.22F;
        // 触手摆动
        for (int i = 0; i < this.tentacles.length; i++) {
            float sway = Mth.sin(ageInTicks * 0.15F + i * 1.3F) * 0.25F;
            this.tentacles[i].xRot = sway * 0.5F;
            this.tentacles[i].zRot = sway;
            this.tentacles[i].yScale = 1.0F + pulse * 0.15F;
        }
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer, int packedLight,
                               int packedOverlay, int color) {
        this.bell.render(poseStack, buffer, packedLight, packedOverlay, color);
        for (ModelPart tentacle : this.tentacles) {
            tentacle.render(poseStack, buffer, packedLight, packedOverlay, color);
        }
    }
}
