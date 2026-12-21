package com.h4rnf.autonomedrones.registry;

import com.h4rnf.autonomedrones.AutonomousDrones;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AutonomousDrones.MOD_ID);

    public static final RegistryObject<CreativeModeTab> DRONES =
            TABS.register("drones", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.autonomedrones"))
                    .icon(() -> new ItemStack(ModItems.DRONE_CONTROLLER.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.DRONE_CONTROLLER.get());
                        output.accept(ModItems.DRONE_BATTERY.get());
                        output.accept(ModItems.SCOUT_DRONE.get());
                        output.accept(ModItems.DEFENDER_DRONE.get());
                        output.accept(ModItems.TRANSPORT_DRONE.get());
                        output.accept(ModItems.MINER_DRONE.get());
                        output.accept(ModItems.BUILDER_DRONE.get());
                        output.accept(ModItems.REPAIR_DRONE.get());
                        output.accept(ModBlockItems.CHARGING_STATION.get());
                        output.accept(ModBlockItems.DRONE_DOCK.get());
                        output.accept(ModBlockItems.RESOURCE_CONTAINER.get());
                    }).build());

    private ModCreativeTabs() {}

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }
}
