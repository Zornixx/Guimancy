package com.example.guimancy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;


@EventBusSubscriber(
        modid = Guimancy.MODID,
        value = Dist.CLIENT
)
public final class ContainerScreenEvents {

    private ContainerScreenEvents() {
    }

    private static final int SHULKER_BOX_SLOT_COUNT = 27;


    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {

        if (event.getScreen() instanceof ContainerScreen screen) {

            ChestMenu menu = screen.getMenu();

            addSortButtons(
                    event,
                    screen,
                    menu,
                    menu.getRowCount() * 9
            );

        } else if (event.getScreen() instanceof ShulkerBoxScreen screen) {

            addSortButtons(
                    event,
                    screen,
                    screen.getMenu(),
                    SHULKER_BOX_SLOT_COUNT
            );
        }
    }


    // --------------------------------------------------
    // ADD CONTAINER AND PLAYER INVENTORY BUTTONS
    // --------------------------------------------------

    private static void addSortButtons(
            ScreenEvent.Init.Post event,
            AbstractContainerScreen<?> screen,
            AbstractContainerMenu menu,
            int containerSlotCount
    ) {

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


        // ----------------------------------------------
        // CONTAINER BUTTONS
        // ----------------------------------------------

        int containerButtonX =
                InventoryButtonLayout.getRightmostButtonX(
                        screen,
                        InventoryButtonLayout.CONTAINER_RIGHT_OFFSET
                );

        int containerButtonY =
                InventoryButtonLayout.getContainerButtonY(screen)
                        + (Config.SHOW_MATCHING_TRANSFER_BUTTON.get()
                        ? InventoryButtonLayout.BUTTON_HEIGHT
                        + InventoryButtonLayout.BUTTON_GAP : 0);


        containerButtonY = SortingButtonHelper.addSortButton(
                event, screen, containerButtonX, containerButtonY,
                "A↕", "Alphabetize",
                Config.SHOW_ALPHABETICAL_BUTTON.get(),
                SortButtonController.ButtonId.ALPHABETICAL,
                ascending -> InventorySorter.sortContainer(
                        menu, containerSlotCount,
                        SortingMode.ALPHABETICAL, ascending
                )
        );


        containerButtonY = SortingButtonHelper.addSortButton(
                event, screen, containerButtonX, containerButtonY,
                "C↕", "Categorize",
                Config.SHOW_CATEGORICAL_BUTTON.get(),
                SortButtonController.ButtonId.CATEGORICAL,
                ascending -> InventorySorter.sortContainer(
                        menu, containerSlotCount,
                        SortingMode.CATEGORICAL, ascending
                )
        );


        containerButtonY = SortingButtonHelper.addSortButton(
                event, screen, containerButtonX, containerButtonY,
                "D↕", "Durability",
                Config.SHOW_DURABILITY_BUTTON.get(),
                SortButtonController.ButtonId.DURABILITY,
                ascending -> InventorySorter.sortContainer(
                        menu, containerSlotCount,
                        SortingMode.DURABILITY, ascending
                )
        );


        containerButtonY = SortingButtonHelper.addSortButton(
                event, screen, containerButtonX, containerButtonY,
                "S↕", "Stack Size",
                Config.SHOW_STACK_SIZE_BUTTON.get(),
                SortButtonController.ButtonId.STACK_SIZE,
                ascending -> InventorySorter.sortContainer(
                        menu, containerSlotCount,
                        SortingMode.STACK_SIZE, ascending
                )
        );


        containerButtonY = SortingButtonHelper.addSortButton(
                event, screen, containerButtonX, containerButtonY,
                "E↕", "Enchantment",
                Config.SHOW_ENCHANTMENT_BUTTON.get(),
                SortButtonController.ButtonId.ENCHANTMENT,
                ascending -> InventorySorter.sortContainer(
                        menu, containerSlotCount,
                        SortingMode.ENCHANTMENT, ascending
                )
        );


        SortingButtonHelper.addSortButton(
                event, screen, containerButtonX, containerButtonY,
                "R↕", "Rarity",
                Config.SHOW_RARITY_BUTTON.get(),
                SortButtonController.ButtonId.RARITY,
                ascending -> InventorySorter.sortContainer(
                        menu, containerSlotCount,
                        SortingMode.RARITY, ascending
                )
        );


        // ----------------------------------------------
        // PLAYER INVENTORY BUTTONS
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
                ) + (Config.SHOW_MATCHING_TRANSFER_BUTTON.get()
                        ? InventoryButtonLayout.BUTTON_HEIGHT
                        + InventoryButtonLayout.BUTTON_GAP : 0);


        playerButtonY = SortingButtonHelper.addSortButton(
                event, screen, playerButtonX, playerButtonY,
                "A↕", "Alphabetize",
                Config.SHOW_ALPHABETICAL_BUTTON.get(),
                SortButtonController.ButtonId.ALPHABETICAL,
                ascending -> InventorySorter.sortPlayerInventoryInContainer(
                        menu, containerSlotCount,
                        SortingMode.ALPHABETICAL, ascending
                )
        );


        playerButtonY = SortingButtonHelper.addSortButton(
                event, screen, playerButtonX, playerButtonY,
                "C↕", "Categorize",
                Config.SHOW_CATEGORICAL_BUTTON.get(),
                SortButtonController.ButtonId.CATEGORICAL,
                ascending -> InventorySorter.sortPlayerInventoryInContainer(
                        menu, containerSlotCount,
                        SortingMode.CATEGORICAL, ascending
                )
        );


        playerButtonY = SortingButtonHelper.addSortButton(
                event, screen, playerButtonX, playerButtonY,
                "D↕", "Durability",
                Config.SHOW_DURABILITY_BUTTON.get(),
                SortButtonController.ButtonId.DURABILITY,
                ascending -> InventorySorter.sortPlayerInventoryInContainer(
                        menu, containerSlotCount,
                        SortingMode.DURABILITY, ascending
                )
        );


        playerButtonY = SortingButtonHelper.addSortButton(
                event, screen, playerButtonX, playerButtonY,
                "S↕", "Stack Size",
                Config.SHOW_STACK_SIZE_BUTTON.get(),
                SortButtonController.ButtonId.STACK_SIZE,
                ascending -> InventorySorter.sortPlayerInventoryInContainer(
                        menu, containerSlotCount,
                        SortingMode.STACK_SIZE, ascending
                )
        );


        playerButtonY = SortingButtonHelper.addSortButton(
                event, screen, playerButtonX, playerButtonY,
                "E↕", "Enchantment",
                Config.SHOW_ENCHANTMENT_BUTTON.get(),
                SortButtonController.ButtonId.ENCHANTMENT,
                ascending -> InventorySorter.sortPlayerInventoryInContainer(
                        menu, containerSlotCount,
                        SortingMode.ENCHANTMENT, ascending
                )
        );


        SortingButtonHelper.addSortButton(
                event, screen, playerButtonX, playerButtonY,
                "R↕", "Rarity",
                Config.SHOW_RARITY_BUTTON.get(),
                SortButtonController.ButtonId.RARITY,
                ascending -> InventorySorter.sortPlayerInventoryInContainer(
                        menu, containerSlotCount,
                        SortingMode.RARITY, ascending
                )
        );
    }
}