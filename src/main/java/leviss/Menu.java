package leviss;

import java.util.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class Menu extends Screen {
    private static final int W = 380, H = 270, SIDE = 92, ROW = 34;
    private static Config.Cat cat = Config.Cat.HUD;
    private final float[] hover = new float[Config.Mod.values().length];
    private String search = "";
    private float open, scroll, scrollTarget, tabY = -1;
    private int dragging = -1;
    private Config.Mod binding;
    private boolean closing;
    private long last = System.nanoTime();

    public Menu() { super(Component.literal("LevissVisuals")); }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private float fit() { return Math.min(1f, Math.min(width / (W + 10f), height / (H + 10f))); }
    private double local(double v, int size) { return (v - size / 2.0) / fit() + size / 2.0; }
    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private List<Config.Mod> visible() {
        String q = search.toLowerCase(Locale.ROOT);
        return Arrays.stream(Config.Mod.values())
            .filter(m -> q.isEmpty() ? m.cat == cat : m.title.toLowerCase(Locale.ROOT).contains(q))
            .toList();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {}

    @Override
    public void render(GuiGraphics g, int rawX, int rawY, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        open = Ui.ease(open, closing ? 0 : 1, dt, 14);
        if (closing && open < 0.04f) { Ui.alpha = 1; minecraft.setScreen(null); return; }
        int mx = (int) local(rawX, width), my = (int) local(rawY, height);
        int x = left(), y = top();

        Ui.alpha = open;
        Ui.rect(g, 0, 0, width, height, Ui.a(0, Config.dim));
        float s = fit() * (0.9f + 0.1f * open);
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f);
        g.pose().scale(s, s);
        g.pose().translate(-width / 2f, -height / 2f);

        Ui.glow(g, x, y, W, H, 10, Config.accent(0));
        Ui.round(g, x, y, W, H, 10, 0xF00E0E15);
        Ui.round(g, x + 4, y + 4, SIDE - 4, H - 8, 8, 0xFF15151F);
        g.drawString(font, "Leviss", x + 14, y + 14, Ui.fade(Config.accent(0)), true);
        g.drawString(font, "Visuals", x + 14 + font.width("Leviss"), y + 14, Ui.fade(0xFFFFFFFF), true);
        Ui.bar(g, x + 14, y + 26, SIDE - 24, 1);

        float target = y + 34 + cat.ordinal() * 18;
        tabY = tabY < 0 ? target : Ui.ease(tabY, target, dt, 18);
        if (search.isEmpty()) {
            Ui.round(g, x + 9, (int) tabY, SIDE - 14, 17, 5, Ui.a(Config.accent(0), 0.28f));
            Ui.round(g, x + 9, (int) tabY + 3, 2, 11, 1, Config.accent(0));
        }
        for (Config.Cat k : Config.Cat.values()) {
            boolean sel = k == cat && search.isEmpty();
            g.drawString(font, k.title, x + 17, y + 38 + k.ordinal() * 18, Ui.fade(sel ? 0xFFFFFFFF : 0xFF8A8AA0), false);
        }
        button(g, x + 10, y + H - 66, "Theme: " + Config.THEMES[Config.theme], mx, my);
        button(g, x + 10, y + H - 46, "Edit HUD", mx, my);
        g.drawString(font, "RShift / Esc", x + 14, y + H - 20, Ui.fade(0xFF55556A), false);

        int cx = x + SIDE + 8, cw = W - SIDE - 16;
        Ui.round(g, cx, y + 8, cw, 18, 5, 0xFF191924);
        boolean blink = System.currentTimeMillis() / 500 % 2 == 0;
        g.drawString(font, search.isEmpty() ? "Пошук: просто почни друкувати" : search + (blink ? "_" : ""),
            cx + 7, y + 13, Ui.fade(search.isEmpty() ? 0xFF666680 : 0xFFFFFFFF), false);

        List<Config.Mod> list = visible();
        int listY = y + 31, listH = H - 31 - 50;
        scrollTarget = Math.max(0, Math.min(scrollTarget, Math.max(0, (list.size() + 1) / 2 * ROW - listH)));
        scroll = Ui.ease(scroll, scrollTarget, dt, 16);
        g.enableScissor(cx - 1, listY, cx + cw + 1, listY + listH);
        int cardW = (cw - 6) / 2;
        for (int i = 0; i < list.size(); i++) {
            Config.Mod m = list.get(i);
            int bx = cx + i % 2 * (cardW + 6), by = listY + i / 2 * ROW - Math.round(scroll);
            boolean h = in(mx, my, bx, by, cardW, ROW - 4) && in(mx, my, cx, listY, cw, listH);
            int id = m.ordinal();
            hover[id] = Ui.ease(hover[id], h ? 1 : 0, dt, 16);
            m.anim = Ui.ease(m.anim, m.on ? 1 : 0, dt, 14);
            int bg = Ui.mix(Ui.mix(0xFF191924, 0xFF252534, hover[id]), 0xFF000000 | Config.accent(i * 0.1f), m.anim * 0.16f);
            Ui.round(g, bx, by, cardW, ROW - 4, 6, bg);
            g.drawString(font, m.title, bx + 8 + Math.round(hover[id] * 2), by + (m.key > 0 || binding == m ? 5 : 11),
                Ui.fade(Ui.mix(0xFF9494AA, 0xFFFFFFFF, m.anim)), false);
            int tx = bx + cardW - 26;
            if (m.key > 0 || binding == m)
                g.drawString(font, binding == m ? "..." : "[" + InputConstants.Type.KEYSYM.getOrCreate(m.key).getDisplayName().getString() + "]",
                    bx + 8, by + 21, Ui.fade(0xFF77778C), false);
            if (m.levels.length > 0) {
                String lv = m.levels[m.level];
                g.drawString(font, lv, tx - 5 - font.width(lv), by + 11, Ui.fade(Config.accent(i * 0.1f)), false);
            }
            Ui.round(g, tx, by + 10, 19, 10, 5, Ui.mix(0xFF3A3A4C, Config.accent(i * 0.1f), m.anim));
            Ui.round(g, tx + 1 + Math.round(m.anim * 9), by + 11, 8, 8, 4, 0xFFFFFFFF);
        }
        g.disableScissor();

        String tip = "ЛКМ: вкл. ПКМ: режим. Колесо-клік: клавіша";
        if (binding != null) tip = "Натисни клавішу. Delete: прибрати";
        else for (int i = 0; i < list.size(); i++)
            if (hover[list.get(i).ordinal()] > 0.5f) tip = list.get(i).desc;
        g.drawString(font, tip, cx + 2, y + H - 45, Ui.fade(0xFFB0B0C4), false);
        slider(g, cx, y + H - 30, cw / 3 - 4, "Частинки", (Config.density - 0.2f) / 2.8f);
        slider(g, cx + cw / 3 + 2, y + H - 30, cw / 3 - 4, "Розмір", (Config.size - 0.4f) / 1.6f);
        slider(g, cx + cw / 3 * 2 + 4, y + H - 30, cw / 3 - 4, "Фон", Config.dim / 0.85f);

        g.pose().popMatrix();
        Ui.alpha = 1;
    }

    private void button(GuiGraphics g, int x, int y, String label, int mx, int my) {
        boolean h = in(mx, my, x, y, SIDE - 16, 16);
        Ui.round(g, x, y, SIDE - 16, 16, 5, h ? Ui.a(Config.accent(0), 0.4f) : 0xFF23232F);
        g.drawCenteredString(font, label, x + (SIDE - 16) / 2, y + 4, Ui.fade(0xFFFFFFFF));
    }

    private void slider(GuiGraphics g, int x, int y, int w, String label, float v) {
        g.drawString(font, label, x, y, Ui.fade(0xFF8A8AA0), false);
        Ui.round(g, x, y + 13, w, 4, 2, 0xFF2A2A38);
        Ui.round(g, x, y + 13, Math.max(4, (int) (w * v)), 4, 2, Config.accent(0));
        Ui.round(g, x + (int) ((w - 8) * v), y + 11, 8, 8, 4, 0xFFFFFFFF);
    }

    private void drag(double mx) {
        int cx = left() + SIDE + 8, third = (W - SIDE - 16) / 3;
        float v = (float) Math.max(0, Math.min(1, (mx - cx - dragging * (third + 2)) / (third - 4)));
        if (dragging == 0) Config.density = 0.2f + v * 2.8f;
        if (dragging == 1) Config.size = 0.4f + v * 1.6f;
        if (dragging == 2) Config.dim = v * 0.85f;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        if (closing || e.button() > 2) return true;
        boolean right = e.button() == 1;
        double mx = local(e.x(), width), my = local(e.y(), height);
        int x = left(), y = top(), cx = x + SIDE + 8, cw = W - SIDE - 16;
        for (Config.Cat k : Config.Cat.values())
            if (!right && in(mx, my, x + 9, y + 34 + k.ordinal() * 18, SIDE - 14, 17)) {
                cat = k; search = ""; scroll = scrollTarget = 0;
            }
        if (!right && in(mx, my, x + 10, y + H - 66, SIDE - 16, 16)) Config.theme = (Config.theme + 1) % Config.THEMES.length;
        if (!right && in(mx, my, x + 10, y + H - 46, SIDE - 16, 16)) { Config.save(); minecraft.setScreen(new HudEditor()); return true; }
        List<Config.Mod> list = visible();
        int listY = y + 31, listH = H - 31 - 50, cardW = (cw - 6) / 2;
        for (int i = 0; i < list.size(); i++) {
            int bx = cx + i % 2 * (cardW + 6), by = listY + i / 2 * ROW - Math.round(scroll);
            if (in(mx, my, bx, by, cardW, ROW - 4) && in(mx, my, cx, listY, cw, listH)) {
                Config.Mod m = list.get(i);
                if (e.button() == 2) binding = m;
                else if (right) {
                    if (m.levels.length > 0) m.level = (m.level + 1) % m.levels.length;
                } else {
                    m.on = !m.on;
                    Hud.notify(m);
                }
            }
        }
        for (int i = 0; i < 3; i++)
            if (!right && in(mx, my, cx + i * (cw / 3 + 2), y + H - 22, cw / 3 - 4, 14)) { dragging = i; drag(mx); }
        Config.save();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (dragging >= 0) drag(local(e.x(), width));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (dragging >= 0) { dragging = -1; Config.save(); }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scrollTarget -= (float) sy * ROW;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (binding != null) {
            if (e.key() == GLFW.GLFW_KEY_DELETE) binding.key = 0;
            else if (e.key() != GLFW.GLFW_KEY_ESCAPE && e.key() != GLFW.GLFW_KEY_RIGHT_SHIFT) binding.key = e.key();
            binding.keyHeld = true;
            binding = null;
            Config.save();
            return true;
        }
        if (e.key() == GLFW.GLFW_KEY_ESCAPE || e.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) closing = true;
        else if (e.key() == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) search = search.substring(0, search.length() - 1);
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent e) {
        if (binding == null && search.length() < 20) { search += Character.toString(e.codepoint()); scrollTarget = 0; }
        return true;
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
