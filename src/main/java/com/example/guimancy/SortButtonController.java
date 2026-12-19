package com.example.guimancy;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Predicate;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(
        modid = Guimancy.MODID,
        value = Dist.CLIENT
)
public final class SortButtonController {

    private SortButtonController() {
    }

    /** Keeps the original reset-on-button-change behavior in a testable helper. */
    private static final SortDirectionTracker DIRECTION_TRACKER =
            new SortDirectionTracker();
    private static Screen pendingFocusClear = null;

    private static final Set<Button> SUPPRESSED_HIGHLIGHTS =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static final Set<Button> GUIMANCY_BUTTONS =
            Collections.newSetFromMap(new WeakHashMap<>());

    // --------------------------------------------------
    // BUTTON VISIBILITY / HIGHLIGHT CONTROL
    // --------------------------------------------------

    public static void configureHighlight(Button button) {
        GUIMANCY_BUTTONS.add(button);
        button.visible = GuimancyClient.areGuiButtonsVisible();

        button.setOverrideRenderHighlightedSprite(() -> {
            if (SUPPRESSED_HIGHLIGHTS.contains(button)
                    && !button.isHovered()) {
                SUPPRESSED_HIGHLIGHTS.remove(button);
            }

            return !SUPPRESSED_HIGHLIGHTS.contains(button)
                    && button.isHoveredOrFocused();
        });
    }

    public static void refreshGuiButtonVisibility() {
        boolean visible = GuimancyClient.areGuiButtonsVisible();
        for (Button button : GUIMANCY_BUTTONS) {
            button.visible = visible;
        }
    }

    /** True when the inventory-screen sort-button column is actually visible. */
    public static boolean hasVisiblePlayerSortButtons() {
        if (!GuimancyClient.areGuiButtonsVisible()) {
            return false;
        }
        for (SortingMode mode : SortingMode.values()) {
            if (mode.isVisible()) {
                return true;
            }
        }
        return false;
    }

    // --------------------------------------------------
    // BUTTON SORT EXECUTION
    // --------------------------------------------------

    public static void execute(
            Screen screen,
            Button button,
            SortTarget target,
            SortingMode mode,
            Predicate<Boolean> sortingAction
    ) {
        executeWithButtonFeedback(
                screen,
                button,
                () -> executeSortingAction(target, mode, sortingAction)
        );
    }

    public static void executeWithButtonFeedback(
            Screen screen,
            Button button,
            Runnable action
    ) {
        SUPPRESSED_HIGHLIGHTS.add(button);
        pendingFocusClear = screen;
        action.run();
    }

    // --------------------------------------------------
    // KEYBOARD SORT EXECUTION
    // --------------------------------------------------

    public static void executeShortcut(
            SortTarget target,
            SortingMode mode,
            Predicate<Boolean> sortingAction
    ) {
        executeSortingAction(target, mode, sortingAction);
    }

    // --------------------------------------------------
    // SHARED SORTING DIRECTION CONTROL
    // --------------------------------------------------

    private static void executeSortingAction(
            SortTarget target,
            SortingMode mode,
            Predicate<Boolean> sortingAction
    ) {
        DIRECTION_TRACKER.execute(target, mode, sortingAction);
    }

    // --------------------------------------------------
    // SCREEN EVENTS
    // --------------------------------------------------

    @SubscribeEvent
    public static void onMouseButtonPressedPost(
            ScreenEvent.MouseButtonPressed.Post event
    ) {
        clearPendingFocus(event.getScreen());
    }

    @SubscribeEvent
    public static void onKeyPressedPost(ScreenEvent.KeyPressed.Post event) {
        clearPendingFocus(event.getScreen());
    }

    @SubscribeEvent
    public static void onScreenClosing(ScreenEvent.Closing event) {
        Screen screen = event.getScreen();
        boolean isSortingScreen = screen instanceof InventoryScreen
                || screen instanceof ContainerScreen
                || screen instanceof ShulkerBoxScreen;

        if (isSortingScreen) {
            resetSortingState();
        }
    }

    private static void resetSortingState() {
        DIRECTION_TRACKER.reset();
        pendingFocusClear = null;
        SUPPRESSED_HIGHLIGHTS.clear();
    }

    private static void clearPendingFocus(Screen screen) {
        if (pendingFocusClear == screen) {
            screen.clearFocus();
            pendingFocusClear = null;
        }
    }
}
