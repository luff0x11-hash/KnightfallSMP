package com.knightfall.smp.essence;

import com.knightfall.smp.KnightfallPlugin;
import com.knightfall.smp.data.PlayerData;
import com.knightfall.smp.util.Messages;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** GUI de sélection / d'information des essences. Tous les clics sont annulés (aucune duplication possible). */
public final class EssenceMenu implements Listener {
    private static final int[] SLOTS = {10, 12, 14, 16, 19, 21, 23, 25};
    private final KnightfallPlugin plugin;

    private static final class Holder implements InventoryHolder {
        private Inventory inv;
        @Override public Inventory getInventory() { return inv; }
    }

    public EssenceMenu(KnightfallPlugin plugin) { this.plugin = plugin; }

    public void open(Player p) {
        Holder h = new Holder();
        h.inv = Bukkit.createInventory(h, 36, Messages.color("&5&lKNIGHTFALL &8- &fEssences"));
        Essence[] all = Essence.values();
        for (int i = 0; i < all.length; i++) h.inv.setItem(SLOTS[i], icon(all[i]));
        p.openInventory(h.inv);
    }

    private ItemStack icon(Essence e) {
        ItemStack it = new ItemStack(Material.NETHER_STAR);
        ItemMeta m = it.getItemMeta();
        m.setItemModel(new NamespacedKey("knightfall", e.modelKey()));
        m.displayName(Messages.color(e.colored()));
        ConfigurationSection s = plugin.essences().getConfigurationSection(e.name());
        List<Component> lore = new ArrayList<>();
        if (s != null) {
            lore.add(Messages.color("&7" + s.getString("description", "")));
            lore.add(Messages.color("&fPassif: &e" + s.getString("passive", "?")));
            lore.add(Messages.color("&fActif 1: &e" + s.getString("active1", "?")));
            lore.add(Messages.color("&fActif 2: &e" + s.getString("active2", "?")));
            lore.add(Messages.color("&fUltime: &d" + s.getString("ultimate", "?")));
        }
        lore.add(Messages.color("&8Clic pour choisir"));
        m.lore(lore);
        it.setItemMeta(m);
        return it;
    }

    @EventHandler
    public void onClick(InventoryClickEvent ev) {
        if (!(ev.getView().getTopInventory().getHolder() instanceof Holder)) return;
        ev.setCancelled(true);
        if (!(ev.getWhoClicked() instanceof Player p) || ev.getClickedInventory() != ev.getView().getTopInventory()) return;
        for (int i = 0; i < SLOTS.length; i++) {
            if (SLOTS[i] != ev.getSlot()) continue;
            PlayerData d = plugin.players().get(p);
            if (!plugin.getConfig().getBoolean("essence.self-select", true) && !p.hasPermission("knightfall.admin")) {
                plugin.messages().send(p, "essence-locked");
            } else if (d.essence != null && !p.hasPermission("knightfall.bypass")) {
                plugin.messages().send(p, "essence-already");
            } else {
                grant(p, d, Essence.values()[i]);
                p.closeInventory();
            }
            return;
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent ev) {
        if (ev.getView().getTopInventory().getHolder() instanceof Holder) ev.setCancelled(true);
    }

    /** Attribue une essence (niveau 1) avec effets visuels et sonores. */
    public void grant(Player p, PlayerData d, Essence e) {
        d.essence = e;
        d.level = 1;
        plugin.players().save(d);
        p.getWorld().spawnParticle(e.particle(), p.getLocation().add(0, 1, 0), 40, 0.5, 0.8, 0.5, 0.05);
        p.playSound(p.getLocation(), e.sound(), 1f, 1f);
        plugin.messages().send(p, "essence-received", "essence", e.colored());
    }
}
