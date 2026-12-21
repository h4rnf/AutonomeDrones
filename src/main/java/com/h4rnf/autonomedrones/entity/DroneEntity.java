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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class DroneEntity extends PathfinderMob {
    private UUID owner;
    private DroneRole role = DroneRole.SCOUT;
    private int followCooldown;
    private boolean parked;
    private DroneTask task = DroneTask.FOLLOW;
    private int taskCooldown;
    private BlockPos scoutTarget;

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

        if (++followCooldown < 10) return;
        followCooldown = 0;

        Player ownerPlayer = level().getPlayerByUUID(owner);
        if (ownerPlayer == null || !ownerPlayer.isAlive()) {
            getNavigation().stop();
            return;
        }

        switch (task) {
            case STAY -> {
                getNavigation().stop();
                setDeltaMovement(getDeltaMovement().scale(0.35D));
            }
            case SCOUT -> tickScout(ownerPlayer);
            case GUARD -> tickGuard(ownerPlayer);
            case MINE -> tickMine(ownerPlayer);
            case TRANSPORT -> tickTransport(ownerPlayer);\n            case REPAIR -> tickRepair(ownerPlayer);\n            case BUILD, FOLLOW -> tickFollow(ownerPlayer);
        }
    }


    private void tickFollow(Player target) {
        double distance = distanceToSqr(target);
        if (distance > 4.0D && distance < 1024.0D) {
            if (role.isFlying()) {
                Vec3 offset = target.position().add(0.0D, 1.2D, 0.0D).subtract(position());
                setDeltaMovement(offset.normalize().scale(Math.min(0.22D, 0.06D + offset.length() * 0.015D)));
            } else {
                getNavigation().moveTo(target, 1.15D);
            }
        } else if (role.isFlying()) {
            setDeltaMovement(getDeltaMovement().scale(0.45D));
        } else {
            getNavigation().stop();
        }
    }

    private void tickScout(Player target) {
        if (!role.isFlying()) {
            tickFollow(target);
            return;
        }
        if (scoutTarget == null || position().distanceToSqr(Vec3.atCenterOf(scoutTarget)) < 3.0D
                || !level().isLoaded(scoutTarget)) {
            int dx = random.nextInt(17) - 8;
            int dz = random.nextInt(17) - 8;
            scoutTarget = target.blockPosition().offset(dx, random.nextInt(5) - 1, dz);
        }
        Vec3 destination = Vec3.atCenterOf(scoutTarget).add(0, 1.0D, 0);
        Vec3 delta = destination.subtract(position());
        setDeltaMovement(delta.normalize().scale(Math.min(0.20D, 0.045D + delta.length() * 0.012D)));
    }

    private void tickGuard(Player target) {
        LivingEntity threat = level().getEntitiesOfClass(Monster.class,
                new AABB(target.blockPosition()).inflate(12.0D),
                mob -> mob.isAlive() && mob.hasLineOfSight(target))
                .stream().min(java.util.Comparator.comparingDouble(target::distanceToSqr)).orElse(null);
        if (threat == null) {
            tickFollow(target);
            return;
        }
        if (distanceToSqr(threat) > 2.8D) {
            if (role.isFlying()) {
                Vec3 delta = threat.position().add(0, 1.0D, 0).subtract(position());
                setDeltaMovement(delta.normalize().scale(0.24D));
            } else {
                getNavigation().moveTo(threat, 1.25D);
            }
        } else if (taskCooldown <= 0) {
            doHurtTarget(threat);
            taskCooldown = 20;
        }
        if (taskCooldown > 0) taskCooldown--;
    }

    private void tickMine(Player target) {
        if (role != DroneRole.MINER) {
            tickFollow(target);
            return;
        }
        if (taskCooldown > 0) {
            taskCooldown -= 10;
            return;
        }
        BlockPos origin = blockPosition();
        BlockPos candidate = null;
        double best = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-3, -2, -3), origin.offset(3, 2, 3))) {
            BlockState state = level().getBlockState(pos);
            if (state.isAir() || state.getDestroySpeed(level(), pos) < 0.0F
                    || state.getDestroySpeed(level(), pos) > 5.0F) continue;
            double distance = pos.distToCenterSqr(position());
            if (distance < best) {
                best = distance;
                candidate = pos.immutable();
            }
        }
        if (candidate == null) {
            tickFollow(target);
            return;
        }
        if (best > 4.0D) {
            getNavigation().moveTo(candidate.getX() + 0.5D, candidate.getY(), candidate.getZ() + 0.5D, 1.0D);
            taskCooldown = 20;
            return;
        }
        // Mining is deliberately restricted to ordinary nearby blocks; protected/claimed regions
        // should be handled by the server's protection hooks before this is expanded.
        level().destroyBlock(candidate, true, this);
        taskCooldown = 40;
    }


    private void tickTransport(Player target) {
        if (role != DroneRole.TRANSPORT) {
            tickFollow(target);
            return;
        }
        var drops = level().getEntitiesOfClass(ItemEntity.class,
                new AABB(target.blockPosition()).inflate(8.0D, 4.0D, 8.0D),
                item -> item.isAlive() && !item.hasPickUpDelay());
        for (ItemEntity drop : drops) {
            if (drop.getItem().isEmpty()) continue;
            ItemStack stack = drop.getItem();
            ItemStack offered = stack.copy();
            target.getInventory().add(offered);
            if (offered.isEmpty()) {
                drop.discard();
            } else {
                stack.setCount(offered.getCount());
            }
        }
        tickFollow(target);
    }

    private void tickRepair(Player target) {
        if (role != DroneRole.REPAIR) {
            tickFollow(target);
            return;
        }
        if (target.getHealth() < target.getMaxHealth() && taskCooldown <= 0
                && distanceToSqr(target) <= 64.0D) {
            target.heal(1.0F);
            taskCooldown = 60;
        }
        if (taskCooldown > 0) taskCooldown -= 10;
        tickFollow(target);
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
