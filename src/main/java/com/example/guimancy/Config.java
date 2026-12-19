package com.example.guimancy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Locale;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

@EventBusSubscriber(modid = Guimancy.MODID)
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
                    "guimancy.configuration.show_alphabetical_button",
                    "Show the alphabetical sorting button."
            );

    public static final ModConfigSpec.BooleanValue SHOW_CATEGORICAL_BUTTON =
            defineButtonToggle(
                    "showCategoricalButton",
                    "guimancy.configuration.show_categorical_button",
                    "Show the category-based sorting button."
            );

    public static final ModConfigSpec.BooleanValue SHOW_DURABILITY_BUTTON =
            defineButtonToggle(
                    "showDurabilityButton",
                    "guimancy.configuration.show_durability_button",
                    "Show the durability sorting button."
            );

    public static final ModConfigSpec.BooleanValue SHOW_STACK_SIZE_BUTTON =
            defineButtonToggle(
                    "showStackSizeButton",
                    "guimancy.configuration.show_stack_size_button",
                    "Show the stack-size sorting button."
            );

    public static final ModConfigSpec.BooleanValue SHOW_ENCHANTMENT_BUTTON =
            defineButtonToggle(
                    "showEnchantmentButton",
                    "guimancy.configuration.show_enchantment_button",
                    "Show the enchantment sorting button."
            );

    public static final ModConfigSpec.BooleanValue SHOW_RARITY_BUTTON =
            defineButtonToggle(
                    "showRarityButton",
                    "guimancy.configuration.show_rarity_button",
                    "Show the item-rarity sorting button."
            );

    public static final ModConfigSpec.BooleanValue SHOW_MATCHING_TRANSFER_BUTTON =
            defineButtonToggle(
                    "showMatchingTransferButton",
                    "guimancy.configuration.show_matching_transfer_button",
                    "Show the matching-item transfer buttons."
            );


    // --------------------------------------------------
    // HOTBAR SETTINGS
    // --------------------------------------------------

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_SORTING =
            defineHotbarToggle(
                    "includeHotbarWhenSorting",
                    "guimancy.configuration.include_hotbar_when_sorting",
                    "Controls whether hotbar slots participate in sorting.",
                    false
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_DEPOSITING =
            defineHotbarToggle(
                    "includeHotbarWhenDepositing",
                    "guimancy.configuration.include_hotbar_when_depositing",
                    "Controls whether Space+click deposits hotbar items.",
                    false
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_WITHDRAWING =
            defineHotbarToggle(
                    "includeHotbarWhenWithdrawing",
                    "guimancy.configuration.include_hotbar_when_withdrawing",
                    "Controls whether Space+click withdrawals may use hotbar slots.",
                    false
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_DRAGGING_OUT =
            defineHotbarToggle(
                    "includeHotbarWhenDraggingOut",
                    "guimancy.configuration.include_hotbar_when_dragging_out",
                    "Controls whether Shift+drag may take items from the hotbar.",
                    true
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_DRAGGING_IN =
            defineHotbarToggle(
                    "includeHotbarWhenDraggingIn",
                    "guimancy.configuration.include_hotbar_when_dragging_in",
                    "Controls whether Shift+drag may place items into the hotbar.",
                    true
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_DOUBLE_CLICK_OUT =
            defineHotbarToggle(
                    "includeHotbarWhenDoubleClickOut",
                    "guimancy.configuration.include_hotbar_when_double_click_out",
                    "Controls whether Shift+double-click may take items from the hotbar.",
                    true
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_DOUBLE_CLICK_IN =
            defineHotbarToggle(
                    "includeHotbarWhenDoubleClickIn",
                    "guimancy.configuration.include_hotbar_when_double_click_in",
                    "Controls whether Shift+double-click may place items into the hotbar.",
                    true
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_MATCHING_TRANSFER_OUT =
            defineHotbarToggle(
                    "includeHotbarWhenMatchingTransferOut",
                    "guimancy.configuration.include_hotbar_when_matching_transfer_out",
                    "Controls whether matching-item deposits may use the hotbar.",
                    false
            );

    public static final ModConfigSpec.BooleanValue INCLUDE_HOTBAR_WHEN_MATCHING_TRANSFER_IN =
            defineHotbarToggle(
                    "includeHotbarWhenMatchingTransferIn",
                    "guimancy.configuration.include_hotbar_when_matching_transfer_in",
                    "Controls whether matching-item withdrawals may use the hotbar.",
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
            .translation("guimancy.configuration.custom_categories")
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
            .translation("guimancy.configuration.category_order")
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
                    "guimancy.configuration.enable_building_blocks",
                    "Include building blocks in categorical sorting."
            );

    public static final ModConfigSpec.BooleanValue ENABLE_NATURAL_MATERIALS =
            defineCategoryToggle(
                    "enableNaturalMaterials",
                    "guimancy.configuration.enable_natural_materials",
                    "Include natural materials in categorical sorting."
            );

    public static final ModConfigSpec.BooleanValue ENABLE_ORES_RESOURCES =
            defineCategoryToggle(
                    "enableOresResources",
                    "guimancy.configuration.enable_ores_resources",
                    "Include ores and resource items in categorical sorting."
            );

    public static final ModConfigSpec.BooleanValue ENABLE_CRAFTING_MATERIALS =
            defineCategoryToggle(
                    "enableCraftingMaterials",
                    "guimancy.configuration.enable_crafting_materials",
                    "Include crafting materials in categorical sorting."
            );

    public static final ModConfigSpec.BooleanValue ENABLE_TOOLS_WEAPONS =
            defineCategoryToggle(
                    "enableToolsWeapons",
                    "guimancy.configuration.enable_tools_weapons",
                    "Include tools and weapons in categorical sorting."
            );

    public static final ModConfigSpec.BooleanValue ENABLE_ARMOR_EQUIPMENT =
            defineCategoryToggle(
                    "enableArmorEquipment",
                    "guimancy.configuration.enable_armor_equipment",
                    "Include armor and equipment in categorical sorting."
            );

    public static final ModConfigSpec.BooleanValue ENABLE_FOOD_CONSUMABLES =
            defineCategoryToggle(
                    "enableFoodConsumables",
                    "guimancy.configuration.enable_food_consumables",
                    "Include food and consumables in categorical sorting."
            );

    public static final ModConfigSpec.BooleanValue ENABLE_REDSTONE_MECHANISMS =
            defineCategoryToggle(
                    "enableRedstoneMechanisms",
                    "guimancy.configuration.enable_redstone_mechanisms",
                    "Include redstone components and mechanisms in categorical sorting."
            );

    public static final ModConfigSpec.BooleanValue ENABLE_FARMING_MOB_DROPS =
            defineCategoryToggle(
                    "enableFarmingMobDrops",
                    "guimancy.configuration.enable_farming_mob_drops",
                    "Include farming items and mob drops in categorical sorting."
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
            .translation("guimancy.configuration.disabled_custom_categories")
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
            .translation("guimancy.configuration.item_category_overrides")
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
            .translation("guimancy.configuration.item_tag_category_rules")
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
            .translation("guimancy.configuration.item_namespace_category_rules")
            .defineListAllowEmpty(
                    "itemNamespaceCategoryRules",
                    List.<String>of(),
                    () -> "create=my_category",
                    Config::isValidItemNamespaceCategoryRule
            );


    // --------------------------------------------------
    // TRANSFER, HUD, AND CONTAINER SAFETY SETTINGS
    // --------------------------------------------------

    public static final ModConfigSpec.BooleanValue ENABLE_DRAG_TRANSFER = BUILDER
            .comment("Enable Shift+drag item transfers.")
            .translation("guimancy.configuration.enable_drag_transfer")
            .define("enableDragTransfer", true);

    public static final ModConfigSpec.BooleanValue ENABLE_DOUBLE_CLICK_TRANSFER = BUILDER
            .comment("Enable Shift+double-click matching-item transfers.")
            .translation("guimancy.configuration.enable_double_click_transfer")
            .define("enableDoubleClickTransfer", true);

    public static final ModConfigSpec.BooleanValue SHOW_ARMOR_HUD = BUILDER
            .comment("Show equipped armor beside the hotbar.")
            .translation("guimancy.configuration.show_armor_hud")
            .define("showArmorHud", true);

    public static final ModConfigSpec.BooleanValue SHOW_SATURATION_OUTLINE = BUILDER
            .comment("Outline hunger icons covered by saturation.")
            .translation("guimancy.configuration.show_saturation_outline")
            .define("showSaturationOutline", true);

    public static final ModConfigSpec.ConfigValue<List<? extends String>>
            IGNORED_CONTAINER_TITLES = BUILDER
            .comment(
                    "Container screen title fragments that Guimancy should ignore.",
                    "Useful for shop, kit, navigation, and other plugin menus.",
                    "Matching is case-insensitive and uses contains()."
            )
            .translation("guimancy.configuration.ignored_container_titles")
            .defineListAllowEmpty(
                    "ignoredContainerTitles",
                    List.<String>of(),
                    () -> "Example Shop",
                    value -> value instanceof String title && title.length() <= 128
            );

    // --------------------------------------------------
    // PRE-PARSED CATEGORY RULE CACHE
    // --------------------------------------------------

    private record TagCategoryRule(
            TagKey<Item> tag,
            SortingCategory category
    ) {
    }

    private static volatile Map<Identifier, SortingCategory> itemOverrideCache = Map.of();
    private static volatile List<TagCategoryRule> tagRuleCache = List.of();
    private static volatile Map<String, SortingCategory> namespaceRuleCache = Map.of();
    private static volatile Map<String, SortingCategory> categoryCache = Map.of();

    private static volatile boolean itemTagsAvailable;

    @SubscribeEvent
    public static void onConfigLoading(ModConfigEvent.Loading event) {
        rebuildRuleCaches();
        if (itemTagsAvailable) {
            validateConfiguredItemTags();
        }
    }

    @SubscribeEvent
    public static void onConfigReloading(ModConfigEvent.Reloading event) {
        rebuildRuleCaches();
        if (itemTagsAvailable) {
            validateConfiguredItemTags();
        }
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        // In singleplayer the tag data is shared between the integrated server
        // and client. NeoForge asks static-data listeners to update it once.
        if (!event.shouldUpdateStaticData()) {
            return;
        }
        itemTagsAvailable = true;
        validateConfiguredItemTags();
    }

    public static SortingCategory getCachedCategoryById(String id) {
        return categoryCache.get(id);
    }

    private static synchronized void rebuildRuleCaches() {
        Map<String, SortingCategory> categories = new HashMap<>();
        for (SortingCategory category : SortingCategories.getAll()) {
            categories.put(category.id(), category);
        }
        categoryCache = Map.copyOf(categories);

        Map<Identifier, SortingCategory> itemRules = new HashMap<>();
        for (String entry : ITEM_CATEGORY_OVERRIDES.get()) {
            ConfigRuleParser.parseIdentifierRule(entry).ifPresent(rule -> {
                Identifier itemId = Identifier.tryParse(rule.identifier());
                SortingCategory category = categories.get(rule.categoryId());
                if (category == null) {
                    Guimancy.LOGGER.warn("Ignoring Guimancy item override '{}': unknown category '{}'", entry, rule.categoryId());
                } else if (itemId == null || BuiltInRegistries.ITEM.getOptional(itemId).isEmpty()) {
                    Guimancy.LOGGER.warn("Ignoring Guimancy item override '{}': item id does not exist", entry);
                } else {
                    itemRules.put(itemId, category);
                }
            });
        }
        itemOverrideCache = Map.copyOf(itemRules);

        List<TagCategoryRule> tagRules = new ArrayList<>();
        for (String entry : ITEM_TAG_CATEGORY_RULES.get()) {
            ConfigRuleParser.parseIdentifierRule(entry).ifPresent(rule -> {
                Identifier tagId = Identifier.tryParse(rule.identifier());
                SortingCategory category = categories.get(rule.categoryId());
                if (category == null) {
                    Guimancy.LOGGER.warn("Ignoring Guimancy tag rule '{}': unknown category '{}'", entry, rule.categoryId());
                } else if (tagId == null) {
                    Guimancy.LOGGER.warn("Ignoring Guimancy tag rule '{}': invalid tag id", entry);
                } else {
                    TagKey<Item> tag = ItemTags.create(tagId);
                    tagRules.add(new TagCategoryRule(tag, category));
                }
            });
        }
        tagRuleCache = List.copyOf(tagRules);

        Map<String, SortingCategory> namespaceRules = new HashMap<>();
        for (String entry : ITEM_NAMESPACE_CATEGORY_RULES.get()) {
            ConfigRuleParser.parseNamespaceRule(entry).ifPresent(rule -> {
                SortingCategory category = categories.get(rule.categoryId());
                if (category == null) {
                    Guimancy.LOGGER.warn("Ignoring Guimancy namespace rule '{}': unknown category '{}'", entry, rule.categoryId());
                } else {
                    boolean namespaceExists = BuiltInRegistries.ITEM.keySet().stream()
                            .anyMatch(id -> id.getNamespace().equals(rule.identifier()));
                    if (!namespaceExists) {
                        Guimancy.LOGGER.warn("Guimancy namespace rule '{}' does not currently match any registered items", entry);
                    }
                    namespaceRules.put(rule.identifier(), category);
                }
            });
        }
        namespaceRuleCache = Map.copyOf(namespaceRules);
    }

    /**
     * Checks configured tag overrides only after the active world's tags have
     * been loaded. Running this during ModConfigEvent.Loading causes false
     * warnings because item tags are not available yet.
     */
    private static void validateConfiguredItemTags() {
        Map<String, SortingCategory> categories = new HashMap<>();
        for (SortingCategory category : SortingCategories.getAll()) {
            categories.put(category.id(), category);
        }

        for (String entry : ITEM_TAG_CATEGORY_RULES.get()) {
            ConfigRuleParser.parseIdentifierRule(entry).ifPresent(rule -> {
                if (!categories.containsKey(rule.categoryId())) {
                    return; // rebuildRuleCaches already reports this.
                }
                Identifier tagId = Identifier.tryParse(rule.identifier());
                if (tagId == null) {
                    return; // Config validation and rebuildRuleCaches handle malformed IDs.
                }
                TagKey<Item> tag = ItemTags.create(tagId);
                if (BuiltInRegistries.ITEM.get(tag).isEmpty()) {
                    Guimancy.LOGGER.warn(
                            "Guimancy item tag rule '{}' is not present in the active world's item tags",
                            entry
                    );
                }
            });
        }
    }

    public static boolean isIgnoredContainerTitle(String title) {
        if (title == null || title.isBlank()) {
            return false;
        }
        String normalized = title.toLowerCase(Locale.ROOT);
        return IGNORED_CONTAINER_TITLES.get().stream()
                .filter(fragment -> fragment != null && !fragment.isBlank())
                .map(fragment -> fragment.trim().toLowerCase(Locale.ROOT))
                .anyMatch(normalized::contains);
    }

    // --------------------------------------------------
    // CONFIGURATION SPECIFICATION
    // --------------------------------------------------

    static final ModConfigSpec SPEC = BUILDER.build();


    // --------------------------------------------------
    // CONFIGURATION HELPERS
    // --------------------------------------------------

    private static ModConfigSpec.BooleanValue defineButtonToggle(
            String configName,
            String translationKey,
            String comment
    ) {

        return BUILDER
                .comment(comment)
                .translation(translationKey)
                .define(configName, true);
    }


    private static ModConfigSpec.BooleanValue defineHotbarToggle(
            String configName,
            String translationKey,
            String comment,
            boolean defaultValue
    ) {

        return BUILDER
                .comment(comment)
                .translation(translationKey)
                .define(configName, defaultValue);
    }


    private static ModConfigSpec.BooleanValue defineCategoryToggle(
            String configName,
            String translationKey,
            String comment
    ) {

        return BUILDER
                .comment(comment)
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

        return ConfigRuleParser.parseIdentifierRule(entry)
                .filter(rule -> rule.identifier().contains(":"))
                .filter(rule -> Identifier.tryParse(rule.identifier()) != null)
                .filter(rule -> SortingCategories.isValidCategoryId(rule.categoryId()))
                .isPresent();
    }


    private static boolean isValidItemNamespaceCategoryRule(Object value) {
        if (!(value instanceof String entry)) {
            return false;
        }

        return ConfigRuleParser.parseNamespaceRule(entry)
                .filter(rule -> rule.identifier().matches("[a-z0-9_.-]{1,64}"))
                .filter(rule -> SortingCategories.isValidCategoryId(rule.categoryId()))
                .isPresent();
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

    public static SortingCategory getItemCategoryOverride(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return itemOverrideCache.get(itemId);
    }

    public static SortingCategory getItemTagCategoryOverride(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }

        SortingCategory result = null;
        for (TagCategoryRule rule : tagRuleCache) {
            if (stack.is(rule.tag())) {
                result = rule.category();
            }
        }
        return result;
    }

    public static SortingCategory getItemNamespaceCategoryOverride(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        String namespace = BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
        return namespaceRuleCache.get(namespace);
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