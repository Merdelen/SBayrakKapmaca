package me.sbayrak.sbayrakkapmaca.util;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class Sounds {
    public static void playFromConfig(SBayrakKapmaca plugin, Player p, String key) {
        String base = "sesler." + key;
        if (!plugin.getConfig().getBoolean(base + ".aktif", false)) return;
        String name = plugin.getConfig().getString(base + ".ses", "");
        if (name.isEmpty()) return;

        Sound sound;
        try {
            sound = Sound.valueOf(name);
        } catch (Exception ignored) {
            return;
        }

        float vol = (float) plugin.getConfig().getDouble(base + ".ses_seviyesi", 1.0);
        float pitch = (float) plugin.getConfig().getDouble(base + ".pitch", 1.0);
        p.playSound(p.getLocation(), sound, vol, pitch);
    }
}
