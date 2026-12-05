package dev.lumifox.client.renderer;

import dev.lumifox.LumiFox;
import dev.lumifox.client.model.LumiFoxModel;
import dev.lumifox.entity.LumiFoxEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class LumiFoxRenderer extends MobRenderer<LumiFoxEntity, LumiFoxModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            LumiFox.MOD_ID, "textures/entity/lumi_fox.png");

    public LumiFoxRenderer(EntityRendererProvider.Context context) {
        super(context, new LumiFoxModel(context.bakeLayer(LumiFoxModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(LumiFoxEntity entity) {
        return TEXTURE;
    }
}
