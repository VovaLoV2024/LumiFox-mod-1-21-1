package dev.lumifox.registry;

import dev.lumifox.LumiFox;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class LumiFoxItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LumiFox.MOD_ID);

    public static final Supplier<SpawnEggItem> LUMI_FOX_SPAWN_EGG = ITEMS.register("lumi_fox_spawn_egg",
            () -> new SpawnEggItem(LumiFoxEntities.LUMI_FOX.get(), 0xD9772B, 0xF5E9D1, new Item.Properties()));

    private LumiFoxItems() {
    }
}
