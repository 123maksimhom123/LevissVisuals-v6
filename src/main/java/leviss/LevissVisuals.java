package leviss;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LevissVisuals implements ClientModInitializer {
    static final Logger LOG = LoggerFactory.getLogger("LevissVisuals");
    static KeyMapping zoomKey, lookKey;
    private boolean attackWasDown, useWasDown, sprintForced;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping open = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("LevissVisuals menu", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        zoomKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("LevissVisuals zoom", GLFW.GLFW_KEY_C, KeyMapping.Category.MISC));
        lookKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("LevissVisuals free look", GLFW.GLFW_KEY_LEFT_ALT, KeyMapping.Category.MISC));
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("levissvisuals", "hud"), (g, d) -> Hud.render(g));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (g, d) -> {
            if (!Config.Mod.CROSSHAIR.on && !Config.Mod.SPIN.on) original.render(g, d);
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) if (mc.screen == null) mc.setScreen(new Menu());

            boolean attack = mc.options.keyAttack.isDown(), use = mc.options.keyUse.isDown();
            if (attack && !attackWasDown && mc.screen == null && mc.level != null) {
                Hud.CLICKS.add(System.currentTimeMillis());
                World.attack(mc);
            }
            if (use && !useWasDown && mc.screen == null) Hud.RCLICKS.add(System.currentTimeMillis());
            attackWasDown = attack;
            useWasDown = use;

            boolean force = Config.Mod.SPRINT.on && mc.player != null && mc.options.keyUp.isDown();
            if (force) mc.options.keySprint.setDown(true);
            else if (sprintForced) mc.options.keySprint.setDown(false);
            sprintForced = force;

            for (Config.Mod m : Config.Mod.values()) {
                boolean down = m.key > 0 && InputConstants.isKeyDown(mc.getWindow(), m.key);
                if (down && !m.keyHeld && mc.screen == null) { m.on = !m.on; Hud.notify(m); Config.save(); }
                m.keyHeld = down;
            }
            FreeLook.tick(mc);
            Extra.tick(mc);
            World.tick(mc);
            Boost.tick(mc);
        });
    }
}
