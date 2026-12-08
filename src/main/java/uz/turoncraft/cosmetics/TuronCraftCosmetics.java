package uz.turoncraft.cosmetics;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Standalone New Year Cosmetics plugin for TuronCraft (Java 21, Paper/Spigot 1.21+).
 */
public final class TuronCraftCosmetics extends JavaPlugin {

    private LangManager langManager;
    private CosmeticManager cosmeticManager;
    private CosmeticsGUI cosmeticsGUI;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.langManager = new LangManager(this);
        this.langManager.load();

        this.cosmeticManager = new CosmeticManager(this);
        this.cosmeticsGUI = new CosmeticsGUI(this);

        Bukkit.getPluginManager().registerEvents(this.cosmeticManager, this);
        Bukkit.getPluginManager().registerEvents(this.cosmeticsGUI, this);

        CosmeticCommand commandHandler = new CosmeticCommand(this);
        PluginCommand cmd = getCommand("kosmetika");
        if (cmd != null) {
            cmd.setExecutor(commandHandler);
            cmd.setTabCompleter(commandHandler);
        }

        this.cosmeticManager.startParticleTask();
        getLogger().info("TuronCraftCosmetics enabled (Java 21, default lang: uz_latn).");
    }

    @Override
    public void onDisable() {
        if (this.cosmeticManager != null) {
            this.cosmeticManager.stop();
        }
        getLogger().info("TuronCraftCosmetics disabled.");
    }

    public void reloadPlugin() {
        reloadConfig();
        langManager.load();
    }

    public LangManager getLang() {
        return langManager;
    }

    public CosmeticManager getCosmeticManager() {
        return cosmeticManager;
    }

    public CosmeticsGUI getCosmeticsGUI() {
        return cosmeticsGUI;
    }
}
