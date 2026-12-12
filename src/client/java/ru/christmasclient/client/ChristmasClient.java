package ru.christmasclient.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChristmasClient implements ClientModInitializer {
    public static final String MOD_ID = "christmas_client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        VisualFeatures.registerDefaults();
        LOGGER.info("CHRISTMAS CLIENT загружен. Визуальных функций: {}", VisualFeatures.all().size());
    }
}
