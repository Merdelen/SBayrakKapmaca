package me.sbayrak.sbayrakkapmaca;

import me.sbayrak.sbayrakkapmaca.cmd.BayrakCommand;
import me.sbayrak.sbayrakkapmaca.cmd.SbayrakCommand;
import me.sbayrak.sbayrakkapmaca.config.ArenaStorage;
import me.sbayrak.sbayrakkapmaca.config.MainConfig;
import me.sbayrak.sbayrakkapmaca.event.EventService;
import me.sbayrak.sbayrakkapmaca.flag.FlagService;
import me.sbayrak.sbayrakkapmaca.listeners.CombatListener;
import me.sbayrak.sbayrakkapmaca.listeners.FlagListener;
import me.sbayrak.sbayrakkapmaca.listeners.JoinListener;
import me.sbayrak.sbayrakkapmaca.listeners.MoveListener;
import me.sbayrak.sbayrakkapmaca.listeners.NoPotionListener;
import me.sbayrak.sbayrakkapmaca.listeners.PlayerDeathListener;
import me.sbayrak.sbayrakkapmaca.listeners.QuitListener;
import me.sbayrak.sbayrakkapmaca.placeholders.SbkExpansion;
import me.sbayrak.sbayrakkapmaca.schedule.SchedulerService;
import me.sbayrak.sbayrakkapmaca.stats.StatsService;
import me.sbayrak.sbayrakkapmaca.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class SBayrakKapmaca extends JavaPlugin {
    private Msg msg;
    private MainConfig mainConfig;
    private ArenaStorage arenaStorage;
    private FlagService flagService;
    private EventService eventService;
    private SchedulerService schedulerService;
    private StatsService statsService;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.msg = new Msg(this);
        this.mainConfig = new MainConfig(this);
        this.arenaStorage = new ArenaStorage(this);
        this.statsService = new StatsService(this);
        this.flagService = new FlagService(this);
        this.eventService = new EventService(this);
        this.schedulerService = new SchedulerService(this);

        if (getCommand("bayrak") != null) getCommand("bayrak").setExecutor(new BayrakCommand(this));

        if (getCommand("sbayrak") != null) {
            SbayrakCommand sb = new SbayrakCommand(this);
            getCommand("sbayrak").setExecutor(sb);
            getCommand("sbayrak").setTabCompleter(sb);
        }

        Bukkit.getPluginManager().registerEvents(new MoveListener(this), this);
        Bukkit.getPluginManager().registerEvents(new FlagListener(this), this);
        Bukkit.getPluginManager().registerEvents(new CombatListener(this), this);
        Bukkit.getPluginManager().registerEvents(new QuitListener(this), this);
        Bukkit.getPluginManager().registerEvents(new JoinListener(this), this);
        Bukkit.getPluginManager().registerEvents(new NoPotionListener(this), this);
        Bukkit.getPluginManager().registerEvents(new PlayerDeathListener(this), this);

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new SbkExpansion(this).register();
        }

        schedulerService.start();
    }

    @Override
    public void onDisable() {
        if (schedulerService != null) schedulerService.stop();
        if (eventService != null) eventService.stop(true);
        if (flagService != null) flagService.stop();
        if (statsService != null) statsService.close();
    }

    public Msg msg() { return msg; }
    public MainConfig mainConfig() { return mainConfig; }
    public ArenaStorage arenaStorage() { return arenaStorage; }
    public FlagService flagService() { return flagService; }
    public EventService eventService() { return eventService; }
    public SchedulerService schedulerService() { return schedulerService; }
    public StatsService statsService() { return statsService; }
}
