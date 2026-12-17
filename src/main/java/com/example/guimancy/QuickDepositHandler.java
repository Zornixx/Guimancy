package com.example.guimancy;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;


@EventBusSubscriber(
        modid = Guimancy.MODID,
        value = Dist.CLIENT
)
public final class QuickDepositHandler {

    private QuickDepositHandler() {
    }

    private static final int LEFT_MOUSE_BUTTON =
            InputConstants.MOUSE_BUTTON_LEFT;

    private static final int MAIN_INVENTORY_START = 9;
    private static final int MAIN_INVENTORY_END = 35;
    private static final int HOTBAR_START = 0;


    @SubscribeEvent
    public static void onMousePressed(
            ScreenEvent.MouseButtonPressed.Pre event
    ) {

        if (event.getButton() != LEFT_MOUSE_BUTTON) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (!InputConstants.isKeyDown(InputConstants.KEY_SPACE)) {
            return;
        }

        if (minecraft.hasShiftDown()) {
            return;
        }

        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }

        if (minecraft.player == null
                || minecraft.gameMode == null) {
            return;
        }

        AbstractContainerMenu menu = screen.getMenu();

        if (minecraft.player.containerMenu != menu
                || !isSupportedInventory(menu)
                || !menu.getCarried().isEmpty()) {
            return;
        }

        Inventory playerInventory =
                minecraft.player.getInventory();

        Slot clickedSlot = InventorySlotUtils.findSlotAt(
                screen,
                event.getMouseX(),
                event.getMouseY()
        );

        if (clickedSlot == null) {
            return;
        }

        if (clickedSlot.container == playerInventory) {

            int inventoryIndex = clickedSlot.getSlotIndex();

            boolean includeHotbar =
                    Config.INCLUDE_HOTBAR_WHEN_DEPOSITING.get();

            int firstAllowedSlot = includeHotbar
                    ? HOTBAR_START
                    : MAIN_INVENTORY_START;

            if (inventoryIndex < firstAllowedSlot
                    || inventoryIndex > MAIN_INVENTORY_END) {
                return;
            }

            event.setCanceled(true);

            depositPlayerInventory(
                    minecraft,
                    menu,
                    playerInventory,
                    firstAllowedSlot
            );

            return;
        }

        event.setCanceled(true);

        withdrawContainerInventory(
                minecraft,
                menu,
                playerInventory
        );
    }

    private static boolean isSupportedInventory(
            AbstractContainerMenu menu
    ) {

        return menu instanceof ChestMenu
                || menu instanceof ShulkerBoxMenu
                || menu instanceof HopperMenu
                || menu instanceof DispenserMenu
                || menu instanceof AbstractFurnaceMenu;
    }

    private static Slot findSlotAt(
            AbstractContainerScreen<?> screen,
            double mouseX,
            double mouseY
    ) {

        double relativeX = mouseX - screen.getLeftPos();
        double relativeY = mouseY - screen.getTopPos();

        for (Slot slot : screen.getMenu().slots) {

            if (!slot.isActive()) {
                continue;
            }

            boolean hovering =
                    relativeX >= slot.x - 1
                            && relativeX < slot.x + 17
                            && relativeY >= slot.y - 1
                            && relativeY < slot.y + 17;

            if (hovering) {
                return slot;
            }
        }

        return null;
    }

    private static void depositPlayerInventory(
            Minecraft minecraft,
            AbstractContainerMenu menu,
            Inventory playerInventory,
            int firstAllowedSlot
    ) {

        for (int menuSlotIndex = 0;
             menuSlotIndex < menu.slots.size();
             menuSlotIndex++) {

            Slot slot = menu.getSlot(menuSlotIndex);

            if (slot.container != playerInventory) {
                continue;
            }

            int inventoryIndex = slot.getSlotIndex();

            if (inventoryIndex < firstAllowedSlot
                    || inventoryIndex > MAIN_INVENTORY_END) {
                continue;
            }

            if (!slot.hasItem()
                    || !slot.mayPickup(minecraft.player)) {
                continue;
            }

            minecraft.gameMode.handleContainerInput(
                    menu.containerId,
                    menuSlotIndex,
                    0,
                    ContainerInput.QUICK_MOVE,
                    minecraft.player
            );

            if (!menu.getCarried().isEmpty()) {
                return;
            }
        }
    }

    private static void withdrawContainerInventory(
            Minecraft minecraft,
            AbstractContainerMenu menu,
            Inventory playerInventory
    ) {

        boolean includeHotbar =
                Config.INCLUDE_HOTBAR_WHEN_WITHDRAWING.get();

        for (int menuSlotIndex = 0;
             menuSlotIndex < menu.slots.size();
             menuSlotIndex++) {

            Slot slot = menu.getSlot(menuSlotIndex);

            if (slot.container == playerInventory) {
                continue;
            }

            if (!slot.hasItem()
                    || !slot.mayPickup(minecraft.player)) {
                continue;
            }

            PlayerInventoryTransferHelper.transferContainerStack(
                    minecraft,
                    menu,
                    menuSlotIndex,
                    includeHotbar
            );

            if (!menu.getCarried().isEmpty()) {
                return;
            }
        }
    }
}