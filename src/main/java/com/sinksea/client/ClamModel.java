package com.sinksea.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * 蛤蜊模型：两片扇形壳 + 中间一颗会发光的珍珠（由发光层表现）。
 *
 * <p>上壳绕**壳顶铰链**旋转实现开合；张开时能看到里面的珍珠。</p>
 */
public class ClamModel<T extends Entity> extends EntityModel<T> {
    public static final net.minecraft.client.model.geom.ModelLayerLocation LAYER =
            new net.minecraft.client.model.geom.ModelLayerLocation(com.sinksea.SinkSea.id("clam"), "main");

    private final ModelPart lowerShell;
    private final ModelPart upperShell;
    private final ModelPart pearl;
    /** 当前张开度（0 闭合、1 全开），由渲染器写入、在 setupAnim 中应用。 */
    private float openAmount = 0.0F;

    public ClamModel(ModelPart root) {
        this.lowerShell = root.getChild("lower_shell");
        this.upperShell = root.getChild("upper_shell");
        this.pearl = root.getChild("pearl");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // 模型空间 Y 向下、地面在 y=24。
        // 下壳：14 宽 × 2 厚 × 10 深，占 y 22..24，上表面在 y=22
        root.addOrReplaceChild("lower_shell", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.0F, -2.0F, -5.0F, 14.0F, 2.0F, 10.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        // 上壳：铰链在后下缘（y=22 = 与下壳贴合的线），盒体从这里向上、向前展开。
        // 绕这条边正向旋转时，前缘（嘴）向上抬起、后缘（铰链）原地不动。
        root.addOrReplaceChild("upper_shell", CubeListBuilder.create()
                        .texOffs(0, 14).addBox(-7.0F, -2.0F, 0.0F, 14.0F, 2.0F, 10.0F),
                PartPose.offset(0.0F, 22.0F, -5.0F));
        // 珍珠：坐在下壳的内表面上（y 21.2..22.0），闭合时被上壳盖住、张开就露出来
        // texOffs 必须和贴图里画珍珠的位置一致（50, 0），否则会采样到壳体的暗色区域而发黑
        root.addOrReplaceChild("pearl", CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-1.4F, 0.0F, -1.4F, 2.8F, 0.9F, 2.8F),
                PartPose.offset(0.0F, 21.2F, 0.5F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    /** 由渲染器每帧传入张开度（0 闭合，1 全开），真正生效在 setupAnim 里。 */
    public void setOpen(float open) {
        this.openAmount = Mth.clamp(open, 0.0F, 1.0F);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // 注意：setupAnim 由父类在 render 内部调用，会覆盖外部设置的值，
        // 所以张开角度必须在这里应用（setOpen 只负责传值）。
        // 张开度映射到一个"小幅度"区间：最小 5.7°（不完全合死，留一条缝）、最大 ~30°
        float open = this.openAmount;
        this.upperShell.xRot = 0.10F + open * 0.42F;
        // 珍珠一直可见：壳永远不会完全合死，光点始终若隐若现
        this.pearl.visible = true;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, int color) {
        this.lowerShell.render(poseStack, buffer, packedLight, packedOverlay, color);
        this.upperShell.render(poseStack, buffer, packedLight, packedOverlay, color);
        if (this.pearl.visible) {
            this.pearl.render(poseStack, buffer, packedLight, packedOverlay, color);
        }
    }
}
