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

        if (VisualFeatures.enabled("snowfall") || VisualFeatures.enabled("snow_particles")) {
            int count = VisualFeatures.enabled("snow_particles") ? 46 : 24;
            for (int i = 0; i < count; i++) {
                int x = Math.floorMod((int)(i * 97L + now / (i % 4 + 3)), Math.max(1, w));
                int y = Math.floorMod((int)(i * 53L + now / (i % 5 + 2)), Math.max(1, h));
                int size = i % 9 == 0 ? 2 : 1;
                g.fill(x, y, x + size, y + size, 0xBFEAF7FF);
            }
        }

        if (VisualFeatures.enabled("aurora")) {
            int wave = (int)(Math.sin(now / 850.0) * 5);
            g.fill(0, 0, w, 2, 0x5538D6B0);
            g.fill(0, 3 + wave, w, 5 + wave, 0x443F9DDA);
            g.fill(0, 7 - wave, w, 8 - wave, 0x3338D6B0);
        }

        if (VisualFeatures.enabled("holiday_lights")) {
            for (int i = 0; i < 18; i++) {
                int x = i * w / 18 + 5;
                int color = switch (i % 4) {
                    case 0 -> 0xFFFF6464;
                    case 1 -> 0xFF70E89A;
                    case 2 -> 0xFFFFD66E;
                    default -> 0xFF8DCBFF;
                };
                int glow = (int)(Math.sin(now / 180.0 + i) * 2);
                g.fill(x, 10, x + 4, 14 + glow, color);
            }
        }

        if (VisualFeatures.enabled("snow_frame")) {
            g.fill(0, 0, w, 2, 0xDDEAF7FF);
            g.fill(0, h - 2, w, h, 0xDDEAF7FF);
            g.fill(0, 0, 2, h, 0xDDEAF7FF);
            g.fill(w - 2, 0, w, h, 0xDDEAF7FF);
        }

        if (VisualFeatures.enabled("holiday_world")) {
            g.fill(w / 2 - 76, 8, w / 2 + 76, 25, 0xA8172633);
            g.centeredText(mc.font, "❄ ЗИМНИЙ РЕЖИМ ❄", w / 2, 12, ICE);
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
