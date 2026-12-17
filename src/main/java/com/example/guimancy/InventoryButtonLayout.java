package com.example.guimancy;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

public final class InventoryButtonLayout {

    private InventoryButtonLayout() {
    }


    // --------------------------------------------------
    // BUTTON DIMENSIONS
    // --------------------------------------------------

    public static final int BUTTON_WIDTH = 9;
    public static final int BUTTON_HEIGHT = 8;
    public static final int BUTTON_GAP = 1;


    // --------------------------------------------------
    // HORIZONTAL POSITIONING
    // --------------------------------------------------

    // Distance from the right edge of the container GUI.
    public static final int CONTAINER_RIGHT_OFFSET = -11;

    // Distance from the right edge of the player inventory GUI.
    public static final int PLAYER_INVENTORY_RIGHT_OFFSET = -11;


    // --------------------------------------------------
    // VERTICAL POSITIONING
    // --------------------------------------------------

    // Container button row vertical offset.
    public static final int CONTAINER_TOP_OFFSET = 17;

    // Distance between player inventory slots and their buttons.
    public static final int PLAYER_INVENTORY_SLOT_GAP = -7;

    // Vertical position of buttons in the regular player inventory.
    public static final int INVENTORY_SCREEN_BUTTON_Y_OFFSET = 83;


    // --------------------------------------------------
    // RECIPE BOOK-AWARE BUTTON POSITIONS
    // --------------------------------------------------

    /**
     * Inventory-screen buttons are anchored to the inventory panel rather than
     * to the window. The recipe book changes the panel's left position while it
     * opens and closes, so these anchors are reapplied before the screen renders
     * and before it processes a mouse click.
     */
    private record ButtonAnchor(
            WeakReference<Button> buttonReference,
            int xOffset,
            int yOffset
    ) {
    }

    private static final Map<InventoryScreen, List<ButtonAnchor>> INVENTORY_BUTTONS =
            new WeakHashMap<>();

    /**
     * Starts a fresh set of anchors whenever the player inventory screen is
     * initialized or resized. This prevents stale button references from being
     * retained after Minecraft rebuilds the screen's widgets.
     */
    public static void beginInventoryScreenLayout(InventoryScreen screen) {
        INVENTORY_BUTTONS.put(screen, new ArrayList<>());
    }

    /**
     * Registers a sorting button using its position relative to the inventory
     * panel's top-left corner.
     */
    public static void trackInventoryScreenButton(
            InventoryScreen screen,
            Button button,
            int initialX,
            int initialY
    ) {
        INVENTORY_BUTTONS.computeIfAbsent(screen, ignored -> new ArrayList<>())
                .add(new ButtonAnchor(
                        new WeakReference<>(button),
                        initialX - screen.getLeftPos(),
                        initialY - screen.getTopPos()
                ));
    }

    /**
     * Repositions all registered inventory buttons after the recipe book moves
     * the inventory panel.
     */
    public static void updateInventoryScreenButtons(InventoryScreen screen) {
        List<ButtonAnchor> anchors = INVENTORY_BUTTONS.get(screen);
        if (anchors == null || anchors.isEmpty()) {
            return;
        }

        int left = screen.getLeftPos();
        int top = screen.getTopPos();

        for (ButtonAnchor anchor : anchors) {
            Button button = anchor.buttonReference().get();
            if (button == null) {
                continue;
            }

            int x = left + anchor.xOffset();
            int y = top + anchor.yOffset();

            if (button.getX() != x || button.getY() != y) {
                button.setPosition(x, y);
            }
        }
    }


    // --------------------------------------------------
    // HORIZONTAL POSITION CALCULATIONS
    // --------------------------------------------------

    /**
     * Gets the horizontal position of the rightmost sorting button.
     */
    public static int getRightmostButtonX(
            AbstractContainerScreen<?> screen,
            int rightOffset
    ) {

        return screen.getLeftPos()
                + screen.getImageWidth()
                - BUTTON_WIDTH
                - rightOffset;
    }

    // --------------------------------------------------
    // VERTICAL POSITION CALCULATIONS
    // --------------------------------------------------

    /**
     * Gets the vertical position of the container button row.
     */
    public static int getContainerButtonY(
            AbstractContainerScreen<?> screen
    ) {

        return screen.getTopPos() + CONTAINER_TOP_OFFSET;
    }


    /**
     * Finds the first main-inventory slot belonging to the player.
     */
    public static Slot findFirstPlayerInventorySlot(
            AbstractContainerMenu menu,
            Inventory playerInventory
    ) {

        for (Slot slot : menu.slots) {

            if (slot.container == playerInventory
                    && slot.getSlotIndex() == 9) {

                return slot;
            }
        }

        return null;
    }


    /**
     * Positions the player inventory button row relative
     * to the actual player inventory slots.
     */
    public static int getPlayerInventoryButtonY(
            AbstractContainerScreen<?> screen,
            Slot firstPlayerSlot
    ) {

        return screen.getTopPos()
                + firstPlayerSlot.y
                - BUTTON_HEIGHT
                - PLAYER_INVENTORY_SLOT_GAP;
    }
}
