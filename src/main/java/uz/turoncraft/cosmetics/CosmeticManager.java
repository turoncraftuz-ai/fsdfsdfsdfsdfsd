package uz.turoncraft.cosmetics;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Standalone manager for all New Year cosmetics, persistent unlocks, and particle rendering.
 */
public class CosmeticManager implements Listener {

    public enum CosmeticCategory {
        TRAIL, HAT, JOIN_EFFECT
    }

    public enum CosmeticType {
        SNOW_AURA(10, CosmeticCategory.TRAIL, Material.SNOWBALL, "cosmetics.snow-aura.name", "cosmetics.snow-aura.desc"),
        FIREWORK_TRAIL(11, CosmeticCategory.TRAIL, Material.BLAZE_POWDER, "cosmetics.firework-trail.name", "cosmetics.firework-trail.desc"),
        AURORA_RING(12, CosmeticCategory.TRAIL, Material.PRISMARINE_CRYSTALS, "cosmetics.aurora-ring.name", "cosmetics.aurora-ring.desc"),
        SANTA_HAT(13, CosmeticCategory.HAT, Material.LEATHER_HELMET, "cosmetics.santa-hat.name", "cosmetics.santa-hat.desc"),
        TREE_CROWN(14, CosmeticCategory.HAT, Material.SPRUCE_SAPLING, "cosmetics.tree-crown.name", "cosmetics.tree-crown.desc"),
        SNOWMAN_HEAD(15, CosmeticCategory.HAT, Material.CARVED_PUMPKIN, "cosmetics.snowman-head.name", "cosmetics.snowman-head.desc"),
        FESTIVE_ROCKET(16, CosmeticCategory.JOIN_EFFECT, Material.FIREWORK_ROCKET, "cosmetics.festive-rocket.name", "cosmetics.festive-rocket.desc");

        private final int guiSlot;
        private final CosmeticCategory category;
        private final Material icon;
        private final String nameKey;
        private final String descKey;

        CosmeticType(int guiSlot, CosmeticCategory category, Material icon, String nameKey, String descKey) {
            this.guiSlot = guiSlot;
            this.category = category;
            this.icon = icon;
            this.nameKey = nameKey;
            this.descKey = descKey;
        }

        public int getGuiSlot() { return guiSlot; }
        public CosmeticCategory getCategory() { return category; }
        public Material getIcon() { return icon; }
        public String getNameKey() { return nameKey; }
        public String getDescKey() { return descKey; }

        public static CosmeticType fromSlot(int slot) {
            for (CosmeticType t : values()) {
                if (t.guiSlot == slot) return t;
            }
            return null;
        }

        public static CosmeticType fromId(String id) {
            for (CosmeticType t : values()) {
                if (t.name().equalsIgnoreCase(id)) return t;
            }
            return null;
        }
    }

    private final TuronCraftCosmetics plugin;
    private final NamespacedKey hatKey;
    private final File dataFile;
    private final FileConfiguration dataConfig;
    private final Map<UUID, Set<CosmeticType>> unlocked = new HashMap<>();
    private final Map<UUID, CosmeticType> activeTrail = new HashMap<>();
    private final Map<UUID, CosmeticType> activeHat = new HashMap<>();
    private final Map<UUID, CosmeticType> activeJoin = new HashMap<>();
    private BukkitTask particleTask;
    private double angle = 0.0;

    public CosmeticManager(TuronCraftCosmetics plugin) {
        this.plugin = plugin;
        this.hatKey = new NamespacedKey(plugin, "turoncraft_cosmetics_hat");
        this.dataFile = new File(plugin.getDataFolder(), "unlocks.yml");
        this.dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        loadUnlocks();
    }

