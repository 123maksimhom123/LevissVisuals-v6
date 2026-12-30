package leviss;

import java.util.concurrent.ThreadLocalRandom;
import leviss.Config.Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

/** Every effect here is a client-side particle placed in the world. */
final class World {
    private static LivingEntity target;
    private static long targetTime;
    private static LivingEntity burst;
    static int combo;
    static long comboTime;
    static double reach;
    private static int ticks;
    private static boolean wasGround = true;
    private static double lastX, lastZ;

    static LivingEntity target() {
        boolean valid = target != null && target.isAlive() && target.level() == Minecraft.getInstance().level && System.currentTimeMillis() - targetTime < 4000;
        return valid ? target : null;
    }

    static void attack(Minecraft mc) {
        if (!(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity e)) return;
        combo = e == target && System.currentTimeMillis() - comboTime < 3000 ? combo + 1 : 1;
        comboTime = System.currentTimeMillis();
        reach = mc.player.getEyePosition().distanceTo(hit.getLocation());
        target = e;
        targetTime = Hud.lastHit = System.currentTimeMillis();
        if (!Mod.HITFX.on) return;
        var at = hit.getLocation();
        var r = ThreadLocalRandom.current();
        for (int i = 0; i < amount(16); i++)
            mc.level.addParticle(i % 2 == 0 ? dust(i / 16f, 1f) : ParticleTypes.ENCHANTED_HIT,
                at.x, at.y, at.z, r.nextDouble(-0.6, 0.6), r.nextDouble(-0.3, 0.6), r.nextDouble(-0.6, 0.6));
    }

    private static DustParticleOptions dust(float offset, float scale) {
        return new DustParticleOptions(Config.accent(offset) & 0xFFFFFF, scale * Config.size);
    }

    private static int amount(int base) {
        double v = base * Config.density * (Minecraft.getInstance().getFps() < 100 ? 0.4 : 1);
        return (int) v + (ThreadLocalRandom.current().nextDouble() < v % 1 ? 1 : 0);
    }

    private static void spawn(Minecraft mc, ParticleOptions type, double x, double y, double z) {
        mc.level.addParticle(type, x, y, z, 0, 0, 0);
    }

    /** Scatter particles in a box around the player, keeping the view in front of the eyes clear. */
    private static void around(Minecraft mc, ParticleOptions type, int base, double radius, double low, double high) {
        var p = mc.player;
        var r = ThreadLocalRandom.current();
        for (int i = 0; i < amount(base); i++) {
            double dx = r.nextDouble(-radius, radius), dz = r.nextDouble(-radius, radius);
            if (dx * dx + dz * dz < 4) continue;
            spawn(mc, type, p.getX() + dx, p.getY() + r.nextDouble(low, high), p.getZ() + dz);
        }
    }

    private static void ring(Minecraft mc, double x, double y, double z, double radius, int points, double spin, double speed) {
        for (int i = 0; i < points; i++) {
            double a = spin + i * Math.PI * 2 / points, cos = Math.cos(a), sin = Math.sin(a);
            mc.level.addParticle(speed == 0 ? dust((float) i / points, 0.6f) : ParticleTypes.END_ROD,
                x + cos * radius, y, z + sin * radius, cos * speed, 0, sin * speed);
        }
    }

    private static void near(Minecraft mc, ParticleOptions type, int base, double radius, double height) {
        var p = mc.player;
        var r = ThreadLocalRandom.current();
        for (int i = 0; i < amount(base); i++)
            spawn(mc, type, p.getX() + r.nextDouble(-radius, radius), p.getY() + r.nextDouble(0, height),
                p.getZ() + r.nextDouble(-radius, radius));
    }

    private static void wings(Minecraft mc, double x, double y, double z, float yaw) {
        double rad = Math.toRadians(yaw), fx = -Math.sin(rad), fz = Math.cos(rad);
        double flap = 0.25 + Math.sin(ticks * 0.15) * 0.12;
        for (int side = -1; side <= 1; side += 2)
            for (int i = 1; i <= 9; i++) {
                double k = i / 9.0, out = k * 1.3 * side, back = 0.3 + k * flap;
                double top = 1.3 + Math.sin(k * Math.PI * 0.8) * 0.55;
                for (int j = 0; j < 3; j++)
                    spawn(mc, dust((float) k, 0.5f), x + fz * out - fx * back, y + top - j * 0.22 * (1.2 - k),
                        z - fx * out - fz * back);
            }
    }

