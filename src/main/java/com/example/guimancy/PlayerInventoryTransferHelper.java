package com.example.guimancy;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class PlayerInventoryTransferHelper {

    private PlayerInventoryTransferHelper() {
    }

    private static final int MAIN_INVENTORY_START = 9;
    private static final int MAIN_INVENTORY_END = 35;


    // --------------------------------------------------
    // TRANSFER CONTAINER STACK INTO PLAYER INVENTORY
    // --------------------------------------------------

    public static boolean transferContainerStack(
            Minecraft minecraft,
            AbstractContainerMenu menu,
            int sourceMenuSlotIndex,
            boolean includeHotbar
    ) {

        if (!includeHotbar) {
            return transferStackIntoPlayerInventory(
                    minecraft,
                    menu,
                    sourceMenuSlotIndex,
                    false
            );
        }

        if (minecraft.player == null
                || minecraft.gameMode == null
                || !menu.getCarried().isEmpty()
                || sourceMenuSlotIndex < 0
                || sourceMenuSlotIndex >= menu.slots.size()) {
            return false;
        }

        Slot sourceSlot = menu.getSlot(sourceMenuSlotIndex);

        if (sourceSlot.container == minecraft.player.getInventory()
                || !sourceSlot.hasItem()
                || !sourceSlot.mayPickup(minecraft.player)) {
            return false;
        }

        minecraft.gameMode.handleContainerInput(
                menu.containerId,
                sourceMenuSlotIndex,
                0,
                ContainerInput.QUICK_MOVE,
                minecraft.player
        );

        return menu.getCarried().isEmpty();
    }


    // --------------------------------------------------
    // CUSTOM PLAYER INVENTORY TRANSFER
    // --------------------------------------------------

    public static boolean transferStackIntoPlayerInventory(
            Minecraft minecraft,
            AbstractContainerMenu menu,
            int sourceMenuSlotIndex,
            boolean includeHotbar
    ) {

        if (minecraft.player == null
                || minecraft.gameMode == null
                || !menu.getCarried().isEmpty()) {
            return false;
        }

        if (sourceMenuSlotIndex < 0
                || sourceMenuSlotIndex >= menu.slots.size()) {
            return false;
        }

        Inventory playerInventory =
                minecraft.player.getInventory();

        Slot sourceSlot = menu.getSlot(sourceMenuSlotIndex);

        if (sourceSlot.container == playerInventory
                || !sourceSlot.hasItem()
                || !sourceSlot.mayPickup(minecraft.player)) {
            return false;
        }

        ItemStack sourceStack = sourceSlot.getItem().copy();

        int firstAllowedSlot = includeHotbar
                ? 0
                : MAIN_INVENTORY_START;

        int availableSpace = getAvailableSpace(
                menu,
                playerInventory,
                sourceStack,
                firstAllowedSlot
        );

        if (availableSpace <= 0) {
            return false;
        }

        boolean canReturnRemainder =
                sourceSlot.mayPlace(sourceStack);

        if (!canReturnRemainder
                && availableSpace < sourceStack.getCount()) {
            return false;
        }

        clickSlot(minecraft, menu, sourceMenuSlotIndex);

        if (menu.getCarried().isEmpty()) {
            return false;
        }

        distributeToPlayerInventory(
                minecraft,
                menu,
                playerInventory,
                firstAllowedSlot
        );

        // Return leftovers to their original slot when possible.
        if (!menu.getCarried().isEmpty()
                && sourceSlot.mayPlace(menu.getCarried())) {

            ItemStack remaining = menu.getCarried();
            ItemStack existing = sourceSlot.getItem();

            if (existing.isEmpty()
                    || ItemStack.isSameItemSameComponents(
                    existing,
                    remaining
            )) {
                clickSlot(minecraft, menu, sourceMenuSlotIndex);
            }
        }

        return menu.getCarried().isEmpty();
    }


    // --------------------------------------------------
    // CALCULATE AVAILABLE INVENTORY SPACE
    // --------------------------------------------------

    private static int getAvailableSpace(
            AbstractContainerMenu menu,
            Inventory playerInventory,
            ItemStack stack,
            int firstAllowedSlot
    ) {

        int availableSpace = 0;

        for (Slot slot : menu.slots) {

            if (slot.container != playerInventory
                    || !slot.isActive()
                    || !slot.mayPlace(stack)) {
                continue;
            }

            int inventoryIndex = slot.getSlotIndex();

            if (inventoryIndex < firstAllowedSlot
                    || inventoryIndex > MAIN_INVENTORY_END) {
                continue;
            }

            ItemStack existingStack = slot.getItem();

            if (!existingStack.isEmpty()
                    && !ItemStack.isSameItemSameComponents(
                    existingStack,
                    stack
            )) {
                continue;
            }

            int maximum = slot.getMaxStackSize(stack);

            int current = existingStack.isEmpty()
                    ? 0
                    : existingStack.getCount();

            availableSpace += Math.max(0, maximum - current);
        }

        return availableSpace;
    }


    // --------------------------------------------------
    // DISTRIBUTE STACK INTO PLAYER INVENTORY
    // --------------------------------------------------

    private static void distributeToPlayerInventory(
            Minecraft minecraft,
            AbstractContainerMenu menu,
            Inventory playerInventory,
            int firstAllowedSlot
    ) {

        // Pass 0: fill matching stacks.
        // Pass 1: fill empty slots.
        for (int pass = 0; pass < 2; pass++) {

            for (int menuSlotIndex = 0;
                 menuSlotIndex < menu.slots.size();
                 menuSlotIndex++) {

                ItemStack carriedStack = menu.getCarried();

                if (carriedStack.isEmpty()) {
                    return;
                }

                Slot targetSlot = menu.getSlot(menuSlotIndex);

                if (targetSlot.container != playerInventory
                        || !targetSlot.isActive()
                        || !targetSlot.mayPlace(carriedStack)) {
                    continue;
                }

                int inventoryIndex = targetSlot.getSlotIndex();

                if (inventoryIndex < firstAllowedSlot
                        || inventoryIndex > MAIN_INVENTORY_END) {
                    continue;
                }

                ItemStack existingStack = targetSlot.getItem();

                if (pass == 0) {

                    if (existingStack.isEmpty()
                            || !ItemStack.isSameItemSameComponents(
                            existingStack,
                            carriedStack
                    )) {
                        continue;
                    }

                } else {

                    if (!existingStack.isEmpty()) {
                        continue;
                    }
                }

                int maximum =
                        targetSlot.getMaxStackSize(carriedStack);

                int current = existingStack.isEmpty()
                        ? 0
                        : existingStack.getCount();

                if (current >= maximum) {
                    continue;
                }

                clickSlot(minecraft, menu, menuSlotIndex);
            }
        }
    }


    // --------------------------------------------------
    // INVENTORY CLICK
    // --------------------------------------------------

    private static void clickSlot(
            Minecraft minecraft,
            AbstractContainerMenu menu,
            int slot
    ) {

        minecraft.gameMode.handleContainerInput(
                menu.containerId,
                slot,
                0,
                ContainerInput.PICKUP,
                minecraft.player
        );
    }
}