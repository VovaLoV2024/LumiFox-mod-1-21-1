package dev.lumifox.client.model;

import dev.lumifox.LumiFox;
import dev.lumifox.entity.LumiFoxEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class LumiFoxModel extends HumanoidModel<LumiFoxEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(LumiFox.MOD_ID, "lumi_fox"), "main");

    private static final int FUR = 0xFFD9772B;
    private static final int CREAM = 0xFFF5E9D1;
    private static final int INNER_EAR = 0xFFE9A2A0;
    private static final int NOSE = 0xFF352720;

    private final ModelPart leftEar;
    private final ModelPart rightEar;
    private final ModelPart leftEarInner;
    private final ModelPart rightEarInner;
    private final ModelPart leftEye;
    private final ModelPart rightEye;
    private final ModelPart muzzle;
    private final ModelPart nose;
    private final ModelPart chest;
    private final ModelPart tail;
    private final ModelPart tailTip;

    public LumiFoxModel(ModelPart root) {
        super(root, RenderType::entityCutoutNoCull);
        this.leftEar = root.getChild("left_ear");
        this.rightEar = root.getChild("right_ear");
        this.leftEarInner = root.getChild("left_ear_inner");
        this.rightEarInner = root.getChild("right_ear_inner");
        this.leftEye = root.getChild("left_eye");
        this.rightEye = root.getChild("right_eye");
        this.muzzle = root.getChild("muzzle");
        this.nose = root.getChild("nose");
        this.chest = root.getChild("chest");
        this.tail = root.getChild("tail");
        this.tailTip = root.getChild("tail_tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror()
                .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror()
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(1.9F, 12.0F, 0.0F));

        root.addOrReplaceChild("left_ear", box(-4.0F, -13.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("right_ear", box(2.0F, -13.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("left_ear_inner", box(-3.5F, -12.0F, -1.08F, 1.0F, 3.0F, 0.1F), PartPose.ZERO);
        root.addOrReplaceChild("right_ear_inner", box(2.5F, -12.0F, -1.08F, 1.0F, 3.0F, 0.1F), PartPose.ZERO);
        root.addOrReplaceChild("left_eye", box(-2.6F, -5.2F, -4.08F, 1.0F, 1.0F, 0.1F), PartPose.ZERO);
        root.addOrReplaceChild("right_eye", box(1.6F, -5.2F, -4.08F, 1.0F, 1.0F, 0.1F), PartPose.ZERO);
        root.addOrReplaceChild("muzzle", box(-2.0F, -4.0F, -5.5F, 4.0F, 2.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("nose", box(-0.5F, -3.8F, -6.4F, 1.0F, 0.8F, 0.8F), PartPose.ZERO);
        root.addOrReplaceChild("chest", box(-2.0F, 3.0F, -2.08F, 4.0F, 8.0F, 0.1F), PartPose.ZERO);
        root.addOrReplaceChild("tail", box(-2.0F, 4.0F, 2.0F, 4.0F, 4.0F, 7.0F), PartPose.ZERO);
        root.addOrReplaceChild("tail_tip", box(-1.5F, 4.25F, 7.0F, 3.0F, 3.5F, 2.0F), PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static CubeListBuilder box(float x, float y, float z, float width, float height, float depth) {
        return CubeListBuilder.create().texOffs(0, 0)
                .addBox(x, y, z, width, height, depth, CubeDeformation.NONE);
    }

    @Override
    public void setupAnim(LumiFoxEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        float wag = Mth.sin(ageInTicks * 0.12F) * 0.12F;
        this.tail.xRot = 0.5F + wag;
        this.tailTip.xRot = this.tail.xRot;
        this.tail.zRot = Mth.sin(ageInTicks * 0.08F) * 0.08F;
        this.tailTip.zRot = this.tail.zRot;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               int color) {
        super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, FUR);

        poseStack.pushPose();
        this.head.translateAndRotate(poseStack);
        renderPart(this.leftEar, poseStack, buffer, packedLight, packedOverlay, FUR);
        renderPart(this.rightEar, poseStack, buffer, packedLight, packedOverlay, FUR);
        renderPart(this.leftEarInner, poseStack, buffer, packedLight, packedOverlay, INNER_EAR);
        renderPart(this.rightEarInner, poseStack, buffer, packedLight, packedOverlay, INNER_EAR);
        renderPart(this.leftEye, poseStack, buffer, packedLight, packedOverlay, NOSE);
        renderPart(this.rightEye, poseStack, buffer, packedLight, packedOverlay, NOSE);
        renderPart(this.muzzle, poseStack, buffer, packedLight, packedOverlay, CREAM);
        renderPart(this.nose, poseStack, buffer, packedLight, packedOverlay, NOSE);
        poseStack.popPose();

        poseStack.pushPose();
        this.body.translateAndRotate(poseStack);
        renderPart(this.chest, poseStack, buffer, packedLight, packedOverlay, CREAM);
        renderPart(this.tail, poseStack, buffer, packedLight, packedOverlay, FUR);
        renderPart(this.tailTip, poseStack, buffer, packedLight, packedOverlay, CREAM);
        poseStack.popPose();
    }

    private static void renderPart(ModelPart part, PoseStack poseStack, VertexConsumer buffer, int packedLight,
                                  int packedOverlay, int color) {
        part.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
