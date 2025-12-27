package me.sbayrak.sbayrakkapmaca.gorsel;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import me.sbayrak.sbayrakkapmaca.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class BarsService {
    private final SBayrakKapmaca plugin;
    private BossBar bar;

    public BarsService(SBayrakKapmaca plugin) {
        this.plugin = plugin;
        this.bar = null;
    }

    public void stop() {
        if (bar != null) {
            bar.removeAll();
            bar.setVisible(false);
            bar = null;
        }
    }

    public void tick(long endsAtMillis) {
        if (!plugin.getConfig().getBoolean("gorsel.bossbar.aktif", true)) {
            stop();
            return;
        }

        if (!plugin.eventService().isActive()) {
            stop();
            return;
        }

        long now = System.currentTimeMillis();
        long leftMs = Math.max(0L, endsAtMillis - now);

        String title = plugin.getConfig().getString("gorsel.bossbar.baslik", "&e⚑ &6&lBAYRAK &8- &7Kalan: &f%kalan%");
        BarColor color = readColor(plugin.getConfig().getString("gorsel.bossbar.renk", "YELLOW"));
        BarStyle style = readStyle(plugin.getConfig().getString("gorsel.bossbar.stil", "SOLID"));

        if (bar == null) {
            bar = Bukkit.createBossBar(Msg.color(plugin, title), color, style);
            bar.setVisible(true);
        } else {
            bar.setColor(color);
            bar.setStyle(style);
        }

        Map<String, String> ph = new HashMap<>();
        ph.put("%kalan%", formatLeft(leftMs));
        String rendered = plugin.msg().apply(title, ph);
        bar.setTitle(Msg.color(plugin, rendered));

        long totalMs = Math.max(1000L, plugin.mainConfig().scheduleDurationMinutes() * 60_000L);
        double progress = Math.max(0.0, Math.min(1.0, (double) leftMs / (double) totalMs));
        bar.setProgress(progress);

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!bar.getPlayers().contains(p)) bar.addPlayer(p);
        }
    }

    private static String formatLeft(long ms) {
        long sec = ms / 1000L;
        long min = sec / 60L;
        long rem = sec % 60L;
        return min + "m " + rem + "s";
    }

    private static BarColor readColor(String s) {
        if (s == null || s.isEmpty()) return BarColor.YELLOW;
        try { return BarColor.valueOf(s.toUpperCase()); } catch (Exception ignored) { return BarColor.YELLOW; }
    }

    private static BarStyle readStyle(String s) {
        if (s == null || s.isEmpty()) return BarStyle.SOLID;
        try { return BarStyle.valueOf(s.toUpperCase()); } catch (Exception ignored) { return BarStyle.SOLID; }
    }
}
