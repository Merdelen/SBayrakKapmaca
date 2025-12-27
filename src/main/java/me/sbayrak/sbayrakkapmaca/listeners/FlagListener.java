package me.sbayrak.sbayrakkapmaca.listeners;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;

public final class FlagListener implements Listener {
    private final SBayrakKapmaca plugin;

    public FlagListener(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent e) {
        if (!plugin.eventService().isActive()) return;
        if (!(e.getDamager() instanceof Player p)) return;
        if (!(e.getEntity() instanceof ArmorStand a)) return;
        if (!plugin.flagService().isFlagStand(a)) return;

        e.setCancelled(true);
        plugin.flagService().tryClaimFromStand(p, a);
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractAtEntityEvent e) {
        if (!plugin.eventService().isActive()) return;
        if (!(e.getRightClicked() instanceof ArmorStand a)) return;
        if (!plugin.flagService().isFlagStand(a)) return;

        e.setCancelled(true);
        plugin.flagService().tryClaimFromStand(e.getPlayer(), a);
    }
}
