package me.sbayrak.sbayrakkapmaca.cmd;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import me.sbayrak.sbayrakkapmaca.stats.StatsService;
import me.sbayrak.sbayrakkapmaca.util.Msg;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public final class BayrakCommand implements CommandExecutor {
    private final SBayrakKapmaca plugin;

    public BayrakCommand(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) return true;
        if (!p.hasPermission("sbayrak.use")) return true;

        if (args.length >= 1) {
            String sub = args[0].toLowerCase();

            if (sub.equals("top")) {
                sendTop(p);
                return true;
            }

            if (sub.equals("istatistik") || sub.equals("stats")) {
                sendStats(p);
                return true;
            }

            p.sendMessage(Msg.color(plugin.msg().prefix() + "&cKullanım: &e/bayrak &7| &e/bayrak top &7| &e/bayrak istatistik"));
            return true;
        }

        if (!plugin.eventService().isActive()) return true;

        Location join = plugin.arenaStorage().joinLocation();
        if (join == null) {
            plugin.msg().send(p, "duyuru.join-yok");
            return true;
        }

        if (plugin.getConfig().getBoolean("genel.join-teleport.aktif", true)) {
            p.teleport(join);
        }

        plugin.msg().send(p, "duyuru.katildin");
        plugin.msg().sound(p, "katildi");
        return true;
    }

    private void sendStats(Player p) {
        StatsService.StatsRow row = plugin.statsService().get(p.getUniqueId());

        p.sendMessage(Msg.color(plugin.msg().prefix() + "&eİstatistiklerin"));
        p.sendMessage(Msg.color(plugin.msg().prefix() + "&7Bayrak Alma: &f" + row.captures()));
        p.sendMessage(Msg.color(plugin.msg().prefix() + "&7Kazanma: &f" + row.wins()));
        p.sendMessage(Msg.color(plugin.msg().prefix() + "&7Taşıma Süresi: &f" + row.holdSeconds() + " &7saniye"));
    }

    private void sendTop(Player p) {
        List<StatsService.TopEntry> top = plugin.statsService().topWins(10);

        p.sendMessage(Msg.color(plugin.msg().prefix() + "&eEn Çok Kazananlar &7(Top 10)"));

        if (top.isEmpty()) {
            p.sendMessage(Msg.color(plugin.msg().prefix() + "&7Henüz veri yok."));
            return;
        }

        int i = 1;
        for (StatsService.TopEntry e : top) {
            String name = plugin.getServer().getOfflinePlayer(e.uuid()).getName();
            if (name == null || name.isEmpty()) name = e.uuid().toString().substring(0, 8);
            p.sendMessage(Msg.color(plugin.msg().prefix() + "&6" + i + ". &e" + name + " &7- &f" + e.wins() + " &7kazanma"));
            i++;
        }
    }
}
