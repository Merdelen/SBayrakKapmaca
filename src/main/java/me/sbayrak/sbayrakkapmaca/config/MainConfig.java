package me.sbayrak.sbayrakkapmaca.config;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;

import java.util.List;

public final class MainConfig {
    private final SBayrakKapmaca plugin;

    public MainConfig(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        plugin.reloadConfig();
    }

    public boolean scheduleEnabled() {
        return plugin.getConfig().getBoolean("otomatik-etkinlik.aktif", true);
    }

    public List<String> scheduleDays() {
        return plugin.getConfig().getStringList("otomatik-etkinlik.gunler");
    }

    public List<String> scheduleTimes() {
        return plugin.getConfig().getStringList("otomatik-etkinlik.saatler");
    }

    public int scheduleDurationMinutes() {
        return Math.max(1, plugin.getConfig().getInt("otomatik-etkinlik.sure-dakika", 15));
    }

    public boolean scheduleAllowRestart() {
        return plugin.getConfig().getBoolean("otomatik-etkinlik.tekrar-baslatmaya-izin-ver", false);
    }

    public int previewSeconds() {
        return Math.max(1, plugin.getConfig().getInt("gorsel.preview-sure-saniye", 10));
    }

    public int previewDistance() {
        return Math.max(1, plugin.getConfig().getInt("gorsel.preview-mesafe", 48));
    }
}
