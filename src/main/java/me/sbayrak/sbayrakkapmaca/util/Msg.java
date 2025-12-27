package me.sbayrak.sbayrakkapmaca.util;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class Msg {
    private final SBayrakKapmaca plugin;

    public Msg(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    public static String color(String s) {
        if (s == null) return "";
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    public static String color(SBayrakKapmaca plugin, String s) {
        return color(s);
    }

    public static String prefix(SBayrakKapmaca plugin) {
        if (plugin == null) return color("&6&lSBK &8» &r");
        return color(plugin.getConfig().getString("genel.prefix", "&6&lSBK &8» &r"));
    }

    public String prefix() {
        return prefix(plugin);
    }

    public void send(CommandSender to, String path) {
        send(to, path, Collections.emptyMap());
    }

    public void send(CommandSender to, String path, Map<String, String> placeholders) {
        if (to == null) return;
        List<String> list = plugin.getConfig().getStringList(path);
        if (list == null || list.isEmpty()) return;
        for (String raw : list) {
            String msg = apply(raw, placeholders);
            if (!msg.isEmpty()) to.sendMessage(color(prefix() + msg));
        }
    }

    public void broadcastPath(String path) {
        broadcastPath(path, Collections.emptyMap());
    }

    public void broadcastPath(String path, Map<String, String> placeholders) {
        List<String> lines = plugin.getConfig().getStringList(path);
        if (lines == null || lines.isEmpty()) return;
        String pre = prefix();
        for (String raw : lines) {
            String msg = apply(raw, placeholders);
            if (!msg.isEmpty()) Bukkit.broadcastMessage(color(pre + msg));
        }
    }

    public static void broadcast(SBayrakKapmaca plugin, List<String> lines) {
        if (plugin == null || lines == null || lines.isEmpty()) return;
        String pre = prefix(plugin);
        for (String raw : lines) {
            String msg = color(pre + (raw == null ? "" : raw));
            if (!msg.isEmpty()) Bukkit.broadcastMessage(msg);
        }
    }

    public void sound(Player p, String key) {
        if (p == null) return;
        String base = "sesler." + key + ".";
        if (!plugin.getConfig().getBoolean(base + "aktif", true)) return;

        String name = plugin.getConfig().getString(base + "ses", "");
        float vol = (float) plugin.getConfig().getDouble(base + "ses_seviyesi", 1.0);
        float pitch = (float) plugin.getConfig().getDouble(base + "pitch", 1.0);

        try {
            Sound s = Sound.valueOf(name);
            p.playSound(p.getLocation(), s, vol, pitch);
        } catch (Exception ignored) {
        }
    }

    public String apply(String s, Map<String, String> placeholders) {
        if (s == null) return "";
        String out = s;
        if (placeholders != null && !placeholders.isEmpty()) {
            for (var e : placeholders.entrySet()) {
                if (e.getKey() == null) continue;
                out = out.replace(e.getKey(), e.getValue() == null ? "" : e.getValue());
            }
        }
        return out;
    }
}
