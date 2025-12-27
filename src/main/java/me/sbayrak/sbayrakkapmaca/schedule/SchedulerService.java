package me.sbayrak.sbayrakkapmaca.schedule;

import me.sbayrak.sbayrakkapmaca.SBayrakKapmaca;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

public final class SchedulerService {
    private final SBayrakKapmaca plugin;
    private BukkitTask task;

    public SchedulerService(SBayrakKapmaca plugin) {
        this.plugin = plugin;
        this.task = null;
    }

    public void start() {
        stop();
        if (!plugin.mainConfig().scheduleEnabled()) return;

        this.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!plugin.mainConfig().scheduleEnabled()) return;
            if (plugin.eventService().isActive() && !plugin.mainConfig().scheduleAllowRestart()) return;

            List<String> days = plugin.mainConfig().scheduleDays();
            List<String> times = plugin.mainConfig().scheduleTimes();
            if (days == null || days.isEmpty() || times == null || times.isEmpty()) return;

            LocalDateTime now = LocalDateTime.now();
            String day = trDay(now.getDayOfWeek());
            if (!days.contains(day)) return;

            String hhmm = String.format("%02d:%02d", now.getHour(), now.getMinute());
            if (!times.contains(hhmm)) return;

            int minutes = plugin.mainConfig().scheduleDurationMinutes();
            plugin.eventService().startMinutes(minutes, false);
        }, 20L, 20L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    private static String trDay(DayOfWeek d) {
        return switch (d) {
            case MONDAY -> "PAZARTESI";
            case TUESDAY -> "SALI";
            case WEDNESDAY -> "CARSAMBA";
            case THURSDAY -> "PERSEMBE";
            case FRIDAY -> "CUMA";
            case SATURDAY -> "CUMARTESI";
            case SUNDAY -> "PAZAR";
        };
    }
}
