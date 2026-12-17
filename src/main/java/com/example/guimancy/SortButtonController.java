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

    public enum ButtonId {
        ALPHABETICAL,
        CATEGORICAL,
        DURABILITY,
        STACK_SIZE,
        ENCHANTMENT,
        RARITY
    }

    private static ButtonId lastUsedMode = null;

    private static boolean nextAscending = true;

    private static Screen pendingFocusClear = null;

    private static final Set<Button> SUPPRESSED_HIGHLIGHTS =
            Collections.newSetFromMap(new WeakHashMap<>());


    // --------------------------------------------------
    // BUTTON HIGHLIGHT CONTROL
    // --------------------------------------------------

    public static void configureHighlight(Button button) {

        button.setOverrideRenderHighlightedSprite(() -> {

            if (SUPPRESSED_HIGHLIGHTS.contains(button)
                    && !button.isHovered()) {

                SUPPRESSED_HIGHLIGHTS.remove(button);
            }

            return !SUPPRESSED_HIGHLIGHTS.contains(button)
                    && button.isHoveredOrFocused();
        });
    }


    // --------------------------------------------------
    // BUTTON SORT EXECUTION
    // --------------------------------------------------

    public static void execute(
            Screen screen,
            Button button,
            ButtonId buttonId,
            Predicate<Boolean> sortingAction
    ) {

        executeWithButtonFeedback(
                screen,
                button,
                () -> executeSortingAction(
                        buttonId,
                        sortingAction
                )
        );
    }


// --------------------------------------------------
// SHARED BUTTON VISUAL BEHAVIOR
// --------------------------------------------------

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
            ButtonId buttonId,
            Predicate<Boolean> sortingAction
    ) {

        executeSortingAction(
                buttonId,
                sortingAction
        );
    }


    // --------------------------------------------------
    // SHARED SORTING DIRECTION CONTROL
    // --------------------------------------------------

    private static void executeSortingAction(
            ButtonId buttonId,
            Predicate<Boolean> sortingAction
    ) {

        if (buttonId != lastUsedMode) {

            lastUsedMode = buttonId;
            nextAscending = true;
        }

        boolean ascending = nextAscending;

        if (sortingAction.test(ascending)) {
            nextAscending = !ascending;
        }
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
    public static void onKeyPressedPost(
            ScreenEvent.KeyPressed.Post event
    ) {
        clearPendingFocus(event.getScreen());
    }


    @SubscribeEvent
    public static void onScreenClosing(
            ScreenEvent.Closing event
    ) {

        Screen screen = event.getScreen();

        boolean isSortingScreen =
                screen instanceof InventoryScreen
                        || screen instanceof ContainerScreen
                        || screen instanceof ShulkerBoxScreen;

        if (isSortingScreen) {
            resetSortingState();
        }
    }


    // --------------------------------------------------
    // RESET SORTING STATE
    // --------------------------------------------------

    private static void resetSortingState() {

        lastUsedMode = null;
        nextAscending = true;

        pendingFocusClear = null;

        SUPPRESSED_HIGHLIGHTS.clear();
    }


    // --------------------------------------------------
    // FOCUS CONTROL
    // --------------------------------------------------

    private static void clearPendingFocus(Screen screen) {

        if (pendingFocusClear == screen) {

            screen.clearFocus();
            pendingFocusClear = null;
        }
    }
}