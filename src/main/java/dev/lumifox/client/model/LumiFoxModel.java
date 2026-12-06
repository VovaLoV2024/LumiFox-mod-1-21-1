package dev.lumifox.client.model;

import dev.lumifox.LumiFox;
import dev.lumifox.entity.LumiFoxEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public final class LumiFoxModel extends GeoModel<LumiFoxEntity> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(
            LumiFox.MOD_ID, "geo/vixen.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            LumiFox.MOD_ID, "textures/entity/vixen_rebecca.png");
    private static final ResourceLocation SLEEP_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            LumiFox.MOD_ID, "textures/entity/vixen_rebecca_sleep.png");
    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(
            LumiFox.MOD_ID, "animations/vixen.animation.json");

    @Override
    public ResourceLocation getModelResource(LumiFoxEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(LumiFoxEntity animatable) {
        return animatable.isSleeping() ? SLEEP_TEXTURE : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(LumiFoxEntity animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(LumiFoxEntity animatable, long instanceId,
                                    AnimationState<LumiFoxEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        var actualTail = getBone("Actual").orElse(null);
        var targetTail = getBone("Target").orElse(null);
        if (actualTail == null || targetTail == null) {
            return;
        }

        var initial = targetTail.getInitialSnapshot();
        Vec3 targetRotation = new Vec3(
                Math.toDegrees(initial.getRotX()),
                Math.toDegrees(initial.getRotY()),
                Math.toDegrees(initial.getRotZ()));
        Vec3 targetAnimation = new Vec3(
                Math.toDegrees(targetTail.getRotX() - initial.getRotX()),
                Math.toDegrees(targetTail.getRotY() - initial.getRotY()),
                Math.toDegrees(targetTail.getRotZ() - initial.getRotZ()));

        Vec3 tailRotation = animatable.updateTailPhysics(
                targetRotation, targetAnimation, animationState.getPartialTick());
        actualTail.setRotX((float) tailRotation.x);
        actualTail.setRotY((float) tailRotation.y);
        actualTail.setRotZ((float) tailRotation.z);
    }
}
