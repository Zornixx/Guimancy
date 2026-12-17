package com.example.guimancy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class InventorySorter {

    private InventorySorter() {
    }

    public static boolean sortPlayerInventory(
            SortingMode mode,
            boolean ascending
    ) {

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null || minecraft.gameMode == null) {
            return false;
        }

        InventoryMenu menu = player.inventoryMenu;

        if (!menu.getCarried().isEmpty()) {
            return false;
        }

        int playerInventoryEnd = InventoryMenu.INV_SLOT_END;

        if (Config.INCLUDE_HOTBAR_WHEN_SORTING.get()) {
            playerInventoryEnd += 9;
        }

        return sortSlots(
                minecraft,
                player,
                menu,
                InventoryMenu.INV_SLOT_START,
                playerInventoryEnd,
                mode,
                ascending
        );
    }


    public static boolean sortContainer(
            AbstractContainerMenu menu,
            int containerSlotCount,
            SortingMode mode,
            boolean ascending
    ) {

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null || minecraft.gameMode == null) {
            return false;
        }

        if (player.containerMenu != menu
                || menu == player.inventoryMenu) {
            return false;
        }

        if (containerSlotCount <= 0
                || containerSlotCount > menu.slots.size()) {
            return false;
        }

        if (!menu.getCarried().isEmpty()) {
            return false;
        }

        return sortSlots(
                minecraft,
                player,
                menu,
                0,
                containerSlotCount,
                mode,
                ascending
        );
    }

    public static boolean sortPlayerInventoryInContainer(
            AbstractContainerMenu menu,
            int containerSlotCount,
            SortingMode mode,
            boolean ascending
    ) {

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null || minecraft.gameMode == null) {
            return false;
        }

        if (player.containerMenu != menu
                || menu == player.inventoryMenu) {
            return false;
        }

        int playerInventoryStart = containerSlotCount;

        int playerInventorySlotCount =
                Config.INCLUDE_HOTBAR_WHEN_SORTING.get() ? 36 : 27;

        int playerInventoryEnd =
                playerInventoryStart + playerInventorySlotCount;

        if (playerInventoryEnd > menu.slots.size()) {
            return false;
        }

        if (!menu.getCarried().isEmpty()) {
            return false;
        }

        return sortSlots(
                minecraft,
                player,
                menu,
                playerInventoryStart,
                playerInventoryEnd,
                mode,
                ascending
        );
    }
    private static boolean sortSlots(
            Minecraft minecraft,
            LocalPlayer player,
            AbstractContainerMenu menu,
            int startSlot,
            int endSlot,
            SortingMode mode,
            boolean ascending
    ) {

        if (startSlot < 0
                || endSlot > menu.slots.size()
                || startSlot >= endSlot) {
            return false;
        }

        // Combine matching stacks before sorting.
        if (!mergeMatchingStacks(
                minecraft,
                player,
                menu,
                startSlot,
                endSlot
        )) {
            return false;
        }

        // Calculate category priorities once per sorting operation.
        Map<String, Integer> categoryPriorities =
                mode == SortingMode.CATEGORICAL
                        ? Config.getCategoryPriorityMap()
                        : Map.of();

        // Build sortable entries with pre-calculated properties.
        List<SortableStack> sortedStacks = new ArrayList<>();

        for (int slot = startSlot; slot < endSlot; slot++) {

            ItemStack stack = menu.getSlot(slot).getItem().copy();

            sortedStacks.add(
                    createSortableStack(
                            slot - startSlot,
                            stack,
                            mode,
                            categoryPriorities
                    )
            );
        }


        // Compare items using their pre-calculated properties.
        Comparator<SortableStack> itemComparator = (first, second) -> {

            if (first.stack().isEmpty() || second.stack().isEmpty()) {
                return 0;
            }

            int comparison;


            // CATEGORICAL

            if (mode == SortingMode.CATEGORICAL) {

                comparison = Integer.compare(
                        first.categoryPriority(),
                        second.categoryPriority()
                );

                if (comparison != 0) {
                    return ascending ? comparison : -comparison;
                }
            }


            // DURABILITY

            if (mode == SortingMode.DURABILITY) {

                if (first.damageable() != second.damageable()) {
                    return first.damageable() ? -1 : 1;
                }

                if (first.damageable()) {

                    comparison = Double.compare(
                            first.remainingDurability(),
                            second.remainingDurability()
                    );

                    if (comparison != 0) {
                        return ascending ? comparison : -comparison;
                    }
                }
            }


            // STACK SIZE

            if (mode == SortingMode.STACK_SIZE) {

                comparison = Integer.compare(
                        second.stack().getCount(),
                        first.stack().getCount()
                );

                if (comparison != 0) {
                    return ascending ? comparison : -comparison;
                }
            }


            // ENCHANTMENT

            if (mode == SortingMode.ENCHANTMENT) {

                EnchantmentStats firstStats = first.enchantmentStats();
                EnchantmentStats secondStats = second.enchantmentStats();

                boolean firstEnchanted = firstStats.enchantmentCount() > 0;
                boolean secondEnchanted = secondStats.enchantmentCount() > 0;

                // Enchanted items always appear first.
                if (firstEnchanted != secondEnchanted) {
                    return firstEnchanted ? -1 : 1;
                }

                // Compare number of enchantments.
                comparison = Integer.compare(
                        secondStats.enchantmentCount(),
                        firstStats.enchantmentCount()
                );

                if (comparison != 0) {
                    return ascending ? comparison : -comparison;
                }

                // Compare combined enchantment levels.
                comparison = Integer.compare(
                        secondStats.totalLevels(),
                        firstStats.totalLevels()
                );

                if (comparison != 0) {
                    return ascending ? comparison : -comparison;
                }
            }


            // RARITY

            if (mode == SortingMode.RARITY) {

                comparison = Integer.compare(
                        first.rarityPriority(),
                        second.rarityPriority()
                );

                // Sort modded rarities by their serialized names.
                if (comparison == 0) {

                    comparison = String.CASE_INSENSITIVE_ORDER.compare(
                            first.rarityName(),
                            second.rarityName()
                    );
                }

                if (comparison != 0) {
                    return ascending ? comparison : -comparison;
                }
            }


            // ALPHABETICAL TIEBREAKER

            comparison = String.CASE_INSENSITIVE_ORDER.compare(
                    first.name(),
                    second.name()
            );

            return ascending ? comparison : -comparison;
        };


        // Empty slots always remain at the bottom.
        Comparator<SortableStack> comparator =
                Comparator.comparing(
                        (SortableStack entry) -> entry.stack().isEmpty()
                ).thenComparing(itemComparator);

        sortedStacks.sort(comparator);


        // REARRANGE INVENTORY SLOTS

        List<Integer> currentLayout = new ArrayList<>();

        for (int i = 0; i < sortedStacks.size(); i++) {
            currentLayout.add(i);
        }

        for (int targetPosition = 0;
             targetPosition < sortedStacks.size();
             targetPosition++) {

            int wantedPosition =
                    sortedStacks.get(targetPosition).originalPosition();

            int currentPosition =
                    currentLayout.indexOf(wantedPosition);

            if (currentPosition != targetPosition) {

                int firstSlot = startSlot + targetPosition;
                int secondSlot = startSlot + currentPosition;

                swapSlots(
                        minecraft,
                        player,
                        menu,
                        firstSlot,
                        secondSlot
                );

                Collections.swap(
                        currentLayout,
                        targetPosition,
                        currentPosition
                );
            }
        }

        return menu.getCarried().isEmpty();
    }


