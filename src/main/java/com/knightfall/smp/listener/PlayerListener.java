package com.knightfall.smp.listener;

import com.knightfall.smp.KnightfallPlugin;
import com.knightfall.smp.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class PlayerListener implements Listener {
    private final KnightfallPlugin plugin;

    public PlayerListener(KnightfallPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        PlayerData d = plugin.players().load(e.getPlayer());
        plugin.energy().refresh(e.getPlayer(), d);
        plugin.debug("Chargé: " + d.name + " énergie=" + d.energy);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        plugin.energy().hide(e.getPlayer());
        plugin.players().saveAndUnload(e.getPlayer());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player p = e.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.energy().refresh(p, plugin.players().get(p)), 1L);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) return;
        PlayerData vd = plugin.players().get(victim), kd = plugin.players().get(killer);
        vd.deaths++;
        kd.kills++;
        kd.power += plugin.getConfig().getInt("power.per-kill", 10);
        vd.power = Math.max(0, vd.power - plugin.getConfig().getInt("power.per-death", 5));
        if (plugin.energyEnabled()) {
            int gain = plugin.energy().killGain(), loss = plugin.energy().deathLoss();
            plugin.energy().set(killer, kd, kd.energy + gain);
            plugin.energy().set(victim, vd, vd.energy - loss);
            plugin.messages().send(killer, "energy-gain", "n", String.valueOf(gain));
            plugin.messages().send(victim, "energy-loss", "n", String.valueOf(loss));
        }
        plugin.players().save(kd);
        plugin.players().save(vd);
        plugin.debug(killer.getName() + " a tué " + victim.getName());
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (plugin.frozen().contains(e.getPlayer().getUniqueId()) && e.hasChangedPosition()) {
            e.setCancelled(true);
        }
    }
}
