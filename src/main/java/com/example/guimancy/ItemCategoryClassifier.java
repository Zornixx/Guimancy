package com.example.guimancy;

import java.util.List;
import java.util.function.Predicate;

import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.ItemTags;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.neoforged.neoforge.common.Tags;

public final class ItemCategoryClassifier {

    private ItemCategoryClassifier() {
    }

    private record CategoryRule(
            SortingCategory category,
            Predicate<ItemStack> condition
    ) {
    }

    private static final List<CategoryRule> DEFAULT_RULES = List.of(

            new CategoryRule(
                    SortingCategory.ARMOR_EQUIPMENT,
                    ItemCategoryClassifier::isArmor
            ),

            new CategoryRule(
                    SortingCategory.TOOLS_WEAPONS,
                    ItemCategoryClassifier::isToolOrWeapon
            ),

            new CategoryRule(
                    SortingCategory.FOOD_CONSUMABLES,
                    ItemCategoryClassifier::isFoodOrConsumable
            ),

            new CategoryRule(
                    SortingCategory.REDSTONE_MECHANISMS,
                    ItemCategoryClassifier::isRedstone
            ),

            new CategoryRule(
                    SortingCategory.ORES_RESOURCES,
                    ItemCategoryClassifier::isResource
            ),

            new CategoryRule(
                    SortingCategory.CRAFTING_MATERIALS,
                    ItemCategoryClassifier::isCraftingMaterial
            ),

            new CategoryRule(
                    SortingCategory.FARMING_MOB_DROPS,
                    ItemCategoryClassifier::isFarmingOrMobDrop
            ),

            new CategoryRule(
                    SortingCategory.NATURAL_MATERIALS,
                    ItemCategoryClassifier::isNaturalMaterial
            ),

            new CategoryRule(
                    SortingCategory.BUILDING_BLOCKS,
                    ItemCategoryClassifier::isBuildingBlock
            )
    );


    /**
     * Determines the effective category of an ItemStack.
     *
     * Classification priority:
     *
     * 1. Individual item overrides.
     * 2. Custom item tag rules.
     * 3. Mod namespace rules.
     * 4. Automatic classification.
     * 5. Miscellaneous fallback.
     */
    public static SortingCategory classify(ItemStack stack) {

        if (stack == null || stack.isEmpty()) {
            return SortingCategory.MISCELLANEOUS;
        }

        // First: Individual item overrides.
        SortingCategory itemOverride =
                Config.getItemCategoryOverride(stack);

        if (itemOverride != null) {
            return itemOverride;
        }

        // Second: Item tag rules.
        SortingCategory tagOverride =
                Config.getItemTagCategoryOverride(stack);

        if (tagOverride != null) {
            return tagOverride;
        }

        // Third: Mod namespace rules.
        SortingCategory namespaceOverride =
                Config.getItemNamespaceCategoryOverride(stack);

        if (namespaceOverride != null) {
            return namespaceOverride;
        }

        // Fourth: Automatic classification.
        for (CategoryRule rule : DEFAULT_RULES) {

            if (rule.condition().test(stack)) {
                return rule.category();
            }
        }

        // Finally: Miscellaneous.
        return SortingCategory.MISCELLANEOUS;
    }


    private static boolean isArmor(ItemStack stack) {

        return stack.is(Tags.Items.ARMORS);
    }


    private static boolean isToolOrWeapon(ItemStack stack) {

        return stack.is(Tags.Items.TOOLS)
                || stack.is(Tags.Items.MELEE_WEAPON_TOOLS)
                || stack.is(Tags.Items.RANGED_WEAPON_TOOLS)
                || stack.is(Tags.Items.TOOLS_SHIELD)
                || stack.is(Tags.Items.TOOLS_BOW)
                || stack.is(Tags.Items.TOOLS_CROSSBOW)
                || stack.is(Tags.Items.TOOLS_TRIDENT)
                || stack.is(Tags.Items.TOOLS_MACE)
                || stack.is(ItemTags.SWORDS)
                || stack.is(ItemTags.AXES)
                || stack.is(ItemTags.HOES)
                || stack.is(ItemTags.PICKAXES)
                || stack.is(ItemTags.SHOVELS)
                || stack.is(ItemTags.SPEARS);
    }


    private static boolean isFoodOrConsumable(ItemStack stack) {

        return stack.is(Tags.Items.FOODS)
                || stack.is(Tags.Items.DRINKS)
                || stack.is(Tags.Items.POTIONS);
    }


