package com.example.guimancy;

import java.util.function.Predicate;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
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
public final class SortKeyInputHandler {

    private SortKeyInputHandler() {
    }

    private enum ScreenTarget {
        PLAYER_INVENTORY,
        CONTAINER,
        PLAYER_INVENTORY_IN_CONTAINER
    }

    @SubscribeEvent
    public static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        Screen screen = event.getScreen();
        KeyEvent keyEvent = event.getKeyEvent();
        InputConstants.Key pressedKey = InputConstants.getKey(keyEvent);

        if (screen instanceof AbstractContainerScreen<?> containerScreen
                && !ContainerMenuSafety.isIgnored(containerScreen)
                && SortKeyMappings.TOGGLE_GUI_BUTTONS.isActiveAndMatches(pressedKey)) {
            GuimancyClient.toggleGuiButtons();
            event.setCanceled(true);
            return;
        }

        boolean handled = false;

        if (screen instanceof InventoryScreen) {
            handled = handleMappings(
                    keyEvent,
                    ScreenTarget.PLAYER_INVENTORY,
                    null,
                    0
            );
        } else if (screen instanceof ContainerScreen containerScreen) {
            if (ContainerMenuSafety.isIgnored(containerScreen)) {
                return;
            }

            ChestMenu menu = containerScreen.getMenu();
            Inventory playerInventory = getPlayerInventory();
            int containerSlotCount = playerInventory == null
                    ? -1
                    : InventorySlotUtils.getContainerSlotCount(menu, playerInventory);
            if (containerSlotCount <= 0) {
                return;
            }

            handled = handleMappings(
                    keyEvent, ScreenTarget.CONTAINER, menu, containerSlotCount
            );
            if (!handled) {
                handled = handleMappings(
                        keyEvent,
                        ScreenTarget.PLAYER_INVENTORY_IN_CONTAINER,
                        menu,
                        containerSlotCount
                );
            }
        } else if (screen instanceof ShulkerBoxScreen shulkerBoxScreen) {
            if (ContainerMenuSafety.isIgnored(shulkerBoxScreen)) {
                return;
            }

            ShulkerBoxMenu menu = shulkerBoxScreen.getMenu();
            Inventory playerInventory = getPlayerInventory();
            int containerSlotCount = playerInventory == null
                    ? -1
                    : InventorySlotUtils.getContainerSlotCount(menu, playerInventory);
            if (containerSlotCount <= 0) {
                return;
            }

            handled = handleMappings(
                    keyEvent, ScreenTarget.CONTAINER, menu, containerSlotCount
            );
            if (!handled) {
                handled = handleMappings(
                        keyEvent,
                        ScreenTarget.PLAYER_INVENTORY_IN_CONTAINER,
                        menu,
                        containerSlotCount
                );
            }
        }

        if (handled) {
            event.setCanceled(true);
        }
    }

    private static Inventory getPlayerInventory() {
        var player = net.minecraft.client.Minecraft.getInstance().player;
        return player == null ? null : player.getInventory();
    }

    private static boolean handleMappings(
            KeyEvent keyEvent,
            ScreenTarget screenTarget,
            AbstractContainerMenu menu,
            int containerSlotCount
    ) {
        SortTarget target = screenTarget == ScreenTarget.CONTAINER
                ? SortTarget.CONTAINER
                : SortTarget.PLAYER;

        for (SortingMode mode : SortingMode.values()) {
            KeyMapping mapping = target == SortTarget.CONTAINER
                    ? SortKeyMappings.getContainerMapping(mode)
                    : SortKeyMappings.getPlayerMapping(mode);

            Predicate<Boolean> sortingAction = ascending -> switch (screenTarget) {
                case PLAYER_INVENTORY -> InventorySorter.sortPlayerInventory(mode, ascending);
                case CONTAINER -> InventorySorter.sortContainer(
                        menu, containerSlotCount, mode, ascending
                );
                case PLAYER_INVENTORY_IN_CONTAINER -> InventorySorter.sortPlayerInventoryInContainer(
                        menu, containerSlotCount, mode, ascending
                );
            };

            if (mapping.isActiveAndMatches(InputConstants.getKey(keyEvent))) {
                SortButtonController.executeShortcut(target, mode, sortingAction);
                return true;
            }
        }

        return false;
    }
}
