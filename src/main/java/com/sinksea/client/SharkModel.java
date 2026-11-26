package com.sinksea.client;

import com.sinksea.entity.Shark;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 沉沦鲨模型：按鲨鱼的真实结构搭——**鱼雷形身体、尖吻、三角背鳍、两侧胸鳍、竖直尾鳍**。
 *
 * <p>朝 -z（Minecraft 生物正面前方），尾巴在 +z。</p>
 */
public class SharkModel extends EntityModel<Shark> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("sink_sea", "shark"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart dorsalFin;
    private final ModelPart finL;
    private final ModelPart finR;

    public SharkModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tail = root.getChild("tail");
        this.dorsalFin = root.getChild("dorsal_fin");
        this.finL = root.getChild("fin_l");
        this.finR = root.getChild("fin_r");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 躯干：长 20、高 9、宽 9（鱼雷形，中段最粗）
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -4.5F, -8.0F, 9.0F, 9.0F, 20.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));

        // 头部：向前收窄成尖吻
        // 头部：按鲨鱼解剖——**平扁（宽 > 高）**，背视呈三角形收窄，眼睛在两侧，口在腹面
        root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        // 后段：最宽（10 宽 × 6 高，明显扁）
                        .texOffs(0, 30).addBox(-5.0F, -3.0F, -4.0F, 10.0F, 6.0F, 4.0F)
                        // 中段：宽度收窄（俯视三角形的关键）
                        .texOffs(0, 30).addBox(-3.8F, -2.5F, -7.0F, 7.6F, 5.0F, 3.0F)
                        // 前段
                        .texOffs(36, 30).addBox(-2.6F, -2.0F, -10.0F, 5.2F, 4.0F, 3.0F)
                        // 吻尖：扁平的小楔形
                        .texOffs(36, 30).addBox(-1.5F, -1.4F, -12.5F, 3.0F, 2.8F, 2.5F),
                PartPose.offset(0.0F, 12.0F, -8.0F));

        // 尾柄 + 尾鳍（竖直的月牙形）
        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 48).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 8.0F)
                        // 尾鳍：竖直月牙，以尾柄中心(y=12)为中心向上 9 向下 9，z 从尾柄末端开始
                        .texOffs(28, 4).addBox(-0.5F, -9.0F, 6.0F, 1.0F, 18.0F, 6.0F),
                PartPose.offset(0.0F, 12.0F, 12.0F));

        // 背鳍：三角形，立在背部
        // 注意：模型空间 +y 朝下，躯干顶面 = 12 - 4.5 = 7.5，鳍从这里向 -y（向上）长
        root.addOrReplaceChild("dorsal_fin",
                CubeListBuilder.create().texOffs(44, 30).addBox(-0.5F, -3.5F, -4.0F, 1.0F, 3.5F, 8.0F),
                PartPose.offset(0.0F, 7.5F, 0.0F));

        // 胸鳍：左右各一，向后下方张开
        root.addOrReplaceChild("fin_l",
                CubeListBuilder.create().texOffs(48, 18).addBox(0.0F, -0.5F, -4.0F, 7.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(4.5F, 12.0F, -2.0F, 0.0F, 0.0F, 0.45F));
        root.addOrReplaceChild("fin_r",
                CubeListBuilder.create().texOffs(48, 24).addBox(-7.0F, -0.5F, -4.0F, 7.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(-4.5F, 12.0F, -2.0F, 0.0F, 0.0F, -0.45F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(Shark entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // 鲨鱼摆尾：整条尾巴左右甩
        this.tail.yRot = Mth.cos(ageInTicks * 0.25F) * 0.45F;
        // 头部随视线
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F) * 0.4F;
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.3F;
        // 胸鳍轻微上下摆动
        float flap = Mth.sin(ageInTicks * 0.15F) * 0.12F;
        this.finL.zRot = 0.45F + flap;
        this.finR.zRot = -0.45F - flap;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer, int packedLight,
                               int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
