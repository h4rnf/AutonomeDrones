package com.h4rnf.autonomedrones.registry;

import com.h4rnf.autonomedrones.AutonomousDrones;
import com.h4rnf.autonomedrones.block.DroneServiceBlock;
import com.h4rnf.autonomedrones.block.DroneStorageBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, AutonomousDrones.MOD_ID);

    public static final RegistryObject<Block> CHARGING_STATION = BLOCKS.register("charging_station",
            () -> new DroneServiceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.0F, 6.0F).requiresCorrectToolForDrops(),
                    DroneServiceBlock.Mode.CHARGER));
    public static final RegistryObject<Block> DRONE_DOCK = BLOCKS.register("drone_dock",
            () -> new DroneServiceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
                    .strength(3.5F, 6.0F).requiresCorrectToolForDrops(),
                    DroneServiceBlock.Mode.DOCK));
    public static final RegistryObject<Block> RESOURCE_CONTAINER = BLOCKS.register("resource_container",
            () -> new DroneStorageBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
                    .strength(2.5F, 6.0F)));

    private ModBlocks() {}
    public static void register(IEventBus bus) { BLOCKS.register(bus); }
}
