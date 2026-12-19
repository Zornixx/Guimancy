package com.example.guimancy;

/** Sorting modes and their short button labels / translated tooltips. */
public enum SortingMode {
    ALPHABETICAL("A↕", "guimancy.button.sort.alphabetical"),
    CATEGORICAL("C↕", "guimancy.button.sort.categorical"),
    DURABILITY("D↕", "guimancy.button.sort.durability"),
    STACK_SIZE("S↕", "guimancy.button.sort.stack_size"),
    ENCHANTMENT("E↕", "guimancy.button.sort.enchantment"),
    RARITY("R↕", "guimancy.button.sort.rarity");

    private final String label;
    private final String tooltipTranslationKey;

    SortingMode(String label, String tooltipTranslationKey) {
        this.label = label;
        this.tooltipTranslationKey = tooltipTranslationKey;
    }

    public String label() {
        return label;
    }

    public String tooltipTranslationKey() {
        return tooltipTranslationKey;
    }

    /** Reads the existing per-button config toggle without changing defaults. */
    public boolean isVisible() {
        return switch (this) {
            case ALPHABETICAL -> Config.SHOW_ALPHABETICAL_BUTTON.get();
            case CATEGORICAL -> Config.SHOW_CATEGORICAL_BUTTON.get();
            case DURABILITY -> Config.SHOW_DURABILITY_BUTTON.get();
            case STACK_SIZE -> Config.SHOW_STACK_SIZE_BUTTON.get();
            case ENCHANTMENT -> Config.SHOW_ENCHANTMENT_BUTTON.get();
            case RARITY -> Config.SHOW_RARITY_BUTTON.get();
        };
    }
}
