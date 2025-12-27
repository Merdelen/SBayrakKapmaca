package me.sbayrak.sbayrakkapmaca.listeners;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public final class CombatListener implements Listener {
    private final SBayrakKapmaca plugin;

    public CombatListener(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent e) {
        if (!plugin.eventService().isActive()) return;
        if (!(e.getEntity() instanceof Player victim)) return;

        Player attacker = null;
        if (e.getDamager() instanceof Player p) attacker = p;

        if (attacker == null) return;

        Player holder = plugin.flagService().holder();
        if (holder == null) return;

        if (!holder.getUniqueId().equals(victim.getUniqueId())) return;

        plugin.flagService().transfer(attacker);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent e) {
        if (!plugin.eventService().isActive()) return;

        Player dead = e.getEntity();
        Player killer = dead.getKiller();
        if (killer == null) return;

        Player holder = plugin.flagService().holder();
        if (holder == null) return;

        if (!holder.getUniqueId().equals(dead.getUniqueId())) return;

        plugin.flagService().transfer(killer);
    }
}
