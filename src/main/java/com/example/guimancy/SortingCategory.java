package com.example.guimancy;

import java.util.List;

public record SortingCategory(
        String id,
        String displayName
) {

    public static final SortingCategory BUILDING_BLOCKS =
            new SortingCategory("building_blocks", "Building Blocks");

    public static final SortingCategory NATURAL_MATERIALS =
            new SortingCategory("natural_materials", "Natural Materials");

    public static final SortingCategory ORES_RESOURCES =
            new SortingCategory("ores_resources", "Ores & Resources");

    public static final SortingCategory CRAFTING_MATERIALS =
            new SortingCategory("crafting_materials", "Crafting Materials");

    public static final SortingCategory TOOLS_WEAPONS =
            new SortingCategory("tools_weapons", "Tools & Weapons");

    public static final SortingCategory ARMOR_EQUIPMENT =
            new SortingCategory("armor_equipment", "Armor & Equipment");

    public static final SortingCategory FOOD_CONSUMABLES =
            new SortingCategory("food_consumables", "Food & Consumables");

    public static final SortingCategory REDSTONE_MECHANISMS =
            new SortingCategory("redstone_mechanisms", "Redstone & Mechanisms");

    public static final SortingCategory FARMING_MOB_DROPS =
            new SortingCategory("farming_mob_drops", "Farming & Mob Drops");

    public static final SortingCategory MISCELLANEOUS =
            new SortingCategory("miscellaneous", "Miscellaneous");

    public static final List<SortingCategory> DEFAULT_ORDER = List.of(
            BUILDING_BLOCKS,
            NATURAL_MATERIALS,
            ORES_RESOURCES,
            CRAFTING_MATERIALS,
            TOOLS_WEAPONS,
            ARMOR_EQUIPMENT,
            FOOD_CONSUMABLES,
            REDSTONE_MECHANISMS,
            FARMING_MOB_DROPS,
            MISCELLANEOUS
    );
}