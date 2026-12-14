package com.knightfall.smp.essence;

import org.bukkit.Particle;
import org.bukkit.Sound;

public enum Essence {
    FIRE("feu", "Feu", "&c", Particle.FLAME, Sound.ENTITY_BLAZE_SHOOT),
    ICE("glace", "Glace", "&b", Particle.SNOWFLAKE, Sound.BLOCK_GLASS_BREAK),
    LIGHTNING("foudre", "Foudre", "&e", Particle.ELECTRIC_SPARK, Sound.ENTITY_LIGHTNING_BOLT_THUNDER),
    NATURE("nature", "Nature", "&a", Particle.HAPPY_VILLAGER, Sound.BLOCK_GRASS_BREAK),
    SHADOW("ombre", "Ombre", "&5", Particle.SOUL_FIRE_FLAME, Sound.ENTITY_ENDERMAN_TELEPORT),
    WIND("vent", "Vent", "&3", Particle.CLOUD, Sound.ENTITY_PHANTOM_FLAP),
    ASTRAL("astral", "Astral", "&6", Particle.END_ROD, Sound.BLOCK_AMETHYST_BLOCK_CHIME),
    EARTH("terre", "Terre", "&6", Particle.WHITE_ASH, Sound.BLOCK_STONE_BREAK);

    private final String id, display, color;
    private final Particle particle;
    private final Sound sound;

    Essence(String id, String display, String color, Particle particle, Sound sound) {
        this.id = id; this.display = display; this.color = color; this.particle = particle; this.sound = sound;
    }

    public String id() { return id; }
    public String display() { return display; }
    public String colored() { return color + display; }
    public Particle particle() { return particle; }
    public Sound sound() { return sound; }
    /** Clé du modèle d'item dans le resource pack (assets/knightfall/items/essence_xxx.json). */
    public String modelKey() { return "essence_" + name().toLowerCase(); }

    public static Essence parse(String s) {
        if (s == null) return null;
        for (Essence e : values()) {
            if (e.name().equalsIgnoreCase(s) || e.id.equalsIgnoreCase(s)) return e;
        }
        return null;
    }
}
