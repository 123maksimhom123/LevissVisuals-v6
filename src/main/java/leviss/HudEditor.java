package leviss;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditor extends Screen {
    private String held;
    private int offX, offY;
    private String picked;

    public HudEditor() { super(Component.literal("HUD editor")); }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {}

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        Ui.rect(g, 0, 0, width, height, 0x60000000);
        Hud.BOUNDS.forEach((id, b) -> {
            int c = Ui.a(Config.accent(0), id.equals(held) ? 1f : 0.55f);
            Ui.rect(g, b[0] - 2, b[1] - 2, b[2] + 4, 1, c);
            Ui.rect(g, b[0] - 2, b[1] + b[3] + 1, b[2] + 4, 1, c);
            Ui.rect(g, b[0] - 2, b[1] - 1, 1, b[3] + 2, c);
            Ui.rect(g, b[0] + b[2] + 1, b[1] - 1, 1, b[3] + 2, c);
        });
        g.drawCenteredString(font, "Перетягуй блоки мишкою. Прилипає до країв і центру. Стрілки: по 1px. ПКМ: скинути блок. Esc: готово.", width / 2, height / 2 - 30, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        if (e.button() == 1) {
            Hud.BOUNDS.forEach((id, b) -> {
                if (e.x() >= b[0] && e.x() < b[0] + b[2] && e.y() >= b[1] && e.y() < b[1] + b[3]) Config.POS.remove(id);
            });
            return true;
        }
        Hud.BOUNDS.forEach((id, b) -> {
            if (e.x() >= b[0] && e.x() < b[0] + b[2] && e.y() >= b[1] && e.y() < b[1] + b[3]) {
                held = picked = id; offX = (int) e.x() - b[0]; offY = (int) e.y() - b[1];
            }
        });
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        int[] b = held == null ? null : Hud.BOUNDS.get(held);
        if (b != null) Config.POS.put(held, new int[]{
            snap((int) e.x() - offX, b[2], width), snap((int) e.y() - offY, b[3], height)});
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) { held = null; return true; }

    private static int snap(int v, int size, int max) {
        if (Math.abs(v - 4) < 7) return 4;
        if (Math.abs(v + size - max + 4) < 7) return max - size - 4;
        if (Math.abs(v + size / 2 - max / 2) < 7) return (max - size) / 2;
        return v;
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent e) {
        int k = e.key(), dx = k == 263 ? -1 : k == 262 ? 1 : 0, dy = k == 265 ? -1 : k == 264 ? 1 : 0;
        int[] b = picked == null ? null : Hud.BOUNDS.get(picked);
        if (b != null && (dx != 0 || dy != 0)) { Config.POS.put(picked, new int[]{b[0] + dx, b[1] + dy}); return true; }
        return super.keyPressed(e);
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
