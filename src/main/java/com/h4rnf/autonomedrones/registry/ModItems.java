package com.h4rnf.autonomedrones.registry;

import com.h4rnf.autonomedrones.AutonomousDrones;
import com.h4rnf.autonomedrones.item.DroneControllerItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AutonomousDrones.MOD_ID);

    public static final RegistryObject<Item> DRONE_CONTROLLER =
            ITEMS.register("drone_controller",
                    () -> new DroneControllerItem(new Item.Properties().stacksTo(1)));

    private ModItems() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
