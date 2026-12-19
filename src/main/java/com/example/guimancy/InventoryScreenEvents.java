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
        int y = screen.getTopPos()
                + InventoryButtonLayout.INVENTORY_SCREEN_BUTTON_Y_OFFSET;

        for (SortingMode mode : SortingMode.values()) {
            y = SortingButtonHelper.addSortButton(
                    event,
                    screen,
                    x,
                    y,
                    mode,
                    SortTarget.PLAYER,
                    ascending -> InventorySorter.sortPlayerInventory(mode, ascending)
            );
        }
    }

    /** Keep buttons attached to the inventory panel as the recipe book moves it. */
    @SubscribeEvent
    public static void onScreenRenderPre(ScreenEvent.Render.Pre event) {
        if (event.getScreen() instanceof InventoryScreen screen) {
            InventoryButtonLayout.updateInventoryScreenButtons(screen);
        }
    }

    /** Refresh button positions before click handling after a recipe-book change. */
    @SubscribeEvent
    public static void onMouseButtonPressedPre(
            ScreenEvent.MouseButtonPressed.Pre event
    ) {
        if (event.getScreen() instanceof InventoryScreen screen) {
            InventoryButtonLayout.updateInventoryScreenButtons(screen);
        }
    }
}
