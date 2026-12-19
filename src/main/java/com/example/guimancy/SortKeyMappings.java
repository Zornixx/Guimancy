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

    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(
                    Identifier.fromNamespaceAndPath(Guimancy.MODID, "sorting")
            );

    private static final Map<SortingMode, KeyMapping> PLAYER_MAPPINGS =
            createMappings("player");
    private static final Map<SortingMode, KeyMapping> CONTAINER_MAPPINGS =
            createMappings("container");

    /** Rebindable modifier used by the Space+click transfer gesture. */
    public static final KeyMapping TRANSFER_ALL_MODIFIER = new KeyMapping(
            "key.guimancy.transfer_all_modifier",
            KeyConflictContext.GUI,
            InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_SPACE),
            CATEGORY
    );

    /** Session-only toggle for all Guimancy screen buttons. */
    public static final KeyMapping TOGGLE_GUI_BUTTONS = new KeyMapping(
            "key.guimancy.toggle_gui_buttons",
            KeyConflictContext.GUI,
            InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_F8),
            CATEGORY
    );

    private static Map<SortingMode, KeyMapping> createMappings(String inventoryType) {
        Map<SortingMode, KeyMapping> mappings = new EnumMap<>(SortingMode.class);

        for (SortingMode mode : SortingMode.values()) {
            String translationKey = "key.guimancy." + inventoryType + "_"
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

    public static KeyMapping getPlayerMapping(SortingMode mode) {
        return PLAYER_MAPPINGS.get(mode);
    }

    public static KeyMapping getContainerMapping(SortingMode mode) {
        return CONTAINER_MAPPINGS.get(mode);
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);

        for (KeyMapping mapping : PLAYER_MAPPINGS.values()) {
            event.register(mapping);
        }
        for (KeyMapping mapping : CONTAINER_MAPPINGS.values()) {
            event.register(mapping);
        }

        event.register(TRANSFER_ALL_MODIFIER);
        event.register(TOGGLE_GUI_BUTTONS);
    }
}
