package me.sbayrak.sbayrakkapmaca.stats;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class StatsService {
    private final SBayrakKapmaca plugin;
    private final File file;
    private YamlConfiguration yaml;

    public StatsService(SBayrakKapmaca plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "stats.yml");
        reload();
    }

    public void reload() {
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        this.yaml = YamlConfiguration.loadConfiguration(file);
    }

    public void close() {
        save();
    }

    public void save() {
        try {
            yaml.save(file);
        } catch (Exception ignored) {
        }
    }

    public StatsRow get(UUID uuid) {
        if (uuid == null) return new StatsRow(0, 0, 0);
        String base = "players." + uuid + ".";
        int wins = yaml.getInt(base + "wins", 0);
        int captures = yaml.getInt(base + "captures", 0);
        long hold = yaml.getLong(base + "holdSeconds", 0L);
        return new StatsRow(wins, captures, hold);
    }

    public void addWin(UUID uuid) {
        if (uuid == null) return;
        String base = "players." + uuid + ".wins";
        yaml.set(base, yaml.getInt(base, 0) + 1);
        save();
    }

    public void addCapture(UUID uuid) {
        if (uuid == null) return;
        String base = "players." + uuid + ".captures";
        yaml.set(base, yaml.getInt(base, 0) + 1);
        save();
    }

    public void addHoldSeconds(UUID uuid, long sec) {
        if (uuid == null) return;
        if (sec <= 0) return;
        String base = "players." + uuid + ".holdSeconds";
        yaml.set(base, yaml.getLong(base, 0L) + sec);
        save();
    }

    public List<TopEntry> topWins(int limit) {
        if (limit < 1) limit = 10;

        var sec = yaml.getConfigurationSection("players");
        if (sec == null) return List.of();

        List<TopEntry> list = new ArrayList<>();
        for (String key : sec.getKeys(false)) {
            UUID uuid;
            try { uuid = UUID.fromString(key); } catch (Exception ignored) { continue; }
            int wins = yaml.getInt("players." + key + ".wins", 0);
            if (wins <= 0) continue;
            list.add(new TopEntry(uuid, wins));
        }

        list.sort(Comparator.comparingInt(TopEntry::wins).reversed());
        if (list.size() > limit) return list.subList(0, limit);
        return list;
    }

    public record StatsRow(int wins, int captures, long holdSeconds) { }

    public record TopEntry(UUID uuid, int wins) { }
}
