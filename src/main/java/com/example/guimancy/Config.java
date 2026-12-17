package com.example.guimancy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {

    private Config() {
    }

    private static final ModConfigSpec.Builder BUILDER =
            new ModConfigSpec.Builder();


    // --------------------------------------------------
    // SORTING BUTTON SETTINGS
    // --------------------------------------------------

    public static final ModConfigSpec.BooleanValue SHOW_ALPHABETICAL_BUTTON =
            defineButtonToggle(
                    "showAlphabeticalButton",
                    "Guimancy.configuration.show_alphabetical_button"
            );

    public static final ModConfigSpec.BooleanValue SHOW_CATEGORICAL_BUTTON =
            defineButtonToggle(
                    "showCategoricalButton",
                    "Guimancy.configuration.show_categorical_button"
            );

    public static final ModConfigSpec.BooleanValue SHOW_DURABILITY_BUTTON =
            defineButtonToggle(
                    "showDurabilityButton",
                    "Guimancy.configuration.show_durability_button"
            );

    public static final ModConfigSpec.BooleanValue SHOW_STACK_SIZE_BUTTON =
            defineButtonToggle(
                    "showStackSizeButton",
                    "Guimancy.configuration.show_stack_size_button"
            );

    public static final ModConfigSpec.BooleanValue SHOW_ENCHANTMENT_BUTTON =
            defineButtonToggle(
                    "showEnchantmentButton",
                    "Guimancy.configuration.show_enchantment_button"
            );

    public static final ModConfigSpec.BooleanValue SHOW_RARITY_BUTTON =
            defineButtonToggle(
                    "showRarityButton",
                    "Guimancy.configuration.show_rarity_button"
            );

    public static final ModConfigSpec.BooleanValue SHOW_MATCHING_TRANSFER_BUTTON =
            defineButtonToggle(
                    "showMatchingTransferButton",
                    "Guimancy.configuration.show_matching_transfer_button"
            );


    // --------------------------------------------------
    // HOTBAR SETTINGS
    // --------------------------------------------------

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_SORTING =
            defineHotbarToggle(
                    "includeHotbarWhenSorting",
                    "Guimancy.configuration.include_hotbar_when_sorting",
                    false
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_DEPOSITING =
            defineHotbarToggle(
                    "includeHotbarWhenDepositing",
                    "Guimancy.configuration.include_hotbar_when_depositing",
                    false
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_WITHDRAWING =
            defineHotbarToggle(
                    "includeHotbarWhenWithdrawing",
                    "Guimancy.configuration.include_hotbar_when_withdrawing",
                    false
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_DRAGGING_OUT =
            defineHotbarToggle(
                    "includeHotbarWhenDraggingOut",
                    "Guimancy.configuration.include_hotbar_when_dragging_out",
                    true
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_DRAGGING_IN =
            defineHotbarToggle(
                    "includeHotbarWhenDraggingIn",
                    "Guimancy.configuration.include_hotbar_when_dragging_in",
                    true
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_DOUBLE_CLICK_OUT =
            defineHotbarToggle(
                    "includeHotbarWhenDoubleClickOut",
                    "Guimancy.configuration.include_hotbar_when_double_click_out",
                    true
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_DOUBLE_CLICK_IN =
            defineHotbarToggle(
                    "includeHotbarWhenDoubleClickIn",
                    "Guimancy.configuration.include_hotbar_when_double_click_in",
                    true
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_MATCHING_TRANSFER_OUT =
            defineHotbarToggle(
                    "includeHotbarWhenMatchingTransferOut",
                    "Guimancy.configuration.include_hotbar_when_matching_transfer_out",
                    false
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_MATCHING_TRANSFER_IN =
            defineHotbarToggle(
                    "includeHotbarWhenMatchingTransferIn",
                    "Guimancy.configuration.include_hotbar_when_matching_transfer_in",
                    false
            );


    // --------------------------------------------------
    // CUSTOM CATEGORIES
    // --------------------------------------------------

    public static final ModConfigSpec.ConfigValue<List<? extends String>>
            CUSTOM_CATEGORIES = BUILDER
            .comment(
                    "Player-created sorting categories.",
                    "Format: category_id=Display Name"
            )
            .translation("Guimancy.configuration.custom_categories")
            .defineListAllowEmpty(
                    "customCategories",
                    List.<String>of(),
                    () -> "my_category=My Category",
                    SortingCategories::isValidCustomCategoryDefinition
            );


    // --------------------------------------------------
    // CATEGORY PRIORITIES
    // --------------------------------------------------

    private static final List<String> DEFAULT_CATEGORY_ORDER =
            SortingCategory.DEFAULT_ORDER.stream()
                    .map(SortingCategory::id)
                    .toList();

    public static final ModConfigSpec.ConfigValue<List<? extends String>>
            CATEGORY_ORDER = BUILDER
            .comment(
                    "Determines the order of categories during categorical sorting.",
                    "Categories appearing earlier have higher priority.",
                    "Custom category IDs are supported."
            )
            .translation("Guimancy.configuration.category_order")
            .defineList(
                    "categoryOrder",
                    DEFAULT_CATEGORY_ORDER,
                    () -> "my_category",
                    SortingCategories::isValidCategoryId
            );


    // --------------------------------------------------
    // BUILT-IN CATEGORY SETTINGS
    // --------------------------------------------------

    public static final ModConfigSpec.BooleanValue ENABLE_BUILDING_BLOCKS =
            defineCategoryToggle(
                    "enableBuildingBlocks",
                    "Guimancy.configuration.enable_building_blocks"
            );

    public static final ModConfigSpec.BooleanValue ENABLE_NATURAL_MATERIALS =
            defineCategoryToggle(
                    "enableNaturalMaterials",
                    "Guimancy.configuration.enable_natural_materials"
            );

    public static final ModConfigSpec.BooleanValue ENABLE_ORES_RESOURCES =
            defineCategoryToggle(
                    "enableOresResources",
                    "Guimancy.configuration.enable_ores_resources"
            );

    public static final ModConfigSpec.BooleanValue ENABLE_CRAFTING_MATERIALS =
            defineCategoryToggle(
                    "enableCraftingMaterials",
                    "Guimancy.configuration.enable_crafting_materials"
            );

    public static final ModConfigSpec.BooleanValue ENABLE_TOOLS_WEAPONS =
            defineCategoryToggle(
                    "enableToolsWeapons",
                    "Guimancy.configuration.enable_tools_weapons"
            );

    public static final ModConfigSpec.BooleanValue ENABLE_ARMOR_EQUIPMENT =
            defineCategoryToggle(
                    "enableArmorEquipment",
                    "Guimancy.configuration.enable_armor_equipment"
            );

    public static final ModConfigSpec.BooleanValue ENABLE_FOOD_CONSUMABLES =
            defineCategoryToggle(
                    "enableFoodConsumables",
                    "Guimancy.configuration.enable_food_consumables"
            );

    public static final ModConfigSpec.BooleanValue ENABLE_REDSTONE_MECHANISMS =
            defineCategoryToggle(
                    "enableRedstoneMechanisms",
                    "Guimancy.configuration.enable_redstone_mechanisms"
            );

    public static final ModConfigSpec.BooleanValue ENABLE_FARMING_MOB_DROPS =
            defineCategoryToggle(
                    "enableFarmingMobDrops",
                    "Guimancy.configuration.enable_farming_mob_drops"
            );


    // --------------------------------------------------
    // CUSTOM CATEGORY SETTINGS
    // --------------------------------------------------

    public static final ModConfigSpec.ConfigValue<List<? extends String>>
            DISABLED_CUSTOM_CATEGORIES = BUILDER
            .comment(
                    "IDs of custom categories that should be disabled.",
                    "Items assigned to disabled categories move into Miscellaneous."
            )
            .translation("Guimancy.configuration.disabled_custom_categories")
            .defineListAllowEmpty(
                    "disabledCustomCategories",
                    List.<String>of(),
                    () -> "my_category",
                    SortingCategories::isValidCategoryId
            );


    // --------------------------------------------------
    // BUILT-IN CATEGORY LOOKUP
    // --------------------------------------------------

    private static final Map<String, ModConfigSpec.BooleanValue>
            CATEGORY_ENABLED = Map.of(

            SortingCategory.BUILDING_BLOCKS.id(), ENABLE_BUILDING_BLOCKS,
            SortingCategory.NATURAL_MATERIALS.id(), ENABLE_NATURAL_MATERIALS,
            SortingCategory.ORES_RESOURCES.id(), ENABLE_ORES_RESOURCES,
            SortingCategory.CRAFTING_MATERIALS.id(), ENABLE_CRAFTING_MATERIALS,
            SortingCategory.TOOLS_WEAPONS.id(), ENABLE_TOOLS_WEAPONS,
            SortingCategory.ARMOR_EQUIPMENT.id(), ENABLE_ARMOR_EQUIPMENT,
            SortingCategory.FOOD_CONSUMABLES.id(), ENABLE_FOOD_CONSUMABLES,
            SortingCategory.REDSTONE_MECHANISMS.id(), ENABLE_REDSTONE_MECHANISMS,
            SortingCategory.FARMING_MOB_DROPS.id(), ENABLE_FARMING_MOB_DROPS
    );


    // --------------------------------------------------
    // INDIVIDUAL ITEM OVERRIDES
    // --------------------------------------------------

    public static final ModConfigSpec.ConfigValue<List<? extends String>>
            ITEM_CATEGORY_OVERRIDES = BUILDER
            .comment(
                    "Assign individual items to sorting categories.",
                    "Format: namespace:item_id=category_id",
                    "Individual overrides take priority over tag rules."
            )
            .translation("Guimancy.configuration.item_category_overrides")
            .defineListAllowEmpty(
                    "itemCategoryOverrides",
                    List.<String>of(),
                    () -> "minecraft:diamond=my_category",
                    Config::isValidIdentifierCategoryRule
            );


    // --------------------------------------------------
    // ITEM TAG CATEGORY RULES
    // --------------------------------------------------

    public static final ModConfigSpec.ConfigValue<List<? extends String>>
            ITEM_TAG_CATEGORY_RULES = BUILDER
            .comment(
                    "Assign all items belonging to an item tag to a category.",
                    "Format: namespace:tag_id=category_id",
                    "If multiple rules match, the last matching rule wins."
            )
            .translation("Guimancy.configuration.item_tag_category_rules")
            .defineListAllowEmpty(
                    "itemTagCategoryRules",
                    List.<String>of(),
                    () -> "minecraft:pickaxes=my_category",
                    Config::isValidIdentifierCategoryRule
            );


    // --------------------------------------------------
    // MOD NAMESPACE CATEGORY RULES
    // --------------------------------------------------

    public static final ModConfigSpec.ConfigValue<List<? extends String>>
            ITEM_NAMESPACE_CATEGORY_RULES = BUILDER
            .comment(
                    "Assign all items from a mod namespace to a category.",
                    "Format: namespace=category_id",
                    "Example: create=modded_resources",
                    "If multiple rules match, the last matching rule wins."
            )
            .translation("Guimancy.configuration.item_namespace_category_rules")
            .defineListAllowEmpty(
                    "itemNamespaceCategoryRules",
                    List.<String>of(),
                    () -> "create=my_category",
                    Config::isValidItemNamespaceCategoryRule
            );


    // --------------------------------------------------
    // CONFIGURATION SPECIFICATION
    // --------------------------------------------------

    static final ModConfigSpec SPEC = BUILDER.build();


    // --------------------------------------------------
    // CONFIGURATION HELPERS
    // --------------------------------------------------

    private static ModConfigSpec.BooleanValue defineButtonToggle(
            String configName,
            String translationKey
    ) {

        return BUILDER
                .comment("Whether this sorting button is displayed.")
                .translation(translationKey)
                .define(configName, true);
    }


    private static ModConfigSpec.BooleanValue defineHotbarToggle(
            String configName,
            String translationKey,
            boolean defaultValue
    ) {

        return BUILDER
                .comment("Controls whether hotbar slots participate in this operation.")
                .translation(translationKey)
                .define(configName, defaultValue);
    }


    private static ModConfigSpec.BooleanValue defineCategoryToggle(
            String configName,
            String translationKey
    ) {

        return BUILDER
                .comment("Whether this category is used during categorical sorting.")
                .translation(translationKey)
                .define(configName, true);
    }


    // --------------------------------------------------
    // VALIDATION HELPERS
    // --------------------------------------------------

    private static boolean isValidIdentifierCategoryRule(Object value) {

        if (!(value instanceof String entry)) {
            return false;
        }

        int separator = entry.indexOf('=');

        if (separator <= 0 || separator != entry.lastIndexOf('=')) {
            return false;
        }

        String identifier = entry.substring(0, separator).trim();
        String categoryId = entry.substring(separator + 1).trim();

        return identifier.contains(":")
                && Identifier.tryParse(identifier) != null
                && SortingCategories.isValidCategoryId(categoryId);
    }


    private static boolean isValidItemNamespaceCategoryRule(Object value) {

        if (!(value instanceof String entry)) {
            return false;
        }

        int separator = entry.indexOf('=');

        if (separator <= 0 || separator != entry.lastIndexOf('=')) {
            return false;
        }

        String namespace = entry.substring(0, separator).trim();
        String categoryId = entry.substring(separator + 1).trim();

        return namespace.matches("[a-z0-9_.-]{1,64}")
                && SortingCategories.isValidCategoryId(categoryId);
    }


    // --------------------------------------------------
    // CATEGORY MANAGEMENT
    // --------------------------------------------------

    public static boolean isCategoryEnabled(SortingCategory category) {

        if (category.id().equals(SortingCategory.MISCELLANEOUS.id())) {
            return true;
        }

        ModConfigSpec.BooleanValue builtInSetting =
                CATEGORY_ENABLED.get(category.id());

        if (builtInSetting != null) {
            return builtInSetting.get();
        }

        return !DISABLED_CUSTOM_CATEGORIES.get()
                .contains(category.id());
    }


    public static SortingCategory getEffectiveCategory(
            SortingCategory category
    ) {

        return isCategoryEnabled(category)
                ? category
                : SortingCategory.MISCELLANEOUS;
    }


    // --------------------------------------------------
    // CATEGORY OVERRIDE LOOKUPS
    // --------------------------------------------------

    public static SortingCategory getItemCategoryOverride(
            ItemStack stack
    ) {

        if (stack == null || stack.isEmpty()) {
            return null;
        }

        Identifier itemId =
                BuiltInRegistries.ITEM.getKey(stack.getItem());

        return findCategoryOverride(
                ITEM_CATEGORY_OVERRIDES.get(),
                identifier -> itemId.equals(Identifier.tryParse(identifier))
        );
    }


    public static SortingCategory getItemTagCategoryOverride(
            ItemStack stack
    ) {

        if (stack == null || stack.isEmpty()) {
            return null;
        }

        return findCategoryOverride(
                ITEM_TAG_CATEGORY_RULES.get(),
                identifier -> {

                    Identifier tagId = Identifier.tryParse(identifier);

                    return tagId != null
                            && stack.is(ItemTags.create(tagId));
                }
        );
    }


    public static SortingCategory getItemNamespaceCategoryOverride(
            ItemStack stack
    ) {

        if (stack == null || stack.isEmpty()) {
            return null;
        }

        String namespace =
                BuiltInRegistries.ITEM
                        .getKey(stack.getItem())
                        .getNamespace();

        return findCategoryOverride(
                ITEM_NAMESPACE_CATEGORY_RULES.get(),
                namespace::equals
        );
    }


    // --------------------------------------------------
    // SHARED CATEGORY OVERRIDE LOOKUP
    // --------------------------------------------------

    private static SortingCategory findCategoryOverride(
            List<? extends String> rules,
            Predicate<String> identifierMatcher
    ) {

        SortingCategory result = null;

        for (String entry : rules) {

            int separator = entry.indexOf('=');

            if (separator <= 0
                    || separator != entry.lastIndexOf('=')) {
                continue;
            }

            String identifier =
                    entry.substring(0, separator).trim();

            String categoryId =
                    entry.substring(separator + 1).trim();

            if (!identifierMatcher.test(identifier)) {
                continue;
            }

            SortingCategory category =
                    SortingCategories.findById(categoryId);

            if (category != null) {
                result = category;
            }
        }

        return result;
    }


    // --------------------------------------------------
    // EFFECTIVE CATEGORY ORDER
    // --------------------------------------------------

    private static List<String> getEffectiveCategoryOrder() {

        List<SortingCategory> categories = SortingCategories.getAll();

        Set<String> availableCategories = new HashSet<>();

        for (SortingCategory category : categories) {
            availableCategories.add(category.id());
        }

        List<String> order = new ArrayList<>();
        Set<String> addedCategories = new HashSet<>();

        // Add configured categories in their specified order.
        for (String categoryId : CATEGORY_ORDER.get()) {

            if (availableCategories.contains(categoryId)
                    && addedCategories.add(categoryId)) {

                order.add(categoryId);
            }
        }

        // Add categories missing from the configured order.
        String miscellaneousId = SortingCategory.MISCELLANEOUS.id();

        for (SortingCategory category : categories) {

            String categoryId = category.id();

            if (categoryId.equals(miscellaneousId)
                    || !addedCategories.add(categoryId)) {
                continue;
            }

            int miscellaneousPosition = order.indexOf(miscellaneousId);

            if (miscellaneousPosition >= 0) {
                order.add(miscellaneousPosition, categoryId);
            } else {
                order.add(categoryId);
            }
        }

        // Ensure Miscellaneous is present.
        if (addedCategories.add(miscellaneousId)) {
            order.add(miscellaneousId);
        }

        return order;
    }


    // --------------------------------------------------
    // CATEGORY PRIORITY MAP
    // --------------------------------------------------

    public static Map<String, Integer> getCategoryPriorityMap() {

        List<String> order = getEffectiveCategoryOrder();

        Map<String, Integer> priorities = new HashMap<>();

        for (int i = 0; i < order.size(); i++) {
            priorities.put(order.get(i), i);
        }

        return Map.copyOf(priorities);
    }
}