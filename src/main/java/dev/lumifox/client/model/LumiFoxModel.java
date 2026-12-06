package dev.lumifox.client.model;

import dev.lumifox.LumiFox;
import dev.lumifox.entity.LumiFoxEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class LumiFoxModel extends GeoModel<LumiFoxEntity> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(
            LumiFox.MOD_ID, "geo/vixen.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            LumiFox.MOD_ID, "textures/entity/vixen_rebecca.png");
    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(
            LumiFox.MOD_ID, "animations/vixen.animation.json");

    @Override
    public ResourceLocation getModelResource(LumiFoxEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(LumiFoxEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(LumiFoxEntity animatable) {
        return ANIMATION;
    }
}
