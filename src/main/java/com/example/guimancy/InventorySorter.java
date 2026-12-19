package com.example.guimancy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.entity.player.Inventory;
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
            Guimancy.LOGGER.debug("Aborted player inventory sort: cursor is not empty");
            return false;
        }

        int playerInventoryEnd = InventoryMenu.INV_SLOT_END;

        if (Config.INCLUDE_HOTBAR_WHEN_SORTING.get()) {
            playerInventoryEnd += InventorySlotUtils.HOTBAR_SIZE;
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
            Guimancy.LOGGER.debug("Aborted container sort: cursor is not empty");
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

        int playerInventorySlotCount = Config.INCLUDE_HOTBAR_WHEN_SORTING.get()
                ? InventorySlotUtils.MAIN_INVENTORY_SLOT_COUNT
                : InventorySlotUtils.MAIN_INVENTORY_LAST
                        - InventorySlotUtils.MAIN_INVENTORY_START + 1;

        int playerInventoryEnd =
                playerInventoryStart + playerInventorySlotCount;

        if (playerInventoryEnd > menu.slots.size()) {
            return false;
        }

        if (!menu.getCarried().isEmpty()) {
            Guimancy.LOGGER.debug("Aborted player-in-container sort: cursor is not empty");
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

        // SWAP clicks use the offhand as a temporary exchange slot. Check the
        // entire range before changing anything so a rejected swap cannot leave
        // the inventory half-sorted.
        if (!canSafelySwapRange(player, menu, startSlot, endSlot)) {
            Guimancy.LOGGER.debug("Aborted inventory sort: a slot in {}..{} cannot safely exchange with the offhand",
                    startSlot, endSlot - 1);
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


        // Compare items using their pre-calculated properties. The ascending
        // flag keeps the original UI semantics: it puts low values first for
        // durability, but high values first for stack size, enchantment count,
        // and rarity. Keep those mode-specific directions intentional.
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

            if (comparison != 0) {
                return ascending ? comparison : -comparison;
            }

            // Stable, reproducible tie-breakers for equal display names.
            comparison = BuiltInRegistries.ITEM.getKey(first.stack().getItem())
                    .compareTo(BuiltInRegistries.ITEM.getKey(second.stack().getItem()));
            if (comparison != 0) {
                return comparison;
            }

            // Larger stacks precede smaller stacks when all other properties tie.
            return Integer.compare(second.stack().getCount(), first.stack().getCount());
        };


        // Empty slots always remain at the bottom.
        Comparator<SortableStack> comparator =
                Comparator.comparing(
                        (SortableStack entry) -> entry.stack().isEmpty()
                ).thenComparing(itemComparator);

        sortedStacks.sort(comparator);


        // REARRANGE INVENTORY SLOTS

        List<Integer> sortedOriginalPositions = new ArrayList<>();
        for (SortableStack stack : sortedStacks) {
            sortedOriginalPositions.add(stack.originalPosition());
        }

        for (int[] swap : SwapPlanner.planSwaps(sortedOriginalPositions)) {
            int firstSlot = startSlot + swap[0];
            int secondSlot = startSlot + swap[1];

            if (!swapSlots(minecraft, player, menu, firstSlot, secondSlot)) {
                Guimancy.LOGGER.debug("Aborted inventory sort after a rejected swap between slots {} and {}",
                        firstSlot, secondSlot);
                return false;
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

    private static final int OFFHAND_BUTTON = Inventory.SLOT_OFFHAND;

    private static boolean canSafelySwapRange(
            LocalPlayer player,
            AbstractContainerMenu menu,
            int startSlot,
            int endSlot
    ) {
        ItemStack offhand = player.getOffhandItem();
        List<ItemStack> stacksToMove = new ArrayList<>();

        for (int index = startSlot; index < endSlot; index++) {
            Slot slot = menu.getSlot(index);
            ItemStack stack = slot.getItem();
            stacksToMove.add(stack);

            if (slot.hasItem() && !slot.mayPickup(player)) {
                return false;
            }

            if (!offhand.isEmpty()
                    && (!slot.mayPlace(offhand)
                    || slot.getMaxStackSize(offhand) < offhand.getCount())) {
                return false;
            }
        }

        // Sorting can move every stack to every other position in the range.
        // Validate those destinations before the first inventory click.
        for (int index = startSlot; index < endSlot; index++) {
            Slot destination = menu.getSlot(index);
            for (ItemStack stack : stacksToMove) {
                if (!stack.isEmpty()
                        && (!destination.mayPlace(stack)
                        || destination.getMaxStackSize(stack) < stack.getCount())) {
                    return false;
                }
            }
        }

        return true;
    }

    private static boolean swapSlots(
            Minecraft minecraft,
            LocalPlayer player,
            AbstractContainerMenu menu,
            int firstSlot,
            int secondSlot
    ) {
        ItemStack firstBefore = menu.getSlot(firstSlot).getItem().copy();
        ItemStack secondBefore = menu.getSlot(secondSlot).getItem().copy();
        ItemStack offhandBefore = player.getOffhandItem().copy();

        if (ItemStack.matches(firstBefore, secondBefore)) {
            return true;
        }

        swapWithOffhand(minecraft, player, menu, firstSlot);
        if (!matchesSwapState(menu, player, firstSlot, secondSlot,
                offhandBefore, secondBefore, firstBefore)) {
            Guimancy.LOGGER.warn(
                    "First offhand swap was rejected; no safe rollback state could be confirmed for slots {} and {}",
                    firstSlot, secondSlot
            );
            return false;
        }

        swapWithOffhand(minecraft, player, menu, secondSlot);
        if (!matchesSwapState(menu, player, firstSlot, secondSlot,
                offhandBefore, firstBefore, secondBefore)) {
            // The first exchange is known to have succeeded, while the second
            // one did not reach its expected state. Restore the first slot.
            if (matchesSwapState(menu, player, firstSlot, secondSlot,
                    offhandBefore, secondBefore, firstBefore)) {
                swapWithOffhand(minecraft, player, menu, firstSlot);
                if (!matchesSwapState(menu, player, firstSlot, secondSlot,
                        firstBefore, secondBefore, offhandBefore)) {
                    Guimancy.LOGGER.error(
                            "Rollback after a rejected second swap did not restore slots {} and {}",
                            firstSlot, secondSlot
                    );
                }
            }
            Guimancy.LOGGER.warn(
                    "Second offhand swap was rejected while sorting slots {} and {}; attempted a guarded rollback",
                    firstSlot, secondSlot
            );
            return false;
        }

        swapWithOffhand(minecraft, player, menu, firstSlot);
        if (matchesSwapState(menu, player, firstSlot, secondSlot,
                secondBefore, firstBefore, offhandBefore)
                && menu.getCarried().isEmpty()) {
            return true;
        }

        // If the final exchange did not happen, the two earlier exchanges are
        // still known to be in their intermediate state. Roll them back in
        // reverse order, but only while each exact expected state is present.
        if (matchesSwapState(menu, player, firstSlot, secondSlot,
                offhandBefore, firstBefore, secondBefore)) {
            swapWithOffhand(minecraft, player, menu, secondSlot);
            if (matchesSwapState(menu, player, firstSlot, secondSlot,
                    offhandBefore, secondBefore, firstBefore)) {
                swapWithOffhand(minecraft, player, menu, firstSlot);
            }
        }
        if (!matchesSwapState(menu, player, firstSlot, secondSlot,
                firstBefore, secondBefore, offhandBefore)) {
            Guimancy.LOGGER.error(
                    "Rollback after a rejected final swap could not confirm restoration of slots {} and {}",
                    firstSlot, secondSlot
            );
        }
        Guimancy.LOGGER.warn(
                "Final offhand swap was rejected while sorting slots {} and {}; attempted a guarded rollback",
                firstSlot, secondSlot
        );
        return false;
    }

    private static boolean matchesSwapState(
            AbstractContainerMenu menu,
            LocalPlayer player,
            int firstSlot,
            int secondSlot,
            ItemStack expectedFirst,
            ItemStack expectedSecond,
            ItemStack expectedOffhand
    ) {
        return ItemStack.matches(menu.getSlot(firstSlot).getItem(), expectedFirst)
                && ItemStack.matches(menu.getSlot(secondSlot).getItem(), expectedSecond)
                && ItemStack.matches(player.getOffhandItem(), expectedOffhand);
    }

    private static void swapWithOffhand(
            Minecraft minecraft,
            LocalPlayer player,
            AbstractContainerMenu menu,
            int slot
    ) {
        minecraft.gameMode.handleContainerInput(
                menu.containerId,
                slot,
                OFFHAND_BUTTON,
                ContainerInput.SWAP,
                player
        );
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