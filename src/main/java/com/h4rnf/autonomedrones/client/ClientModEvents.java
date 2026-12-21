package com.h4rnf.autonomedrones.client;

import com.h4rnf.autonomedrones.AutonomousDrones;
import com.h4rnf.autonomedrones.registry.ModEntities;
import com.h4rnf.autonomedrones.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AutonomousDrones.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.DRONE.get(), DroneRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DroneModel.LAYER, DroneModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerScreens(net.minecraftforge.client.event.RegisterMenuScreensEvent event) {
        event.register(ModMenus.DRONE_CONTROLLER.get(), DroneControllerScreen::new);
    }
}
