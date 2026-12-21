package com.h4rnf.autonomedrones.client;

import com.h4rnf.autonomedrones.entity.DroneEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class DroneRenderer extends MobRenderer<DroneEntity, DroneModel> {

    public DroneRenderer(EntityRendererProvider.Context context) {
        super(context, new DroneModel(context.bakeLayer(DroneModel.LAYER)), 0.25F);
    }

    @Override
    public ResourceLocation getTextureLocation(DroneEntity entity) {
        String texture = switch (entity.getRole()) {
            case SCOUT -> "light_blue_concrete";
            case DEFENDER -> "red_concrete";
            case TRANSPORT -> "yellow_concrete";
            case MINER -> "deepslate_tiles";
            case BUILDER -> "orange_concrete";
            case REPAIR -> "lime_concrete";
        };
        return new ResourceLocation("minecraft", "textures/block/" + texture + ".png");
    }
}
