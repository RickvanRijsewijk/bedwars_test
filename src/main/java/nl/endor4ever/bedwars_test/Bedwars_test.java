package nl.endor4ever.bedwars_test;

import nl.endor4ever.bedwars_test.commands.EndGameCommand;
import nl.endor4ever.bedwars_test.commands.FlyCommand;
import nl.endor4ever.bedwars_test.commands.ForceStartCommand;
import nl.endor4ever.bedwars_test.commands.OPSwordCommand;
import nl.endor4ever.bedwars_test.shop.ShopListener;
import org.bukkit.GameMode;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class Bedwars_test extends JavaPlugin {
    private static final int CONFIG_VERSION = 2;

    private LobbyManager lobbyManager;

    @Override
    public void onEnable() {
        replaceOutdatedConfig();
        GameConfig gameConfig = new GameConfig(this);
        lobbyManager = new LobbyManager(this, gameConfig);
        lobbyManager.getShopManager().removeShopkeepers();

        PluginManager pluginManager = getServer().getPluginManager();
        pluginManager.registerEvents(new ShopListener(lobbyManager), this);
        pluginManager.registerEvents(new LobbyListener(lobbyManager), this);
        pluginManager.registerEvents(new BedListener(lobbyManager), this);
        pluginManager.registerEvents(new GameListener(lobbyManager), this);
        pluginManager.registerEvents(new BlockListener(lobbyManager), this);
        pluginManager.registerEvents(new AdvancementListener(), this);

        getCommand("fly").setExecutor(new FlyCommand());
        getCommand("opsword").setExecutor(new OPSwordCommand());
        ForceStartCommand forceStartCommand = new ForceStartCommand(lobbyManager);
        getCommand("forcestart").setExecutor(forceStartCommand);
        getCommand("forcestart").setTabCompleter(forceStartCommand);
        getCommand("endgame").setExecutor(new EndGameCommand(lobbyManager));

        getServer().setDefaultGameMode(GameMode.ADVENTURE);
        getLogger().info("Bedwars_test has been enabled!");
    }

    private void replaceOutdatedConfig() {
        File config = new File(getDataFolder(), "config.yml");
        if (!config.exists()) return;
        if (YamlConfiguration.loadConfiguration(config).getInt("config-version", 1) >= CONFIG_VERSION) return;

        File backup = new File(getDataFolder(), "config-old.yml");
        if (backup.exists() && !backup.delete()) {
            getLogger().warning("Outdated config.yml found, but config-old.yml could not be replaced. Delete config.yml manually.");
            return;
        }
        if (config.renameTo(backup)) {
            getLogger().warning("Outdated config.yml moved to config-old.yml; a new config.yml has been created.");
        } else {
            getLogger().warning("Outdated config.yml found, but it could not be moved. Delete config.yml manually.");
        }
    }

    @Override
    public void onDisable() {
        if (lobbyManager != null) lobbyManager.shutdown();
    }
}