    private void loadUnlocks() {
        for (String uuidStr : dataConfig.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                Set<CosmeticType> set = EnumSet.noneOf(CosmeticType.class);
                for (String key : dataConfig.getStringList(uuidStr)) {
                    CosmeticType t = CosmeticType.fromId(key);
                    if (t != null) set.add(t);
                }
                unlocked.put(uuid, set);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    private void saveUnlocks(UUID uuid) {
        Set<CosmeticType> set = unlocked.getOrDefault(uuid, EnumSet.noneOf(CosmeticType.class));
        dataConfig.set(uuid.toString(), set.stream().map(Enum::name).toList());
        try {
            dataConfig.save(dataFile);
        } catch (IOException ignored) {}
    }

    public boolean isUnlocked(Player player, CosmeticType type) {
        if (player.hasPermission("turoncraft.cosmetics.all") ||
            player.hasPermission("turoncraft.cosmetics." + type.name().toLowerCase())) {
            return true;
        }
        List<String> freeList = plugin.getConfig().getStringList("free-for-all");
        if (freeList.stream().anyMatch(s -> s.equalsIgnoreCase(type.name()))) {
            return true;
        }
        return unlocked.getOrDefault(player.getUniqueId(), EnumSet.noneOf(CosmeticType.class)).contains(type);
    }

    public void grantCosmetic(Player player, CosmeticType type) {
        unlocked.computeIfAbsent(player.getUniqueId(), k -> EnumSet.noneOf(CosmeticType.class)).add(type);
        saveUnlocks(player.getUniqueId());
        plugin.getLang().send(player, "messages.granted-player", Map.of(
            "cosmetic", plugin.getLang().get(type.getNameKey())
        ));
    }

    public boolean isEquipped(Player player, CosmeticType type) {
        UUID id = player.getUniqueId();
        return switch (type.getCategory()) {
            case TRAIL -> activeTrail.get(id) == type;
            case HAT -> activeHat.get(id) == type;
            case JOIN_EFFECT -> activeJoin.get(id) == type;
        };
    }

    public void toggleCosmetic(Player player, CosmeticType type) {
        String name = plugin.getLang().get(type.getNameKey());
        if (!isUnlocked(player, type)) {
            plugin.getLang().send(player, "errors.cosmetic-locked", Map.of("cosmetic", name));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }

        if (isEquipped(player, type)) {
            unequip(player, type);
        } else {
            equip(player, type);
        }
    }

    private void equip(Player player, CosmeticType type) {
        UUID id = player.getUniqueId();
        String name = plugin.getLang().get(type.getNameKey());

        switch (type.getCategory()) {
            case TRAIL -> activeTrail.put(id, type);
            case JOIN_EFFECT -> activeJoin.put(id, type);
            case HAT -> {
                ItemStack helmet = player.getInventory().getHelmet();
                if (helmet != null && !isCosmeticHat(helmet)) {
                    plugin.getLang().send(player, "errors.helmet-occupied");
                    return;
                }
                activeHat.put(id, type);
                player.getInventory().setHelmet(buildHatItem(type));
            }
        }
        plugin.getLang().send(player, "messages.equipped", Map.of("cosmetic", name));
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_LEATHER, 1.0f, 1.2f);
    }

    private void unequip(Player player, CosmeticType type) {
        UUID id = player.getUniqueId();
        String name = plugin.getLang().get(type.getNameKey());
        switch (type.getCategory()) {
            case TRAIL -> activeTrail.remove(id);
            case JOIN_EFFECT -> activeJoin.remove(id);
            case HAT -> {
                activeHat.remove(id);
                removeCosmeticHat(player);
            }
        }
        plugin.getLang().send(player, "messages.unequipped", Map.of("cosmetic", name));
    }

    public void disableAll(Player player) {
        UUID id = player.getUniqueId();
        activeTrail.remove(id);
        activeHat.remove(id);
        activeJoin.remove(id);
        removeCosmeticHat(player);
        plugin.getLang().send(player, "messages.disabled-all");
    }

    public void startParticleTask() {
        int interval = Math.max(2, plugin.getConfig().getInt("particles.tick-interval", 4));
        particleTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            angle += Math.PI / 8.0;
            for (Player player : Bukkit.getOnlinePlayers()) {
                CosmeticType trail = activeTrail.get(player.getUniqueId());
                if (trail == null) continue;
                Location loc = player.getLocation();
                switch (trail) {
                    case SNOW_AURA -> {
                        double x = Math.cos(angle) * 0.85;
                        double z = Math.sin(angle) * 0.85;
                        player.getWorld().spawnParticle(Particle.SNOWFLAKE, loc.clone().add(x, 1.1, z), 2, 0.1, 0.2, 0.1, 0.01);
                    }
                    case FIREWORK_TRAIL ->
                        player.getWorld().spawnParticle(Particle.FIREWORK, loc.clone().add(0, 0.25, 0), 3, 0.25, 0.1, 0.25, 0.02);
                    case AURORA_RING -> {
                        Particle.DustOptions dust = new Particle.DustOptions(Color.fromRGB(56, 189, 248), 1.15f);
                        for (int i = 0; i < 6; i++) {
                            double theta = angle + (i * Math.PI / 3.0);
                            double x = Math.cos(theta) * 0.9;
                            double z = Math.sin(theta) * 0.9;
                            player.getWorld().spawnParticle(Particle.DUST, loc.clone().add(x, 0.15, z), 1, dust);
                        }
                    }
                    default -> {}
                }
            }
        }, 10L, interval);
    }

    public void stop() {
        if (particleTask != null) {
            particleTask.cancel();
            particleTask = null;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            removeCosmeticHat(player);
        }
    }

    private ItemStack buildHatItem(CosmeticType type) {
        ItemStack stack = new ItemStack(type.getIcon());
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.getLang().get(type.getNameKey()));
            meta.getPersistentDataContainer().set(hatKey, PersistentDataType.BYTE, (byte) 1);
            if (meta instanceof LeatherArmorMeta leatherMeta) {
                leatherMeta.setColor(type == CosmeticType.SANTA_HAT ? Color.RED : Color.fromRGB(22, 163, 74));
            }
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private boolean isCosmeticHat(ItemStack item) {
        return item != null && item.hasItemMeta() &&
            item.getItemMeta().getPersistentDataContainer().has(hatKey, PersistentDataType.BYTE);
    }

    private void removeCosmeticHat(Player player) {
        if (isCosmeticHat(player.getInventory().getHelmet())) {
            player.getInventory().setHelmet(null);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (activeJoin.get(player.getUniqueId()) == CosmeticType.FESTIVE_ROCKET) {
            Firework fw = player.getWorld().spawn(player.getLocation().add(0, 1.5, 0), Firework.class);
            FireworkMeta meta = fw.getFireworkMeta();
            meta.addEffect(FireworkEffect.builder()
                .withColor(Color.AQUA, Color.RED, Color.WHITE)
                .with(FireworkEffect.Type.BURST)
                .trail(true)
                .build());
            meta.setPower(1);
            fw.setFireworkMeta(meta);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        removeCosmeticHat(event.getPlayer());
    }

    @EventHandler
    public void onHelmetClick(InventoryClickEvent event) {
        if (event.getSlotType() == InventoryType.SlotType.ARMOR && isCosmeticHat(event.getCurrentItem())) {
            event.setCancelled(true);
        }
    }
}
