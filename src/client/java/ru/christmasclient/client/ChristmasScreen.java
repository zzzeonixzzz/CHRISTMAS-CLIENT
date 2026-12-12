package ru.christmasclient.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Главное меню CHRISTMAS CLIENT. Открывается клавишей Right Shift. */
public final class ChristmasScreen extends Screen {
    private static final int PURPLE = 0xFF9B6CFF;
    private static final int PANEL = 0xE8171722;
    private static final int MUTED = 0xFFAAA6B8;

    private final Screen parent;
    private final List<Button> featureButtons = new ArrayList<>();

    public ChristmasScreen(Screen parent) {
        super(Component.literal("CHRISTMAS CLIENT"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        featureButtons.clear();

        int gap = 8;
        int buttonWidth = Math.min(205, (this.width - 80) / 2);
        int totalWidth = buttonWidth * 2 + gap;
        int startX = (this.width - totalWidth) / 2;
        int startY = Math.max(76, (this.height - 260) / 2);
        int rowHeight = 24;

        List<VisualFeatures.Feature> features = VisualFeatures.all();
        for (int i = 0; i < features.size(); i++) {
            VisualFeatures.Feature feature = features.get(i);
            int column = i / 10;
            int row = i % 10;
            int x = startX + column * (buttonWidth + gap);
            int y = startY + row * rowHeight;

            Button button = Button.builder(label(feature), pressed -> {
                boolean enabled = VisualFeatures.toggle(feature.id());
                pressed.setMessage(Component.literal((enabled ? "●  " : "○  ") + feature.name()));
            }).bounds(x, y, buttonWidth, 20).build();

            featureButtons.add(button);
            addRenderableWidget(button);
        }

        int closeWidth = 120;
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), button -> onClose())
                .bounds(this.width / 2 - closeWidth / 2, this.height - 34, closeWidth, 20)
                .build());
    }

    private static Component label(VisualFeatures.Feature feature) {
        return Component.literal((feature.enabled() ? "●  " : "○  ") + feature.name());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int panelWidth = Math.min(500, this.width - 28);
        int left = (this.width - panelWidth) / 2;
        graphics.fill(left, 18, left + panelWidth, this.height - 18, PANEL);
        graphics.fill(left, 18, left + panelWidth, 20, PURPLE);
        graphics.centeredText(this.font, "CHRISTMAS CLIENT", this.width / 2, 31, 0xFFFFFFFF);
        graphics.centeredText(this.font, "НОВОГОДНИЙ ВИЗУАЛЬНЫЙ КЛИЕНТ", this.width / 2, 48, PURPLE);
        graphics.centeredText(this.font, "20 визуальных переключателей  •  Right Shift — открыть меню",
                this.width / 2, this.height - 52, MUTED);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
