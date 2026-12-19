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
            SortingMode mode,
            SortTarget target,
            Predicate<Boolean> sortingAction
    ) {
        if (!mode.isVisible()) {
            return y;
        }

        ScaledTextButton button = new ScaledTextButton(
                x,
                y,
                InventoryButtonLayout.BUTTON_WIDTH,
                InventoryButtonLayout.BUTTON_HEIGHT,
                Component.literal(mode.label()),
                clickedButton -> SortButtonController.execute(
                        screen,
                        clickedButton,
                        target,
                        mode,
                        sortingAction
                ),
                ScaledTextButton.DEFAULT_TEXT_SCALE
        );

        var tooltipText = Component.translatable(mode.tooltipTranslationKey());
        if (mode == SortingMode.CATEGORICAL) {
            for (SortingCategory category : SortingCategories.getAll()) {
                if (Config.isCategoryEnabled(category)) {
                    tooltipText.append(Component.literal("\n• " + category.displayName()));
                }
            }
        }
        button.setTooltip(Tooltip.create(tooltipText));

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
