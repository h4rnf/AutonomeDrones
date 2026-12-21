package com.h4rnf.autonomedrones.menu;

import com.h4rnf.autonomedrones.drone.DroneTask;
import com.h4rnf.autonomedrones.entity.DroneEntity;
import com.h4rnf.autonomedrones.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class DroneControllerMenu extends AbstractContainerMenu {
    private final Inventory inventory;
    private final List<UUID> droneIds;
    private int selectedIndex;

    public DroneControllerMenu(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, readIds(buffer));
    }

    public DroneControllerMenu(int containerId, Inventory inventory, List<UUID> droneIds) {
        super(ModMenus.DRONE_CONTROLLER.get(), containerId);
        this.inventory = inventory;
        this.droneIds = new ArrayList<>(droneIds);
    }

    private static List<UUID> readIds(FriendlyByteBuf buffer) {
        int count = Math.min(buffer.readVarInt(), 64);
        List<UUID> ids = new ArrayList<>(count);
        for (int i = 0; i < count; i++) ids.add(buffer.readUUID());
        return ids;
    }

    public int getDroneCount() {
        return droneIds.size();
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public int getSelectedEnergy() {
        DroneEntity drone = findOwnedDrone(inventory.player.level(), inventory.player, getDroneId(selectedIndex));
        return drone == null ? -1 : drone.getEnergy();
    }

    public int getSelectedUpgradeTier() {
        DroneEntity drone = findOwnedDrone(inventory.player.level(), inventory.player, getDroneId(selectedIndex));
        return drone == null ? 0 : drone.getUpgradeTier();
    }

    public int getSelectedMaxEnergy() {
        DroneEntity drone = findOwnedDrone(inventory.player.level(), inventory.player, getDroneId(selectedIndex));
        return drone == null ? 0 : drone.getMaxEnergy();
    }

    public UUID getDroneId(int index) {
        return index >= 0 && index < droneIds.size() ? droneIds.get(index) : null;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId >= 0 && buttonId < droneIds.size()) {
            selectedIndex = buttonId;
            return true;
        }
        if (buttonId >= 10 && buttonId < 10 + DroneTask.values().length) {
            DroneTask task = DroneTask.byId(buttonId - 10);
            UUID id = getDroneId(selectedIndex);
            if (id == null) return false;
            DroneEntity drone = findOwnedDrone(player.level(), player, id);
            if (drone == null) return false;
            drone.setTask(task);
            return true;
        }
        if (buttonId >= 50 && buttonId <= 52) {
            UUID id = getDroneId(selectedIndex);
            DroneEntity drone = id == null ? null : findOwnedDrone(player.level(), player, id);
            int nextTier = buttonId - 49;
            if (drone == null || nextTier != drone.getUpgradeTier() + 1) return false;
            net.minecraft.world.item.Item required = switch (nextTier) {
                case 1 -> net.minecraft.world.item.Items.IRON_INGOT;
                case 2 -> net.minecraft.world.item.Items.GOLD_INGOT;
                case 3 -> net.minecraft.world.item.Items.DIAMOND;
                default -> net.minecraft.world.item.Items.AIR;
            };
            int cost = nextTier == 1 ? 8 : nextTier == 2 ? 6 : 3;
            if (!player.getAbilities().instabuild && !removeItems(player, required, cost)) return false;
            return drone.applyTerminalUpgrade(nextTier);
        }
        if (buttonId >= 30 && buttonId < 30 + DroneTask.values().length) {
            DroneTask task = DroneTask.byId(buttonId - 30);
            boolean changed = false;
            for (UUID id : droneIds) {
                DroneEntity drone = findOwnedDrone(player.level(), player, id);
                if (drone != null) {
                    drone.setTask(task);
                    changed = true;
                }
            }
            return changed;
        }
        return false;
    }

    private static boolean removeItems(Player player, net.minecraft.world.item.Item item, int amount) {
        int found = 0;
        for (ItemStack stack : player.getInventory().items) if (stack.is(item)) found += stack.getCount();
        if (found < amount) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Недостаточно ресурсов: нужно " + amount + " " + item.getDescription().getString()), true);
            return false;
        }
        int remaining = amount;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item) && remaining > 0) {
                int taken = Math.min(remaining, stack.getCount());
                stack.shrink(taken);
                remaining -= taken;
            }
        }
        return true;
    }

    private static DroneEntity findOwnedDrone(Level level, Player player, UUID id) {
        for (DroneEntity drone : level.getEntitiesOfClass(DroneEntity.class,
                player.getBoundingBox().inflate(128.0D), entity -> entity.getUUID().equals(id))) {
            if (drone.isOwnedBy(player)) return drone;
        }
        return null;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
