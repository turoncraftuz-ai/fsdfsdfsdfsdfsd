package uz.turoncraft.cosmetics;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import uz.turoncraft.cosmetics.CosmeticManager.CosmeticType;

import java.util.List;

/**
 * Interactive Chest GUI for standalone TuronCraft Cosmetics.
 */
public class CosmeticsGUI implements Listener {

    private final TuronCraftCosmetics plugin;

    public CosmeticsGUI(TuronCraftCosmetics plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, plugin.getLang().get("gui.title"));

        ItemStack glass = createItem(Material.CYAN_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, glass);
        }

        CosmeticManager cm = plugin.getCosmeticManager();
        for (CosmeticType type : CosmeticType.values()) {
            boolean equipped = cm.isEquipped(player, type);
            boolean unlocked = cm.isUnlocked(player, type);
            String status = equipped
                ? plugin.getLang().get("gui.status-equipped")
                : unlocked
                    ? plugin.getLang().get("gui.status-unlocked")
                    : plugin.getLang().get("gui.status-locked");

            inv.setItem(type.getGuiSlot(), createItem(
                type.getIcon(),
                plugin.getLang().get(type.getNameKey()),
                List.of("§7" + plugin.getLang().get(type.getDescKey()), "", status)
            ));
        }

        inv.setItem(21, createItem(Material.MILK_BUCKET, plugin.getLang().get("gui.disable-all-button"), List.of()));
        inv.setItem(23, createItem(Material.BARRIER, plugin.getLang().get("gui.close-button"), List.of()));

        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!event.getView().getTitle().equals(plugin.getLang().get("gui.title"))) return;

        event.setCancelled(true);
        int slot = event.getRawSlot();
        if (slot == 21) {
            plugin.getCosmeticManager().disableAll(player);
            open(player);
            return;
        }
        if (slot == 23) {
            player.closeInventory();
            return;
        }
        CosmeticType clicked = CosmeticType.fromSlot(slot);
        if (clicked != null) {
            plugin.getCosmeticManager().toggleCosmetic(player, clicked);
            open(player);
        }
    }

    private ItemStack createItem(Material mat, String name, List<String> lore) {
        ItemStack stack = new ItemStack(mat);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (!lore.isEmpty()) {
                meta.setLore(lore);
            }
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
