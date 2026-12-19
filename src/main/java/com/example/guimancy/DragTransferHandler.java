package com.example.guimancy;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;


@EventBusSubscriber(
        modid = Guimancy.MODID,
        value = Dist.CLIENT
)
public final class DragTransferHandler {

    private DragTransferHandler() {
    }


    // --------------------------------------------------
    // CONSTANTS
    // --------------------------------------------------

    private static final int LEFT_MOUSE_BUTTON =
            InputConstants.MOUSE_BUTTON_LEFT;

    private static final double MOUSE_SAMPLE_DISTANCE = 4.0;


    // --------------------------------------------------
    // DRAG STATE
    // --------------------------------------------------

    private static PendingStart pendingStart = null;

    private static DragSession activeSession = null;


    // --------------------------------------------------
    // DETECT STARTING CLICK
    // --------------------------------------------------

    @SubscribeEvent
    public static void onMousePressedPre(
            ScreenEvent.MouseButtonPressed.Pre event
    ) {

        pendingStart = null;

        if (!Config.ENABLE_DRAG_TRANSFER.get()) {
            activeSession = null;
            return;
        }

        if (event.getButton() != LEFT_MOUSE_BUTTON) {
            activeSession = null;
            return;
        }

        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)
                || ContainerMenuSafety.isIgnored(screen)) {
            activeSession = null;
            return;
        }

        // Let double-click transfer handle its own gesture.
        if (event.isDoubleClick()) {
            activeSession = null;
            return;
        }

        if (!event.getMouseButtonEvent().hasShiftDown()) {
            activeSession = null;
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null
                || minecraft.gameMode == null) {
            activeSession = null;
            return;
        }

        AbstractContainerMenu menu = screen.getMenu();

        if (minecraft.player.containerMenu != menu) {
            activeSession = null;
            return;
        }

        if (!menu.getCarried().isEmpty()) {
            Guimancy.LOGGER.debug("Aborted Shift+drag transfer: cursor is not empty");
            activeSession = null;
            return;
        }

        // Don't interfere with actual screen buttons.
        if (screen.getChildAt(
                event.getMouseX(),
                event.getMouseY()
        ).isPresent()) {
            activeSession = null;
            return;
        }

        Inventory playerInventory =
                minecraft.player.getInventory();

        Slot startingSlot = InventorySlotUtils.findSlotAt(
                screen,
                event.getMouseX(),
                event.getMouseY()
        );

        int startingSlotIndex = startingSlot == null
                ? -1
                : menu.slots.indexOf(startingSlot);

        boolean startingSlotWasOccupied =
                startingSlot != null
                        && startingSlot.hasItem()
                        && startingSlot.mayPickup(minecraft.player);

        pendingStart = new PendingStart(
                screen,
                menu,
                playerInventory,
                startingSlotIndex,
                startingSlotWasOccupied,
                event.getMouseX(),
                event.getMouseY()
        );
    }


    // --------------------------------------------------
    // CONFIRM STARTING CLICK
    // --------------------------------------------------

    @SubscribeEvent
    public static void onMousePressedPost(
            ScreenEvent.MouseButtonPressed.Post event
    ) {

        PendingStart pending = pendingStart;

        pendingStart = null;

        if (pending == null
                || event.getButton() != LEFT_MOUSE_BUTTON
                || event.getScreen() != pending.screen()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null
                || minecraft.gameMode == null
                || minecraft.player.containerMenu != pending.menu()) {
            return;
        }

        if (!pending.menu().getCarried().isEmpty()) {
            return;
        }

        // Allow dragging to begin from empty slots and background areas.
        event.setResult(
                ScreenEvent.MouseButtonPressed.Post.Result.FORCE_HANDLED
        );

        activeSession = new DragSession(
                pending.screen(),
                pending.menu(),
                pending.playerInventory(),
                pending.mouseX(),
                pending.mouseY()
        );

        // The original Shift + Click already handled an occupied
        // starting slot. Don't immediately process it a second time.
        if (pending.startingSlotWasOccupied()) {
            activeSession.lastHoveredSlotIndex =
                    pending.startingSlotIndex();
        }
    }


    // --------------------------------------------------
    // PROCESS MOUSE DRAGGING
    // --------------------------------------------------

    @SubscribeEvent
    public static void onMouseDraggedPre(
            ScreenEvent.MouseDragged.Pre event
    ) {

        DragSession session = activeSession;

        if (session == null) {
            return;
        }

        if (event.getScreen() != session.screen) {
            activeSession = null;
            return;
        }

        if (!Config.ENABLE_DRAG_TRANSFER.get()
                || ContainerMenuSafety.isIgnored(session.screen)) {
            activeSession = null;
            return;
        }

        if (event.getMouseButton() != LEFT_MOUSE_BUTTON) {
            return;
        }

        if (!event.getMouseButtonEvent().hasShiftDown()) {
            activeSession = null;
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null
                || minecraft.gameMode == null
                || minecraft.player.containerMenu != session.menu) {
            activeSession = null;
            return;
        }

        if (!session.menu.getCarried().isEmpty()) {
            activeSession = null;
            return;
        }

        event.setCanceled(true);
        double currentX = event.getMouseX();
        double currentY = event.getMouseY();
        processDragPath(
                minecraft,
                session,
                session.lastMouseX,
                session.lastMouseY,
                currentX,
                currentY
        );
        session.lastMouseX = currentX;
        session.lastMouseY = currentY;
    }

    private static void processDragPath(
            Minecraft minecraft,
            DragSession session,
            double startX,
            double startY,
            double endX,
            double endY
    ) {
        double distance = Math.hypot(
                endX - startX,
                endY - startY
        );

        int samples = Math.max(
                1,
                (int) Math.ceil(distance / MOUSE_SAMPLE_DISTANCE)
        );

        for (int i = 1; i <= samples; i++) {

            if (activeSession != session) {
                return;
            }

            double progress = (double) i / samples;

            double sampleX =
                    startX + (endX - startX) * progress;

            double sampleY =
                    startY + (endY - startY) * progress;

            Slot slot = InventorySlotUtils.findSlotAt(
                    session.screen,
                    sampleX,
                    sampleY
            );

            int slotIndex = slot == null
                    ? -1
                    : session.menu.slots.indexOf(slot);

            if (slotIndex != session.lastHoveredSlotIndex) {

                session.lastHoveredSlotIndex = slotIndex;

                processSlot(
                        minecraft,
                        session,
                        slot
                );
            }
        }
    }

    private static void processSlot(
            Minecraft minecraft,
            DragSession session,
            Slot slot
    ) {

        if (slot == null
                || !slot.hasItem()
                || !slot.mayPickup(minecraft.player)) {
            return;
        }

        int slotIndex = session.menu.slots.indexOf(slot);

        if (slotIndex < 0) {
            return;
        }

        Inventory playerInventory =
                session.playerInventory;

        boolean sourceIsPlayerInventory =
                slot.container == playerInventory;

        if (sourceIsPlayerInventory) {

            if (!InventorySlotUtils.isStorageSlot(slot, playerInventory, true)) {
                return;
            }

            boolean isHotbarSlot = slot.getSlotIndex() < InventorySlotUtils.HOTBAR_SIZE;

            if (isHotbarSlot
                    && !Config.INCLUDE_HOTBAR_WHEN_DRAGGING_OUT.get()) {
                return;
            }

            // Player inventory -> open inventory.
            minecraft.gameMode.handleContainerInput(
                    session.menu.containerId,
                    slotIndex,
                    0,
                    ContainerInput.QUICK_MOVE,
                    minecraft.player
            );
        }

        else {

            PlayerInventoryTransferHelper.transferContainerStack(
                    minecraft,
                    session.menu,
                    slotIndex,
                    Config.INCLUDE_HOTBAR_WHEN_DRAGGING_IN.get()
            );
        }

        if (!session.menu.getCarried().isEmpty()) {
            Guimancy.LOGGER.debug("Stopped Shift+drag transfer: cursor became non-empty");
            activeSession = null;
        }
    }

    @SubscribeEvent
    public static void onMouseReleasedPost(
            ScreenEvent.MouseButtonReleased.Post event
    ) {

        if (event.getButton() == LEFT_MOUSE_BUTTON) {

            pendingStart = null;

            if (activeSession != null
                    && activeSession.screen == event.getScreen()) {
                activeSession = null;
            }
        }
    }

    @SubscribeEvent
    public static void onScreenClosing(
            ScreenEvent.Closing event
    ) {

        if (pendingStart != null
                && pendingStart.screen() == event.getScreen()) {
            pendingStart = null;
        }

        if (activeSession != null
                && activeSession.screen == event.getScreen()) {
            activeSession = null;
        }
    }

    private record PendingStart(
            AbstractContainerScreen<?> screen,
            AbstractContainerMenu menu,
            Inventory playerInventory,
            int startingSlotIndex,
            boolean startingSlotWasOccupied,
            double mouseX,
            double mouseY
    ) {
    }

    private static final class DragSession {

        private final AbstractContainerScreen<?> screen;
        private final AbstractContainerMenu menu;
        private final Inventory playerInventory;

        private double lastMouseX;
        private double lastMouseY;

        // Tracks the slot currently under the cursor.
        // A slot can be processed again after leaving and re-entering.
        private int lastHoveredSlotIndex = -2;

        private DragSession(
                AbstractContainerScreen<?> screen,
                AbstractContainerMenu menu,
                Inventory playerInventory,
                double mouseX,
                double mouseY
        ) {
            this.screen = screen;
            this.menu = menu;
            this.playerInventory = playerInventory;
            this.lastMouseX = mouseX;
            this.lastMouseY = mouseY;
        }
    }
}