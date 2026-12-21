package com.h4rnf.autonomedrones.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import com.h4rnf.autonomedrones.entity.DroneEntity;

public class DroneServiceBlock extends Block {
    public enum Mode { CHARGER, DOCK, STORAGE }
    private final Mode mode;

    public DroneServiceBlock(Properties properties, Mode mode) {
        super(properties);
        this.mode = mode;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        var drones = level.getEntitiesOfClass(DroneEntity.class,
                new AABB(pos).inflate(5.0D),
                drone -> drone.isOwnedBy(player));
        if (mode == Mode.CHARGER || mode == Mode.DOCK) {
            int charged = 0;
            for (DroneEntity drone : drones) {
                if (drone.getEnergy() < drone.getMaxEnergy()) {
                    drone.chargeFromStation(mode == Mode.DOCK ? 1000 : 500);
                    if (mode == Mode.DOCK) {
                        drone.setHealth(drone.getMaxHealth());
                        drone.setTask(com.h4rnf.autonomedrones.drone.DroneTask.STAY);
                    }
                    charged++;
                }
            }
            player.displayClientMessage(Component.literal(charged > 0
                    ? (mode == Mode.DOCK ? "Дронов обслужено: " : "Зарядка дронов: ") + charged
                    : "Рядом нет дронов, которым нужна зарядка"), true);
        } else {
            player.displayClientMessage(Component.literal("Контейнер ресурсов: хранилище подключается к терминалу"), true);
        }
        return InteractionResult.CONSUME;
    }
}
