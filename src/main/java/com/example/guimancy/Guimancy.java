package com.example.guimancy;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(Guimancy.MODID)
public final class Guimancy {

    public static final String MODID = "guimancy";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Guimancy(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, Config.SPEC);
    }
}
