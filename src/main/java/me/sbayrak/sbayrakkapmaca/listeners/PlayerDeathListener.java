package me.sbayrak.sbayrakkapmaca.listeners;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public final class PlayerDeathListener implements Listener {
    private final SBayrakKapmaca plugin;

    public PlayerDeathListener(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (!plugin.eventService().isActive()) return;
        Player dead = e.getEntity();
        Player holder = plugin.flagService().holder();
        if (holder == null) return;
        if (!holder.getUniqueId().equals(dead.getUniqueId())) return;
        plugin.flagService().dropToSpawn();
        plugin.msg().broadcastPath("duyuru.bayrak-dustu-olum");
    }
}
