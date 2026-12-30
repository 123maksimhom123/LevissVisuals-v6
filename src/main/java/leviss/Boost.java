package leviss;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;

/** Lowers the heaviest vanilla video settings and restores them when turned off. */
final class Boost {
    static void tick(Minecraft mc) {
        boolean applied = !Config.boostBackup.isEmpty();
        if (Config.Mod.BOOST.on == applied) return;
        var o = mc.options;
        if (!applied) {
            Config.boostBackup = o.renderDistance().get() + ";" + o.simulationDistance().get() + ";"
                + o.entityDistanceScaling().get() + ";" + o.entityShadows().get() + ";"
                + o.biomeBlendRadius().get() + ";" + o.enableVsync().get() + ";"
                + o.framerateLimit().get() + ";" + o.cloudStatus().get().name();
            o.renderDistance().set(Math.min(8, o.renderDistance().get()));
            o.simulationDistance().set(Math.min(5, o.simulationDistance().get()));
            o.entityDistanceScaling().set(Math.min(0.75, o.entityDistanceScaling().get()));
            o.entityShadows().set(false);
            o.biomeBlendRadius().set(0);
            o.enableVsync().set(false);
            o.framerateLimit().set(260);
            o.cloudStatus().set(CloudStatus.OFF);
        } else {
            try {
                String[] v = Config.boostBackup.split(";");
                o.renderDistance().set(Integer.parseInt(v[0]));
                o.simulationDistance().set(Integer.parseInt(v[1]));
                o.entityDistanceScaling().set(Double.parseDouble(v[2]));
                o.entityShadows().set(Boolean.parseBoolean(v[3]));
                o.biomeBlendRadius().set(Integer.parseInt(v[4]));
                o.enableVsync().set(Boolean.parseBoolean(v[5]));
                o.framerateLimit().set(Integer.parseInt(v[6]));
                o.cloudStatus().set(CloudStatus.valueOf(v[7]));
            } catch (RuntimeException e) { LevissVisuals.LOG.warn("Settings restore failed", e); }
            Config.boostBackup = "";
        }
        o.save();
        Config.save();
    }
}
