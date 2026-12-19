package com.example.guimancy;

import java.util.List;
import java.util.Set;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.neoforged.neoforge.common.Tags;

public final class ItemCategoryClassifier {

    private ItemCategoryClassifier() {
    }

    private record CategoryRule(
            SortingCategory category,
            java.util.function.Predicate<ItemStack> condition
    ) {
    }

    private static final List<CategoryRule> DEFAULT_RULES = List.of(
            new CategoryRule(SortingCategory.ARMOR_EQUIPMENT,
                    ItemCategoryClassifier::isArmor),
            new CategoryRule(SortingCategory.TOOLS_WEAPONS,
                    ItemCategoryClassifier::isToolOrWeapon),
            new CategoryRule(SortingCategory.FOOD_CONSUMABLES,
                    ItemCategoryClassifier::isFoodOrConsumable),
            new CategoryRule(SortingCategory.REDSTONE_MECHANISMS,
                    ItemCategoryClassifier::isRedstone),
            new CategoryRule(SortingCategory.ORES_RESOURCES,
                    ItemCategoryClassifier::isResource),
            new CategoryRule(SortingCategory.CRAFTING_MATERIALS,
                    ItemCategoryClassifier::isCraftingMaterial),
            new CategoryRule(SortingCategory.FARMING_MOB_DROPS,
                    ItemCategoryClassifier::isFarmingOrMobDrop),
            new CategoryRule(SortingCategory.NATURAL_MATERIALS,
                    ItemCategoryClassifier::isNaturalMaterial),
            new CategoryRule(SortingCategory.BUILDING_BLOCKS,
                    ItemCategoryClassifier::isBuildingBlock)
    );

    /** Vanilla tools that may lack the TOOL/WEAPON data components on servers without convention tags. */
    private static final Set<String> VANILLA_TOOL_ITEMS = Set.of(
            "bow", "crossbow", "shield", "fishing_rod", "flint_and_steel", "brush"
    );

    private static final Set<String> VANILLA_RESOURCE_ITEMS = Set.of(
            "diamond", "emerald", "lapis_lazuli", "coal", "charcoal",
            "quartz", "amethyst_shard", "prismarine_shard",
            "prismarine_crystals", "raw_iron", "raw_copper", "raw_gold",
            "nether_star", "echo_shard", "resin_clump"
    );

    private static final Set<String> VANILLA_CRAFTING_ITEMS = Set.of(
            "iron_ingot", "gold_ingot", "copper_ingot", "netherite_ingot",
            "iron_nugget", "gold_nugget", "stick", "leather",
            "rabbit_hide", "blaze_powder", "gunpowder", "brick",
            "clay_ball", "flint", "paper", "bone_meal",
            "glowstone_dust", "sugar", "copper_nugget", "nether_brick",
            "resin_brick", "string", "blaze_rod", "breeze_rod"
    );

    private static final Set<String> VANILLA_FARMING_AND_DROPS = Set.of(
            "wheat", "wheat_seeds", "beetroot_seeds", "melon_seeds",
            "pumpkin_seeds", "pumpkin", "egg", "bone", "feather",
            "rabbit_foot", "ink_sac", "glow_ink_sac", "honeycomb",
            "slime_ball", "magma_cream", "ender_pearl", "ghast_tear",
            "phantom_membrane", "nautilus_shell", "shulker_shell",
            "totem_of_undying", "sugar_cane", "cactus", "nether_wart",
            "cocoa_beans", "torchflower_seeds", "pitcher_pod"
    );

    /**
     * Classification priority:
     * item override, tag override, namespace override, automatic rules,
     * then Miscellaneous.
     */
    public static SortingCategory classify(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return SortingCategory.MISCELLANEOUS;
        }

        SortingCategory itemOverride = Config.getItemCategoryOverride(stack);
        if (itemOverride != null) {
            return itemOverride;
        }

        SortingCategory tagOverride = Config.getItemTagCategoryOverride(stack);
        if (tagOverride != null) {
            return tagOverride;
        }

        SortingCategory namespaceOverride = Config.getItemNamespaceCategoryOverride(stack);
        if (namespaceOverride != null) {
            return namespaceOverride;
        }

        for (CategoryRule rule : DEFAULT_RULES) {
            if (rule.condition().test(stack)) {
                return rule.category();
            }
        }

        // Any remaining block item is a buildable block unless a more specific
        // rule above already classified it as natural material or a resource.
        if (stack.getItem() instanceof BlockItem) {
            return SortingCategory.BUILDING_BLOCKS;
        }

        return SortingCategory.MISCELLANEOUS;
    }

    private static boolean isArmor(ItemStack stack) {
        return stack.is(Tags.Items.ARMORS)
                || stack.is(ItemTags.HEAD_ARMOR)
                || stack.is(ItemTags.CHEST_ARMOR)
                || stack.is(ItemTags.LEG_ARMOR)
                || stack.is(ItemTags.FOOT_ARMOR);
    }

    private static boolean isToolOrWeapon(ItemStack stack) {
        return stack.has(DataComponents.TOOL)
                || stack.has(DataComponents.WEAPON)
                || isVanillaItem(stack, VANILLA_TOOL_ITEMS)
                || stack.is(Tags.Items.TOOLS)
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
        return stack.has(DataComponents.FOOD)
                || (stack.has(DataComponents.POTION_CONTENTS)
                && !stack.is(ItemTags.ARROWS))
                || stack.is(Tags.Items.FOODS)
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
                || stack.is(ItemTags.COPPER_ORES)
                || isVanillaItem(stack, VANILLA_RESOURCE_ITEMS);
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
                || stack.is(Tags.Items.BRICKS)
                || isVanillaDye(stack)
                || isVanillaItem(stack, VANILLA_CRAFTING_ITEMS);
    }

    private static boolean isFarmingOrMobDrop(ItemStack stack) {
        return stack.is(Tags.Items.CROPS)
                || stack.is(Tags.Items.SEEDS)
                || stack.is(Tags.Items.BONES)
                || stack.is(Tags.Items.FEATHERS)
                || stack.is(Tags.Items.FERTILIZERS)
                || stack.is(Tags.Items.EGGS)
                || isVanillaItem(stack, VANILLA_FARMING_AND_DROPS);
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

    private static boolean isVanillaDye(ItemStack stack) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return "minecraft".equals(id.getNamespace()) && id.getPath().endsWith("_dye");
    }

    private static boolean isVanillaItem(ItemStack stack, Set<String> itemPaths) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return "minecraft".equals(id.getNamespace()) && itemPaths.contains(id.getPath());
    }
}
