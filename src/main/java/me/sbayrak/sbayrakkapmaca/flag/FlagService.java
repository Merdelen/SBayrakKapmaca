package me.sbayrak.sbayrakkapmaca.flag;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import me.sbayrak.sbayrakkapmaca.util.Msg;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.UUID;

public final class FlagService {
    private final SBayrakKapmaca plugin;
    private volatile UUID holder;
    private volatile ArmorStand flagStand;
    private volatile ArmorStand holoStand;
    private volatile Location spawn;

    public FlagService(SBayrakKapmaca plugin) {
        this.plugin = plugin;
        this.holder = null;
        this.flagStand = null;
        this.holoStand = null;
        this.spawn = null;
    }

    public Player holder() {
        if (holder == null) return null;
        return plugin.getServer().getPlayer(holder);
    }

    public boolean isCarried() {
        return holder != null;
    }

    public Location spawnLocation() {
        if (spawn != null) return spawn.clone();
        Location c = plugin.arenaStorage().arenaCenter();
        return c == null ? null : c.clone();
    }

    public void start() {
        this.holder = null;
        this.spawn = spawnLocation();
        resetEntities();
        if (spawn == null) return;
        spawnFlagAt(spawn);
    }

    public void stop() {
        this.holder = null;
        resetEntities();
    }

    public void resetEntities() {
        if (flagStand != null && !flagStand.isDead()) flagStand.remove();
        if (holoStand != null && !holoStand.isDead()) holoStand.remove();
        flagStand = null;
        holoStand = null;
    }

    public boolean isFlagStand(ArmorStand a) {
        if (a == null) return false;
        ArmorStand fs = this.flagStand;
        if (fs == null) return false;
        return fs.getUniqueId().equals(a.getUniqueId());
    }

    public void tryClaimFromStand(Player p, ArmorStand a) {
        if (!plugin.eventService().isActive()) return;
        if (p == null || !p.isOnline()) return;
        if (holder != null) return;
        if (spawn == null) return;
        if (a == null) return;
        if (!isFlagStand(a)) return;
        if (!isNear(p.getLocation(), a.getLocation(), 3.0)) return;
        setHolder(p, true);
    }

    public void tryClaim(Player p) {
        if (!plugin.eventService().isActive()) return;
        if (p == null || !p.isOnline()) return;
        if (holder != null) return;
        if (spawn == null) return;
        if (!isNear(p.getLocation(), spawn, 1.2)) return;
        setHolder(p, true);
    }

    public void transfer(Player to) {
        if (!plugin.eventService().isActive()) return;
        if (to == null || !to.isOnline()) return;
        Player from = holder();
        if (holder == null) return;
        if (holder.equals(to.getUniqueId())) return;
        setHolder(to, false);
        if (from != null) plugin.eventService().announceFlagTransfer(to, from);
    }

    public void dropToSpawn() {
        this.holder = null;
        Location s = spawnLocation();
        this.spawn = s;
        resetEntities();
        if (s != null) spawnFlagAt(s);
    }

    private void setHolder(Player p, boolean firstClaim) {
        this.holder = p.getUniqueId();
        resetEntities();

        ArmorStand a = (ArmorStand) p.getWorld().spawnEntity(p.getLocation().add(0, 0.2, 0), EntityType.ARMOR_STAND);
        a.setMarker(true);
        a.setInvisible(true);
        a.setInvulnerable(true);
        a.setGravity(false);
        a.setSilent(true);
        a.setCollidable(false);
        a.setPersistent(false);
        a.setSmall(true);
        a.getEquipment().setHelmet(buildBannerItem());

        a.setVelocity(new Vector(0, 0, 0));
        p.addPassenger(a);
        this.flagStand = a;

        if (plugin.statsService() != null) plugin.statsService().addCapture(p.getUniqueId());

        if (firstClaim) plugin.msg().sound(p, "bayrak-alindi");
        else plugin.msg().sound(p, "bayrak-transfer");
    }

    private void spawnFlagAt(Location loc) {
        ArmorStand a = (ArmorStand) loc.getWorld().spawnEntity(loc.clone().add(0, 0.1, 0), EntityType.ARMOR_STAND);
        a.setMarker(true);
        a.setInvisible(true);
        a.setInvulnerable(true);
        a.setGravity(false);
        a.setSilent(true);
        a.setCollidable(false);
        a.setPersistent(false);
        a.setSmall(true);
        a.getEquipment().setHelmet(buildBannerItem());
        this.flagStand = a;

        boolean holo = plugin.getConfig().getBoolean("bayrak.hologram.aktif", true);
        if (holo) {
            ArmorStand h = (ArmorStand) loc.getWorld().spawnEntity(loc.clone().add(0, 1.25, 0), EntityType.ARMOR_STAND);
            h.setMarker(true);
            h.setInvisible(true);
            h.setInvulnerable(true);
            h.setGravity(false);
            h.setSilent(true);
            h.setCollidable(false);
            h.setPersistent(false);
            h.setSmall(true);
            h.setCustomNameVisible(true);

            List<String> lines = plugin.getConfig().getStringList("bayrak.hologram.satirlar");
            String name = lines == null || lines.isEmpty() ? "&e⚑ &6&lBAYRAK" : String.join("\n", lines);
            h.setCustomName(Msg.color(name));
            this.holoStand = h;
        }
    }

    private ItemStack buildBannerItem() {
        String matName = plugin.getConfig().getString("bayrak.item.material", "RED_BANNER");
        Material m;
        try { m = Material.valueOf(matName); } catch (Exception ignored) { m = Material.RED_BANNER; }

        ItemStack it = new ItemStack(m, 1);
        ItemMeta meta = it.getItemMeta();

        String name = plugin.getConfig().getString("bayrak.item.isim", "&e⚑ &6&lBAYRAK");
        if (name != null && !name.isEmpty()) meta.setDisplayName(Msg.color(name));

        List<String> lore = plugin.getConfig().getStringList("bayrak.item.lore");
        if (lore != null && !lore.isEmpty()) meta.setLore(lore.stream().map(Msg::color).toList());

        int cmd = plugin.getConfig().getInt("bayrak.item.custom-model-data", 0);
        if (cmd > 0) meta.setCustomModelData(cmd);

        it.setItemMeta(meta);
        return it;
    }

    private static boolean isNear(Location a, Location b, double r) {
        if (a == null || b == null) return false;
        if (a.getWorld() != b.getWorld()) return false;
        return a.distanceSquared(b) <= r * r;
    }
}
