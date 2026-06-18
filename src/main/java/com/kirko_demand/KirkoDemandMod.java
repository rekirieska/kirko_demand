package com.kirko_demand;

import com.kirko_demand.config.KirkoDemandConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(KirkoDemandMod.MOD_ID)
public class KirkoDemandMod {
    public static final String MOD_ID = "kirko_demand";
    public static final Logger LOGGER = LogManager.getLogger("kirko_demand");

    public KirkoDemandMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, KirkoDemandConfig.SPEC, "kirko_demand-common.toml");
        modEventBus.addListener(KirkoDemandConfig::onConfigLoad);

        if (ModList.get().isLoaded("curios")) {
            NeoForge.EVENT_BUS.register(com.kirko_demand.compat.CuriosGatingHandler.class);
        }

        LOGGER.info("Kirko Demand: Multi-Skill Gating Module initialized.");
    }
}