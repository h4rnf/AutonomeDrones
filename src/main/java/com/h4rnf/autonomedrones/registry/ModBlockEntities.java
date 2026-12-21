package com.h4rnf.autonomedrones.registry;

import com.h4rnf.autonomedrones.AutonomousDrones;
import com.h4rnf.autonomedrones.block.DroneStorageBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, AutonomousDrones.MOD_ID);
    public static final RegistryObject<BlockEntityType<DroneStorageBlockEntity>> DRONE_STORAGE =
            TYPES.register("drone_storage", () -> BlockEntityType.Builder.of(
                    DroneStorageBlockEntity::new, ModBlocks.RESOURCE_CONTAINER.get()).build(null));
    private ModBlockEntities() {}
    public static void register(IEventBus bus) { TYPES.register(bus); }
}
