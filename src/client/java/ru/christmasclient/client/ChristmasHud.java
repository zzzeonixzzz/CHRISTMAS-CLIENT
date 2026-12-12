package ru.christmasclient.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.DeltaTracker;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Реальные клиентские HUD-эффекты CHRISTMAS CLIENT. */
public final class ChristmasHud {
    private static final int PURPLE = 0xFFB58AFF;
    private static final int ICE = 0xFFBDEBFF;
    private static final int PANEL = 0xA8171722;
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(ChristmasClient.MOD_ID, "christmas_hud");

    private ChristmasHud() {}

    public static void register() {
        HudElementRegistry.addLast(HUD_ID, ChristmasHud::render);
    }

    private static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.screen() != null || mc.gui.hud.isHidden()) return;

        int w = g.guiWidth();
        int h = g.guiHeight();
        long now = System.currentTimeMillis();
        int accent = VisualFeatures.enabled("winter_theme") ? ICE : PURPLE;
        boolean minimal = VisualFeatures.enabled("minimal_hud");

        // Все эффекты ниже рисуются поверх игрового кадра; координаты анимируются от времени.
        if (VisualFeatures.enabled("snowfall") || VisualFeatures.enabled("snow_particles")) {
            int count = VisualFeatures.enabled("snow_particles") ? 84 : 48;
            for (int i = 0; i < count; i++) {
                int speed = 2 + i % 5;
                int x = Math.floorMod((int)(i * 97L + now / (speed + 1)), Math.max(1, w));
                int y = Math.floorMod((int)(i * 53L + now / speed), Math.max(1, h));
                int size = i % 7 == 0 ? 3 : (i % 3 == 0 ? 2 : 1);
                int color = i % 4 == 0 ? 0xFFE7F8FF : 0xBFEAF7FF;
                g.fill(x, y, x + size, y + size, color);
                if (size == 3) g.fill(x + 1, y - 2, x + 2, y + 5, 0x99EAF8FF);
            }
        }

        if (VisualFeatures.enabled("aurora")) {
            // Несколько широких полупрозрачных волн вместо почти невидимых полос у края.
            for (int band = 0; band < 3; band++) {
                int baseY = 26 + band * 13;
                for (int segment = 0; segment < 32; segment++) {
                    int x1 = segment * w / 32;
                    int x2 = (segment + 1) * w / 32 + 1;
                    int wave = (int)(Math.sin(now / 1050.0 + segment * 0.34 + band) * (8 + band * 3));
                    int y = baseY + wave;
                    int alpha = 28 + (int)(Math.abs(Math.sin(now / 900.0 + segment * 0.2)) * 30);
                    int rgb = band == 1 ? 0x003F9DDA : 0x0038D6B0;
                    g.fill(x1, y, x2, y + 3, (alpha << 24) | rgb);
                }
            }
        }

        if (VisualFeatures.enabled("holiday_lights")) {
            g.fill(0, 17, w, 19, 0xCC252333);
            for (int i = 0; i < 22; i++) {
                int x = (i + 1) * w / 23;
                int color = switch (i % 4) {
                    case 0 -> 0xFFFF6464;
                    case 1 -> 0xFF70E89A;
                    case 2 -> 0xFFFFD66E;
                    default -> 0xFF8DCBFF;
                };
                int pulse = (int)(Math.sin(now / 210.0 + i * 0.8) * 2);
                g.fill(x - 3, 18, x + 4, 28 + pulse, 0x33444444);
                g.fill(x - 1, 19, x + 2, 23 + pulse, color);
                g.fill(x, 20, x + 1, 22 + pulse, 0xFFFFFFFF);
            }
        }

        if (VisualFeatures.enabled("snow_frame")) {
            int edge = 0x99EAF8FF;
            g.fill(0, 0, w, 1, edge);
            g.fill(0, h - 1, w, h, edge);
            g.fill(0, 0, 1, h, edge);
            g.fill(w - 1, 0, w, h, edge);
            for (int i = 0; i < 8; i++) {
                int d = i * 3;
                g.fill(d, d, d + 2, d + 2, 0xFFEAF8FF);
                g.fill(w - d - 2, d, w - d, d + 2, 0xFFEAF8FF);
                g.fill(d, h - d - 2, d + 2, h - d, 0xFFEAF8FF);
                g.fill(w - d - 2, h - d - 2, w - d, h - d, 0xFFEAF8FF);
            }
        }

        if (VisualFeatures.enabled("holiday_world")) {
            int pulse = (int)(Math.sin(now / 500.0) * 2);
            g.fill(w / 2 - 94, 34 + pulse, w / 2 + 94, 58 + pulse, 0xB8172633);
            g.fill(w / 2 - 94, 34 + pulse, w / 2 - 91, 58 + pulse, ICE);
            g.centeredText(mc.font, "❄  ЗИМНИЙ РЕЖИМ  ❄", w / 2, 42 + pulse, ICE);
        }

        if (VisualFeatures.enabled("crosshair")) {
            int cx = w / 2, cy = h / 2;
            g.fill(cx - 9, cy - 9, cx + 9, cy - 8, 0xDDB58AFF);
            g.fill(cx - 9, cy + 8, cx + 9, cy + 9, 0xDDB58AFF);
            g.fill(cx - 9, cy - 9, cx - 8, cy + 9, 0xDDB58AFF);
            g.fill(cx + 8, cy - 9, cx + 9, cy + 9, 0xDDB58AFF);
        }

        int line = 0;
        boolean anyPlayerInfo = VisualFeatures.enabled("coordinates") || VisualFeatures.enabled("biome")
                || VisualFeatures.enabled("clock") || VisualFeatures.enabled("potion_effects")
                || VisualFeatures.enabled("fps") || VisualFeatures.enabled("ping")
                || VisualFeatures.enabled("combat_status") || VisualFeatures.enabled("winter_hud")
                || VisualFeatures.enabled("countdown");

        if (anyPlayerInfo && !minimal || minimal && anyPlayerInfo) {
            int boxWidth = 154;
            int boxHeight = 8;
            if (VisualFeatures.enabled("winter_hud") || VisualFeatures.enabled("transparent_panels")
                    || VisualFeatures.enabled("coordinates") || VisualFeatures.enabled("biome")
                    || VisualFeatures.enabled("clock") || VisualFeatures.enabled("fps")
                    || VisualFeatures.enabled("ping") || VisualFeatures.enabled("combat_status")
                    || VisualFeatures.enabled("potion_effects") || VisualFeatures.enabled("countdown")) {
                int infoLines = 0;
                if (VisualFeatures.enabled("winter_hud")) infoLines++;
                if (VisualFeatures.enabled("coordinates")) infoLines++;
                if (VisualFeatures.enabled("biome")) infoLines++;
                if (VisualFeatures.enabled("clock")) infoLines++;
                if (VisualFeatures.enabled("fps")) infoLines++;
                if (VisualFeatures.enabled("combat_status")) infoLines++;
                if (VisualFeatures.enabled("potion_effects")) infoLines++;
                if (VisualFeatures.enabled("ping")) infoLines++;
                if (VisualFeatures.enabled("countdown")) infoLines++;
                int panelBottom = Math.min(h - 7, 7 + 10 + infoLines * 11);
                g.fill(7, 7, boxWidth, panelBottom, VisualFeatures.enabled("transparent_panels") ? 0x55171722 : PANEL);
                g.fill(7, 7, 9, panelBottom, accent);
            }
            if (VisualFeatures.enabled("winter_hud")) {
                g.text(mc.font, "CHRISTMAS CLIENT", 15, 12, accent);
                line = 13;
            }
            if (!minimal || VisualFeatures.enabled("coordinates")) {
                if (VisualFeatures.enabled("coordinates")) {
                    g.text(mc.font, String.format(java.util.Locale.ROOT, "XYZ: %.1f  %.1f  %.1f",
                            mc.player.getX(), mc.player.getY(), mc.player.getZ()), 15, 14 + line, 0xFFFFFFFF);
                    line += 11;
                }
            }
            if (!minimal || VisualFeatures.enabled("biome")) {
                if (VisualFeatures.enabled("biome")) {
                    String biome = mc.level.getBiome(mc.player.blockPosition()).unwrapKey()
                            .map(key -> key.identifier().getPath()).orElse("неизвестно");
                    g.text(mc.font, "Биом: " + biome, 15, 14 + line, 0xFFD8D4E8);
                    line += 11;
                }
            }
            if (!minimal || VisualFeatures.enabled("clock")) {
                if (VisualFeatures.enabled("clock")) {
                    java.time.LocalTime time = java.time.LocalTime.now();
                    g.text(mc.font, "Время: " + time.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")), 15, 14 + line, 0xFFD8D4E8);
                    line += 11;
                }
            }
            if (!minimal || VisualFeatures.enabled("fps")) {
                if (VisualFeatures.enabled("fps")) {
                    g.text(mc.font, "FPS: " + mc.getFps(), 15, 14 + line, 0xFFD8D4E8);
                    line += 11;
                }
            }
            if (!minimal || VisualFeatures.enabled("combat_status")) {
                if (VisualFeatures.enabled("combat_status")) {
                    g.text(mc.font, String.format(java.util.Locale.ROOT, "Здоровье: %.1f  |  Броня: %d",
                            mc.player.getHealth(), mc.player.getArmorValue()), 15, 14 + line, 0xFFFFD0D0);
                    line += 11;
                }
            }
            if (!minimal || VisualFeatures.enabled("potion_effects")) {
                if (VisualFeatures.enabled("potion_effects")) {
                    g.text(mc.font, "Эффекты: " + mc.player.getActiveEffects().size(), 15, 14 + line, 0xFFD8D4E8);
                    line += 11;
                }
            }
            if (!minimal || VisualFeatures.enabled("ping")) {
                if (VisualFeatures.enabled("ping")) {
                    int ping = mc.getConnection() == null ? -1 :
                            java.util.Optional.ofNullable(mc.getConnection().getPlayerInfo(mc.player.getUUID()))
                                    .map(info -> info.getLatency()).orElse(-1);
                    g.text(mc.font, "Задержка: " + (ping < 0 ? "нет данных" : ping + " мс"), 15, 14 + line, 0xFFD8D4E8);
                    line += 11;
                }
            }
            if (!minimal || VisualFeatures.enabled("countdown")) {
                if (VisualFeatures.enabled("countdown")) {
                    long days = Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.of(LocalDate.now().getYear() + 1, 1, 1)));
                    g.text(mc.font, "До Нового года: " + days + " дн.", 15, 14 + line, accent);
                }
            }
        }

        if (VisualFeatures.enabled("colored_labels") && !minimal) {
            g.text(mc.font, "❄", w - 18, 8, accent);
        }
        // smooth_transitions: плавно пульсирующий акцентный маркер.
        if (VisualFeatures.enabled("smooth_transitions")) {
            int alpha = 90 + (int)(Math.abs(Math.sin(now / 420.0)) * 150);
            g.fill(w - 12, h - 12, w - 7, h - 7, (alpha << 24) | (accent & 0x00FFFFFF));
        }
    }
}
