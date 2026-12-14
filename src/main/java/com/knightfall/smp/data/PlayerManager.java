package com.knightfall.smp.data;

import com.knightfall.smp.KnightfallPlugin;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;

public final class PlayerManager {
    private final KnightfallPlugin plugin;
    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();

    public PlayerManager(KnightfallPlugin plugin) { this.plugin = plugin; }

    public PlayerData load(Player p) {
        PlayerData d;
        try {
            d = plugin.database().load(p.getUniqueId(), p.getName(), plugin.energy().start());
        } catch (SQLException e) {
            plugin.error("Chargement de " + p.getName(), e);
            d = new PlayerData(p.getUniqueId(), p.getName(), plugin.energy().start());
        }
        d.name = p.getName();
        cache.put(p.getUniqueId(), d);
        return d;
    }

    public PlayerData get(Player p) {
        PlayerData d = cache.get(p.getUniqueId());
        return d != null ? d : load(p);
    }

    public void save(PlayerData d) {
        try { plugin.database().save(d); } catch (SQLException e) { plugin.error("Sauvegarde de " + d.name, e); }
    }

    public void saveAndUnload(Player p) {
        PlayerData d = cache.remove(p.getUniqueId());
        if (d != null) save(d);
    }

    /** Sauvegarde de tous les joueurs en cache (appelée en asynchrone par l'autosave). */
    public void saveAll() {
        for (PlayerData d : new ArrayList<>(cache.values())) save(d);
    }

    public void reset(Player p) {
        PlayerData d = new PlayerData(p.getUniqueId(), p.getName(), plugin.energy().start());
        cache.put(p.getUniqueId(), d);
        save(d);
    }
}
