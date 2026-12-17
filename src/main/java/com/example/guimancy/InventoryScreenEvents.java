package com.example.guimancy;

import net.minecraft.client.gui.screens.inventory.InventoryScreen;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;


@EventBusSubscriber(
        modid = Guimancy.MODID,
        value = Dist.CLIENT
)
public final class InventoryScreenEvents {

    private InventoryScreenEvents() {
    }


    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {

        if (!(event.getScreen() instanceof InventoryScreen screen)) {
            return;
        }

        InventoryButtonLayout.beginInventoryScreenLayout(screen);

        int x = InventoryButtonLayout.getRightmostButtonX(
                screen,
                InventoryButtonLayout.PLAYER_INVENTORY_RIGHT_OFFSET
        );

        int buttonY = screen.getTopPos()
                + InventoryButtonLayout.INVENTORY_SCREEN_BUTTON_Y_OFFSET;


        // ALPHABETICAL

        buttonY = SortingButtonHelper.addSortButton(
                event, screen, x, buttonY,
                "A↕", "Alphabetize",
                Config.SHOW_ALPHABETICAL_BUTTON.get(),
                SortButtonController.ButtonId.ALPHABETICAL,
                ascending -> InventorySorter.sortPlayerInventory(
                        SortingMode.ALPHABETICAL, ascending
                )
        );


        // CATEGORICAL

        buttonY = SortingButtonHelper.addSortButton(
                event, screen, x, buttonY,
                "C↕", "Categorize",
                Config.SHOW_CATEGORICAL_BUTTON.get(),
                SortButtonController.ButtonId.CATEGORICAL,
                ascending -> InventorySorter.sortPlayerInventory(
                        SortingMode.CATEGORICAL, ascending
                )
        );


        // DURABILITY

        buttonY = SortingButtonHelper.addSortButton(
                event, screen, x, buttonY,
                "D↕", "Durability",
                Config.SHOW_DURABILITY_BUTTON.get(),
                SortButtonController.ButtonId.DURABILITY,
                ascending -> InventorySorter.sortPlayerInventory(
                        SortingMode.DURABILITY, ascending
                )
        );


        // STACK SIZE

        buttonY = SortingButtonHelper.addSortButton(
                event, screen, x, buttonY,
                "S↕", "Stack Size",
                Config.SHOW_STACK_SIZE_BUTTON.get(),
                SortButtonController.ButtonId.STACK_SIZE,
                ascending -> InventorySorter.sortPlayerInventory(
                        SortingMode.STACK_SIZE, ascending
                )
        );


        // ENCHANTMENT

        buttonY = SortingButtonHelper.addSortButton(
                event, screen, x, buttonY,
                "E↕", "Enchantment",
                Config.SHOW_ENCHANTMENT_BUTTON.get(),
                SortButtonController.ButtonId.ENCHANTMENT,
                ascending -> InventorySorter.sortPlayerInventory(
                        SortingMode.ENCHANTMENT, ascending
                )
        );


        // RARITY

        SortingButtonHelper.addSortButton(
                event, screen, x, buttonY,
                "R↕", "Rarity",
                Config.SHOW_RARITY_BUTTON.get(),
                SortButtonController.ButtonId.RARITY,
                ascending -> InventorySorter.sortPlayerInventory(
                        SortingMode.RARITY, ascending
                )
        );
    }


    /**
     * Keep the sorting buttons attached to the inventory panel as the recipe
     * book changes the panel's horizontal position.
     */
    @SubscribeEvent
    public static void onScreenRenderPre(ScreenEvent.Render.Pre event) {
        if (event.getScreen() instanceof InventoryScreen screen) {
            InventoryButtonLayout.updateInventoryScreenButtons(screen);
        }
    }

    /**
     * Refresh positions before click handling as well. This covers a click that
     * arrives immediately after the recipe book was opened or closed.
     */
    @SubscribeEvent
    public static void onMouseButtonPressedPre(
            ScreenEvent.MouseButtonPressed.Pre event
    ) {
        if (event.getScreen() instanceof InventoryScreen screen) {
            InventoryButtonLayout.updateInventoryScreenButtons(screen);
        }
    }
}
