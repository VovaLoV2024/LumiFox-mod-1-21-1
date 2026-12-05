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

    private static final int FUR = 0xFFFF_FFFF;
    private static final int FUR_ACCENT = 0xFFFFE0B8;
    private static final int CREAM = 0xFFFFFFFF;
    private static final int INNER_EAR = 0xFFFFB6AD;
    private static final int EYE = 0xFF211914;
    private static final int NOSE = 0xFF30221C;

    private final ModelPart leftEar;
    private final ModelPart rightEar;
    private final ModelPart leftEarInner;
    private final ModelPart rightEarInner;
    private final ModelPart leftEye;
    private final ModelPart rightEye;
    private final ModelPart muzzle;
    private final ModelPart nose;
    private final ModelPart chest;
    private final ModelPart tailBase;
    private final ModelPart tailMid;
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
        this.tailBase = root.getChild("tail_base");
        this.tailMid = this.tailBase.getChild("tail_mid");
        this.tailTip = this.tailMid.getChild("tail_tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // A slightly narrower waist and broader shoulders give Lumi a more
        // recognisably upright, anthropomorphic silhouette while staying voxel-friendly.
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.25F, -8.0F, -4.0F, 8.5F, 8.0F, 8.0F), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-3.5F, 0.0F, -2.25F, 7.0F, 12.0F, 4.5F), PartPose.ZERO);

        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-2.5F, -2.0F, -1.75F, 3.5F, 12.0F, 3.5F),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror()
                .addBox(-1.0F, -2.0F, -1.75F, 3.5F, 12.0F, 3.5F),
                PartPose.offset(5.0F, 2.0F, 0.0F));

        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-1.8F, 0.0F, -2.0F, 3.6F, 12.0F, 4.0F),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror()
                .addBox(-1.8F, 0.0F, -2.0F, 3.6F, 12.0F, 4.0F),
                PartPose.offset(1.9F, 12.0F, 0.0F));

        // Tall, separate ears with inset inner-ear panels.
        root.addOrReplaceChild("left_ear", box(-4.0F, -13.5F, -1.0F, 2.5F, 5.5F, 2.0F),
                PartPose.offset(-0.15F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_ear", box(1.5F, -13.5F, -1.0F, 2.5F, 5.5F, 2.0F),
                PartPose.offset(0.15F, 0.0F, 0.0F));
        root.addOrReplaceChild("left_ear_inner", box(-3.45F, -12.4F, -1.075F, 1.4F, 3.9F, 0.12F),
                PartPose.ZERO);
        root.addOrReplaceChild("right_ear_inner", box(2.05F, -12.4F, -1.075F, 1.4F, 3.9F, 0.12F),
                PartPose.ZERO);

        // Face details are kept as their own surfaces for clear pixel-art colours.
        root.addOrReplaceChild("left_eye", box(-2.65F, -5.2F, -4.08F, 1.15F, 1.25F, 0.12F),
                PartPose.ZERO);
        root.addOrReplaceChild("right_eye", box(1.5F, -5.2F, -4.08F, 1.15F, 1.25F, 0.12F),
                PartPose.ZERO);
        root.addOrReplaceChild("muzzle", box(-2.1F, -3.9F, -5.45F, 4.2F, 2.1F, 1.9F),
                PartPose.ZERO);
        root.addOrReplaceChild("nose", box(-0.55F, -4.0F, -6.25F, 1.1F, 0.8F, 0.85F),
                PartPose.ZERO);

        root.addOrReplaceChild("chest", box(-2.0F, 2.2F, -2.31F, 4.0F, 8.9F, 0.12F),
                PartPose.ZERO);

        // The tail is a three-link articulated chain. Its pivot starts at the
        // lower back, not at the middle of the torso, so it stays attached while walking.
        PartDefinition tail = root.addOrReplaceChild("tail_base",
                CubeListBuilder.create().texOffs(0, 40)
                        .addBox(-1.65F, -1.65F, 0.0F, 3.3F, 3.3F, 5.4F),
                PartPose.offset(0.0F, 8.5F, 1.8F));
        PartDefinition tailMiddle = tail.addOrReplaceChild("tail_mid",
                CubeListBuilder.create().texOffs(20, 40)
                        .addBox(-1.4F, -1.4F, 0.0F, 2.8F, 2.8F, 5.2F),
                PartPose.offset(0.0F, 0.0F, 4.8F));
        tailMiddle.addOrReplaceChild("tail_tip",
                CubeListBuilder.create().texOffs(40, 40)
                        .addBox(-1.2F, -1.2F, 0.0F, 2.4F, 2.4F, 3.2F),
                PartPose.offset(0.0F, 0.0F, 4.7F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static CubeListBuilder box(float x, float y, float z, float width, float height, float depth) {
        return CubeListBuilder.create().texOffs(48, 0)
                .addBox(x, y, z, width, height, depth, CubeDeformation.NONE);
    }

    @Override
    public void setupAnim(LumiFoxEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        float walk = Mth.sin(limbSwing * 0.65F) * limbSwingAmount;
        float idle = Mth.sin(ageInTicks * 0.075F);
        float wag = Mth.sin(ageInTicks * 0.18F);

        // The ears react subtly to idle motion and movement.
        this.leftEar.zRot = -0.035F + idle * 0.035F - walk * 0.035F;
        this.rightEar.zRot = 0.035F - idle * 0.035F + walk * 0.035F;
        this.leftEar.xRot = -0.025F + Mth.sin(ageInTicks * 0.11F) * 0.025F;
        this.rightEar.xRot = -0.025F + Mth.sin(ageInTicks * 0.11F + 0.4F) * 0.025F;

        // Tail sway is distributed across three pivots instead of rotating one rigid slab.
        this.tailBase.xRot = -0.38F + walk * 0.10F + Mth.sin(ageInTicks * 0.10F) * 0.035F;
        this.tailBase.yRot = wag * 0.16F;
        this.tailBase.zRot = Mth.sin(ageInTicks * 0.13F) * 0.10F;
        this.tailMid.xRot = -0.10F + Mth.sin(ageInTicks * 0.16F + 0.8F) * 0.11F + walk * 0.08F;
        this.tailMid.yRot = wag * 0.12F;
        this.tailTip.xRot = 0.12F + Mth.sin(ageInTicks * 0.20F + 1.4F) * 0.13F;
        this.tailTip.yRot = wag * 0.08F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               int color) {
        super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, FUR);

        poseStack.pushPose();
        this.head.translateAndRotate(poseStack);
        renderPart(this.leftEar, poseStack, buffer, packedLight, packedOverlay, FUR_ACCENT);
        renderPart(this.rightEar, poseStack, buffer, packedLight, packedOverlay, FUR_ACCENT);
        renderPart(this.leftEarInner, poseStack, buffer, packedLight, packedOverlay, INNER_EAR);
        renderPart(this.rightEarInner, poseStack, buffer, packedLight, packedOverlay, INNER_EAR);
        renderPart(this.leftEye, poseStack, buffer, packedLight, packedOverlay, EYE);
        renderPart(this.rightEye, poseStack, buffer, packedLight, packedOverlay, EYE);
        renderPart(this.muzzle, poseStack, buffer, packedLight, packedOverlay, CREAM);
        renderPart(this.nose, poseStack, buffer, packedLight, packedOverlay, NOSE);
        poseStack.popPose();

        poseStack.pushPose();
        this.body.translateAndRotate(poseStack);
        renderPart(this.chest, poseStack, buffer, packedLight, packedOverlay, CREAM);
        this.tailBase.render(poseStack, buffer, packedLight, packedOverlay, FUR);
        poseStack.popPose();
    }

    private static void renderPart(ModelPart part, PoseStack poseStack, VertexConsumer buffer, int packedLight,
                                   int packedOverlay, int color) {
        part.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
