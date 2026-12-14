package com.knightfall.smp.util;

import com.knightfall.smp.KnightfallPlugin;
import java.io.File;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

public final class Messages {
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();
    private final KnightfallPlugin plugin;
    private YamlConfiguration cfg;

    public Messages(KnightfallPlugin plugin) { this.plugin = plugin; reload(); }

    public void reload() { cfg = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml")); }

    public static Component color(String s) {
        return LEGACY.deserialize(s).decoration(TextDecoration.ITALIC, false);
    }

    public String raw(String key, String... kv) {
        String s = cfg.getString(key, "&c[message manquant: " + key + "]");
        for (int i = 0; i + 1 < kv.length; i += 2) s = s.replace("{" + kv[i] + "}", kv[i + 1]);
        return s;
    }

    public Component get(String key, String... kv) { return color(cfg.getString("prefix", "") + raw(key, kv)); }

    public Component plain(String key, String... kv) { return color(raw(key, kv)); }

    public void send(CommandSender to, String key, String... kv) { to.sendMessage(get(key, kv)); }

    public List<String> list(String key) { return cfg.getStringList(key); }
}
