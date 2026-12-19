package com.example.guimancy;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

public final class InventorySlotUtils {

    private InventorySlotUtils() {
    }

    public static final int HOTBAR_SIZE = 9;
    public static final int MAIN_INVENTORY_START = HOTBAR_SIZE;
    public static final int MAIN_INVENTORY_LAST = 35;
    public static final int MAIN_INVENTORY_SLOT_COUNT = MAIN_INVENTORY_LAST + 1;

    public static boolean isStorageSlot(
            Slot slot,
            Inventory inventory,
            boolean includeHotbar
    ) {
        if (slot == null || slot.container != inventory) {
            return false;
        }

        int index = slot.getSlotIndex();
        return index >= (includeHotbar ? 0 : HOTBAR_SIZE)
                && index <= MAIN_INVENTORY_LAST;
    }

    /**
     * Finds the menu index at which the player's main inventory begins.
     * This works for single/double chests, shulker boxes, and chest-style
     * modded storage screens that expose the player's inventory slots.
     */
    public static int getContainerSlotCount(
            AbstractContainerMenu menu,
            Inventory playerInventory
    ) {
        for (int index = 0; index < menu.slots.size(); index++) {
            Slot slot = menu.getSlot(index);
            if (slot.container == playerInventory
                    && slot.getSlotIndex() == MAIN_INVENTORY_START) {
                return index;
            }
        }
        return -1;
    }

    public static Slot findFirstPlayerInventorySlot(
            AbstractContainerMenu menu,
            Inventory playerInventory
    ) {
        int index = getContainerSlotCount(menu, playerInventory);
        return index < 0 ? null : menu.getSlot(index);
    }

    public static Slot findSlotAt(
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

            boolean hovering = relativeX >= slot.x - 1
                    && relativeX < slot.x + 17
                    && relativeY >= slot.y - 1
                    && relativeY < slot.y + 17;

            if (hovering) {
                return slot;
            }
        }

        return null;
    }
}
