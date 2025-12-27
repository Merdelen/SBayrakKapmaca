package me.sbayrak.sbayrakkapmaca.listeners;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class JoinListener implements Listener {
    private final SBayrakKapmaca plugin;

    public JoinListener(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        plugin.eventService().handleJoin(e.getPlayer());
    }
}
