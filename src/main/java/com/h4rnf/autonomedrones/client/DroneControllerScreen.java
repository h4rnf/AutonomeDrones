package com.h4rnf.autonomedrones.client;

import com.h4rnf.autonomedrones.drone.DroneTask;
import com.h4rnf.autonomedrones.menu.DroneControllerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DroneControllerScreen extends AbstractContainerScreen<DroneControllerMenu> {
    public DroneControllerScreen(DroneControllerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 300;
        imageHeight = 220;
    }

    @Override
    protected void init() {
        super.init();
        int left = leftPos;
        int top = topPos;
        for (int i = 0; i < menu.getDroneCount() && i < 6; i++) {
            final int index = i;
            addRenderableWidget(Button.builder(Component.literal("Дрон " + (i + 1)),
                    button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index))
                    .bounds(left + 8 + (i % 3) * 80, top + 28 + (i / 3) * 24, 76, 20).build());
        }

        String[] labels = {"Следовать", "Стоять", "Разведка", "Охрана", "Добыча", "Перенос", "Строить", "Ремонт"};
        for (int i = 0; i < labels.length; i++) {
            final int taskId = i;
            addRenderableWidget(Button.builder(Component.literal(labels[i]),
                    button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 10 + taskId))
                    .bounds(left + 8 + (i % 4) * 72, top + 100 + (i / 4) * 25, 68, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Всем"),
                    button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 30 + taskId))
                    .bounds(left + 8 + (i % 4) * 72, top + 150 + (i / 4) * 25, 68, 20).build());
        }
        String[] upgrades = {"Улучшить I", "Улучшить II", "Улучшить III"};
        for (int i = 0; i < upgrades.length; i++) {
            final int tier = i + 1;
            addRenderableWidget(Button.builder(Component.literal(upgrades[i]),
                    button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 49 + tier))
                    .bounds(left + 8 + i * 96, top + 195, 90, 20).build());
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xE020242B);
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + 22, 0xFF343B49);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, "Дроны: " + menu.getDroneCount(), 8, 8, 0xFFFFFF, false);
        int energy = menu.getSelectedEnergy();
        if (energy >= 0) graphics.drawString(font, "Энергия: " + energy + " / " + menu.getSelectedMaxEnergy(), 170, 8, 0x9FE8FF, false);
        graphics.drawString(font, "Команда для выбранного дрона или всей группы", 8, 82, 0xD6DCE8, false);
        graphics.drawString(font, "Уровень: " + menu.getSelectedUpgradeTier() + " / 3", 8, 190, 0xD6DCE8, false);
        graphics.drawString(font, "I: 8 железа   II: 6 золота   III: 3 алмаза", 8, 178, 0xAAB8CC, false);
    }
}
