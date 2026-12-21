package com.h4rnf.autonomedrones.registry;

import com.h4rnf.autonomedrones.AutonomousDrones;
import com.h4rnf.autonomedrones.drone.DroneRole;
import com.h4rnf.autonomedrones.item.DroneControllerItem;
import com.h4rnf.autonomedrones.item.DroneSpawnItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AutonomousDrones.MOD_ID);

    public static final RegistryObject<Item> DRONE_BATTERY = ITEMS.register("drone_battery", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> DRONE_CONTROLLER =
            ITEMS.register("drone_controller",
                    () -> new DroneControllerItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SCOUT_DRONE =
            ITEMS.register("scout_drone", () -> new DroneSpawnItem(DroneRole.SCOUT, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> DEFENDER_DRONE =
            ITEMS.register("defender_drone", () -> new DroneSpawnItem(DroneRole.DEFENDER, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> TRANSPORT_DRONE =
            ITEMS.register("transport_drone", () -> new DroneSpawnItem(DroneRole.TRANSPORT, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> MINER_DRONE =
            ITEMS.register("miner_drone", () -> new DroneSpawnItem(DroneRole.MINER, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BUILDER_DRONE =
            ITEMS.register("builder_drone", () -> new DroneSpawnItem(DroneRole.BUILDER, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> REPAIR_DRONE =
            ITEMS.register("repair_drone", () -> new DroneSpawnItem(DroneRole.REPAIR, new Item.Properties().stacksTo(1)));

    private ModItems() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        ModBlockItems.register(bus);
    }
}
