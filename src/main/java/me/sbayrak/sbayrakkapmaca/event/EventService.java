package me.sbayrak.sbayrakkapmaca.event;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import me.sbayrak.sbayrakkapmaca.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class EventService {
    private final SBayrakKapmaca plugin;
    private volatile boolean active;
    private volatile long endsAtMillis;
    private BukkitTask ticker;
    private BossBar bossBar;
    private volatile long lastStartMillis;

    public EventService(SBayrakKapmaca plugin) {
        this.plugin = plugin;
        this.active = false;
        this.endsAtMillis = 0L;
        this.ticker = null;
        this.bossBar = null;
        this.lastStartMillis = 0L;
    }

    public boolean isActive() {
        return active;
    }

    public void startMinutes(int minutes, boolean silent) {
        if (minutes < 1) minutes = 1;
        if (active && !plugin.mainConfig().scheduleAllowRestart()) return;

        stop(false);

        this.active = true;
        this.lastStartMillis = System.currentTimeMillis();
        this.endsAtMillis = lastStartMillis + minutes * 60_000L;

        plugin.flagService().start();

        if (plugin.getConfig().getBoolean("anti.potion.aktif", true)) clearAllPotionEffects();

        if (!silent) {
            plugin.msg().broadcastPath("duyuru.basladi");
            plugin.msg().broadcastPath("duyuru.katil-hatirlat");
        }

        ensureBossBar();
        refreshBossBar();

        this.ticker = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!active) return;

            if (plugin.getConfig().getBoolean("anti.potion.aktif", true)) clearAllPotionEffects();

            Player h = plugin.flagService().holder();
            if (h != null) plugin.statsService().addHoldSeconds(h.getUniqueId(), 1);

            if (System.currentTimeMillis() >= endsAtMillis) {
                Player winner = plugin.flagService().holder();
                stop(false);
                plugin.msg().broadcastPath("duyuru.bitti");

                if (winner != null && winner.isOnline()) {
                    plugin.statsService().addWin(winner.getUniqueId());
                    rewardWinner(winner);
                } else {
                    plugin.msg().broadcastPath("duyuru.kazanan-yok");
                }
                return;
            }

            refreshBossBar();
        }, 20L, 20L);
    }

    public void stop(boolean announce) {
        if (ticker != null) {
            ticker.cancel();
            ticker = null;
        }

        boolean wasActive = active;

        this.active = false;
        this.endsAtMillis = 0L;
        this.lastStartMillis = 0L;

        plugin.flagService().stop();

        if (bossBar != null) {
            bossBar.removeAll();
            bossBar.setVisible(false);
            bossBar = null;
        }

        if (announce && wasActive) plugin.msg().broadcastPath("duyuru.durdu");
    }

    private void clearAllPotionEffects() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            for (PotionEffect pe : p.getActivePotionEffects()) {
                p.removePotionEffect(pe.getType());
            }
        }
    }

    private void rewardWinner(Player winner) {
        if (!plugin.getConfig().getBoolean("odul.aktif", true)) return;

        Map<String, String> ph = new HashMap<>();
        ph.put("%oyuncu%", winner.getName());

        List<String> cmds = plugin.getConfig().getStringList("odul.komutlar");
        if (cmds != null && !cmds.isEmpty()) {
            for (String raw : cmds) {
                if (raw == null || raw.isEmpty()) continue;
                String cmd = plugin.msg().apply(raw, ph).trim();
                if (cmd.startsWith("/")) cmd = cmd.substring(1);
                if (!cmd.isEmpty()) Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            }
        }

        plugin.msg().broadcastPath("duyuru.kazandi", ph);
        plugin.msg().sound(winner, "odul");
    }

    private void ensureBossBar() {
        if (!plugin.getConfig().getBoolean("bossbar.aktif", true)) return;
        if (bossBar != null) return;

        String title = plugin.getConfig().getString("bossbar.baslik", "&6&lSBK &8» &eKalan: &f%kalan%");
        bossBar = Bukkit.createBossBar(Msg.color(title), BarColor.YELLOW, BarStyle.SOLID);
        bossBar.setVisible(true);
        for (Player p : Bukkit.getOnlinePlayers()) bossBar.addPlayer(p);
    }

    public void handleJoin(Player p) {
        if (p == null) return;
        if (!active) return;

        if (bossBar == null) ensureBossBar();
        if (bossBar != null) bossBar.addPlayer(p);

        plugin.msg().send(p, "duyuru.katil-hatirlat");
        refreshBossBar();
    }

    public void handleQuit(Player p) {
        if (p == null) return;
        if (bossBar == null) return;
        bossBar.removePlayer(p);
    }

    private void refreshBossBar() {
        if (bossBar == null) return;
        if (!plugin.getConfig().getBoolean("bossbar.aktif", true)) return;

        Map<String, String> ph = commonPlaceholders();
        String title = plugin.getConfig().getString("bossbar.baslik", "&6&lSBK &8» &eKalan: &f%kalan%");
        bossBar.setTitle(Msg.color(plugin.msg().apply(title, ph)));

        long left = Math.max(0L, endsAtMillis - System.currentTimeMillis());
        long denom = Math.max(1L, endsAtMillis - lastStartMillis);
        double progress = Math.max(0.0, Math.min(1.0, left / (double) denom));
        bossBar.setProgress(progress);

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!bossBar.getPlayers().contains(p)) bossBar.addPlayer(p);
        }
    }

    public Map<String, String> commonPlaceholders() {
        Map<String, String> ph = new HashMap<>();
        ph.put("%aktif%", active ? "true" : "false");

        long left = Math.max(0L, endsAtMillis - System.currentTimeMillis());
        long sec = left / 1000L;
        long min = sec / 60L;
        long rem = sec % 60L;

        ph.put("%kalan%", min + "m " + rem + "s");
        ph.put("%kalan_sure%", min + "m " + rem + "s");
        ph.put("%kalan_dakika%", String.valueOf(min));
        ph.put("%kalan_saniye%", String.valueOf(sec));
        ph.put("%kalan_saniye_kalan%", String.valueOf(rem));
        return ph;
    }

    public void announceFlagTransfer(Player to, Player from) {
        if (to == null || from == null) return;
        if (!plugin.getConfig().getBoolean("bayrak.transfer-mesaji.aktif", true)) return;

        String fmt = plugin.getConfig().getString("bayrak.transfer-mesaji.format", "");
        if (fmt == null || fmt.isEmpty()) return;

        String msg = fmt.replace("%alan%", to.getName()).replace("%kaptiran%", from.getName());
        Msg.broadcast(plugin, List.of(msg));
    }
}
