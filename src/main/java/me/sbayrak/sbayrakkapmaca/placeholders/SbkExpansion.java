package me.sbayrak.sbayrakkapmaca.placeholders;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class SbkExpansion extends PlaceholderExpansion {
    private final SBayrakKapmaca plugin;

    public SbkExpansion(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getIdentifier() {
        return "sbk";
    }

    @Override
    public String getAuthor() {
        return "SBayrak";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, String params) {
        if (params == null) return "";
        String p = params.toLowerCase();

        if (p.equals("aktif")) return plugin.eventService().isActive() ? "true" : "false";
        if (p.equals("kalan")) return plugin.eventService().commonPlaceholders().getOrDefault("%kalan%", "");
        if (p.equals("kalan_saniye")) return plugin.eventService().commonPlaceholders().getOrDefault("%kalan_saniye%", "");
        if (p.equals("bayrak_tasiyan")) {
            var h = plugin.flagService().holder();
            return h == null ? "-" : h.getName();
        }

        if (player == null) return "";

        UUID uuid = player.getUniqueId();
        var row = plugin.statsService().get(uuid);

        if (p.equals("wins")) return String.valueOf(row.wins());
        if (p.equals("captures")) return String.valueOf(row.captures());
        if (p.equals("hold_seconds")) return String.valueOf(row.holdSeconds());

        return "";
    }
}
