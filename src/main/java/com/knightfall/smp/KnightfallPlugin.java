package com.knightfall.smp;

import com.knightfall.smp.command.Commands;
import com.knightfall.smp.data.Database;
import com.knightfall.smp.data.PlayerManager;
import com.knightfall.smp.energy.EnergyManager;
import com.knightfall.smp.essence.EssenceMenu;
import com.knightfall.smp.listener.PlayerListener;
import com.knightfall.smp.util.Messages;
import java.io.File;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class KnightfallPlugin extends JavaPlugin {
    private Database database;
    private Messages messages;
    private EnergyManager energy;
    private PlayerManager players;
    private EssenceMenu menu;
    private YamlConfiguration essences;
    private boolean debug, powersEnabled, energyEnabled;
    private final Set<UUID> frozen = ConcurrentHashMap.newKeySet();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        for (String f : new String[] {"energy.yml", "messages.yml", "essences.yml"}) {
            if (!new File(getDataFolder(), f).exists()) saveResource(f, false);
        }
        new File(getDataFolder(), "players").mkdirs();
        try {
            database = new Database(new File(getDataFolder(), "database.db"));
        } catch (Exception e) {
            error("Ouverture de database.db", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        loadSettings();
        messages = new Messages(this);
        energy = new EnergyManager(this);
        players = new PlayerManager(this);
        menu = new EssenceMenu(this);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(menu, this);
        Commands cmds = new Commands(this);
        for (String name : new String[] {"knightfall", "essence", "energy"}) {
            PluginCommand pc = getCommand(name);
            if (pc != null) { pc.setExecutor(cmds); pc.setTabCompleter(cmds); }
        }
        long ticks = Math.max(30, getConfig().getLong("autosave-seconds", 300)) * 20L;
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> players.saveAll(), ticks, ticks);
        for (Player p : Bukkit.getOnlinePlayers()) energy.refresh(p, players.load(p));
        getLogger().info("KNIGHTFALL SMP activé.");
    }

    @Override
    public void onDisable() {
        if (players != null) players.saveAll();
        if (energy != null) Bukkit.getOnlinePlayers().forEach(energy::hide);
        if (database != null) database.close();
    }

    private void loadSettings() {
        debug = getConfig().getBoolean("debug", false);
        powersEnabled = getConfig().getBoolean("systems.powers-enabled", true);
        energyEnabled = getConfig().getBoolean("systems.energy-enabled", true);
        essences = yaml("essences.yml");
    }

    public void reloadAll() {
        reloadConfig();
        loadSettings();
        messages.reload();
        energy.reload();
        for (Player p : Bukkit.getOnlinePlayers()) energy.refresh(p, players.get(p));
    }

    public YamlConfiguration yaml(String name) {
        return YamlConfiguration.loadConfiguration(new File(getDataFolder(), name));
    }

    public void debug(String msg) { if (debug) getLogger().info("[DEBUG] " + msg); }

    public void error(String context, Throwable t) {
        getLogger().log(Level.SEVERE, context + " : " + t.getMessage(), debug ? t : null);
    }

    public Database database() { return database; }
    public Messages messages() { return messages; }
    public EnergyManager energy() { return energy; }
    public PlayerManager players() { return players; }
    public EssenceMenu menu() { return menu; }
    public YamlConfiguration essences() { return essences; }
    public Set<UUID> frozen() { return frozen; }
    public boolean debugEnabled() { return debug; }
    public void setDebug(boolean v) { debug = v; getConfig().set("debug", v); saveConfig(); }
    public boolean powersEnabled() { return powersEnabled; }
    public boolean energyEnabled() { return energyEnabled; }
    public void setPowersEnabled(boolean v) { powersEnabled = v; getConfig().set("systems.powers-enabled", v); saveConfig(); }
    public void setEnergyEnabled(boolean v) { energyEnabled = v; getConfig().set("systems.energy-enabled", v); saveConfig(); }
}
