package me.sbayrak.sbayrakkapmaca.listeners;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public final class MoveListener implements Listener {
    private final SBayrakKapmaca plugin;

    public MoveListener(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        if (!plugin.eventService().isActive()) return;

        if (e.getFrom().getBlockX() == e.getTo().getBlockX()
                && e.getFrom().getBlockY() == e.getTo().getBlockY()
                && e.getFrom().getBlockZ() == e.getTo().getBlockZ()) return;

        Player p = e.getPlayer();
        plugin.flagService().tryClaim(p);
    }
}
