package me.sbayrak.sbayrakkapmaca.util;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class MsgService {
    private final SBayrakKapmaca plugin;

    public MsgService(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    public void sound(Player p, String key) {
        if (p == null || !p.isOnline()) return;
        String path = "sesler." + key;
        if (!plugin.getConfig().getBoolean(path + ".aktif", true)) return;

        String s = plugin.getConfig().getString(path + ".ses", "");
        if (s == null || s.isEmpty()) return;

        Sound sound;
        try { sound = Sound.valueOf(s); } catch (Exception ignored) { return; }

        float vol = (float) plugin.getConfig().getDouble(path + ".ses_seviyesi", 1.0);
        float pitch = (float) plugin.getConfig().getDouble(path + ".pitch", 1.0);

        p.playSound(p.getLocation(), sound, vol, pitch);
    }

    public void soundAll(String key) {
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            sound(p, key);
        }
    }
}
