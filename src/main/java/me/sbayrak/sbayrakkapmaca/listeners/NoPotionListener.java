package me.sbayrak.sbayrakkapmaca.listeners;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;

public final class NoPotionListener implements Listener {
    private final SBayrakKapmaca plugin;

    public NoPotionListener(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onEffect(EntityPotionEffectEvent e) {
        if (!plugin.eventService().isActive()) return;
        if (!(e.getEntity() instanceof Player)) return;
        if (!plugin.getConfig().getBoolean("anti.potion.aktif", true)) return;
        e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent e) {
        if (!plugin.eventService().isActive()) return;
        if (!plugin.getConfig().getBoolean("anti.potion.aktif", true)) return;
        ItemStack it = e.getItem();
        if (it == null) return;
        Material m = it.getType();
        if (m == Material.POTION || m == Material.SPLASH_POTION || m == Material.LINGERING_POTION) {
            e.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onThrow(ProjectileLaunchEvent e) {
        if (!plugin.eventService().isActive()) return;
        if (!plugin.getConfig().getBoolean("anti.potion.aktif", true)) return;
        Projectile pr = e.getEntity();
        if (!(pr instanceof ThrownPotion)) return;
        if (!(pr.getShooter() instanceof Player)) return;
        e.setCancelled(true);
    }
}
