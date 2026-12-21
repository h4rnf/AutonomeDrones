package com.h4rnf.autonomedrones.registry;

import com.h4rnf.autonomedrones.AutonomousDrones;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AutonomousDrones.MOD_ID);
    public static final RegistryObject<Item> CHARGING_STATION = ITEMS.register("charging_station",
            () -> new BlockItem(ModBlocks.CHARGING_STATION.get(), new Item.Properties()));
    public static final RegistryObject<Item> DRONE_DOCK = ITEMS.register("drone_dock",
            () -> new BlockItem(ModBlocks.DRONE_DOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> RESOURCE_CONTAINER = ITEMS.register("resource_container",
            () -> new BlockItem(ModBlocks.RESOURCE_CONTAINER.get(), new Item.Properties()));
    private ModBlockItems() {}
    public static void register(IEventBus bus) { ITEMS.register(bus); }
}
