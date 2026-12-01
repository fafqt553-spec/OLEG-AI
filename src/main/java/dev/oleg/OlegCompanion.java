package dev.oleg;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class OlegCompanion implements ModInitializer {
    public static final String MOD_ID = "oleg_companion";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        OlegConfig.load();
        OlegEntities.initialize();
        OlegCommands.register();
        OlegNetworking.register();
        LOGGER.info("OLEG AI initialized.");
    }
}
