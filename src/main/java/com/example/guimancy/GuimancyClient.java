package com.example.guimancy;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Guimancy.MODID, dist = Dist.CLIENT)
public final class GuimancyClient {

    private static boolean guiButtonsVisible = true;

    public GuimancyClient(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                ConfigurationScreen::new
        );
    }

    public static boolean areGuiButtonsVisible() {
        return guiButtonsVisible;
    }

    public static void toggleGuiButtons() {
        guiButtonsVisible = !guiButtonsVisible;
        SortButtonController.refreshGuiButtonVisibility();
        Guimancy.LOGGER.debug("Guimancy GUI buttons are now {}",
                guiButtonsVisible ? "visible" : "hidden");
    }
}
