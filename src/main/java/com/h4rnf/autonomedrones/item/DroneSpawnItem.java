package com.h4rnf.autonomedrones.item;

import com.h4rnf.autonomedrones.drone.DroneRole;
import com.h4rnf.autonomedrones.entity.DroneEntity;
import com.h4rnf.autonomedrones.registry.ModEntities;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class DroneSpawnItem extends Item {
    private final DroneRole role;

    public DroneSpawnItem(DroneRole role, Properties properties) {
        super(properties);
        this.role = role;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            long ownedCount = level.getEntitiesOfClass(DroneEntity.class,
                    player.getBoundingBox().inflate(128.0D),
                    drone -> drone.isOwnedBy(player)).size();
            if (ownedCount >= 6) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable("message.autonomedrones.drone_limit"), true);
                return InteractionResultHolder.consume(stack);
            }
            DroneEntity drone = ModEntities.DRONE.get().create(level);
            if (drone != null) {
                drone.moveTo(player.getX(), player.getY() + 0.5D, player.getZ(),
                        player.getYRot(), 0.0F);
                drone.configure(role, player.getUUID());
                level.addFreshEntity(drone);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
