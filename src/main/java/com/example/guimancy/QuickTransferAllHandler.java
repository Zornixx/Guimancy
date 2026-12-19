package com.example.guimancy;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;


@EventBusSubscriber(
        modid = Guimancy.MODID,
        value = Dist.CLIENT
)
public final class QuickTransferAllHandler {

    private QuickTransferAllHandler() {
    }

    private static PendingClick previousClick = null;

    @SubscribeEvent
    public static void onMousePressed(
            ScreenEvent.MouseButtonPressed.Pre event
    ) {

        if (!Config.ENABLE_DOUBLE_CLICK_TRANSFER.get()) {
            previousClick = null;
            return;
        }

        if (event.getButton() != InputConstants.MOUSE_BUTTON_LEFT) {
            previousClick = null;
            return;
        }

        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)
                || ContainerMenuSafety.isIgnored(screen)) {
            previousClick = null;
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null
                || minecraft.gameMode == null
                || !event.getMouseButtonEvent().hasShiftDown()) {
            previousClick = null;
            return;
        }

        AbstractContainerMenu menu = screen.getMenu();

        if (minecraft.player.containerMenu != menu) {
            previousClick = null;
            return;
        }

        if (!menu.getCarried().isEmpty()) {
            Guimancy.LOGGER.debug("Aborted Shift+double-click transfer: cursor is not empty");
            previousClick = null;
            return;
        }

        Slot clickedSlot = InventorySlotUtils.findSlotAt(
                screen,
                event.getMouseX(),
                event.getMouseY()
        );

        if (clickedSlot == null) {
            previousClick = null;
            return;
        }

        int clickedSlotIndex = menu.slots.indexOf(clickedSlot);

        if (clickedSlotIndex < 0) {
            previousClick = null;
            return;
        }

        if (event.isDoubleClick()) {

            PendingClick firstClick = previousClick;

            previousClick = null;

            if (firstClick != null
                    && firstClick.screen() == screen
                    && firstClick.menu() == menu
                    && firstClick.slotIndex() == clickedSlotIndex
                    && firstClick.sourceContainer() == clickedSlot.container) {

                event.setCanceled(true);

                transferMatchingStacks(
                        minecraft,
                        menu,
                        firstClick.sourceContainer(),
                        firstClick.referenceStack()
                );

                return;
            }
        }

        if (!clickedSlot.hasItem()
                || !clickedSlot.mayPickup(minecraft.player)) {
            previousClick = null;
            return;
        }

        Inventory playerInventory =
                minecraft.player.getInventory();

        // Exclude armor and offhand equipment.
        if (clickedSlot.container == playerInventory) {

            if (!InventorySlotUtils.isStorageSlot(
                    clickedSlot, playerInventory, true)) {
                previousClick = null;
                return;
            }
        }

        previousClick = new PendingClick(
                screen,
                menu,
                clickedSlot.container,
                clickedSlotIndex,
                clickedSlot.getItem().copy()
        );
    }

    private static void transferMatchingStacks(
            Minecraft minecraft,
            AbstractContainerMenu menu,
            Container sourceContainer,
            ItemStack referenceStack
    ) {

        if (referenceStack.isEmpty()) {
            return;
        }

        Inventory playerInventory =
                minecraft.player.getInventory();

        boolean sourceIsPlayerInventory =
                sourceContainer == playerInventory;

        for (int slotIndex = 0;
             slotIndex < menu.slots.size();
             slotIndex++) {

            Slot slot = menu.getSlot(slotIndex);

            if (slot.container != sourceContainer) {
                continue;
            }

            if (sourceIsPlayerInventory) {

                if (!InventorySlotUtils.isStorageSlot(slot, playerInventory, true)) {
                    continue;
                }

                boolean isHotbarSlot = slot.getSlotIndex() < InventorySlotUtils.HOTBAR_SIZE;

                if (isHotbarSlot
                        && !Config.INCLUDE_HOTBAR_WHEN_DOUBLE_CLICK_OUT.get()) {
                    continue;
                }
            }

            if (!slot.hasItem()
                    || !slot.mayPickup(minecraft.player)) {
                continue;
            }

            ItemStack currentStack = slot.getItem();

            if (!ItemStack.isSameItemSameComponents(
                    referenceStack,
                    currentStack
            )) {
                continue;
            }

            if (sourceIsPlayerInventory) {

                minecraft.gameMode.handleContainerInput(
                        menu.containerId,
                        slotIndex,
                        0,
                        ContainerInput.QUICK_MOVE,
                        minecraft.player
                );

            }

            else {

                PlayerInventoryTransferHelper.transferContainerStack(
                        minecraft,
                        menu,
                        slotIndex,
                        Config.INCLUDE_HOTBAR_WHEN_DOUBLE_CLICK_IN.get()
                );
            }

            if (!menu.getCarried().isEmpty()) {
                Guimancy.LOGGER.debug("Stopped Shift+double-click transfer: cursor became non-empty");
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onScreenClosing(
            ScreenEvent.Closing event
    ) {

        if (previousClick != null
                && previousClick.screen() == event.getScreen()) {
            previousClick = null;
        }
    }

    private record PendingClick(
            AbstractContainerScreen<?> screen,
            AbstractContainerMenu menu,
            Container sourceContainer,
            int slotIndex,
            ItemStack referenceStack
    ) {
    }
}