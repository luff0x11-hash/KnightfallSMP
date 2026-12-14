package com.knightfall.smp.energy;

import com.knightfall.smp.KnightfallPlugin;
import com.knightfall.smp.data.PlayerData;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class EnergyManager {
    private final KnightfallPlugin plugin;
    private final Map<UUID, BossBar> bars = new HashMap<>();
    private int start, max, min, killGain, deathLoss, bonusAmp;
    private PotionEffectType bonusType;
    private boolean barEnabled;
    private String barTitle;
    private BarColor barColor;
    private BarStyle barStyle;

    public EnergyManager(KnightfallPlugin plugin) { this.plugin = plugin; reload(); }

    public void reload() {
        YamlConfiguration c = plugin.yaml("energy.yml");
        start = c.getInt("start", 5); max = Math.max(1, c.getInt("max", 10)); min = c.getInt("min", 0);
        killGain = c.getInt("kill-gain", 1); deathLoss = c.getInt("death-loss", 1);
        bonusAmp = c.getInt("max-bonus.amplifier", 0);
        bonusType = Registry.EFFECT.get(NamespacedKey.minecraft(c.getString("max-bonus.effect", "strength").toLowerCase()));
        if (bonusType == null) plugin.debug("Effet de bonus inconnu dans energy.yml");
        barEnabled = c.getBoolean("bossbar.enabled", true);
        barTitle = c.getString("bossbar.title", "&5Énergie {energy}/{max}");
        barColor = parse(BarColor.class, c.getString("bossbar.color"), BarColor.PURPLE);
        barStyle = parse(BarStyle.class, c.getString("bossbar.style"), BarStyle.SOLID);
        bars.values().forEach(BossBar::removeAll);
        bars.clear();
    }

    private static <E extends Enum<E>> E parse(Class<E> type, String s, E def) {
        try { return s == null ? def : Enum.valueOf(type, s.toUpperCase()); } catch (IllegalArgumentException e) { return def; }
    }

    public int start() { return start; }
    public int max() { return max; }
    public int min() { return min; }
    public int killGain() { return killGain; }
    public int deathLoss() { return deathLoss; }

    /** Les pouvoirs sont actifs si le système global est activé et que l'énergie dépasse le minimum. */
    public boolean powersActive(PlayerData d) {
        return plugin.powersEnabled() && (!plugin.energyEnabled() || d.energy > min);
    }

    public void set(Player p, PlayerData d, int value) {
        int old = d.energy;
        d.energy = Math.max(min, Math.min(max, value));
        refresh(p, d);
        if (d.energy == old) return;
        p.sendActionBar(plugin.messages().plain("energy-actionbar", "energy", String.valueOf(d.energy), "max", String.valueOf(max)));
        if (d.energy == min) plugin.messages().send(p, "energy-zero");
        else if (d.energy == max) plugin.messages().send(p, "energy-max");
    }

    /** Met à jour la BossBar et le bonus d'énergie maximale. */
    public void refresh(Player p, PlayerData d) {
        BossBar bar = bars.get(p.getUniqueId());
        if (!barEnabled || !plugin.energyEnabled()) {
            if (bar != null) { bar.removeAll(); bars.remove(p.getUniqueId()); }
        } else {
            if (bar == null) {
                bar = Bukkit.createBossBar("", barColor, barStyle);
                bar.addPlayer(p);
                bars.put(p.getUniqueId(), bar);
            }
            bar.setTitle(legacy(barTitle, d));
            double span = Math.max(1, max - min);
            bar.setProgress(Math.max(0.0, Math.min(1.0, (d.energy - min) / span)));
        }
        applyBonus(p, d);
    }

    private String legacy(String s, PlayerData d) {
        return s.replace("&", "§").replace("{energy}", String.valueOf(d.energy)).replace("{max}", String.valueOf(max));
    }

    private void applyBonus(Player p, PlayerData d) {
        if (bonusType == null) return;
        boolean should = plugin.energyEnabled() && plugin.powersEnabled() && d.energy >= max;
        PotionEffect cur = p.getPotionEffect(bonusType);
        boolean ours = cur != null && cur.getDuration() == PotionEffect.INFINITE_DURATION;
        if (should && !ours) p.addPotionEffect(new PotionEffect(bonusType, PotionEffect.INFINITE_DURATION, bonusAmp, true, false, true));
        else if (!should && ours) p.removePotionEffect(bonusType);
    }

    public void hide(Player p) {
        BossBar bar = bars.remove(p.getUniqueId());
        if (bar != null) bar.removeAll();
    }
}
