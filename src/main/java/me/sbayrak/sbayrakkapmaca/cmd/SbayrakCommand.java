package me.sbayrak.sbayrakkapmaca.cmd;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import me.sbayrak.sbayrakkapmaca.util.Msg;
import org.bukkit.Particle;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SbayrakCommand implements CommandExecutor, TabCompleter {
    private final SBayrakKapmaca plugin;

    public SbayrakCommand(SBayrakKapmaca plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) return true;
        if (!p.hasPermission("sbayrak.admin")) return true;

        if (args.length == 0) return help(p);

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "arenasec" -> {
                plugin.arenaStorage().setArenaCenter(p.getLocation());
                p.sendMessage(Msg.color(plugin.msg().prefix() + "&aArena seçildi."));
                return true;
            }

            case "arenagoster" -> {
                var center0 = plugin.arenaStorage().arenaCenter();
                if (center0 == null) {
                    plugin.msg().send(p, "duyuru.arena-yok");
                    return true;
                }

                final var center = center0.clone();
                final int size = plugin.arenaStorage().arenaSize();
                final int half = size / 2;
                final int sec = plugin.mainConfig().previewSeconds();
                final int dist = plugin.mainConfig().previewDistance();
                final long endAt = System.currentTimeMillis() + sec * 1000L;

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (!p.isOnline()) { cancel(); return; }
                        if (System.currentTimeMillis() >= endAt) { cancel(); return; }
                        if (p.getWorld() != center.getWorld()) return;
                        if (p.getLocation().distanceSquared(center) > (double) dist * dist) return;

                        double y = center.getY() + 0.5;
                        for (int dx : new int[]{-half, half}) {
                            for (int dz : new int[]{-half, half}) {
                                p.spawnParticle(
                                        Particle.END_ROD,
                                        center.getX() + dx + 0.5,
                                        y,
                                        center.getZ() + dz + 0.5,
                                        2,
                                        0, 0, 0, 0
                                );
                            }
                        }
                    }
                }.runTaskTimer(plugin, 0L, 10L);

                return true;
            }

            case "setspawn" -> {
                plugin.arenaStorage().setJoinLocation(p.getLocation());
                p.sendMessage(Msg.color(plugin.msg().prefix() + "&aKatılım noktası ayarlandı."));
                return true;
            }

            case "baslat" -> {

                if (plugin.arenaStorage().arenaCenter() == null) {
                    plugin.msg().send(p, "duyuru.arena-yok");
                    return true;
                }

                if (plugin.arenaStorage().joinLocation() == null) {
                    plugin.msg().send(p, "duyuru.join-yok");
                    return true;
                }

                int minutes = plugin.mainConfig().scheduleDurationMinutes();
                if (args.length >= 2) {
                    try {
                        minutes = Math.max(1, Integer.parseInt(args[1]));
                    } catch (Exception ignored) {
                    }
                }

                plugin.eventService().startMinutes(minutes, false);
                return true;
            }

            case "durdur" -> {
                plugin.eventService().stop(true);
                return true;
            }

            case "durum" -> {
                plugin.msg().send(p, "duyuru.durum", plugin.eventService().commonPlaceholders());
                return true;
            }

            case "reload" -> {
                plugin.reloadConfig();
                plugin.mainConfig().reload();
                plugin.arenaStorage().reload();
                plugin.schedulerService().start();
                p.sendMessage(Msg.color(plugin.msg().prefix() + "&aYüklendi."));
                return true;
            }

            default -> {
                return help(p);
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player p)) return Collections.emptyList();
        if (!p.hasPermission("sbayrak.admin")) return Collections.emptyList();

        if (args.length == 1) {
            String start = args[0] == null ? "" : args[0].toLowerCase();
            List<String> subs = List.of(
                    "arenasec",
                    "arenagoster",
                    "setspawn",
                    "baslat",
                    "durdur",
                    "durum",
                    "reload"
            );
            return filter(subs, start);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("baslat")) {
            List<String> mins = List.of("1", "3", "5", "10", "15", "30", "60");
            return filter(mins, args[1]);
        }

        return Collections.emptyList();
    }

    private List<String> filter(List<String> all, String start) {
        String s = start == null ? "" : start.toLowerCase();
        List<String> out = new ArrayList<>();
        for (String v : all) {
            if (v.toLowerCase().startsWith(s)) out.add(v);
        }
        return out;
    }

    private boolean help(Player p) {
        List<String> lines = plugin.getConfig().getStringList("mesajlar.admin-yardim");
        if (lines != null && !lines.isEmpty()) {
            for (String raw : lines) {
                p.sendMessage(Msg.color(plugin.msg().prefix() + raw));
            }
            return true;
        }

        p.sendMessage(Msg.color(plugin.msg().prefix() + "&eKomutlar:"));
        p.sendMessage(Msg.color(plugin.msg().prefix() + "&e/sbayrak arenasec"));
        p.sendMessage(Msg.color(plugin.msg().prefix() + "&e/sbayrak arenagoster"));
        p.sendMessage(Msg.color(plugin.msg().prefix() + "&e/sbayrak setspawn"));
        p.sendMessage(Msg.color(plugin.msg().prefix() + "&e/sbayrak baslat [dakika]"));
        p.sendMessage(Msg.color(plugin.msg().prefix() + "&e/sbayrak durdur"));
        p.sendMessage(Msg.color(plugin.msg().prefix() + "&e/sbayrak durum"));
        p.sendMessage(Msg.color(plugin.msg().prefix() + "&e/sbayrak reload"));
        return true;
    }
}
