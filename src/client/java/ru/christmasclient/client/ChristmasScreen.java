package ru.christmasclient.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Главное меню CHRISTMAS CLIENT с постраничным списком функций. */
public final class ChristmasScreen extends Screen {
    private static final int PURPLE = 0xFFAA7BFF;
    private static final int PANEL = 0xF014141D;
    private static final int MUTED = 0xFFAAA6B8;
    private static final String[] CATEGORIES = {"Игрок", "Бой", "Визуалы", "Эффекты игроков", "Интерфейс"};
    private static final int PAGE_SIZE = 8;

    private final Screen parent;
    private String selectedCategory = "Визуалы";
    private int page = 0;

    public ChristmasScreen(Screen parent) {
        super(Component.literal("CHRISTMAS CLIENT"));
        this.parent = parent;
    }

    public Screen parentScreen() { return parent; }

    @Override
    protected void init() {
        clearWidgets();
        int panelWidth = Math.min(520, this.width - 24);
        int left = (this.width - panelWidth) / 2;
        int tabGap = 4;
        int tabWidth = (panelWidth - 32 - tabGap * (CATEGORIES.length - 1)) / CATEGORIES.length;
        int tabY = 72;

        for (int i = 0; i < CATEGORIES.length; i++) {
            String category = CATEGORIES[i];
            int x = left + 16 + i * (tabWidth + tabGap);
            addRenderableWidget(Button.builder(Component.literal(
                    (selectedCategory.equals(category) ? "◆ " : "") + category), button -> {
                selectedCategory = category;
                page = 0;
                rebuildWidgets();
            }).bounds(x, tabY, tabWidth, 22).build());
        }

        List<VisualFeatures.Feature> features = VisualFeatures.byCategory(selectedCategory);
        int pages = Math.max(1, (features.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, pages - 1));
        int start = page * PAGE_SIZE;
        int end = Math.min(features.size(), start + PAGE_SIZE);
        int columns = 2;
        int gap = 8;
        int buttonWidth = (panelWidth - 40 - gap) / columns;
        int startX = left + 16;
        int startY = 108;
        int rowHeight = 38;

        for (int i = start; i < end; i++) {
            VisualFeatures.Feature feature = features.get(i);
            int local = i - start;
            int x = startX + (local % columns) * (buttonWidth + gap);
            int y = startY + (local / columns) * rowHeight;
            addRenderableWidget(Button.builder(label(feature), pressed -> {
                VisualFeatures.toggle(feature.id());
                pressed.setMessage(label(VisualFeatures.find(feature.id())));
            }).bounds(x, y, buttonWidth, 28).build());
        }

        int navY = Math.min(this.height - 70, startY + 4 * rowHeight + 2);
        addRenderableWidget(Button.builder(Component.literal("← Назад"), b -> {
            page = Math.max(0, page - 1);
            rebuildWidgets();
        }).bounds(left + 16, navY, 100, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Далее →"), b -> {
            page = Math.min(pages - 1, page + 1);
            rebuildWidgets();
        }).bounds(left + panelWidth - 116, navY, 100, 22).build());

        addRenderableWidget(Button.builder(Component.literal("Закрыть  [Right Shift]"), button -> onClose())
                .bounds(this.width / 2 - 90, this.height - 38, 180, 22).build());
    }

    private static Component label(VisualFeatures.Feature feature) {
        return Component.literal((feature.enabled() ? "●  " : "○  ") + feature.name());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int panelWidth = Math.min(520, this.width - 24);
        int left = (this.width - panelWidth) / 2;
        graphics.fill(left, 18, left + panelWidth, this.height - 18, PANEL);
        graphics.fill(left, 18, left + panelWidth, 20, PURPLE);
        graphics.fill(left + 12, 62, left + panelWidth - 12, 63, 0xFF393344);
        graphics.centeredText(this.font, "CHRISTMAS CLIENT", this.width / 2, 31, 0xFFFFFFFF);
        graphics.centeredText(this.font, "ЗИМНИЙ CLIENT  •  НАСТРОЙКИ И ФУНКЦИИ", this.width / 2, 48, PURPLE);
        List<VisualFeatures.Feature> features = VisualFeatures.byCategory(selectedCategory);
        int pages = Math.max(1, (features.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        graphics.centeredText(this.font, "Раздел: " + selectedCategory + "  •  Страница " + (page + 1) + "/" + pages,
                this.width / 2, this.height - 58, MUTED);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() { this.minecraft.gui.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}