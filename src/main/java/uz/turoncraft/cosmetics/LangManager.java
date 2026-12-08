package uz.turoncraft.cosmetics;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Loads Uzbek (Latin) player-facing messages from lang.yml.
 */
public class LangManager {

    private final TuronCraftCosmetics plugin;
    private FileConfiguration langConfig;

    public LangManager(TuronCraftCosmetics plugin) {
        this.plugin = plugin;
    }

    public void load() {
        File langFile = new File(plugin.getDataFolder(), "lang.yml");
        if (!langFile.exists()) {
            plugin.saveResource("lang.yml", false);
        }
        langConfig = YamlConfiguration.loadConfiguration(langFile);

        InputStream defaultStream = plugin.getResource("lang.yml");
        if (defaultStream != null) {
            YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                new InputStreamReader(defaultStream, StandardCharsets.UTF_8)
            );
            langConfig.setDefaults(defaults);
        }
    }

    public String get(String key) {
        String raw = langConfig.getString(key);
        if (raw == null) {
            return color("&c[Xabar topilmadi: " + key + "]");
        }
        return color(raw);
    }

    public String get(String key, Map<String, String> placeholders) {
        String message = get(key);
        if (placeholders != null) {
            for (var entry : placeholders.entrySet()) {
                message = message.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }
        return message;
    }

    public List<String> getList(String key) {
        List<String> list = langConfig.getStringList(key);
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(this::color).collect(Collectors.toList());
    }

    public void send(CommandSender target, String key) {
        target.sendMessage(get(key));
    }

    public void send(CommandSender target, String key, Map<String, String> placeholders) {
        target.sendMessage(get(key, placeholders));
    }

    public String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text.replace('§', '&'));
    }
}
