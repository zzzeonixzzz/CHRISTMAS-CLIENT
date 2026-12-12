package ru.christmasclient.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Реестр визуальных функций. Пока хранит настройки; отрисовка каждой функции
 * подключается отдельным этапом после проверки API Minecraft 26.2.
 */
public final class VisualFeatures {
    public record Feature(String id, String name, String description, boolean enabled) {}

    private static final List<Feature> FEATURES = new ArrayList<>();

    private VisualFeatures() {}

    public static void registerDefaults() {
        if (!FEATURES.isEmpty()) return;
        add("holiday_world", "Новогодний Minecraft", "Общий праздничный режим оформления.");
        add("snowfall", "Падающий снег", "Снежинки поверх игрового изображения.");
        add("aurora", "Северное сияние", "Декоративное сияние в небе.");
        add("holiday_lights", "Новогодние огни", "Мягкие цветные огоньки в оформлении.");
        add("winter_theme", "Праздничная тема", "Зимняя цветовая палитра меню.");
        add("snow_frame", "Снежная рамка", "Тонкая декоративная рамка экрана.");
        add("winter_hud", "Зимний HUD", "Праздничное оформление информационных панелей.");
        add("countdown", "Обратный отсчёт", "Виджет времени до выбранной даты.");
        add("crosshair", "Украшенный прицел", "Настройка формы, размера и цвета прицела.");
        add("coordinates", "Координаты", "Компактное отображение координат игрока.");
        add("fps", "Счётчик FPS", "Отображение текущей частоты кадров.");
        add("ping", "Индикатор задержки", "Отображение сетевой задержки, если доступна.");
        add("clock", "Часы", "Отображение локального времени.");
        add("biome", "Информация о биоме", "Название текущего биома.");
        add("potion_effects", "Эффекты зелий", "Компактный список активных эффектов.");
        add("transparent_panels", "Прозрачные панели", "Настройка прозрачности панелей интерфейса.");
        add("smooth_transitions", "Плавные переходы", "Анимации интерфейса.");
        add("snow_particles", "Частицы-снежинки", "Декоративные снежинки в интерфейсе.");
        add("colored_labels", "Цветные подписи", "Настройка цветов информационных надписей.");
        add("minimal_hud", "Минималистичный режим", "Скрытие выбранных второстепенных элементов HUD.");
    }

    private static void add(String id, String name, String description) {
        FEATURES.add(new Feature(id, name, description, false));
    }

    public static List<Feature> all() {
        return Collections.unmodifiableList(FEATURES);
    }
}
