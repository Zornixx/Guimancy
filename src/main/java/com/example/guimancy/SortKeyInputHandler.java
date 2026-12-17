package com.example.guimancy;

import java.util.function.Predicate;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.input.KeyEvent;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;


@EventBusSubscriber(
        modid = Guimancy.MODID,
        value = Dist.CLIENT
)
public final class SortKeyInputHandler {

    private SortKeyInputHandler() {
    }


    private enum Target {
        PLAYER_INVENTORY,
        CONTAINER,
        PLAYER_INVENTORY_IN_CONTAINER
    }


    // --------------------------------------------------
    // KEYBOARD INPUT
    // --------------------------------------------------

    @SubscribeEvent
    public static void onKeyPressed(
            ScreenEvent.KeyPressed.Pre event
    ) {

        if (event.isCanceled()) {
            return;
        }

        Screen screen = event.getScreen();
        KeyEvent keyEvent = event.getKeyEvent();

        boolean handled = false;


        // PLAYER INVENTORY

        if (screen instanceof InventoryScreen) {

            handled = handleMappings(
                    keyEvent,
                    Target.PLAYER_INVENTORY,
                    null,
                    0
            );
        }


        // CHESTS, DOUBLE CHESTS, AND BARRELS

        else if (screen instanceof ContainerScreen containerScreen) {

            ChestMenu menu = containerScreen.getMenu();

            int containerSlotCount =
                    menu.getRowCount() * 9;

            handled = handleMappings(
                    keyEvent,
                    Target.CONTAINER,
                    menu,
                    containerSlotCount
            );

            if (!handled) {

                handled = handleMappings(
                        keyEvent,
                        Target.PLAYER_INVENTORY_IN_CONTAINER,
                        menu,
                        containerSlotCount
                );
            }
        }


        // SHULKER BOXES

        else if (screen instanceof ShulkerBoxScreen shulkerBoxScreen) {

            ShulkerBoxMenu menu = shulkerBoxScreen.getMenu();

            handled = handleMappings(
                    keyEvent,
                    Target.CONTAINER,
                    menu,
                    27
            );

            if (!handled) {

                handled = handleMappings(
                        keyEvent,
                        Target.PLAYER_INVENTORY_IN_CONTAINER,
                        menu,
                        27
                );
            }
        }


        if (handled) {
            event.setCanceled(true);
        }
    }


    // --------------------------------------------------
    // HANDLE ALL SORTING MODES
    // --------------------------------------------------

    private static boolean handleMappings(
            KeyEvent keyEvent,
            Target target,
            AbstractContainerMenu menu,
            int containerSlotCount
    ) {

        for (SortingMode mode : SortingMode.values()) {

            KeyMapping mapping = getKeyMapping(mode, target);

            Predicate<Boolean> sortingAction = ascending ->
                    switch (target) {

                        case PLAYER_INVENTORY ->
                                InventorySorter.sortPlayerInventory(
                                        mode,
                                        ascending
                                );

                        case CONTAINER ->
                                InventorySorter.sortContainer(
                                        menu,
                                        containerSlotCount,
                                        mode,
                                        ascending
                                );

                        case PLAYER_INVENTORY_IN_CONTAINER ->
                                InventorySorter.sortPlayerInventoryInContainer(
                                        menu,
                                        containerSlotCount,
                                        mode,
                                        ascending
                                );
                    };

            if (handleMapping(
                    mapping,
                    keyEvent,
                    mode,
                    sortingAction
            )) {
                return true;
            }
        }

        return false;
    }


    // --------------------------------------------------
    // GET APPROPRIATE KEYBINDING
    // --------------------------------------------------

    private static KeyMapping getKeyMapping(
            SortingMode mode,
            Target target
    ) {

        return target == Target.CONTAINER
                ? SortKeyMappings.getContainerMapping(mode)
                : SortKeyMappings.getPlayerMapping(mode);
    }


    // --------------------------------------------------
    // SHARED KEYBINDING CHECK
    // --------------------------------------------------

    private static boolean handleMapping(
            KeyMapping mapping,
            KeyEvent keyEvent,
            SortingMode mode,
            Predicate<Boolean> sortingAction
    ) {

        if (!mapping.isActiveAndMatches(
                InputConstants.getKey(keyEvent)
        )) {
            return false;
        }

        SortButtonController.executeShortcut(
                SortButtonController.ButtonId.valueOf(mode.name()),
                sortingAction
        );

        return true;
    }
}