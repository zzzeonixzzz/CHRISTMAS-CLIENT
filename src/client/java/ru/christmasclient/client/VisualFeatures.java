package ru.christmasclient.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Состояние функций клиента, сгруппированных по разделам. */
public final class VisualFeatures {
    public record Feature(String id, String name, String description, String category, boolean enabled) {}

    private static final List<Feature> FEATURES = new ArrayList<>();

    private VisualFeatures() {}

    public static void registerDefaults() {
        if (!FEATURES.isEmpty()) return;
        add("coordinates", "Координаты", "Показывает X, Y и Z игрока.", "Игрок");
        add("biome", "Информация о биоме", "Показывает название текущего биома.", "Игрок");
        add("clock", "Часы", "Показывает текущее время.", "Игрок");
        add("potion_effects", "Эффекты зелий", "Показывает активные эффекты игрока.", "Игрок");
        add("fps", "Счётчик FPS", "Показывает частоту кадров.", "Игрок");

        add("ping", "Индикатор задержки", "Показывает сетевую задержку, если она доступна.", "Бой");
        add("combat_status", "Статус игрока", "Показывает здоровье и броню.", "Бой");
        add("crosshair", "Украшенный прицел", "Добавляет аккуратную рамку вокруг прицела.", "Бой");

        add("holiday_world", "Новогодний Minecraft", "Включает зимнее оформление.", "Визуалы");
        add("snowfall", "Падающий снег", "Рисует снежинки поверх игрового мира.", "Визуалы");
        add("aurora", "Северное сияние", "Добавляет сияющие полосы в верхней части экрана.", "Визуалы");
        add("holiday_lights", "Новогодние огни", "Добавляет праздничные огоньки.", "Визуалы");
        add("snow_frame", "Снежная рамка", "Добавляет тонкую снежную рамку.", "Визуалы");
        add("snow_particles", "Частицы-снежинки", "Добавляет дополнительные снежинки.", "Визуалы");
        add("winter_theme", "Праздничная тема", "Включает зимние цвета оформления.", "Визуалы");

        add("winter_hud", "Зимний HUD", "Добавляет компактную зимнюю панель.", "Интерфейс");
        add("countdown", "Обратный отсчёт", "Показывает подпись праздничного режима.", "Интерфейс");
        add("transparent_panels", "Прозрачные панели", "Включает полупрозрачную панель HUD.", "Интерфейс");
        add("smooth_transitions", "Плавные переходы", "Включает мягкую анимацию визуальных элементов.", "Интерфейс");
        add("colored_labels", "Цветные подписи", "Использует цветные подписи HUD.", "Интерфейс");
        add("minimal_hud", "Минималистичный режим", "Оставляет на экране только выбранную информацию.", "Интерфейс");

        add("effect_snow_hat", "Снежная шапка", "Снежные частицы над головой игроков.", "Эффекты игроков");
        add("effect_trail", "След частиц", "Частицы за движущимися игроками.", "Эффекты игроков");
        add("effect_jump", "Свечение прыжка", "Искры при прыжке.", "Эффекты игроков");
        add("effect_landing", "Кольцо приземления", "Облако частиц при касании земли.", "Эффекты игроков");
        add("effect_aura", "Аура", "Мягкие частицы вокруг игроков.", "Эффекты игроков");
        add("effect_wings", "Снежные крылья", "Снежинки по бокам игроков.", "Эффекты игроков");
        add("effect_crown", "Корона", "Звёздные частицы над головой.", "Эффекты игроков");
        add("effect_magic_circle", "Магический круг", "Частицы у ног игроков.", "Эффекты игроков");
        add("effect_run", "След бега", "Искры за бегущими игроками.", "Эффекты игроков");
        add("effect_breath", "Морозное дыхание", "Лёгкое облако перед игроками.", "Эффекты игроков");
        add("effect_snow_burst", "Снежный всплеск", "Снежинки вокруг игроков.", "Эффекты игроков");
        add("effect_sparkles", "Мерцание", "Редкие сияющие искры.", "Эффекты игроков");
        add("effect_rainbow", "Радужный след", "Чередующиеся цветные частицы позади игроков.", "Эффекты игроков");
        add("effect_eyes", "Сияющие глаза", "Декоративные частицы возле головы.", "Эффекты игроков");
        add("effect_ice_shell", "Ледяная оболочка", "Ледяные частицы вокруг игроков.", "Эффекты игроков");
        add("effect_snowman", "Снеговик-компаньон", "Маленький вихрь снежных частиц рядом.", "Эффекты игроков");
        add("effect_snow_crown", "Снежная корона", "Снежинки над игроками.", "Эффекты игроков");
        add("effect_teleport", "Облако телепорта", "Портальные частицы вокруг игроков.", "Эффекты игроков");
        add("effect_stars", "Падающие звёзды", "Звёздные частицы над игроками.", "Эффекты игроков");
        add("effect_falling", "Падающий след", "Светящиеся частицы за игроками.", "Эффекты игроков");
        loadSettings();
    }

    private static void add(String id, String name, String description, String category) {
        FEATURES.add(new Feature(id, name, description, category, false));
    }

    public static List<Feature> all() {
        return Collections.unmodifiableList(FEATURES);
    }

    public static List<Feature> byCategory(String category) {
        return FEATURES.stream().filter(feature -> feature.category().equals(category)).toList();
    }

    public static Feature find(String id) {
        return FEATURES.stream().filter(feature -> feature.id().equals(id)).findFirst().orElse(null);
    }

    public static boolean enabled(String id) {
        Feature feature = find(id);
        return feature != null && feature.enabled();
    }

    private static Path settingsPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("christmas-client.properties");
    }

    private static void loadSettings() {
        Properties properties = new Properties();
        Path path = settingsPath();
        if (!Files.isRegularFile(path)) return;
        try (var input = Files.newInputStream(path)) {
            properties.load(input);
            for (int i = 0; i < FEATURES.size(); i++) {
                Feature feature = FEATURES.get(i);
                boolean enabled = Boolean.parseBoolean(properties.getProperty(feature.id(), "false"));
                FEATURES.set(i, new Feature(feature.id(), feature.name(), feature.description(), feature.category(), enabled));
            }
        } catch (IOException exception) {
            ChristmasClient.LOGGER.warn("Не удалось загрузить настройки CHRISTMAS CLIENT", exception);
        }
    }

    private static void saveSettings() {
        Properties properties = new Properties();
        for (Feature feature : FEATURES) properties.setProperty(feature.id(), Boolean.toString(feature.enabled()));
        Path path = settingsPath();
        try {
            Files.createDirectories(path.getParent());
            try (var output = Files.newOutputStream(path)) {
                properties.store(output, "CHRISTMAS CLIENT settings");
            }
        } catch (IOException exception) {
            ChristmasClient.LOGGER.warn("Не удалось сохранить настройки CHRISTMAS CLIENT", exception);
        }
    }

    public static boolean toggle(String id) {
        for (int i = 0; i < FEATURES.size(); i++) {
            Feature feature = FEATURES.get(i);
            if (feature.id().equals(id)) {
                boolean next = !feature.enabled();
                FEATURES.set(i, new Feature(feature.id(), feature.name(), feature.description(), feature.category(), next));
                saveSettings();
                return next;
            }
        }
        return false;
    }
}
