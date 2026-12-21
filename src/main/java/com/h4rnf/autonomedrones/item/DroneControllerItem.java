package com.h4rnf.autonomedrones.item;

import com.h4rnf.autonomedrones.entity.DroneEntity;
import com.h4rnf.autonomedrones.menu.DroneControllerMenu;
import com.h4rnf.autonomedrones.registry.ModMenus;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

import java.util.List;
import java.util.UUID;

public final class DroneControllerItem extends Item {
    public DroneControllerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player,
                                                   net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            List<UUID> droneIds = level.getEntitiesOfClass(DroneEntity.class,
                    player.getBoundingBox().inflate(128.0D),
                    drone -> drone.isOwnedBy(player)).stream()
                    .map(DroneEntity::getUUID).limit(64).toList();

            NetworkHooks.openScreen(serverPlayer,
                    new SimpleMenuProvider((id, inventory, owner) ->
                            new DroneControllerMenu(id, inventory, droneIds),
                            Component.translatable("item.autonomedrones.drone_controller")),
                    buffer -> {
                        buffer.writeVarInt(droneIds.size());
                        droneIds.forEach(buffer::writeUUID);
                    });
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
