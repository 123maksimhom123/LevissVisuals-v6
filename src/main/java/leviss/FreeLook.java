package leviss;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

public final class FreeLook {
    public static boolean active;
    public static float yaw, pitch;
    private static CameraType before;

    static void tick(Minecraft mc) {
        boolean want = Config.Mod.FREELOOK.on && mc.player != null && mc.screen == null && LevissVisuals.lookKey.isDown();
        if (want && !active) {
            before = mc.options.getCameraType();
            yaw = mc.player.getYRot();
            pitch = mc.player.getXRot();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (!want && active) mc.options.setCameraType(before);
        active = want;
    }

    public static void turn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Math.max(-90f, Math.min(90f, pitch + (float) dy * 0.15f));
    }
}
