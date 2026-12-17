package com.example.guimancy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ShulkerBoxMenu;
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
public final class MatchingItemTransferButtons {

    private MatchingItemTransferButtons() {
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {

        if (!Config.SHOW_MATCHING_TRANSFER_BUTTON.get()) {
            return;
        }

        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }

        AbstractContainerMenu menu = screen.getMenu();

        if (!isSupportedInventory(menu)) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {
            return;
        }

        Inventory playerInventory =
                minecraft.player.getInventory();

        Slot firstPlayerSlot =
                InventoryButtonLayout.findFirstPlayerInventorySlot(
                        menu,
                        playerInventory
                );

        if (firstPlayerSlot == null) {
            return;
        }

        int containerSlotCount = menu.slots.indexOf(firstPlayerSlot);

        if (containerSlotCount <= 0) {
            return;
        }

        int containerButtonX =
                InventoryButtonLayout.getRightmostButtonX(
                        screen,
                        InventoryButtonLayout.CONTAINER_RIGHT_OFFSET
                );

        int containerButtonY =
                InventoryButtonLayout.getContainerButtonY(screen);

        ScaledTextButton containerMatchingButton =
                new ScaledTextButton(
                        containerButtonX,
                        containerButtonY,
                        InventoryButtonLayout.BUTTON_WIDTH,
                        InventoryButtonLayout.BUTTON_HEIGHT,
                        Component.literal("M↓"),
                        button -> SortButtonController.executeWithButtonFeedback(
                                screen,
                                button,
                                () -> transferMatchingToPlayer(
                                        minecraft,
                                        menu,
                                        playerInventory,
                                        containerSlotCount
                                )
                        ),
                        ScaledTextButton.DEFAULT_TEXT_SCALE
                );

        containerMatchingButton.setTooltip(
                Tooltip.create(
                        Component.literal("Transfer Matching from Container to Player Inventory")
                )
        );

        SortButtonController.configureHighlight(
                containerMatchingButton
        );


        // ----------------------------------------------
        // PLAYER INVENTORY MATCHING BUTTON
        // ----------------------------------------------

        int playerButtonX =
                InventoryButtonLayout.getRightmostButtonX(
                        screen,
                        InventoryButtonLayout.PLAYER_INVENTORY_RIGHT_OFFSET
                );

        int playerButtonY =
                InventoryButtonLayout.getPlayerInventoryButtonY(
                        screen,
                        firstPlayerSlot
                );

        ScaledTextButton playerMatchingButton =
                new ScaledTextButton(
                        playerButtonX,
                        playerButtonY,
                        InventoryButtonLayout.BUTTON_WIDTH,
                        InventoryButtonLayout.BUTTON_HEIGHT,
                        Component.literal("M↑"),
                        button -> SortButtonController.executeWithButtonFeedback(
                                screen,
                                button,
                                () -> transferMatchingToContainer(
                                        minecraft,
                                        menu,
                                        playerInventory,
                                        containerSlotCount
                                )
                        ),
                        ScaledTextButton.DEFAULT_TEXT_SCALE
                );

        playerMatchingButton.setTooltip(
                Tooltip.create(
                        Component.literal("Transfer Matching from Player Inventory to Container")
                )
        );

        SortButtonController.configureHighlight(
                playerMatchingButton
        );


        // ----------------------------------------------
        // REGISTER BUTTONS
        // ----------------------------------------------

        event.addListener(containerMatchingButton);
        event.addListener(playerMatchingButton);
    }


    // --------------------------------------------------
    // SUPPORTED INVENTORIES
    // --------------------------------------------------

    private static boolean isSupportedInventory(
            AbstractContainerMenu menu
    ) {

        return menu instanceof ChestMenu
                || menu instanceof ShulkerBoxMenu;
    }

