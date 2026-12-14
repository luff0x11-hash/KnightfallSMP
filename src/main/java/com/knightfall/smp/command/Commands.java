package com.knightfall.smp.command;

import com.knightfall.smp.KnightfallPlugin;
import com.knightfall.smp.data.PlayerData;
import com.knightfall.smp.essence.Essence;
import com.knightfall.smp.item.Legendary;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public final class Commands implements TabExecutor {
    private static final List<String> ADMIN = List.of("give", "set", "remove", "energy", "reset", "resetall", "revive",
            "stats", "togglepowers", "toggleenergy", "invsee", "freeze", "unfreeze", "weapon", "reload", "debug");
    private final KnightfallPlugin pl;

    public Commands(KnightfallPlugin pl) { this.pl = pl; }

    @Override
    public boolean onCommand(CommandSender s, Command c, String label, String[] a) {
        try {
            switch (c.getName().toLowerCase(Locale.ROOT)) {
                case "knightfall" -> kf(s, a);
                case "essence" -> essence(s, a);
                case "energy" -> energy(s);
                default -> { }
            }
        } catch (Exception e) {
            pl.error("Commande /" + c.getName(), e);
            pl.messages().send(s, "error");
        }
        return true;
    }

    private boolean perm(CommandSender s, String p) {
        if (s.hasPermission(p)) return true;
        pl.messages().send(s, "no-permission");
        return false;
    }

    private Player online(CommandSender s, String name) {
        Player p = name == null ? null : Bukkit.getPlayerExact(name);
        if (p == null) pl.messages().send(s, "player-not-found");
        return p;
    }

    private void usage(CommandSender s, String u) { pl.messages().send(s, "usage", "usage", u); }

    // ---------- /knightfall ----------
    private void kf(CommandSender s, String[] a) {
        String sub = a.length == 0 ? "help" : a[0].toLowerCase(Locale.ROOT);
        if (sub.equals("help")) { pl.messages().list("help").forEach(l -> s.sendMessage(com.knightfall.smp.util.Messages.color(l))); return; }
        if (sub.equals("top")) { if (perm(s, "knightfall.essence")) top(s); return; }
        if (!ADMIN.contains(sub)) { pl.messages().send(s, "unknown-sub"); return; }
        if (!perm(s, "knightfall.admin")) return;
        switch (sub) {
            case "reload" -> { pl.reloadAll(); pl.messages().send(s, "reload-done"); }
            case "debug" -> { pl.setDebug(!pl.debugEnabled()); pl.messages().send(s, "debug-toggle", "state", pl.debugEnabled() ? "ON" : "OFF"); }
            case "togglepowers" -> { pl.setPowersEnabled(!pl.powersEnabled()); refreshAll(); pl.messages().send(s, "toggle-powers", "state", pl.powersEnabled() ? "ON" : "OFF"); }
            case "toggleenergy" -> { pl.setEnergyEnabled(!pl.energyEnabled()); refreshAll(); pl.messages().send(s, "toggle-energy", "state", pl.energyEnabled() ? "ON" : "OFF"); }
            case "resetall" -> resetAll(s, a);
            case "give", "set" -> {
                if (a.length < 3) { usage(s, "/kf " + sub + " <joueur> <essence>"); return; }
                Player t = online(s, a[1]); if (t == null) return;
                Essence e = Essence.parse(a[2]);
                if (e == null) { pl.messages().send(s, "essence-unknown"); return; }
                pl.menu().grant(t, pl.players().get(t), e);
                pl.messages().send(s, "essence-given", "essence", e.colored(), "player", t.getName());
            }
            case "remove" -> {
                if (a.length < 2) { usage(s, "/kf remove <joueur>"); return; }
                Player t = online(s, a[1]); if (t == null) return;
                PlayerData d = pl.players().get(t); d.essence = null; d.level = 1; pl.players().save(d);
                pl.messages().send(s, "essence-removed", "player", t.getName());
            }
            case "weapon" -> {
                if (a.length < 3) { usage(s, "/kf weapon <joueur> <arme>"); return; }
                Player t = online(s, a[1]); if (t == null) return;
                Legendary w = Legendary.parse(a[2]);
                if (w == null) { pl.messages().send(s, "weapon-unknown"); return; }
                t.getInventory().addItem(w.create(pl)).values().forEach(i -> t.getWorld().dropItemNaturally(t.getLocation(), i));
                pl.messages().send(s, "weapon-given", "weapon", w.display(), "player", t.getName());
            }
            case "energy" -> energyAdmin(s, a);
            case "reset" -> {
                if (a.length < 2) { usage(s, "/kf reset <joueur>"); return; }
                Player t = online(s, a[1]); if (t == null) return;
                pl.players().reset(t); pl.energy().refresh(t, pl.players().get(t));
                pl.messages().send(s, "reset-done", "player", t.getName());
            }
            case "revive" -> {
                if (a.length < 2) { usage(s, "/kf revive <joueur>"); return; }
                Player t = online(s, a[1]); if (t == null) return;
                PlayerData d = pl.players().get(t);
                pl.energy().set(t, d, Math.max(d.energy, pl.energy().min() + 1)); pl.players().save(d);
                pl.messages().send(s, "revive-done", "player", t.getName());
            }
            case "stats" -> {
                Player t = a.length > 1 ? online(s, a[1]) : (s instanceof Player p ? p : null);
                if (t == null) { if (a.length < 2) usage(s, "/kf stats <joueur>"); return; }
                sendStats(s, t);
            }
            case "invsee" -> {
                if (!(s instanceof Player p)) { pl.messages().send(s, "player-only"); return; }
                if (a.length < 2) { usage(s, "/kf invsee <joueur>"); return; }
                Player t = online(s, a[1]); if (t != null) p.openInventory(t.getInventory());
            }
            case "freeze", "unfreeze" -> {
                if (a.length < 2) { usage(s, "/kf " + sub + " <joueur>"); return; }
                Player t = online(s, a[1]); if (t == null) return;
                if (sub.equals("freeze")) { pl.frozen().add(t.getUniqueId()); pl.messages().send(t, "frozen-notice"); }
                else pl.frozen().remove(t.getUniqueId());
                pl.messages().send(s, sub, "player", t.getName());
            }
            default -> pl.messages().send(s, "unknown-sub");
        }
    }

    private void energyAdmin(CommandSender s, String[] a) {
        if (a.length < 4) { usage(s, "/kf energy <set|add|remove> <joueur> <n>"); return; }
        Player t = online(s, a[2]); if (t == null) return;
        int n;
        try { n = Integer.parseInt(a[3]); } catch (NumberFormatException e) { usage(s, "/kf energy <set|add|remove> <joueur> <n>"); return; }
        PlayerData d = pl.players().get(t);
        switch (a[1].toLowerCase(Locale.ROOT)) {
            case "set" -> pl.energy().set(t, d, n);
            case "add" -> pl.energy().set(t, d, d.energy + n);
            case "remove" -> pl.energy().set(t, d, d.energy - n);
            default -> { usage(s, "/kf energy <set|add|remove> <joueur> <n>"); return; }
        }
        pl.players().save(d);
        pl.messages().send(s, "energy-set", "player", t.getName(), "energy", String.valueOf(d.energy));
    }

    private void resetAll(CommandSender s, String[] a) throws java.sql.SQLException {
        if (a.length < 2 || !a[1].equalsIgnoreCase("confirm")) { pl.messages().send(s, "resetall-confirm"); return; }
        pl.database().deleteAll();
        for (Player p : Bukkit.getOnlinePlayers()) { pl.players().reset(p); pl.energy().refresh(p, pl.players().get(p)); }
        pl.messages().send(s, "resetall-done");
    }

    private void refreshAll() { for (Player p : Bukkit.getOnlinePlayers()) pl.energy().refresh(p, pl.players().get(p)); }

    private void top(CommandSender s) throws java.sql.SQLException {
        s.sendMessage(pl.messages().plain("top-title"));
        int rank = 1;
        for (PlayerData d : pl.database().top(10)) {
            s.sendMessage(pl.messages().plain("top-line", "rank", String.valueOf(rank++), "player", d.name,
                    "power", String.valueOf(d.power), "kills", String.valueOf(d.kills), "deaths", String.valueOf(d.deaths)));
        }
    }

    private void sendStats(CommandSender to, Player t) {
        PlayerData d = pl.players().get(t);
        to.sendMessage(pl.messages().get("stats", "player", t.getName(), "essence", d.essence == null ? "aucune" : d.essence.colored(),
                "level", String.valueOf(d.level), "energy", String.valueOf(d.energy), "kills", String.valueOf(d.kills),
                "deaths", String.valueOf(d.deaths), "power", String.valueOf(d.power)));
    }

    // ---------- /essence ----------
    private void essence(CommandSender s, String[] a) {
        if (!(s instanceof Player p)) { pl.messages().send(s, "player-only"); return; }
        if (!perm(s, "knightfall.essence")) return;
        String sub = a.length == 0 ? "menu" : a[0].toLowerCase(Locale.ROOT);
        PlayerData d = pl.players().get(p);
        switch (sub) {
            case "menu" -> pl.menu().open(p);
            case "stats" -> sendStats(p, p);
            case "info", "powers", "evolution" -> {
                if (d.essence == null) { pl.messages().send(p, "essence-none"); return; }
                ConfigurationSection c = pl.essences().getConfigurationSection(d.essence.name());
                p.sendMessage(pl.messages().get("stats", "player", p.getName(), "essence", d.essence.colored(), "level", String.valueOf(d.level),
                        "energy", String.valueOf(d.energy), "kills", String.valueOf(d.kills), "deaths", String.valueOf(d.deaths), "power", String.valueOf(d.power)));
                if (c != null && !sub.equals("evolution")) {
                    for (String k : new String[] {"passive", "active1", "active2", "ultimate"})
                        p.sendMessage(com.knightfall.smp.util.Messages.color("&7" + k + ": &f" + c.getString(k, "?")));
                }
            }
            default -> pl.messages().send(p, "unknown-sub");
        }
    }

    private void energy(CommandSender s) {
        if (!(s instanceof Player p)) { pl.messages().send(s, "player-only"); return; }
        if (!perm(s, "knightfall.essence")) return;
        pl.messages().send(p, "energy-show", "energy", String.valueOf(pl.players().get(p).energy), "max", String.valueOf(pl.energy().max()));
    }

    // ---------- autocomplétion ----------
    @Override
    public List<String> onTabComplete(CommandSender s, Command c, String alias, String[] a) {
        List<String> out = new ArrayList<>();
        String name = c.getName().toLowerCase(Locale.ROOT);
        if (name.equals("essence") && a.length == 1) out.addAll(List.of("info", "powers", "stats", "evolution"));
        else if (name.equals("knightfall")) {
            boolean admin = s.hasPermission("knightfall.admin");
            if (a.length == 1) { out.addAll(List.of("help", "top")); if (admin) out.addAll(ADMIN); }
            else if (admin) {
                String sub = a[0].toLowerCase(Locale.ROOT);
                if (a.length == 2 && sub.equals("energy")) out.addAll(List.of("set", "add", "remove"));
                else if (a.length == 2 && sub.equals("resetall")) out.add("confirm");
                else if (a.length == 2 && !sub.equals("reload") && !sub.equals("debug") && !sub.startsWith("toggle")) out.addAll(names());
                else if (a.length == 3 && sub.equals("energy")) out.addAll(names());
                else if (a.length == 3 && (sub.equals("give") || sub.equals("set")))
                    Arrays.stream(Essence.values()).forEach(e -> out.add(e.id()));
                else if (a.length == 3 && sub.equals("weapon"))
                    Arrays.stream(Legendary.values()).forEach(x -> out.add(x.id()));
            }
        }
        String last = a.length == 0 ? "" : a[a.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(x -> !x.toLowerCase(Locale.ROOT).startsWith(last));
        return out;
    }

    private List<String> names() { return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(); }
}
