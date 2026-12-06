package dev.lumifox;

import dev.lumifox.registry.LumiFoxEntities;
import dev.lumifox.registry.LumiFoxItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import software.bernie.geckolib.GeckoLib;

@Mod(LumiFox.MOD_ID)
public final class LumiFox {
    public static final String MOD_ID = "lumifox";
    private static final ResourceLocation SPAWN_EGGS_TAB = ResourceLocation.withDefaultNamespace("spawn_eggs");

    public LumiFox(IEventBus modEventBus) {
        GeckoLib.initialize();
        LumiFoxEntities.ENTITY_TYPES.register(modEventBus);
        LumiFoxItems.ITEMS.register(modEventBus);

        modEventBus.addListener(LumiFoxEntities::registerAttributes);
        modEventBus.addListener(this::addCreativeItems);
    }

    private void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().equals(SPAWN_EGGS_TAB)) {
            event.accept(LumiFoxItems.LUMI_FOX_SPAWN_EGG.get());
        }
    }
}