    private static void transferMatchingToContainer(
            Minecraft minecraft,
            AbstractContainerMenu menu,
            Inventory playerInventory,
            int containerSlotCount
    ) {

        boolean includeHotbar =
                Config.INCLUDE_HOTBAR_WHEN_MATCHING_TRANSFER_OUT.get();

        int firstAllowedPlayerSlot = includeHotbar ? 0 : 9;

        for (int menuSlotIndex = 0;
             menuSlotIndex < menu.slots.size();
             menuSlotIndex++) {

            Slot sourceSlot = menu.getSlot(menuSlotIndex);

            if (sourceSlot.container != playerInventory) {
                continue;
            }

            int inventoryIndex = sourceSlot.getSlotIndex();

            if (inventoryIndex < firstAllowedPlayerSlot
                    || inventoryIndex > 35) {
                continue;
            }

            if (!sourceSlot.hasItem()
                    || !sourceSlot.mayPickup(minecraft.player)) {
                continue;
            }

            ItemStack sourceStack =
                    sourceSlot.getItem().copy();

            if (!hasMatchingContainerItem(
                    menu,
                    playerInventory,
                    containerSlotCount,
                    sourceStack
            )) {
                continue;
            }

            minecraft.gameMode.handleContainerInput(
                    menu.containerId,
                    menuSlotIndex,
                    0,
                    ContainerInput.QUICK_MOVE,
                    minecraft.player
            );
        }
    }


    // --------------------------------------------------
    // CHECK FOR MATCHING CONTAINER ITEM
    // --------------------------------------------------

    private static boolean hasMatchingContainerItem(
            AbstractContainerMenu menu,
            Inventory playerInventory,
            int containerSlotCount,
            ItemStack stack
    ) {

        for (int i = 0; i < containerSlotCount; i++) {

            Slot targetSlot = menu.getSlot(i);

            if (targetSlot.container == playerInventory
                    || !targetSlot.mayPlace(stack)) {
                continue;
            }

            ItemStack targetStack = targetSlot.getItem();

            if (!targetStack.isEmpty()
                    && ItemStack.isSameItemSameComponents(
                    stack,
                    targetStack
            )) {
                return true;
            }
        }

        return false;
    }


    // --------------------------------------------------
    // TRANSFER MATCHING CONTAINER ITEMS INTO PLAYER
    // --------------------------------------------------

    private static void transferMatchingToPlayer(
            Minecraft minecraft,
            AbstractContainerMenu menu,
            Inventory playerInventory,
            int containerSlotCount
    ) {

        boolean includeHotbar =
                Config.INCLUDE_HOTBAR_WHEN_MATCHING_TRANSFER_IN.get();

        for (int menuSlotIndex = 0;
             menuSlotIndex < containerSlotCount;
             menuSlotIndex++) {

            Slot sourceSlot = menu.getSlot(menuSlotIndex);

            if (sourceSlot.container == playerInventory
                    || !sourceSlot.hasItem()
                    || !sourceSlot.mayPickup(minecraft.player)) {
                continue;
            }

            ItemStack sourceStack =
                    sourceSlot.getItem().copy();

            if (!hasMatchingPlayerItem(
                    menu,
                    playerInventory,
                    sourceStack,
                    includeHotbar
            )) {
                continue;
            }

            PlayerInventoryTransferHelper
                    .transferStackIntoPlayerInventory(
                            minecraft,
                            menu,
                            menuSlotIndex,
                            includeHotbar
                    );

            if (!menu.getCarried().isEmpty()) {
                return;
            }
        }
    }


    // --------------------------------------------------
    // CHECK FOR MATCHING PLAYER ITEM
    // --------------------------------------------------

    private static boolean hasMatchingPlayerItem(
            AbstractContainerMenu menu,
            Inventory playerInventory,
            ItemStack stack,
            boolean includeHotbar
    ) {

        int firstAllowedSlot = includeHotbar ? 0 : 9;

        for (Slot targetSlot : menu.slots) {

            if (targetSlot.container != playerInventory
                    || !targetSlot.mayPlace(stack)) {
                continue;
            }

            int inventoryIndex = targetSlot.getSlotIndex();

            if (inventoryIndex < firstAllowedSlot
                    || inventoryIndex > 35) {
                continue;
            }

            ItemStack targetStack = targetSlot.getItem();

            if (!targetStack.isEmpty()
                    && ItemStack.isSameItemSameComponents(
                    stack,
                    targetStack
            )) {
                return true;
            }
        }

        return false;
    }
}