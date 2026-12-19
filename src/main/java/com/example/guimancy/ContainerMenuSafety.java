package com.example.guimancy;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/** Shared safeguards for server-defined chest-style menus. */
public final class ContainerMenuSafety {

    private ContainerMenuSafety() {
    }

    /** Returns true when the screen title matches a configured ignored phrase. */
    public static boolean isIgnored(AbstractContainerScreen<?> screen) {
        return screen != null
                && Config.isIgnoredContainerTitle(screen.getTitle().getString());
    }
}