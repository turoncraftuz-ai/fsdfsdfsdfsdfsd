package uz.turoncraft.cosmetics;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import uz.turoncraft.cosmetics.CosmeticManager.CosmeticType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Command executor & tab completer for /kosmetika.
 */
public class CosmeticCommand implements CommandExecutor, TabCompleter {

    private final TuronCraftCosmetics plugin;

    public CosmeticCommand(TuronCraftCosmetics plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                plugin.getLang().send(sender, "errors.player-only");
                return true;
            }
            plugin.getCosmeticsGUI().open(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "yordam" -> {
                for (String line : plugin.getLang().getList("messages.help-lines")) {
                    sender.sendMessage(line);
                }
                return true;
            }
            case "yechish" -> {
                if (!(sender instanceof Player player)) {
                    plugin.getLang().send(sender, "errors.player-only");
                    return true;
                }
                plugin.getCosmeticManager().disableAll(player);
                return true;
            }
            case "qaytayuklash" -> {
                if (!sender.hasPermission("turoncraft.cosmetics.admin")) {
                    plugin.getLang().send(sender, "errors.no-permission");
                    return true;
                }
                plugin.reloadPlugin();
                plugin.getLang().send(sender, "messages.reloaded");
                return true;
            }
            case "ber" -> {
                if (!sender.hasPermission("turoncraft.cosmetics.admin")) {
                    plugin.getLang().send(sender, "errors.no-permission");
                    return true;
                }
                if (args.length < 3) {
                    plugin.getLang().send(sender, "errors.usage-grant");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    plugin.getLang().send(sender, "errors.player-not-found", Map.of("player", args[1]));
                    return true;
                }
                if (args[2].equalsIgnoreCase("hammasi")) {
                    for (CosmeticType type : CosmeticType.values()) {
                        plugin.getCosmeticManager().grantCosmetic(target, type);
                    }
                    plugin.getLang().send(sender, "messages.granted-admin", Map.of(
                        "player", target.getName(),
                        "cosmetic", "Barcha kosmetikalar"
                    ));
                    return true;
                }
                CosmeticType type = CosmeticType.fromId(args[2]);
                if (type == null) {
                    String allIds = Arrays.stream(CosmeticType.values())
                        .map(Enum::name)
                        .collect(Collectors.joining(", "));
                    plugin.getLang().send(sender, "errors.invalid-cosmetic", Map.of("list", allIds));
                    return true;
                }
                plugin.getCosmeticManager().grantCosmetic(target, type);
                plugin.getLang().send(sender, "messages.granted-admin", Map.of(
                    "player", target.getName(),
                    "cosmetic", plugin.getLang().get(type.getNameKey())
                ));
                return true;
            }
            default -> {
                for (String line : plugin.getLang().getList("messages.help-lines")) {
                    sender.sendMessage(line);
                }
                return true;
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> subs = new ArrayList<>(List.of("yechish", "yordam"));
            if (sender.hasPermission("turoncraft.cosmetics.admin")) {
                subs.add("ber");
                subs.add("qaytayuklash");
            }
            return subs.stream().filter(s -> s.startsWith(args[0].toLowerCase())).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("ber") && sender.hasPermission("turoncraft.cosmetics.admin")) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("ber") && sender.hasPermission("turoncraft.cosmetics.admin")) {
            List<String> ids = new ArrayList<>(Arrays.stream(CosmeticType.values()).map(Enum::name).toList());
            ids.add("hammasi");
            return ids.stream().filter(s -> s.toLowerCase().startsWith(args[2].toLowerCase())).toList();
        }
        return Collections.emptyList();
    }
}