    private static boolean isRedstone(ItemStack stack) {

        Item item = stack.getItem();

        return stack.is(Tags.Items.DUSTS_REDSTONE)
                || stack.is(ItemTags.RAILS)
                || item == Items.REDSTONE
                || item == Items.REDSTONE_BLOCK
                || item == Items.REDSTONE_TORCH
                || item == Items.REPEATER
                || item == Items.COMPARATOR
                || item == Items.PISTON
                || item == Items.STICKY_PISTON
                || item == Items.OBSERVER
                || item == Items.DISPENSER
                || item == Items.DROPPER
                || item == Items.HOPPER
                || item == Items.LEVER
                || item == Items.TRIPWIRE_HOOK
                || item == Items.DAYLIGHT_DETECTOR
                || item == Items.REDSTONE_LAMP
                || item == Items.TARGET
                || item == Items.CRAFTER
                || item == Items.SCULK_SENSOR
                || item == Items.CALIBRATED_SCULK_SENSOR;
    }


    private static boolean isResource(ItemStack stack) {

        return stack.is(Tags.Items.GEMS)
                || stack.is(Tags.Items.RAW_MATERIALS)
                || stack.is(Tags.Items.NETHER_STARS)
                || stack.is(Tags.Items.CLUMPS)
                || stack.is(Tags.BlockItems.ORES.item())
                || stack.is(Tags.BlockItems.STORAGE_BLOCKS.item())
                || stack.is(ItemTags.GOLD_ORES)
                || stack.is(ItemTags.IRON_ORES)
                || stack.is(ItemTags.DIAMOND_ORES)
                || stack.is(ItemTags.REDSTONE_ORES)
                || stack.is(ItemTags.LAPIS_ORES)
                || stack.is(ItemTags.COAL_ORES)
                || stack.is(ItemTags.EMERALD_ORES)
                || stack.is(ItemTags.COPPER_ORES);
    }


    private static boolean isCraftingMaterial(ItemStack stack) {

        return stack.is(Tags.Items.INGOTS)
                || stack.is(Tags.Items.NUGGETS)
                || stack.is(Tags.Items.DUSTS)
                || stack.is(Tags.Items.LEATHERS)
                || stack.is(Tags.Items.STRINGS)
                || stack.is(Tags.Items.RODS)
                || stack.is(Tags.Items.DYES)
                || stack.is(Tags.Items.GUNPOWDERS)
                || stack.is(Tags.Items.BRICKS);
    }


    private static boolean isFarmingOrMobDrop(ItemStack stack) {

        return stack.is(Tags.Items.CROPS)
                || stack.is(Tags.Items.SEEDS)
                || stack.is(Tags.Items.BONES)
                || stack.is(Tags.Items.FEATHERS)
                || stack.is(Tags.Items.FERTILIZERS)
                || stack.is(Tags.Items.EGGS);
    }


    private static boolean isNaturalMaterial(ItemStack stack) {

        return stack.is(ItemTags.LOGS)
                || stack.is(ItemTags.LEAVES)
                || stack.is(ItemTags.SAPLINGS)
                || stack.is(ItemTags.SAND)
                || stack.is(ItemTags.DIRT)
                || stack.is(ItemTags.MUD)
                || stack.is(ItemTags.MOSS_BLOCKS)
                || stack.is(ItemTags.MUSHROOMS)
                || stack.is(BlockItemTags.FLOWERS.item())
                || stack.is(BlockItemTags.SMALL_FLOWERS.item());
    }


    private static boolean isBuildingBlock(ItemStack stack) {

        return stack.is(Tags.BlockItems.STONES.item())
                || stack.is(Tags.BlockItems.COBBLESTONES.item())
                || stack.is(Tags.BlockItems.GLASS_BLOCKS.item())
                || stack.is(Tags.BlockItems.GLASS_PANES.item())
                || stack.is(Tags.BlockItems.SANDSTONE_BLOCKS.item())
                || stack.is(Tags.BlockItems.SANDSTONE_SLABS.item())
                || stack.is(Tags.BlockItems.SANDSTONE_STAIRS.item())
                || stack.is(ItemTags.PLANKS)
                || stack.is(ItemTags.STONE_BRICKS)
                || stack.is(ItemTags.WALLS)
                || stack.is(ItemTags.WOOL)
                || stack.is(ItemTags.WOOL_CARPETS)
                || stack.is(ItemTags.WOODEN_BUTTONS)
                || stack.is(ItemTags.WOODEN_DOORS)
                || stack.is(ItemTags.WOODEN_STAIRS)
                || stack.is(ItemTags.WOODEN_SLABS)
                || stack.is(ItemTags.WOODEN_FENCES)
                || stack.is(ItemTags.FENCE_GATES)
                || stack.is(ItemTags.WOODEN_PRESSURE_PLATES)
                || stack.is(ItemTags.WOODEN_TRAPDOORS)
                || stack.is(ItemTags.WOODEN_SHELVES)
                || stack.is(ItemTags.TERRACOTTA)
                || stack.is(ItemTags.GLAZED_TERRACOTTA)
                || stack.is(ItemTags.CONCRETE)
                || stack.is(ItemTags.CONCRETE_STAIRS)
                || stack.is(ItemTags.CONCRETE_SLABS)
                || stack.is(ItemTags.CONCRETE_POWDERS)
                || stack.is(Items.SMOOTH_STONE)
                || stack.is(Items.SMOOTH_STONE_SLAB);
    }
}