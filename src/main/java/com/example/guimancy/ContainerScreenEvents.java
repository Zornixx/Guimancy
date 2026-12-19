package com.example.guimancy;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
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

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof ContainerScreen screen) {
            addSortButtons(event, screen, screen.getMenu());
        } else if (event.getScreen() instanceof ShulkerBoxScreen screen) {
            addSortButtons(event, screen, screen.getMenu());
        }
    }

    private static void addSortButtons(
            ScreenEvent.Init.Post event,
            AbstractContainerScreen<?> screen,
            AbstractContainerMenu menu
    ) {
        if (ContainerMenuSafety.isIgnored(screen)) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }

        Inventory playerInventory = minecraft.player.getInventory();
        Slot firstPlayerSlot = InventorySlotUtils.findFirstPlayerInventorySlot(
                menu, playerInventory
        );
        if (firstPlayerSlot == null) {
            return;
        }

        int containerSlotCount = menu.slots.indexOf(firstPlayerSlot);
        if (containerSlotCount <= 0) {
            return;
        }

        int containerButtonX = InventoryButtonLayout.getRightmostButtonX(
                screen, InventoryButtonLayout.CONTAINER_RIGHT_OFFSET
        );
        int containerButtonY = InventoryButtonLayout.getContainerButtonY(screen)
                + (Config.SHOW_MATCHING_TRANSFER_BUTTON.get()
                ? InventoryButtonLayout.BUTTON_HEIGHT + InventoryButtonLayout.BUTTON_GAP
                : 0);

        List<SortingMode> visibleContainerModes = new ArrayList<>();
        for (SortingMode mode : SortingMode.values()) {
            if (mode.isVisible()) {
                visibleContainerModes.add(mode);
            }
        }

        // One- and two-row chest menus have little vertical space between the
        // container slots and the player's inventory. Split the six container
        // sorting buttons into two short columns in those menus.
        boolean useTwoColumns = menu instanceof ChestMenu chestMenu
                && chestMenu.getRowCount() < 3;
        if (useTwoColumns) {
            int firstColumnCount = Math.min(3, visibleContainerModes.size());
            for (int index = 0; index < visibleContainerModes.size(); index++) {
                SortingMode mode = visibleContainerModes.get(index);
                int column = index < firstColumnCount ? 0 : 1;
                int row = column == 0 ? index : index - firstColumnCount;
                int buttonX = containerButtonX
                        - column * (InventoryButtonLayout.BUTTON_WIDTH
                        + InventoryButtonLayout.BUTTON_GAP + 2);
                int buttonY = containerButtonY
                        + row * (InventoryButtonLayout.BUTTON_HEIGHT
                        + InventoryButtonLayout.BUTTON_GAP);
                SortingButtonHelper.addSortButton(
                        event,
                        screen,
                        buttonX,
                        buttonY,
                        mode,
                        SortTarget.CONTAINER,
                        ascending -> InventorySorter.sortContainer(
                                menu, containerSlotCount, mode, ascending
                        )
                );
            }
        } else {
            for (SortingMode mode : SortingMode.values()) {
                containerButtonY = SortingButtonHelper.addSortButton(
                        event,
                        screen,
                        containerButtonX,
                        containerButtonY,
                        mode,
                        SortTarget.CONTAINER,
                        ascending -> InventorySorter.sortContainer(
                                menu, containerSlotCount, mode, ascending
                        )
                );
            }
        }

        int playerButtonX = InventoryButtonLayout.getRightmostButtonX(
                screen, InventoryButtonLayout.PLAYER_INVENTORY_RIGHT_OFFSET
        );
        int playerButtonY = InventoryButtonLayout.getPlayerInventoryButtonY(
                screen, firstPlayerSlot
        ) + (Config.SHOW_MATCHING_TRANSFER_BUTTON.get()
                ? InventoryButtonLayout.BUTTON_HEIGHT + InventoryButtonLayout.BUTTON_GAP
                : 0);

        for (SortingMode mode : SortingMode.values()) {
            playerButtonY = SortingButtonHelper.addSortButton(
                    event,
                    screen,
                    playerButtonX,
                    playerButtonY,
                    mode,
                    SortTarget.PLAYER,
                    ascending -> InventorySorter.sortPlayerInventoryInContainer(
                            menu, containerSlotCount, mode, ascending
                    )
            );
        }
    }

    /** Shift vanilla status-effect icons past the player-inventory button column. */
    @SubscribeEvent
    public static void onRenderInventoryMobEffects(
            ScreenEvent.RenderInventoryMobEffects event
    ) {
        if (event.getScreen() instanceof InventoryScreen
                && SortButtonController.hasVisiblePlayerSortButtons()) {
            event.addHorizontalOffset(InventoryButtonLayout.BUTTON_WIDTH + 3);
        }
    }
}
