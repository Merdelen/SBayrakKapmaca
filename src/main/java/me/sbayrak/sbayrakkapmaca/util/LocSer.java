package me.sbayrak.sbayrakkapmaca.util;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

public final class LocSer {
    private LocSer() {}

    public static void write(ConfigurationSection sec, Location loc) {
        if (sec == null || loc == null || loc.getWorld() == null) return;
        sec.set("world", loc.getWorld().getName());
        sec.set("x", loc.getX());
        sec.set("y", loc.getY());
        sec.set("z", loc.getZ());
        sec.set("yaw", (double) loc.getYaw());
        sec.set("pitch", (double) loc.getPitch());
    }

    public static Location read(ConfigurationSection sec) {
        if (sec == null) return null;
        String w = sec.getString("world", "");
        if (w.isEmpty()) return null;
        World world = org.bukkit.Bukkit.getWorld(w);
        if (world == null) return null;

        double x = sec.getDouble("x");
        double y = sec.getDouble("y");
        double z = sec.getDouble("z");
        float yaw = (float) sec.getDouble("yaw");
        float pitch = (float) sec.getDouble("pitch");
        return new Location(world, x, y, z, yaw, pitch);
    }
}
