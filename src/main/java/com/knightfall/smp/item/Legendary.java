package com.knightfall.smp.item;

import com.knightfall.smp.KnightfallPlugin;
import com.knightfall.smp.essence.Essence;
import com.knightfall.smp.util.Messages;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

/** Armes légendaires : une par essence. Le modèle vient du resource pack (knightfall:weapon_<id>). */
public enum Legendary {
    LAME_SOLAIRE("lame_solaire", "Lame Solaire", Material.NETHERITE_SWORD, Essence.FIRE, "Enflamme les ennemis touchés."),
    HACHE_BOREALE("hache_boreale", "Hache Boréale", Material.NETHERITE_AXE, Essence.ICE, "Givre la cible et la ralentit."),
    RAPIERE_FOUDROYANTE("rapiere_foudroyante", "Rapière Foudroyante", Material.DIAMOND_SWORD, Essence.LIGHTNING, "Frappes rapides, éclair au 3e coup."),
    FAUX_SYLVESTRE("faux_sylvestre", "Faux Sylvestre", Material.NETHERITE_HOE, Essence.NATURE, "Draine la vie et fait pousser des lianes."),
    LAME_DU_NEANT("lame_du_neant", "Lame du Néant", Material.NETHERITE_SWORD, Essence.SHADOW, "Dégâts doublés dans le dos."),
    LAME_ZEPHYR("lame_zephyr", "Lame Zéphyr", Material.GOLDEN_SWORD, Essence.WIND, "Allonge de frappe, projette l’ennemi."),
    SCEPTRE_STELLAIRE("sceptre_stellaire", "Sceptre Stellaire", Material.NETHERITE_SHOVEL, Essence.ASTRAL, "Invoque des comètes."),
    MARTEAU_TELLURIQUE("marteau_tellurique", "Marteau Tellurique", Material.MACE, Essence.EARTH, "Onde de choc au sol.");

    private final String id, display, effect;
    private final Material material;
    private final Essence essence;

    Legendary(String id, String display, Material material, Essence essence, String effect) {
        this.id = id; this.display = display; this.material = material; this.essence = essence; this.effect = effect;
    }

    public String id() { return id; }
    public String display() { return display; }

    public ItemStack create(KnightfallPlugin plugin) {
        ItemStack it = new ItemStack(material);
        ItemMeta m = it.getItemMeta();
        m.setItemModel(new NamespacedKey("knightfall", "weapon_" + id));
        m.displayName(Messages.color("&6&l" + display));
        m.lore(List.<Component>of(
                Messages.color("&6Arme légendaire"),
                Messages.color("&7Essence: " + essence.colored()),
                Messages.color("&8" + effect)));
        m.setUnbreakable(true);
        m.getPersistentDataContainer().set(new NamespacedKey(plugin, "legendary"), PersistentDataType.STRING, id);
        it.setItemMeta(m);
        return it;
    }

    public static Legendary parse(String s) {
        for (Legendary l : values()) if (l.id.equalsIgnoreCase(s)) return l;
        return null;
    }
}
