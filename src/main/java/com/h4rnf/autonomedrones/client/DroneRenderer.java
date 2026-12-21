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
            case SCOUT -> "amethyst_block";
            case DEFENDER -> "redstone_block";
            case TRANSPORT -> "gold_block";
            case MINER -> "raw_iron_block";
            case BUILDER -> "copper_block";
            case REPAIR -> "emerald_block";
        };
        return new ResourceLocation("minecraft", "textures/block/" + texture + ".png");
    }
}
