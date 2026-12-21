package com.h4rnf.autonomedrones.entity;

import com.h4rnf.autonomedrones.drone.DroneRole;
import com.h4rnf.autonomedrones.drone.DroneTask;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class DroneEntity extends PathfinderMob {
    private UUID owner;
    private DroneRole role = DroneRole.SCOUT;
    private int followCooldown;
    private boolean parked;
    private DroneTask task = DroneTask.FOLLOW;

    public DroneEntity(EntityType<? extends DroneEntity> type, Level level) {
        super(type, level);
        this.moveControl = new MoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FLYING_SPEED, 0.35D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    public void configure(DroneRole role, UUID owner) {
        this.role = role == null ? DroneRole.SCOUT : role;
        this.owner = owner;
        setCustomName(Component.translatable("entity.autonomedrones.drone." +
                this.role.name().toLowerCase()));
        setCustomNameVisible(true);
        setNoGravity(this.role.isFlying());
    }

    public DroneRole getRole() {
        return role;
    }

    public DroneTask getTask() { return task; }

    public void setTask(DroneTask task) {
        this.task = task == null ? DroneTask.FOLLOW : task;
        this.parked = this.task == DroneTask.STAY;
    }

    public UUID getOwnerUUID() {
        return owner;
    }

    public boolean isOwnedBy(Player player) {
        return owner != null && owner.equals(player.getUUID());
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || owner == null || parked) {
            return;
        }

        if (++followCooldown < 10) {
            return;
        }
        followCooldown = 0;

        Player target = level().getPlayerByUUID(owner);
        if (target == null || !target.isAlive()) {
            getNavigation().stop();
            return;
        }

        double distance = distanceToSqr(target);
        if (distance > 4.0D && distance < 1024.0D) {
            if (role.isFlying()) {
                Vec3 offset = target.position().add(0.0D, 1.2D, 0.0D).subtract(position());
                Vec3 motion = offset.normalize().scale(Math.min(0.22D, 0.06D + offset.length() * 0.015D));
                setDeltaMovement(motion);
            } else {
                getNavigation().moveTo(target, 1.15D);
            }
        } else if (role.isFlying()) {
            setDeltaMovement(getDeltaMovement().scale(0.45D));
        } else {
            getNavigation().stop();
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!isOwnedBy(player)) {
            player.displayClientMessage(
                    Component.translatable("message.autonomedrones.not_owner"), true);
            return InteractionResult.CONSUME;
        }

        parked = !parked;
        player.displayClientMessage(
                Component.translatable(parked
                        ? "message.autonomedrones.drone_stopped"
                        : "message.autonomedrones.drone_following"), true);
        return InteractionResult.CONSUME;
    }


    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (owner != null) {
            tag.putUUID("DroneOwner", owner);
        }
        tag.putString("DroneRole", role.name());
        tag.putBoolean("DroneParked", parked);
        tag.putString("DroneTask", task.name());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        owner = tag.hasUUID("DroneOwner") ? tag.getUUID("DroneOwner") : null;
        role = DroneRole.byName(tag.getString("DroneRole"));
        parked = tag.getBoolean("DroneParked");
        try { task = DroneTask.valueOf(tag.getString("DroneTask")); } catch (IllegalArgumentException ignored) { task = parked ? DroneTask.STAY : DroneTask.FOLLOW; }
        setNoGravity(role.isFlying());
    }
}
