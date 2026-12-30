package leviss;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import leviss.Config.Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class Hud {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    static final long START = System.currentTimeMillis();
    static final List<Long> CLICKS = new ArrayList<>(), RCLICKS = new ArrayList<>();
    static final Map<String, int[]> BOUNDS = new LinkedHashMap<>();
    static long lastHit;
    private static long last = System.nanoTime(), toastTime;
    private static String toast = "";
    private static boolean toastOn;
    private static float dt, targetAnim, hpAnim, toastAnim, yawAnim, coolAnim;
    private static LivingEntity shown;

    static void notify(Mod m) {
        toast = m.title; toastOn = m.on; toastTime = System.currentTimeMillis();
    }

    /** Position of a draggable block, clamped to the screen. */
    static int[] place(GuiGraphics g, String id, int x, int y, int w, int h) {
        int[] p = Config.POS.get(id);
        if (p != null) { x = p[0]; y = p[1]; }
        x = Math.max(0, Math.min(x, g.guiWidth() - w));
        y = Math.max(0, Math.min(y, g.guiHeight() - h));
        int[] b = {x, y, w, h};
        BOUNDS.put(id, b);
        return b;
    }

    static void str(GuiGraphics g, Minecraft mc, String s, int x, int y, int c) {
        g.drawString(mc.font, s, x, y, Ui.fade(c), true);
    }

    private static long refreshed;
    private static final List<String[]> INFO = new ArrayList<>();
    private static final List<Mod> SORTED = new ArrayList<>();
    private static final int[] COUNTS = new int[4];
    private static String stats = "";
    private static final Item[] TYPES = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.ARROW};

    private static void refresh(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (now - refreshed < 250) return;
        refreshed = now;
        var p = mc.player;
        var pos = p.blockPosition();
        var info = p.connection.getPlayerInfo(p.getUUID());
        stats = mc.getFps() + " FPS   " + (info == null ? 0 : info.getLatency()) + " ms   "
            + LocalTime.now().format(CLOCK);
        INFO.clear();
        if (Mod.COORDS.on) {
            INFO.add(new String[]{"XYZ", pos.getX() + "  " + pos.getY() + "  " + pos.getZ()});
            INFO.add(new String[]{"DIR", p.getDirection().getName()});
        }
        if (Mod.BIOME.on) INFO.add(new String[]{"BIOME", mc.level.getBiome(pos).getRegisteredName().replace("minecraft:", "")});
        if (Mod.SPEED.on) { double dx = p.getX() - p.xOld, dz = p.getZ() - p.zOld; INFO.add(new String[]{"SPEED", String.format("%.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20)}); }
        if (Mod.LIGHT.on) INFO.add(new String[]{"LIGHT", String.valueOf(mc.level.getMaxLocalRawBrightness(pos))});
        if (Mod.WORLDTIME.on) { long t = (mc.level.getDayTime() + 6000) % 24000; INFO.add(new String[]{"WORLD", String.format("%02d:%02d", t / 1000, t % 1000 * 60 / 1000)}); }
        if (Mod.SESSION.on) { long sec = (now - START) / 1000; INFO.add(new String[]{"PLAYED", String.format("%d:%02d", sec / 60, sec % 60)}); }
        if (Mod.ITEMS.on) {
            Arrays.fill(COUNTS, 0);
            var inv = p.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack st = inv.getItem(i);
                for (int k = 0; k < 4; k++) if (st.is(TYPES[k])) COUNTS[k] += st.getCount();
                if (st.is(Items.ENCHANTED_GOLDEN_APPLE)) COUNTS[1] += st.getCount();
            }
        }
    }

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.nanoTime();
        dt = Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        BOUNDS.clear();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        CLICKS.removeIf(t -> System.currentTimeMillis() - t > 1000);
        RCLICKS.removeIf(t -> System.currentTimeMillis() - t > 1000);
        int w = g.guiWidth(), h = g.guiHeight();

        refresh(mc);
        screen(g, mc, w, h);
        if (Mod.WATERMARK.on) watermark(g, mc);
        info(g, mc);
        if (Mod.MODLIST.on) moduleList(g, mc, w);
        if (Mod.ARMOR.on) armor(g, mc, w, h);
        if (Mod.ITEMS.on) items(g, mc, w, h);
        if (Mod.KEYS.on) keys(g, mc, h);
        if (Mod.NEAR.on) near(g, mc, w, h);
        if (Mod.TARGETHUD.on) target(g, mc, w, h);
        if (Mod.COMPASS.on) compass(g, mc, w);
        if (Mod.POTIONS.on) potions(g, mc, w);
        if (Mod.COMBO.on) combo(g, mc, w, h);
        if (Mod.REACH.on) reach(g, mc, w, h);
        if (Mod.MEMORY.on) memory(g, mc, w);
        if (Mod.FPSGRAPH.on) graph(g, mc, w);
        Extra.render(g, mc, w, h);
        if (Mod.NOTIFY.on) toast(g, mc, w, h);
    }

    private static void screen(GuiGraphics g, Minecraft mc, int w, int h) {
        var p = mc.player;
        int cx = w / 2, cy = h / 2;
        if (Mod.VIGNETTE.on) edges(g, w, h, 0x000000, 0.55f);
        if (Mod.LOWHP.on && p.getHealth() <= 6 && p.getHealth() > 0)
            edges(g, w, h, 0xFF1030, 0.35f + 0.25f * (float) Math.sin(System.currentTimeMillis() / 160.0));
        if (Mod.CINEMA.on) { Ui.rect(g, 0, 0, w, h / 12, 0xFF000000); Ui.rect(g, 0, h - h / 12, w, h / 12, 0xFF000000); }
        if (Mod.HOTBAR.on) { Ui.glow(g, cx - 91, h - 24, 182, 2, 1, Config.accent(0)); Ui.bar(g, cx - 91, h - 24, 182, 2); }
        if (Mod.COOLDOWN.on) {
            coolAnim = Ui.ease(coolAnim, p.getAttackStrengthScale(0f), dt, 30);
            if (coolAnim < 0.98f) {
                Ui.round(g, cx - 12, cy + 13, 24, 3, 1, 0x90000000);
                Ui.round(g, cx - 12, cy + 13, (int) (24 * coolAnim), 3, 1, Config.accent(0));
            }
        }
        if (mc.options.getCameraType().isFirstPerson() && (Mod.CROSSHAIR.on || Mod.SPIN.on)) {
            int gap = 3 + Math.round((1 - p.getAttackStrengthScale(0f)) * 5);
            g.pose().pushMatrix();
            g.pose().translate(cx, cy);
            if (Mod.SPIN.on) g.pose().rotate((System.currentTimeMillis() % 2400) / 2400f * (float) (Math.PI * 2));
            int c = Config.accent(0);
            Ui.rect(g, -gap - 5, -1, 5, 2, c); Ui.rect(g, gap, -1, 5, 2, c);
            Ui.rect(g, -1, -gap - 5, 2, 5, c); Ui.rect(g, -1, gap, 2, 5, c);
            g.pose().popMatrix();
        }
        long since = System.currentTimeMillis() - lastHit;
        if (Mod.HITMARK.on && since < 300) {
            int c = Ui.a(0xFFFFFF, 1 - since / 300f), push = (int) (since / 80);
            for (int i = 5 + push; i < 9 + push; i++)
                for (int sx = -1; sx <= 1; sx += 2)
                    for (int sy = -1; sy <= 1; sy += 2) Ui.rect(g, cx + sx * i, cy + sy * i, 1, 1, c);
        }
    }

    private static void edges(GuiGraphics g, int w, int h, int color, float strength) {
        int d = h / 4, c = Ui.fade(Ui.a(color, strength)), none = color & 0xFFFFFF;
        g.fillGradient(0, 0, w, d, c, none);
        g.fillGradient(0, h - d, w, h, none, c);
        for (int i = 0; i < 6; i++) {
            int side = Ui.a(color, strength * (6 - i) * (6 - i) / 60f);
            Ui.rect(g, i * 5, 0, 5, h, side);
            Ui.rect(g, w - i * 5 - 5, 0, 5, h, side);
        }
    }

    private static void watermark(GuiGraphics g, Minecraft mc) {
        int nw = mc.font.width("LEVISS");
        int[] b = place(g, "watermark", 6, 6, nw + mc.font.width(stats) + 30, 19);
        Ui.panel(g, b[0], b[1], b[2], b[3]);
        Ui.round(g, b[0] + 3, b[1] + 3, nw + 10, 13, 4, Ui.a(Config.accent(0), 0.9f));
        str(g, mc, "LEVISS", b[0] + 8, b[1] + 6, 0xFFFFFFFF);
        str(g, mc, stats, b[0] + nw + 20, b[1] + 6, 0xFFD6D6E6);
        Ui.bar(g, b[0] + 5, b[1] + b[3] - 1, b[2] - 10, 1);
    }

    /** Card with a titled header, shared by the list-style widgets. */
    private static void card(GuiGraphics g, Minecraft mc, int[] b, String title) {
        Ui.panel(g, b[0], b[1], b[2], b[3]);
        Ui.round(g, b[0] + 6, b[1] + 5, 3, 7, 1, Config.accent(0));
        str(g, mc, title, b[0] + 13, b[1] + 5, 0xFFFFFFFF);
        Ui.rect(g, b[0] + 6, b[1] + 16, b[2] - 12, 1, 0x20FFFFFF);
    }

    private static void info(GuiGraphics g, Minecraft mc) {
        if (INFO.isEmpty()) return;
        int labels = 0, values = 0;
        for (String[] r : INFO) {
            labels = Math.max(labels, mc.font.width(r[0]));
            values = Math.max(values, mc.font.width(r[1]));
        }
        int[] b = place(g, "info", 6, 31, Math.max(90, labels + values + 24), INFO.size() * 11 + 22);
        card(g, mc, b, "Info");
        for (int i = 0; i < INFO.size(); i++) {
            String[] r = INFO.get(i);
            int y = b[1] + 20 + i * 11;
            str(g, mc, r[0], b[0] + 7, y, Config.accent(i * 0.08f));
            str(g, mc, r[1], b[0] + b[2] - 7 - mc.font.width(r[1]), y, 0xFFE8E8F4);
        }
    }

    private static void moduleList(GuiGraphics g, Minecraft mc, int w) {
        if (SORTED.isEmpty()) {
            SORTED.addAll(List.of(Mod.values()));
            SORTED.sort(Comparator.comparingInt(m -> -mc.font.width(m.title)));
        }
        float y = 4;
        listBottom = 4;
        int i = 0;
        for (Mod m : SORTED) {
            m.list = Ui.ease(m.list, m.on && m != Mod.MODLIST ? 1 : 0, dt, 12);
            if (m.list < 0.02f) continue;
            int tw = mc.font.width(m.title), x = w - Math.round((tw + 9) * m.list), c = Config.accent(i++ * 0.07f);
            Ui.alpha = m.list;
            Ui.rect(g, x - 5, (int) y, tw + 14, 12, 0xC0101018);
            Ui.rect(g, x - 6, (int) y, 1, 12, c);
            str(g, mc, m.title, x, (int) y + 2, c);
            Ui.alpha = 1;
            y += 12 * m.list;
            listBottom = (int) y;
        }
    }

    static int listBottom = 120;

    private static void potions(GuiGraphics g, Minecraft mc, int w) {
        var effects = mc.player.getActiveEffects().stream().filter(e -> e.showIcon()).toList();
        if (effects.isEmpty()) return;
        int[] b = place(g, "potions", w - 146, Mod.MODLIST.on ? listBottom + 6 : 30, 140, effects.size() * 12 + 22);
        card(g, mc, b, "Effects");
        int i = 0;
        for (var e : effects) {
            String name = e.getEffect().value().getDisplayName().getString();
            if (e.getAmplifier() > 0) name += " " + (e.getAmplifier() + 1);
            int sec = e.getDuration() / 20, y = b[1] + 20 + i++ * 12;
            String time = e.getDuration() < 0 ? "\u221e" : String.format("%d:%02d", sec / 60, sec % 60);
            str(g, mc, mc.font.plainSubstrByWidth(name, 94), b[0] + 7, y, 0xFFE8E8F4);
            str(g, mc, time, b[0] + 133 - mc.font.width(time), y, sec < 10 && e.getDuration() >= 0 ? 0xFFFF6070 : Config.accent(0));
        }
    }

    private static void armor(GuiGraphics g, Minecraft mc, int w, int h) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int[] b = place(g, "armor", w / 2 + 98, h - 36, 102, 33);
        Ui.panel(g, b[0], b[1], b[2], b[3]);
        for (int i = 0; i < 4; i++) {
            ItemStack s = mc.player.getItemBySlot(slots[i]);
            int x = b[0] + 4 + i * 24;
            Ui.round(g, x, b[1] + 3, 22, 27, 4, 0x18FFFFFF);
            g.renderItem(s, x + 3, b[1] + 5);
            if (s.isDamageableItem()) {
                float f = 1 - (float) s.getDamageValue() / s.getMaxDamage();
                int c = Ui.mix(0xFFEF4444, 0xFF34D399, f);
                Ui.rect(g, x + 3, b[1] + 25, 16, 2, 0xFF2A2A38);
                Ui.rect(g, x + 3, b[1] + 25, Math.max(1, (int) (16 * f)), 2, c);
            }
        }
    }

    private static void items(GuiGraphics g, Minecraft mc, int w, int h) {
        int[] b = place(g, "items", w - 108, h - 36, 102, 33);
        Ui.panel(g, b[0], b[1], b[2], b[3]);
        for (int i = 0; i < 4; i++) {
            int x = b[0] + 4 + i * 24;
            Ui.round(g, x, b[1] + 3, 22, 27, 4, 0x18FFFFFF);
            g.renderItem(new ItemStack(TYPES[i]), x + 3, b[1] + 4);
            g.drawCenteredString(mc.font, String.valueOf(COUNTS[i]), x + 11, b[1] + 21, COUNTS[i] == 0 ? 0xFF777788 : 0xFFFFFFFF);
        }
    }

    private static void keys(GuiGraphics g, Minecraft mc, int h) {
        var o = mc.options;
        int[] b = place(g, "keys", 6, h - 110, 70, 94);
        int x = b[0], y = b[1];
        key(g, mc, "w", "W", x + 24, y, 22, o.keyUp.isDown());
        key(g, mc, "a", "A", x, y + 24, 22, o.keyLeft.isDown());
        key(g, mc, "s", "S", x + 24, y + 24, 22, o.keyDown.isDown());
        key(g, mc, "d", "D", x + 48, y + 24, 22, o.keyRight.isDown());
        key(g, mc, "l", "L " + CLICKS.size(), x, y + 48, 34, o.keyAttack.isDown());
        key(g, mc, "r", "R " + RCLICKS.size(), x + 36, y + 48, 34, o.keyUse.isDown());
        key(g, mc, "j", "SPACE", x, y + 72, 70, o.keyJump.isDown());
    }

    private static final Map<String, Float> PRESS = new HashMap<>();

    private static void key(GuiGraphics g, Minecraft mc, String id, String label, int x, int y, int w, boolean down) {
        float a = Ui.ease(PRESS.getOrDefault(id, 0f), down ? 1 : 0, dt, 22);
        PRESS.put(id, a);
        Ui.panel(g, x, y, w, 22);
        Ui.round(g, x, y, w, 22, 5, Ui.a(Config.accent(x / 100f), a));
        Ui.rect(g, x + 4, y + 19, w - 8, 1, Ui.a(Config.accent(x / 100f), 0.7f));
        g.drawCenteredString(mc.font, label, x + w / 2, y + 7, 0xFFFFFFFF);
    }

    private static void near(GuiGraphics g, Minecraft mc, int w, int h) {
        var p = mc.player;
        var near = mc.level.players().stream()
            .filter(o -> o != p && !o.isSpectator() && !o.isInvisible() && p.distanceTo(o) <= 80)
            .sorted((x, y) -> Float.compare(p.distanceTo(x), p.distanceTo(y)))
            .limit(5).toList();
        if (near.isEmpty()) return;
        int[] b = place(g, "near", w - 146, h / 2 - 40, 140, 22 + near.size() * 12);
        card(g, mc, b, "Near");
        String arrows = "\u2191\u2197\u2192\u2198\u2193\u2199\u2190\u2196";
        for (int i = 0; i < near.size(); i++) {
            var o = near.get(i);
            float yaw = (float) Math.toDegrees(Math.atan2(-(o.getX() - p.getX()), o.getZ() - p.getZ()));
            int dir = Math.floorMod(Math.round(Mth.wrapDegrees(yaw - p.getYRot()) / 45), 8);
            str(g, mc, arrows.charAt(dir) + " " + mc.font.plainSubstrByWidth(o.getName().getString(), 80)
                + " " + (int) p.distanceTo(o) + "m", b[0] + 7, b[1] + 20 + i * 12, 0xFFFFFFFF);
        }
    }

    private static void target(GuiGraphics g, Minecraft mc, int w, int h) {
        LivingEntity t = World.target();
        if (mc.screen instanceof HudEditor) t = mc.player;
        if (t != null) { if (t != shown) hpAnim = t.getHealth(); shown = t; }
        targetAnim = Ui.ease(targetAnim, t != null ? 1 : 0, dt, 12);
        if (shown == null || targetAnim < 0.03f) return;
        int[] b = place(g, "target", w / 2 + 24, h / 2 + 18, 150, 44);
        hpAnim = Ui.ease(hpAnim, shown.getHealth(), dt, 6);
        float max = Math.max(1, shown.getMaxHealth()), f = Math.max(0, Math.min(1, shown.getHealth() / max));
        Ui.alpha = targetAnim;
        int x = b[0], y = b[1] + Math.round((1 - targetAnim) * 8);
        Ui.panel(g, x, y, b[2], b[3]);
        String name = shown.getName().getString();
        Ui.round(g, x + 6, y + 6, 32, 32, 5, Ui.a(Config.accent(0), 0.35f));
        g.drawCenteredString(mc.font, name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(), x + 22, y + 18, Ui.fade(0xFFFFFFFF));
        str(g, mc, mc.font.plainSubstrByWidth(name, 100), x + 44, y + 7, 0xFFFFFFFF);
        str(g, mc, String.format("%.1f HP", shown.getHealth()), x + 44, y + 19, Ui.mix(0xFFEF4444, 0xFF34D399, f));
        String dist = (int) mc.player.distanceTo(shown) + "m";
        str(g, mc, dist, x + 144 - mc.font.width(dist), y + 19, 0xFF9090A8);
        Ui.round(g, x + 44, y + 32, 100, 6, 2, 0xFF262634);
        Ui.round(g, x + 44, y + 32, (int) (100 * Math.max(0, Math.min(1, hpAnim / max))), 6, 2, 0xFFFFC4C4);
        Ui.round(g, x + 44, y + 32, (int) (100 * f), 6, 2, Config.accent(0));
        Ui.alpha = 1;
    }

    private static void compass(GuiGraphics g, Minecraft mc, int w) {
        yawAnim += Mth.wrapDegrees(mc.player.getYRot() - yawAnim) * (1 - (float) Math.exp(-dt * 18));
        int[] b = place(g, "compass", w / 2 - 90, 4, 180, 18);
        Ui.panel(g, b[0], b[1], b[2], b[3]);
        String[] dirs = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        for (int deg = 0; deg < 360; deg += 15) {
            float rel = Mth.wrapDegrees(deg - yawAnim);
            if (Math.abs(rel) > 88) continue;
            int x = b[0] + 90 + Math.round(rel);
            Ui.alpha = 1 - Math.abs(rel) / 100f;
            if (deg % 45 == 0) g.drawCenteredString(mc.font, dirs[deg / 45], x, b[1] + 5, Ui.fade(0xFFFFFFFF));
            else Ui.rect(g, x, b[1] + 7, 1, 4, 0xFF777790);
            Ui.alpha = 1;
        }
        Ui.rect(g, b[0] + 89, b[1] + 15, 3, 3, Config.accent(0));
    }

    static void chip(GuiGraphics g, Minecraft mc, String id, String text, int x, int y) {
        int[] b = place(g, id, x, y, mc.font.width(text) + 14, 17);
        Ui.panel(g, b[0], b[1], b[2], b[3]);
        str(g, mc, text, b[0] + 7, b[1] + 5, Config.accent(0));
    }

    private static void combo(GuiGraphics g, Minecraft mc, int w, int h) {
        boolean live = System.currentTimeMillis() - World.comboTime < 3000 && World.combo > 0;
        if (live || mc.screen instanceof HudEditor)
            chip(g, mc, "combo", "Combo x" + World.combo, w / 2 - 80, h / 2 + 24);
    }

    private static void reach(GuiGraphics g, Minecraft mc, int w, int h) {
        boolean live = System.currentTimeMillis() - lastHit < 3000;
        if (live || mc.screen instanceof HudEditor)
            chip(g, mc, "reach", String.format("Reach %.2f", World.reach), w / 2 - 80, h / 2 + 44);
    }

    private static void memory(GuiGraphics g, Minecraft mc, int w) {
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) >> 20;
        chip(g, mc, "memory", "RAM " + used + " / " + (rt.maxMemory() >> 20) + " MB", w / 2 - 55, 26);
    }

    private static final int[] FPS = new int[60];
    private static long sampled;

    private static void graph(GuiGraphics g, Minecraft mc, int w) {
        if (System.currentTimeMillis() - sampled > 200) {
            sampled = System.currentTimeMillis();
            System.arraycopy(FPS, 1, FPS, 0, FPS.length - 1);
            FPS[FPS.length - 1] = mc.getFps();
        }
        int max = 1;
        for (int v : FPS) max = Math.max(max, v);
        int[] b = place(g, "fpsgraph", w / 2 - 65, 46, 128, 46);
        Ui.panel(g, b[0], b[1], b[2], b[3]);
        str(g, mc, "FPS " + mc.getFps(), b[0] + 5, b[1] + 4, 0xFFFFFFFF);
        for (int i = 0; i < FPS.length; i++) {
            int bar = FPS[i] * 26 / max;
            Ui.rect(g, b[0] + 4 + i * 2, b[1] + 42 - bar, 2, bar, Config.accent(i / 60f));
        }
    }

    private static void toast(GuiGraphics g, Minecraft mc, int w, int h) {
        long age = System.currentTimeMillis() - toastTime;
        toastAnim = Ui.ease(toastAnim, age < 1800 ? 1 : 0, dt, 12);
        if (toastAnim < 0.02f) return;
        String s = toast + (toastOn ? " увімкнено" : " вимкнено");
        int tw = mc.font.width(s) + 24, x = w - Math.round((tw + 8) * toastAnim), y = h - 64;
        Ui.panel(g, x, y, tw, 22);
        Ui.round(g, x + 6, y + 8, 6, 6, 3, toastOn ? 0xFF34D399 : 0xFFEF4444);
        str(g, mc, s, x + 17, y + 7, 0xFFFFFFFF);
        Ui.rect(g, x + 4, y + 20, (int) ((tw - 8) * Math.max(0, 1 - age / 1800f)), 1, Config.accent(0));
    }
}
