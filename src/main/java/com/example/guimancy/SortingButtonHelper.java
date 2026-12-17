package com.example.guimancy;

import java.util.function.Predicate;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

import net.neoforged.neoforge.client.event.ScreenEvent;

public final class SortingButtonHelper {

    private SortingButtonHelper() {
    }

    public static int addSortButton(
            ScreenEvent.Init.Post event,
            Screen screen,
            int x,
            int y,
            String label,
            String tooltip,
            boolean enabled,
            SortButtonController.ButtonId buttonId,
            Predicate<Boolean> sortingAction
    ) {

        if (!enabled) {
            return y;
        }

        ScaledTextButton button = new ScaledTextButton(
                x,
                y,
                InventoryButtonLayout.BUTTON_WIDTH,
                InventoryButtonLayout.BUTTON_HEIGHT,
                Component.literal(label),
                clickedButton -> SortButtonController.execute(
                        screen,
                        clickedButton,
                        buttonId,
                        sortingAction
                ),
                ScaledTextButton.DEFAULT_TEXT_SCALE
        );

        button.setTooltip(
                Tooltip.create(Component.literal(tooltip))
        );

        SortButtonController.configureHighlight(button);

        event.addListener(button);

        if (screen instanceof InventoryScreen inventoryScreen) {
            InventoryButtonLayout.trackInventoryScreenButton(
                    inventoryScreen,
                    button,
                    x,
                    y
            );
        }

        return y + InventoryButtonLayout.BUTTON_HEIGHT
                + InventoryButtonLayout.BUTTON_GAP;
    }
}
