package com.h4rnf.autonomedrones;

import com.h4rnf.autonomedrones.registry.ModEntities;
import com.h4rnf.autonomedrones.registry.ModItems;
import com.h4rnf.autonomedrones.registry.ModCreativeTabs;
import com.h4rnf.autonomedrones.registry.ModBlocks;
import com.h4rnf.autonomedrones.registry.ModBlockEntities;
import com.h4rnf.autonomedrones.registry.ModMenus;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AutonomousDrones.MOD_ID)
public final class AutonomousDrones {
    public static final String MOD_ID = "autonomedrones";

    public AutonomousDrones() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModEntities.register(modEventBus);
        ModMenus.register(modEventBus);
    }
}
