package ru.christmasclient.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Клиентские декоративные частицы возле локального и видимых сетевых игроков. */
public final class ChristmasEffects {
    private static long ticks;
    private static final Map<UUID, Boolean> WAS_ON_GROUND = new HashMap<>();

    private ChristmasEffects() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ChristmasEffects::tick);
    }

    private static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null) {
            WAS_ON_GROUND.clear();
            return;
        }
        ticks++;
        boolean drawParticles = ticks % 3 == 0 && mc.gui.screen() == null;

        int playerLimit = 0;
        for (Player player : mc.level.players()) {
            boolean onGround = player.onGround();
            boolean wasOnGround = WAS_ON_GROUND.getOrDefault(player.getUUID(), onGround);
            boolean justLanded = !wasOnGround && onGround;
            WAS_ON_GROUND.put(player.getUUID(), onGround);
            if (!drawParticles || player.isRemoved() || player.isSpectator()
                    || player.distanceToSqr(mc.player) > 32 * 32) continue;
            if (++playerLimit > 8) break;

            double x = player.getX();
            double y = player.getY();
            double z = player.getZ();
            double h = player.getBbHeight();
            boolean moving = player.getDeltaMovement().horizontalDistanceSqr() > 0.0025;

            spawn(mc, player, "effect_snow_hat", ParticleTypes.SNOWFLAKE, x, y + h + 0.18, z, 0, 0.025, 0);
            if (moving) spawn(mc, player, "effect_trail", ParticleTypes.CLOUD, x, y + 0.15, z, 0, 0.015, 0);
            if (!player.onGround()) spawn(mc, player, "effect_jump", ParticleTypes.END_ROD, x, y + 0.2, z, 0, 0.035, 0);
            if (justLanded) spawn(mc, player, "effect_landing", ParticleTypes.CLOUD, x, y + 0.08, z, 0.02, 0, 0.02);
            spawn(mc, player, "effect_aura", ParticleTypes.ENCHANT, x, y + h * 0.55, z, 0, 0.025, 0);
            spawn(mc, player, "effect_wings", ParticleTypes.SNOWFLAKE, x + 0.42, y + h * 0.65, z, 0, 0.015, 0);
            spawn(mc, player, "effect_wings", ParticleTypes.SNOWFLAKE, x - 0.42, y + h * 0.65, z, 0, 0.015, 0);
            spawn(mc, player, "effect_crown", ParticleTypes.END_ROD, x, y + h + 0.35, z, 0, 0.01, 0);
            spawn(mc, player, "effect_magic_circle", ParticleTypes.ENCHANT, x, y + 0.08, z, 0.035, 0, 0.035);
            if (moving) spawn(mc, player, "effect_run", ParticleTypes.CRIT, x, y + 0.25, z, 0, 0.01, 0);
            spawn(mc, player, "effect_breath", ParticleTypes.CLOUD, x + player.getLookAngle().x * 0.65, y + h * 0.72, z + player.getLookAngle().z * 0.65, 0, 0.01, 0);
            spawn(mc, player, "effect_snow_burst", ParticleTypes.SNOWFLAKE, x, y + 0.5, z, 0.035, 0.02, 0.035);
            spawn(mc, player, "effect_sparkles", ParticleTypes.FIREWORK, x, y + h * 0.8, z, 0, 0.02, 0);
            ParticleOptions rainbow = switch ((int)(ticks / 4 % 4)) {
                case 0 -> ParticleTypes.FLAME;
                case 1 -> ParticleTypes.HAPPY_VILLAGER;
                case 2 -> ParticleTypes.END_ROD;
                default -> ParticleTypes.WAX_ON;
            };
            spawn(mc, player, "effect_rainbow", rainbow, x, y + 0.25, z, 0, 0.01, 0);
            spawn(mc, player, "effect_eyes", ParticleTypes.GLOW, x, y + h * 0.82, z, 0, 0.01, 0);
            spawn(mc, player, "effect_ice_shell", ParticleTypes.SNOWFLAKE, x + 0.32, y + h * 0.45, z, 0, 0.02, 0);
            spawn(mc, player, "effect_snowman", ParticleTypes.SNOWFLAKE, x + 0.75, y + 0.12, z + 0.35, 0, 0.02, 0);
            spawn(mc, player, "effect_snow_crown", ParticleTypes.SNOWFLAKE, x, y + h + 0.28, z, 0, 0.035, 0);
            spawn(mc, player, "effect_teleport", ParticleTypes.PORTAL, x, y + h * 0.5, z, 0, 0.025, 0);
            spawn(mc, player, "effect_stars", ParticleTypes.END_ROD, x + 0.18, y + h + 0.5, z, 0, -0.035, 0);
            spawn(mc, player, "effect_falling", ParticleTypes.WHITE_ASH, x, y + h * 0.5, z, 0, -0.025, 0);
        }
    }

    private static void spawn(Minecraft mc, Player player, String id, ParticleOptions particle,
                              double x, double y, double z, double dx, double dy, double dz) {
        if (VisualFeatures.enabled(id)) {
            mc.level.addParticle(particle, x, y, z, dx, dy, dz);
            mc.level.addParticle(particle, x + 0.07, y + 0.035, z - 0.07, dx, dy, dz);
        }
    }
}
