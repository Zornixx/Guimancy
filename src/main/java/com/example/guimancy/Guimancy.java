package com.example.guimancy;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(Guimancy.MODID)
public final class Guimancy {

    public static final String MODID = "guimancy";

    public Guimancy(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, Config.SPEC);
    }
}