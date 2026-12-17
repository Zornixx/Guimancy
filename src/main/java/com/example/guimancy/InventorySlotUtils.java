package com.example.guimancy;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

public final class InventorySlotUtils {

    private InventorySlotUtils() {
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
}