    static void tick(Minecraft mc) {
        var p = mc.player;
        if (p == null || mc.level == null || mc.isPaused()) return;
        ticks++;
        double x = p.getX(), y = p.getY(), z = p.getZ();
        boolean third = !mc.options.getCameraType().isFirstPerson();

        if (Mod.SNOW.on) around(mc, ParticleTypes.SNOWFLAKE, 6, 12, 1, 8);
        if (Mod.SAKURA.on) around(mc, ParticleTypes.CHERRY_LEAVES, 4, 12, 2, 8);
        if (Mod.FIREFLIES.on) around(mc, ParticleTypes.FIREFLY, 2, 10, 0, 3);
        if (Mod.STARS.on) around(mc, ParticleTypes.END_ROD, 2, 14, 0, 9);

        boolean moved = Math.abs(x - lastX) + Math.abs(z - lastZ) > 0.05;
        if (Mod.TRAIL.on && moved)
            for (int i = 0; i < 3; i++) {
                double k = i / 3.0;
                spawn(mc, dust(i * 0.1f, 1.1f), x + (lastX - x) * k, y + 0.15, z + (lastZ - z) * k);
            }
        lastX = x; lastZ = z;

        boolean ground = p.onGround();
        if (Mod.JUMPCIRCLE.on && ground != wasGround && !p.isInWater() && !p.getAbilities().flying)
            ring(mc, x, y + 0.1, z, 0.4, 28, 0, 0.12);
        wasGround = ground;

        if (Mod.HAT.on && third)
            for (int layer = 0; layer < 3; layer++)
                ring(mc, x, y + p.getBbHeight() + 0.05 + layer * 0.1, z, 0.65 - layer * 0.22, 12 - layer * 3, ticks * 0.15, 0);
        if (Mod.ORBIT.on)
            for (int i = 0; i < 2; i++) {
                double a = ticks * 0.22 + i * Math.PI;
                spawn(mc, dust(i * 0.5f, 1f), x + Math.cos(a) * 1.3, y + 1 + Math.sin(ticks * 0.1 + i) * 0.5, z + Math.sin(a) * 1.3);
            }

        if (p.hurtTime > 0) combo = 0;
        if (Mod.KILLFX.on && target != null && target != burst && target.level() == mc.level
                && target.isDeadOrDying() && System.currentTimeMillis() - targetTime < 4000) {
            burst = target;
            var r = ThreadLocalRandom.current();
            for (int i = 0; i < amount(60); i++)
                mc.level.addParticle(ParticleTypes.TOTEM_OF_UNDYING, target.getX(), target.getY() + 1, target.getZ(),
                    r.nextDouble(-0.6, 0.6), r.nextDouble(-0.2, 0.8), r.nextDouble(-0.6, 0.6));
        }

        if (Mod.SOULAURA.on) near(mc, ParticleTypes.SOUL_FIRE_FLAME, 2, 0.8, 0.3);
        if (Mod.PORTALAURA.on) near(mc, ParticleTypes.PORTAL, 4, 0.8, 1.8);
        if (Mod.RUNES.on) near(mc, ParticleTypes.ENCHANT, 4, 1.5, 2.5);
        if (Mod.ASHFALL.on) around(mc, ParticleTypes.ASH, 20, 10, 1, 8);
        if (Mod.GLOWRAIN.on) around(mc, ParticleTypes.GLOW, 3, 8, 0, 5);
        if (Mod.SPIRAL.on)
            for (int i = 0; i < 2; i++) {
                double a = ticks * 0.35 + i * Math.PI, up = (ticks % 40) / 40.0 * 2.2;
                spawn(mc, dust((float) up / 2.2f, 0.8f), x + Math.cos(a), y + up, z + Math.sin(a));
            }
        if (Mod.HALO.on && third) ring(mc, x, y + p.getBbHeight() + 0.45, z, 0.35, 14, ticks * 0.1, 0);
        if (Mod.WINGS.on && third && ticks % 2 == 0) wings(mc, x, y, z, p.yBodyRot);

        LivingEntity t = target();
        if (Mod.TARGETRING.on && t != null) {
            double h = (Math.sin(ticks * 0.2) + 1) / 2 * t.getBbHeight();
            ring(mc, t.getX(), t.getY() + h, t.getZ(), t.getBbWidth() * 0.9, 12, ticks * 0.1, 0);
        }
    }
}
