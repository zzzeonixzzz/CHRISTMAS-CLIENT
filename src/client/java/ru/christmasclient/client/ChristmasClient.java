package ru.christmasclient.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChristmasClient implements ClientModInitializer {
    public static final String MOD_ID = "christmas_client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        VisualFeatures.registerDefaults();
        ChristmasHud.register();
        ChristmasEffects.register();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );
        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.christmas_client.open_menu",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.gui.screen() instanceof ChristmasScreen screen) {
                    screen.onClose();
                } else {
                    client.gui.setScreen(new ChristmasScreen(client.gui.screen()));
                }
            }
        });

        LOGGER.info("CHRISTMAS CLIENT загружен. Функций: {}", VisualFeatures.all().size());
    }
}
