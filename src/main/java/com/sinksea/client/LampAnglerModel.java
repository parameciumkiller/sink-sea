package com.sinksea.client;

import com.sinksea.entity.LampAngler;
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
 * 灯眼鮟鱇模型：**大头、大嘴、细尾、头顶钓竿**——不是普通鱼的比例。
 *
 * <p>头占全身 2/3，下颚可开合，头顶的钓竿（illicium）向前弯出、末端一颗发光诱饵（esca）。</p>
 */
public class LampAnglerModel extends EntityModel<LampAngler> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("sink_sea", "lamp_angler"),
                    "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart tail;
    private final ModelPart rod;
    private final ModelPart esca;

    public LampAnglerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail = root.getChild("tail");
        this.rod = this.head.getChild("rod");
        this.esca = this.rod.getChild("esca");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 巨大的头：宽 11、高 9、深 12
        // 注意：Minecraft 生物的"正面"是 -z，所以头必须放在负 z 一侧，否则会拿尾巴对着玩家
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 8).addBox(-5.5F, -4.5F, -12.0F, 11.0F, 9.0F, 12.0F),
                PartPose.offset(0.0F, 12.0F, 1.0F));

        // 下颚：从头的下缘向前伸出，可以张开
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(0, 30).addBox(-5.0F, 0.0F, -11.0F, 10.0F, 3.0F, 11.0F),
                PartPose.offset(0.0F, 4.5F, 0.0F));

        // 细小的身体与尾
        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 42).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 10.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));

        // 背鳍
        root.addOrReplaceChild("dorsal",
                CubeListBuilder.create().texOffs(50, 42).addBox(-0.5F, 0.0F, 2.0F, 1.0F, 4.0F, 6.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        // 头顶钓竿：向前（-z）上方弯出
        PartDefinition rod = head.addOrReplaceChild("rod",
                CubeListBuilder.create().texOffs(32, 52).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -4.0F, -6.0F, 0.9F, 0.0F, 0.0F));

        // 诱饵（发光）
        rod.addOrReplaceChild("esca",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LampAngler entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // 头部朝向
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F) * 0.5F;
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.5F;

        // 尾巴摆动
        this.tail.yRot = Mth.cos(ageInTicks * 0.3F) * 0.35F;
        this.tail.xRot = -headPitch * ((float) Math.PI / 180.0F) * 0.2F;

        // 下颚缓慢开合：突袭时张得更开
        float speed = entity.getDeltaMovement().lengthSqr() > 0.02D ? 0.7F : 0.25F;
        this.jaw.xRot = -(0.15F + Mth.sin(ageInTicks * speed) * 0.12F);

        // 诱饵轻微摆动
        this.rod.zRot = Mth.sin(ageInTicks * 0.1F) * 0.12F;
        this.esca.yRot = ageInTicks * 0.15F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer, int packedLight,
                               int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
