package me.sbayrak.sbayrakkapmaca.config;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import me.sbayrak.sbayrakkapmaca.util.LocSer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

public final class ArenaStorage {
    private final SBayrakKapmaca plugin;
    private final File file;
    private YamlConfiguration yaml;

    public ArenaStorage(SBayrakKapmaca plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "arenas.yml");
        reload();
    }

    public void reload() {
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        this.yaml = YamlConfiguration.loadConfiguration(file);
    }

    public void save() {
        try {
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("arenas.yml kaydedilemedi: " + e.getMessage());
        }
    }

    public boolean hasArena() {
        String w = yaml.getString("arena.world", "");
        return !w.isEmpty() && plugin.getServer().getWorld(w) != null;
    }

    public Location arenaCenter() {
        String w = yaml.getString("arena.world", "");
        World world = w.isEmpty() ? null : plugin.getServer().getWorld(w);
        if (world == null) return null;
        int x = yaml.getInt("arena.center.x");
        int y = yaml.getInt("arena.center.y");
        int z = yaml.getInt("arena.center.z");
        return new Location(world, x + 0.5, y, z + 0.5);
    }

    public int arenaSize() {
        return Math.max(5, yaml.getInt("arena.size", 5));
    }

    public void setArenaCenter(Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        yaml.set("arena.world", loc.getWorld().getName());
        yaml.set("arena.center.x", loc.getBlockX());
        yaml.set("arena.center.y", loc.getBlockY());
        yaml.set("arena.center.z", loc.getBlockZ());
        if (yaml.getConfigurationSection("arena.join") == null) {
            var sec = yaml.createSection("arena.join");
            LocSer.write(sec, loc);
        }
        save();
    }

    public Location joinLocation() {
        return LocSer.read(yaml.getConfigurationSection("arena.join"));
    }

    public void setJoinLocation(Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        var sec = yaml.getConfigurationSection("arena.join");
        if (sec == null) sec = yaml.createSection("arena.join");
        LocSer.write(sec, loc);
        save();
    }
}
