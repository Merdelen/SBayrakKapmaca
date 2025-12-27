package me.sbayrak.sbayrakkapmaca.listeners;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public final class QuitListener implements Listener {
    private final SBayrakKapmaca plugin;

    public QuitListener(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        plugin.eventService().handleQuit(p);

        if (!plugin.eventService().isActive()) return;

        Player holder = plugin.flagService().holder();
        if (holder == null) return;
        if (!holder.getUniqueId().equals(p.getUniqueId())) return;

        plugin.flagService().dropToSpawn();
    }
}
