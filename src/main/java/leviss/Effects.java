package leviss;

import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import leviss.Config.Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;

/** Screen shaders and camera tweaks, called from GameRendererMixin. */
public final class Effects {
    private static final Mod[] SHADERS = {
        Mod.SATURATION, Mod.GRAYSCALE, Mod.SEPIA, Mod.NIGHTTINT, Mod.WARM, Mod.COLD, Mod.NEON, Mod.CHROMA, Mod.BLOOM, Mod.SHARPEN, Mod.SCANLINES, Mod.PIXELATE, Mod.RADIAL, Mod.CARTOON, Mod.EDGES, Mod.FISHEYE};
    private static final CrossFrameResourcePool POOL = new CrossFrameResourcePool(3);
    private static final float[] RATIOS = {4f / 3, 16f / 10, 5f / 4, 1f, 21f / 9};
    private static final float[] ZOOMS = {3f, 5f, 8f};
    private static float zoom = 1f;
    private static long last = System.nanoTime();

    public static void apply() {
        for (Mod m : SHADERS) if (m.on) run(m.name().toLowerCase(java.util.Locale.ROOT));
        if (Mod.MOTIONBLUR.on) run("motion_" + Mod.MOTIONBLUR.level);
        POOL.endFrame();
    }

    private static void run(String name) {
        Minecraft mc = Minecraft.getInstance();
        PostChain chain = mc.getShaderManager().getPostChain(
            Identifier.fromNamespaceAndPath("levissvisuals", name), LevelTargetBundle.MAIN_TARGETS);
        if (chain != null) chain.process(mc.getMainRenderTarget(), POOL);
    }

    /** Horizontal and vertical multipliers for the projection matrix. */
    public static float scaleX() {
        var window = Minecraft.getInstance().getWindow();
        float x = 1f;
        if (Mod.ASPECT.on && window.getHeight() > 0)
            x = (float) window.getWidth() / window.getHeight() / RATIOS[Mod.ASPECT.level];
        return x * zoom * wobble(0);
    }

    public static float scaleY() {
        return zoom * wobble(1.6);
    }

    private static float wobble(double phase) {
        return Mod.DRUNK.on ? 1f + 0.06f * (float) Math.sin(System.currentTimeMillis() / 450.0 + phase) : 1f;
    }

    public static void update() {
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        boolean held = Mod.ZOOM.on && LevissVisuals.zoomKey.isDown();
        zoom = Ui.ease(zoom, held ? ZOOMS[Mod.ZOOM.level] : 1f, dt, 14);
    }
}
