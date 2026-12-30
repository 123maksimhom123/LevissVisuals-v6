package leviss;

import java.util.concurrent.ThreadLocalRandom;
import leviss.Config.Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Fun effects, Legal Soft helpers and Full Bright. */
final class Extra {
    private static BlockPos death, way;
    private static Object deathDim, wayDim;
    private static int ticks, row;
    private static boolean ground = true;

    private static void puff(Minecraft mc, ParticleOptions type, int n, double radius, double y, double height) {
        var r = ThreadLocalRandom.current();
        for (int i = 0; i < n; i++)
            mc.level.addParticle(type, mc.player.getX() + r.nextDouble(-radius, radius),
                mc.player.getY() + y + r.nextDouble(height), mc.player.getZ() + r.nextDouble(-radius, radius), 0, 0, 0);
    }

    static void tick(Minecraft mc) {
        var p = mc.player;
        if (p == null || mc.level == null || mc.isPaused()) return;
        ticks++;
        var night = p.getEffect(MobEffects.NIGHT_VISION);
        if (Mod.FULLBRIGHT.on) {
            if (night == null) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
        } else if (night != null && night.isInfiniteDuration() && !night.showIcon()) p.removeEffect(MobEffects.NIGHT_VISION);

        if (p.isDeadOrDying()) { death = p.blockPosition(); deathDim = mc.level.dimension(); }
        if (!Mod.WAYPOINT.on) way = null;
        else if (way == null) { way = p.blockPosition(); wayDim = mc.level.dimension(); }

        if (Mod.HEARTS.on && ticks % 6 == 0) puff(mc, ParticleTypes.HEART, 1, 0.8, 0.5, 1.5);
        if (Mod.MUSIC.on && ticks % 5 == 0) puff(mc, ParticleTypes.NOTE, 1, 0.6, 2.1, 0.4);
        if (Mod.SLIME.on && p.onGround() && ticks % 2 == 0) puff(mc, ParticleTypes.ITEM_SLIME, 2, 0.3, 0.05, 0.1);
        if (Mod.RAINCLOUD.on) {
            puff(mc, ParticleTypes.CLOUD, 2, 0.6, 3.1, 0.15);
            puff(mc, ParticleTypes.FALLING_WATER, 2, 0.5, 2.9, 0.1);
        }
        if (Mod.CONFETTI.on && p.onGround() && !ground) puff(mc, ParticleTypes.TOTEM_OF_UNDYING, 30, 0.8, 0.3, 1);
        ground = p.onGround();
    }

    private static void chip(GuiGraphics g, Minecraft mc, String id, String text) {
        Hud.chip(g, mc, id, text, g.guiWidth() / 2 - 60, g.guiHeight() / 2 + 66 - row);
        row -= 19;
    }

    private static String route(Minecraft mc, BlockPos to) {
        var p = mc.player;
        double dx = to.getX() + 0.5 - p.getX(), dz = to.getZ() + 0.5 - p.getZ();
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz)) - p.getYRot();
        int dir = Math.floorMod(Math.round(yaw / 45), 8);
        return "\u2191\u2197\u2192\u2198\u2193\u2199\u2190\u2196".charAt(dir) + " " + (int) Math.sqrt(dx * dx + dz * dz)
            + "m (" + to.getX() + " " + to.getY() + " " + to.getZ() + ")";
    }

    static void render(GuiGraphics g, Minecraft mc, int w, int h) {
        var p = mc.player;
        long t = System.currentTimeMillis();
        row = 0;
        if (Mod.DISCO.on) Ui.rect(g, 0, 0, w, h, Ui.a(java.awt.Color.HSBtoRGB(t % 2000 / 2000f, 0.8f, 1f), 0.12f));
        if (Mod.PARTY.on) {
            Ui.bar(g, 0, 0, w, 3); Ui.bar(g, 0, h - 3, w, 3);
            Ui.rect(g, 0, 0, 3, h, Config.accent(0)); Ui.rect(g, w - 3, 0, 3, h, Config.accent(0.5f));
        }
        if (Mod.MATRIX.on)
            for (int x = 3, i = 0; x < w; x += 24, i++) {
                int y = (int) ((t / (8 + i * 7 % 9) + i * 97) % (h + 60));
                for (int k = 0; k < 6; k++)
                    g.drawString(mc.font, (t / 150 + i + k) % 2 == 0 ? "1" : "0", x, y - k * 10, Ui.a(0x33FF66, 0.7f - k * 0.1f), false);
            }
        if (Mod.DVD.on) {
            int rx = Math.max(1, w - 50), ry = Math.max(1, h - 14);
            int x = (int) (t / 20 % (rx * 2)), y = (int) (t / 27 % (ry * 2));
            g.drawString(mc.font, "LEVISS", x > rx ? rx * 2 - x : x, y > ry ? ry * 2 - y : y, Config.accent(0), true);
        }

        if (Mod.DURA.on)
            for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) {
                ItemStack s = p.getItemBySlot(slot);
                int left = s.getMaxDamage() - s.getDamageValue();
                if (s.isDamageableItem() && left < s.getMaxDamage() / 10)
                    chip(g, mc, "dura" + slot.name(), "\u26a0 " + s.getHoverName().getString() + ": " + left);
            }
        if (Mod.TOTEM.on && !p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)
                && p.getInventory().contains(new ItemStack(Items.TOTEM_OF_UNDYING)))
            chip(g, mc, "totem", "\u26a0 Візьми тотем!");
        if (Mod.FOOD.on && p.getFoodData().getFoodLevel() <= 6) chip(g, mc, "food", "\u26a0 Поїж!");
        long day = mc.level.getDayTime() % 24000;
        if (Mod.NIGHT.on && day > 11500 && day < 13000) chip(g, mc, "night", "Скоро ніч");
        if (Mod.DEATH.on && death != null && deathDim == mc.level.dimension()) chip(g, mc, "death", "Смерть " + route(mc, death));
        if (way != null && wayDim == mc.level.dimension()) chip(g, mc, "way", "Мітка " + route(mc, way));
        if (Mod.NETHER.on) {
            boolean nether = mc.level.dimension() == Level.NETHER;
            double k = nether ? 8 : 0.125;
            chip(g, mc, "nether", (nether ? "Світ: " : "Незер: ") + (int) Math.floor(p.getX() * k) + " " + (int) Math.floor(p.getZ() * k));
        }
        if (Mod.SLOTS.on) {
            int free = 0;
            for (int i = 0; i < 36; i++) if (p.getInventory().getItem(i).isEmpty()) free++;
            chip(g, mc, "slots", "Вільно слотів: " + free);
        }
        if (Mod.BLOCK.on && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK)
            chip(g, mc, "block", mc.level.getBlockState(hit.getBlockPos()).getBlock().getName().getString());
    }
}
