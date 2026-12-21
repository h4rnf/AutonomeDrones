package com.h4rnf.autonomedrones.entity;

import com.h4rnf.autonomedrones.drone.DroneRole;
import com.h4rnf.autonomedrones.drone.DroneTask;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.common.util.BlockSnapshot;

import java.util.UUID;

public class DroneEntity extends PathfinderMob {
    private UUID owner;
    private DroneRole role = DroneRole.SCOUT;
    private DroneTask task = DroneTask.FOLLOW;
    private int taskCooldown;
    private int energy = 1000;
    private int maxEnergy = 1000;
    private int upgradeTier;
    private boolean parked;
    private BlockPos scoutTarget;
    private int returnTicks;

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
        setCustomName(Component.translatable("entity.autonomedrones.drone." + this.role.name().toLowerCase()));
        setCustomNameVisible(true);
        setNoGravity(this.role.isFlying());
    }

    public DroneRole getRole() { return role; }
    public DroneTask getTask() { return task; }
    public int getEnergy() { return energy; }
    public int getMaxEnergy() { return maxEnergy; }
    public int getUpgradeTier() { return upgradeTier; }
    public void chargeFromStation(int amount) { energy = Math.min(maxEnergy, energy + Math.max(0, amount)); }
    public boolean applyTerminalUpgrade(int tier) {
        if (tier != upgradeTier + 1 || tier > 3) return false;
        upgradeTier = tier;
        maxEnergy += 500;
        energy = maxEnergy;
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.28D + tier * 0.035D);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(12.0D + tier * 2.0D);
        setHealth(getMaxHealth());
        level().playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.ANVIL_USE,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.65F, 1.0F + tier * 0.12F);
        for (int i = 0; i < 12; i++) {
            double ox = (random.nextDouble() - 0.5D) * 0.8D;
            double oz = (random.nextDouble() - 0.5D) * 0.8D;
            level().addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD,
                    getX() + ox, getY() + 0.5D, getZ() + oz, 0.0D, 0.06D, 0.0D);
        }
        return true;
    }
    public UUID getOwnerUUID() { return owner; }
    public boolean isOwnedBy(Player player) { return owner != null && owner.equals(player.getUUID()); }

    public void setTask(DroneTask task) {
        this.task = task == null ? DroneTask.FOLLOW : task;
        this.parked = this.task == DroneTask.STAY;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || owner == null) return;

        Player ownerPlayer = level().getPlayerByUUID(owner);
        if (ownerPlayer == null || !ownerPlayer.isAlive()) {
            getNavigation().stop();
            return;
        }

        if (tickCount % 20 == 0) {
            if (distanceToSqr(ownerPlayer) < 16.0D && energy < maxEnergy) {
                energy = Math.min(maxEnergy, energy + 8 + upgradeTier * 2);
            } else if (!parked && task != DroneTask.STAY && energy > 0) {
                energy = Math.max(0, energy - energyCost());
            }
        }

        if (energy <= 100 && distanceToSqr(ownerPlayer) > 9.0D) {
            task = DroneTask.FOLLOW;
            parked = false;
            if (++returnTicks > 1200) returnTicks = 0;
            tickFollow(ownerPlayer);
            return;
        }
        if (energy <= 0 || parked) {
            getNavigation().stop();
            setDeltaMovement(getDeltaMovement().scale(0.25D));
            return;
        }

        if (tickCount % 10 != 0) return;
        switch (task) {
            case STAY -> getNavigation().stop();
            case SCOUT -> tickScout(ownerPlayer);
            case GUARD -> tickGuard(ownerPlayer);
            case MINE -> tickMine(ownerPlayer);
            case TRANSPORT -> tickTransport(ownerPlayer);
            case REPAIR -> tickRepair(ownerPlayer);
            case BUILD -> tickBuild(ownerPlayer);
            case FOLLOW -> tickFollow(ownerPlayer);
        }
    }

    private int energyCost() {
        return switch (task) {
            case SCOUT, GUARD, MINE, BUILD -> Math.max(1, 3 - upgradeTier);
            case TRANSPORT, REPAIR, FOLLOW -> 1;
            case STAY -> 0;
        };
    }

    private void tickFollow(Player target) {
        double distance = distanceToSqr(target);
        if (distance > 4.0D && distance < 1024.0D) {
            if (role.isFlying()) {
                Vec3 delta = target.position().add(0, 1.2D, 0).subtract(position());
                setDeltaMovement(delta.normalize().scale(Math.min(0.22D, 0.06D + delta.length() * 0.015D)));
            } else getNavigation().moveTo(target, 1.15D);
        } else if (role.isFlying()) setDeltaMovement(getDeltaMovement().scale(0.45D));
        else getNavigation().stop();
    }

    private void tickScout(Player target) {
        if (!role.isFlying()) { tickFollow(target); return; }
        if (scoutTarget == null || position().distanceToSqr(Vec3.atCenterOf(scoutTarget)) < 3
                || !level().isLoaded(scoutTarget)) {
            scoutTarget = target.blockPosition().offset(random.nextInt(17)-8, random.nextInt(5)-1, random.nextInt(17)-8);
        }
        Vec3 delta = Vec3.atCenterOf(scoutTarget).add(0,1,0).subtract(position());
        setDeltaMovement(delta.normalize().scale(Math.min(0.20D, 0.045D + delta.length()*0.012D)));
    }

    private void tickGuard(Player target) {
        LivingEntity threat = level().getEntitiesOfClass(Monster.class, new AABB(target.blockPosition()).inflate(12),
                mob -> mob.isAlive() && mob.hasLineOfSight(target)).stream()
                .min(java.util.Comparator.comparingDouble(target::distanceToSqr)).orElse(null);
        if (threat == null) { tickFollow(target); return; }
        if (distanceToSqr(threat) > 2.8D) {
            if (role.isFlying()) {
                Vec3 delta = threat.position().add(0,1,0).subtract(position());
                setDeltaMovement(delta.normalize().scale(0.24D));
            } else getNavigation().moveTo(threat, 1.25D);
        } else if (taskCooldown <= 0) {
            doHurtTarget(threat);
            taskCooldown = 20;
        }
        if (taskCooldown > 0) taskCooldown--;
    }

    private void tickMine(Player target) {
        if (role != DroneRole.MINER) { tickFollow(target); return; }
        if (taskCooldown > 0) { taskCooldown -= 10; return; }
        BlockPos origin = blockPosition();
        BlockPos candidate = null;
        double best = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-3,-2,-3), origin.offset(3,2,3))) {
            BlockState state = level().getBlockState(pos);
            if (state.isAir() || state.getDestroySpeed(level(),pos) < 0 || state.getDestroySpeed(level(),pos) > 5
                    || state.getBlock() == Blocks.BEDROCK || state.getBlock() == Blocks.END_PORTAL
                    || state.getBlock() == Blocks.END_PORTAL_FRAME) continue;
            if (pos.distToCenterSqr(target.position()) > 144) continue;
            double distance = pos.distToCenterSqr(position());
            if (distance < best) { best=distance; candidate=pos.immutable(); }
        }
        if (candidate == null) { tickFollow(target); return; }
        if (best > 4) { getNavigation().moveTo(candidate.getX()+0.5,candidate.getY(),candidate.getZ()+0.5,1); taskCooldown=20; return; }
        if (!mayModify(candidate, target)) { taskCooldown=40; return; }
        level().destroyBlock(candidate,true,this);
        taskCooldown=40;
    }

    private boolean mayModify(BlockPos pos, Player player) {
        if (!level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) return false;
        if (!level().isLoaded(pos) || pos.distToCenterSqr(player.position()) > 256) return false;
        BlockState state=level().getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level(),pos) < 0) return false;
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(level(), pos, state, player);
        return !MinecraftForge.EVENT_BUS.post(event) && !event.isCanceled();
    }

    private void tickTransport(Player target) {
        if (role != DroneRole.TRANSPORT) { tickFollow(target); return; }
        for (ItemEntity drop : level().getEntitiesOfClass(ItemEntity.class,
                new AABB(target.blockPosition()).inflate(8,4,8), item -> item.isAlive() && !item.hasPickUpDelay())) {
            ItemStack offered=drop.getItem().copy();
            target.getInventory().add(offered);
            if (offered.isEmpty()) drop.discard();
            else drop.getItem().setCount(offered.getCount());
        }
        tickFollow(target);
    }

    private void tickRepair(Player target) {
        if (role != DroneRole.REPAIR) { tickFollow(target); return; }
        if (target.getHealth()<target.getMaxHealth() && taskCooldown<=0 && distanceToSqr(target)<=64) {
            target.heal(1.0F); taskCooldown=60;
        }
        if(taskCooldown>0) taskCooldown-=10;
        tickFollow(target);
    }

    private void tickBuild(Player target) {
        if (role != DroneRole.BUILDER) { tickFollow(target); return; }
        if (taskCooldown > 0) { taskCooldown-=10; return; }
        BlockPos base = target.blockPosition().relative(target.getDirection(), 3);
        // Compact 3x3 shelter footprint: floor, two side walls and a rear wall.
        int[][] blueprint = {
                {-1,0,-1},{0,0,-1},{1,0,-1},
                {-1,1,-1},{1,1,-1},{-1,2,-1},{1,2,-1},
                {-1,0,0},{1,0,0},{-1,1,0},{1,1,0},{-1,2,0},{1,2,0},
                {-1,0,1},{0,0,1},{1,0,1}
        };
        for (int[] cell : blueprint) {
            BlockPos pos=base.offset(cell[0],cell[1],cell[2]);
            if (!level().isLoaded(pos) || !level().getBlockState(pos).isAir()
                    || pos.distToCenterSqr(target.position()) > 100 || !mayPlace(pos,target)) continue;
            ItemStack material=findBuildingMaterial(target);
            if(material.isEmpty()) { target.displayClientMessage(Component.literal("Дрону нужны доски или булыжник"),true); return; }
            BlockState placed=material.is(Blocks.COBBLESTONE.asItem()) ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.OAK_PLANKS.defaultBlockState();
            BlockEvent.EntityPlaceEvent event=new BlockEvent.EntityPlaceEvent(BlockSnapshot.create(level().dimension(), level(), pos, 3), placed, this);
            if(MinecraftForge.EVENT_BUS.post(event) || event.isCanceled()) continue;
            if(level().setBlock(pos,placed,3)) {
                if(!target.getAbilities().instabuild) material.shrink(1);
                energy=Math.max(0,energy-8);
                taskCooldown=10;
                return;
            }
        }
        target.displayClientMessage(Component.literal("Шаблон укрытия завершён или место занято"),true);
        setTask(DroneTask.FOLLOW);
    }

    private boolean mayPlace(BlockPos pos, Player player) {
        return level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)
                && pos.distToCenterSqr(player.position()) <= 100
                && level().getBlockState(pos).canBeReplaced();
    }

    private ItemStack findBuildingMaterial(Player player) {
        for(int i=0;i<player.getInventory().getContainerSize();i++) {
            ItemStack stack=player.getInventory().getItem(i);
            if(stack.is(Blocks.OAK_PLANKS.asItem()) || stack.is(Blocks.COBBLESTONE.asItem())) return stack;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if(level().isClientSide) return InteractionResult.SUCCESS;
        ItemStack held=player.getItemInHand(hand);
        if (isOwnedBy(player) && held.is(com.h4rnf.autonomedrones.registry.ModItems.DRONE_BATTERY.get())) {
            chargeFromStation(500);
            if (!player.getAbilities().instabuild) held.shrink(1);
            player.displayClientMessage(Component.literal("Заряд дрона: " + energy + "/" + maxEnergy), true);
            level().playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.BEACON_POWER_SELECT,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.6F, 1.4F);
            for (int i = 0; i < 8; i++) {
                double ox = (random.nextDouble() - 0.5D) * 0.7D;
                double oz = (random.nextDouble() - 0.5D) * 0.7D;
                level().addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD,
                        getX() + ox, getY() + 0.4D, getZ() + oz, 0.0D, 0.04D, 0.0D);
            }
            return InteractionResult.CONSUME;
        }
        if(isOwnedBy(player) && (held.is(net.minecraft.world.item.Items.REDSTONE)
                || held.is(net.minecraft.world.item.Items.GOLD_INGOT)
                || held.is(net.minecraft.world.item.Items.DIAMOND))) {
            if(upgradeTier>=3) {
                player.displayClientMessage(Component.literal("Максимальный уровень улучшения"),true);
            } else {
                if(!player.getAbilities().instabuild) held.shrink(1);
                upgradeTier++;
                maxEnergy+=500;
                energy=maxEnergy;
                player.displayClientMessage(Component.literal("Уровень улучшения дрона: "+upgradeTier),true);
            }
            return InteractionResult.CONSUME;
        }
        if(!isOwnedBy(player)) {
            player.displayClientMessage(Component.translatable("message.autonomedrones.not_owner"),true);
            return InteractionResult.CONSUME;
        }
        parked=!parked;
        player.displayClientMessage(Component.translatable(parked
                ?"message.autonomedrones.drone_stopped":"message.autonomedrones.drone_following"),true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if(owner!=null) tag.putUUID("DroneOwner",owner);
        tag.putString("DroneRole",role.name());
        tag.putString("DroneTask",task.name());
        tag.putBoolean("DroneParked",parked);
        tag.putInt("DroneEnergy",energy);
        tag.putInt("DroneMaxEnergy",maxEnergy);
        tag.putInt("DroneUpgradeTier",upgradeTier);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        owner=tag.hasUUID("DroneOwner")?tag.getUUID("DroneOwner"):null;
        role=DroneRole.byName(tag.getString("DroneRole"));
        try { task=DroneTask.valueOf(tag.getString("DroneTask")); } catch(IllegalArgumentException ignored) { task=DroneTask.FOLLOW; }
        parked=tag.getBoolean("DroneParked");
        maxEnergy=Math.max(100,tag.getInt("DroneMaxEnergy"));
        energy=Math.max(0,Math.min(maxEnergy,tag.getInt("DroneEnergy")));
        upgradeTier=Math.max(0,Math.min(3,tag.getInt("DroneUpgradeTier")));
        setNoGravity(role.isFlying());
    }
}
