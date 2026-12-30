package leviss;

import net.minecraft.client.gui.GuiGraphics;

final class Ui {
    /** Global opacity used by every helper, for fade animations. */
    static float alpha = 1f;

    static int fade(int argb) {
        int a = (int) ((argb >>> 24) * Math.max(0f, Math.min(1f, alpha)));
        return a << 24 | (argb & 0xFFFFFF);
    }
    static int a(int color, float opacity) {
        return (int) (Math.max(0f, Math.min(1f, opacity)) * 255) << 24 | (color & 0xFFFFFF);
    }
    static int mix(int a, int b, float t) {
        int r = (int) ((a >> 16 & 255) + ((b >> 16 & 255) - (a >> 16 & 255)) * t);
        int g = (int) ((a >> 8 & 255) + ((b >> 8 & 255) - (a >> 8 & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return (a >>> 24) << 24 | r << 16 | g << 8 | bl;
    }
    /** Frame-rate independent smoothing. */
    static float ease(float cur, float target, float dt, float speed) {
        return cur + (target - cur) * (1f - (float) Math.exp(-dt * speed));
    }
    static void rect(GuiGraphics g, int x, int y, int w, int h, int color) {
        if (w > 0 && h > 0) g.fill(x, y, x + w, y + h, fade(color));
    }
    /** Cheap rounded rectangle: at most 5 fills. */
    static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        if (r < 2 || w < 6 || h < 6) {
            if (r < 1 || w < 3 || h < 3) { rect(g, x, y, w, h, color); return; }
            rect(g, x + 1, y, w - 2, 1, color);
            rect(g, x, y + 1, w, h - 2, color);
            rect(g, x + 1, y + h - 1, w - 2, 1, color);
            return;
        }
        rect(g, x + 2, y, w - 4, 1, color);
        rect(g, x + 1, y + 1, w - 2, 1, color);
        rect(g, x, y + 2, w, h - 4, color);
        rect(g, x + 1, y + h - 2, w - 2, 1, color);
        rect(g, x + 2, y + h - 1, w - 4, 1, color);
    }
    static void glow(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        round(g, x - 2, y - 2, w + 4, h + 4, r, a(color, 0.08f));
        round(g, x - 1, y - 1, w + 2, h + 2, r, a(color, 0.14f));
    }
    /** HUD card: soft shadow, dark body, thin highlight on top. */
    static void panel(GuiGraphics g, int x, int y, int w, int h) {
        round(g, x + 1, y + 2, w, h, 5, 0x50000000);
        round(g, x, y, w, h, 5, 0xE0101018);
        rect(g, x + 3, y, w - 6, 1, 0x28FFFFFF);
        rect(g, x, y + 4, 1, h - 8, Config.accent(y / 300f));
    }
    /** Horizontal accent gradient in 8 segments. */
    static void bar(GuiGraphics g, int x, int y, int w, int h) {
        for (int i = 0; i < 8; i++)
            rect(g, x + w * i / 8, y, w * (i + 1) / 8 - w * i / 8, h, Config.accent(i / 10f));
    }
}
