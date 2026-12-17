package com.example.guimancy;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;


@EventBusSubscriber(
        modid = Guimancy.MODID,
        value = Dist.CLIENT
)
public final class SortKeyMappings {

    private SortKeyMappings() {
    }


    // --------------------------------------------------
    // KEYBINDING CATEGORY
    // --------------------------------------------------

    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(
                    Identifier.fromNamespaceAndPath(
                            Guimancy.MODID,
                            "sorting"
                    )
            );


    // --------------------------------------------------
    // KEYBINDING COLLECTIONS
    // --------------------------------------------------

    private static final Map<SortingMode, KeyMapping> PLAYER_MAPPINGS =
            createMappings("player");

    private static final Map<SortingMode, KeyMapping> CONTAINER_MAPPINGS =
            createMappings("container");


    // --------------------------------------------------
    // KEYBINDING CREATION
    // --------------------------------------------------

    private static Map<SortingMode, KeyMapping> createMappings(
            String inventoryType
    ) {

        Map<SortingMode, KeyMapping> mappings =
                new EnumMap<>(SortingMode.class);

        for (SortingMode mode : SortingMode.values()) {

            String translationKey =
                    "key.Guimancy."
                            + inventoryType
                            + "_"
                            + mode.name().toLowerCase(Locale.ROOT);

            mappings.put(
                    mode,
                    new KeyMapping(
                            translationKey,
                            KeyConflictContext.GUI,
                            InputConstants.UNKNOWN,
                            CATEGORY
                    )
            );
        }

        return Map.copyOf(mappings);
    }


    // --------------------------------------------------
    // GET KEYBINDINGS
    // --------------------------------------------------

    public static KeyMapping getPlayerMapping(SortingMode mode) {
        return PLAYER_MAPPINGS.get(mode);
    }


    public static KeyMapping getContainerMapping(SortingMode mode) {
        return CONTAINER_MAPPINGS.get(mode);
    }


    // --------------------------------------------------
    // REGISTER KEYBINDINGS
    // --------------------------------------------------

    @SubscribeEvent
    public static void registerKeyMappings(
            RegisterKeyMappingsEvent event
    ) {

        event.registerCategory(CATEGORY);

        for (KeyMapping mapping : PLAYER_MAPPINGS.values()) {
            event.register(mapping);
        }

        for (KeyMapping mapping : CONTAINER_MAPPINGS.values()) {
            event.register(mapping);
        }
    }
}