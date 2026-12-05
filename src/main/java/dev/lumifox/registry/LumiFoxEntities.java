package dev.lumifox.registry;

import dev.lumifox.LumiFox;
import dev.lumifox.entity.LumiFoxEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class LumiFoxEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, LumiFox.MOD_ID);

    public static final Supplier<EntityType<LumiFoxEntity>> LUMI_FOX = ENTITY_TYPES.register("lumi_fox",
            () -> EntityType.Builder.of(LumiFoxEntity::new, MobCategory.CREATURE)
                    .sized(0.7F, 1.8F)
                    .clientTrackingRange(8)
                    .build(LumiFox.MOD_ID + ":lumi_fox"));

    private LumiFoxEntities() {
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(LUMI_FOX.get(), LumiFoxEntity.createAttributes().build());
    }
}
