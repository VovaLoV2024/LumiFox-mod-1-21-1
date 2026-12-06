package dev.lumifox.client.renderer;

import dev.lumifox.client.model.LumiFoxModel;
import dev.lumifox.entity.LumiFoxEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class LumiFoxRenderer extends GeoEntityRenderer<LumiFoxEntity> {
    public LumiFoxRenderer(EntityRendererProvider.Context context) {
        super(context, new LumiFoxModel());
        this.shadowRadius = 0.35F;
    }
}