// --------------------------------------------------
// PRE-CALCULATE SORTING PROPERTIES
// --------------------------------------------------

    private static SortableStack createSortableStack(
            int originalPosition,
            ItemStack stack,
            SortingMode mode,
            Map<String, Integer> categoryPriorities
    ) {

        if (stack.isEmpty()) {

            return new SortableStack(
                    originalPosition,
                    stack,
                    "",
                    Integer.MAX_VALUE,
                    false,
                    1.0,
                    new EnchantmentStats(0, 0),
                    4,
                    ""
            );
        }

        String name = stack.getHoverName().getString();


        // Category priority
        int categoryPriority = Integer.MAX_VALUE;

        if (mode == SortingMode.CATEGORICAL) {

            SortingCategory category =
                    Config.getEffectiveCategory(
                            ItemCategoryClassifier.classify(stack)
                    );

            categoryPriority = categoryPriorities.getOrDefault(
                    category.id(),
                    Integer.MAX_VALUE
            );
        }


        // Durability
        boolean damageable =
                mode == SortingMode.DURABILITY
                        && stack.isDamageableItem();

        double remainingDurability = damageable
                ? getRemainingDurability(stack)
                : 1.0;


        // Enchantment
        EnchantmentStats enchantmentStats =
                mode == SortingMode.ENCHANTMENT
                        ? getEnchantmentStats(stack)
                        : new EnchantmentStats(0, 0);


        // Rarity
        int rarityPriority = 4;
        String rarityName = "";

        if (mode == SortingMode.RARITY) {

            Rarity rarity = stack.getRarity();

            rarityPriority = getRarityPriority(rarity);
            rarityName = rarity.getSerializedName();
        }

        return new SortableStack(
                originalPosition,
                stack,
                name,
                categoryPriority,
                damageable,
                remainingDurability,
                enchantmentStats,
                rarityPriority,
                rarityName
        );
    }


    // --------------------------------------------------
    // RARITY CALCULATIONS
    // --------------------------------------------------

    /**
     * Gives vanilla rarities a fixed sorting priority.
     *
     * Modded rarities are placed after the four vanilla
     * rarities and are sorted by their serialized names.
     */
    private static int getRarityPriority(Rarity rarity) {

        return switch (rarity) {
            case EPIC -> 0;
            case RARE -> 1;
            case UNCOMMON -> 2;
            case COMMON -> 3;
            default -> 4;
        };
    }


    // --------------------------------------------------
    // DURABILITY CALCULATIONS
    // --------------------------------------------------

    private static double getRemainingDurability(ItemStack stack) {

        int maximum = stack.getMaxDamage();

        if (maximum <= 0) {
            return 1.0;
        }

        int damage = stack.getDamageValue();

        int remaining = Math.max(
                0,
                maximum - damage
        );

        return (double) remaining / maximum;
    }


    // --------------------------------------------------
    // ENCHANTMENT CALCULATIONS
    // --------------------------------------------------

    /**
     * Reads both normal enchantments and stored enchantments.
     *
     * This includes enchanted books and modded enchantments
     * that use Minecraft's standard enchantment components.
     */
    private static EnchantmentStats getEnchantmentStats(ItemStack stack) {

        ItemEnchantments normalEnchantments =
                stack.getOrDefault(
                        DataComponents.ENCHANTMENTS,
                        ItemEnchantments.EMPTY
                );

        ItemEnchantments storedEnchantments =
                stack.getOrDefault(
                        DataComponents.STORED_ENCHANTMENTS,
                        ItemEnchantments.EMPTY
                );

        int enchantmentCount =
                normalEnchantments.size()
                        + storedEnchantments.size();

        int totalLevels =
                getTotalEnchantmentLevels(normalEnchantments)
                        + getTotalEnchantmentLevels(storedEnchantments);

        return new EnchantmentStats(
                enchantmentCount,
                totalLevels
        );
    }


    /**
     * Adds together the levels of every enchantment.
     */
    private static int getTotalEnchantmentLevels(
            ItemEnchantments enchantments
    ) {

        int total = 0;

        for (var enchantment : enchantments.keySet()) {
            total += enchantments.getLevel(enchantment);
        }

        return total;
    }


    // --------------------------------------------------
    // STACK MERGING
    // --------------------------------------------------

    private static boolean mergeMatchingStacks(
            Minecraft minecraft,
            LocalPlayer player,
            AbstractContainerMenu menu,
            int startSlot,
            int endSlot
    ) {

        for (int targetIndex = startSlot;
             targetIndex < endSlot;
             targetIndex++) {

            Slot targetSlot = menu.getSlot(targetIndex);

            ItemStack targetStack = targetSlot.getItem();

            if (targetStack.isEmpty() || !targetStack.isStackable()) {
                continue;
            }

            for (int sourceIndex = targetIndex + 1;
                 sourceIndex < endSlot;
                 sourceIndex++) {

                Slot sourceSlot = menu.getSlot(sourceIndex);

                ItemStack sourceStack = sourceSlot.getItem();

                if (sourceStack.isEmpty() || !sourceStack.isStackable()) {
                    continue;
                }

                if (!ItemStack.isSameItemSameComponents(
                        targetStack,
                        sourceStack
                )) {
                    continue;
                }

                if (!sourceSlot.mayPickup(player)
                        || !targetSlot.mayPlace(sourceStack)) {
                    continue;
                }

                int maxStackSize =
                        targetSlot.getMaxStackSize(targetStack);

                if (targetStack.getCount() >= maxStackSize) {
                    break;
                }

                clickSlot(
                        minecraft,
                        player,
                        menu,
                        sourceIndex
                );

                clickSlot(
                        minecraft,
                        player,
                        menu,
                        targetIndex
                );

                clickSlot(
                        minecraft,
                        player,
                        menu,
                        sourceIndex
                );

                if (!menu.getCarried().isEmpty()) {
                    return false;
                }

                targetStack = targetSlot.getItem();
            }
        }

        return menu.getCarried().isEmpty();
    }


    // --------------------------------------------------
    // INVENTORY CLICK OPERATIONS
    // --------------------------------------------------

    private static void clickSlot(
            Minecraft minecraft,
            LocalPlayer player,
            AbstractContainerMenu menu,
            int slot
    ) {

        minecraft.gameMode.handleContainerInput(
                menu.containerId,
                slot,
                0,
                ContainerInput.PICKUP,
                player
        );
    }

    private static void swapSlots(
            Minecraft minecraft,
            LocalPlayer player,
            AbstractContainerMenu menu,
            int firstSlot,
            int secondSlot
    ) {

        clickSlot(minecraft, player, menu, firstSlot);
        clickSlot(minecraft, player, menu, secondSlot);
        clickSlot(minecraft, player, menu, firstSlot);
    }

    private record SortableStack(
            int originalPosition,
            ItemStack stack,
            String name,
            int categoryPriority,
            boolean damageable,
            double remainingDurability,
            EnchantmentStats enchantmentStats,
            int rarityPriority,
            String rarityName
    ) {
    }

    private record EnchantmentStats(
            int enchantmentCount,
            int totalLevels
    ) {
    }
}