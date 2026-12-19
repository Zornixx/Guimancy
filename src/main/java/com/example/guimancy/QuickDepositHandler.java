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

    /**
     * KeyMapping's held state is cleared while screens are open. Read the
     * physical keyboard state for the key currently assigned to the mapping.
     */
    private static boolean isTransferModifierDown() {
        InputConstants.Key key = SortKeyMappings.TRANSFER_ALL_MODIFIER.getKey();
        return key.getType() == InputConstants.Type.KEYBOARD
                && !key.equals(InputConstants.UNKNOWN)
                && InputConstants.isKeyDown(key.getValue());
    }



    @SubscribeEvent
    public static void onMousePressed(
            ScreenEvent.MouseButtonPressed.Pre event
    ) {

        if (event.getButton() != LEFT_MOUSE_BUTTON) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (!GuimancyClient.areGuiButtonsVisible()
                || !isTransferModifierDown()) {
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
                || !supportsWithdraw(menu)
                || ContainerMenuSafety.isIgnored(screen)) {
            return;
        }

        if (!menu.getCarried().isEmpty()) {
            Guimancy.LOGGER.debug("Aborted Space+click transfer: cursor is not empty");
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

            if (!supportsDeposit(menu)) {
                return;
            }

            boolean includeHotbar =
                    Config.INCLUDE_HOTBAR_WHEN_DEPOSITING.get();
            if (!InventorySlotUtils.isStorageSlot(
                    clickedSlot, playerInventory, includeHotbar)) {
                return;
            }

            event.setCanceled(true);

            depositPlayerInventory(
                    minecraft,
                    menu,
                    playerInventory,
                    includeHotbar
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

    private static boolean supportsDeposit(AbstractContainerMenu menu) {
        return menu instanceof ChestMenu
                || menu instanceof ShulkerBoxMenu
                || menu instanceof HopperMenu
                || menu instanceof DispenserMenu;
    }

    private static boolean supportsWithdraw(AbstractContainerMenu menu) {
        return supportsDeposit(menu) || menu instanceof AbstractFurnaceMenu;
    }

    private static void depositPlayerInventory(
            Minecraft minecraft,
            AbstractContainerMenu menu,
            Inventory playerInventory,
            boolean includeHotbar
    ) {

        for (int menuSlotIndex = 0;
             menuSlotIndex < menu.slots.size();
             menuSlotIndex++) {

            Slot slot = menu.getSlot(menuSlotIndex);

            if (slot.container != playerInventory) {
                continue;
            }

            if (!InventorySlotUtils.isStorageSlot(
                    slot, playerInventory, includeHotbar)) {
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
                Guimancy.LOGGER.debug("Stopped Space+click deposit: cursor became non-empty");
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
                Guimancy.LOGGER.debug("Stopped Space+click withdrawal: cursor became non-empty");
                return;
            }
        }
    }
}