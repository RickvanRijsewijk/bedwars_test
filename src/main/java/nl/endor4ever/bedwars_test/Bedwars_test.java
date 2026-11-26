package nl.endor4ever.bedwars_test;

import nl.endor4ever.bedwars_test.commands.FlyCommand;
import nl.endor4ever.bedwars_test.commands.ForceStartCommand;
import nl.endor4ever.bedwars_test.commands.OPSwordCommand;
import nl.endor4ever.bedwars_test.shop.ShopListener;
import org.bukkit.GameMode;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class Bedwars_test extends JavaPlugin {
    private LobbyManager lobbyManager;

    @Override
    public void onEnable() {
        GameConfig gameConfig = new GameConfig(this);
        lobbyManager = new LobbyManager(this, gameConfig);
        lobbyManager.getShopManager().removeShopkeepers();

        PluginManager pluginManager = getServer().getPluginManager();
        pluginManager.registerEvents(new ShopListener(lobbyManager), this);
        pluginManager.registerEvents(new LobbyListener(lobbyManager), this);
        pluginManager.registerEvents(new BedListener(lobbyManager), this);
        pluginManager.registerEvents(new GameListener(lobbyManager), this);
        pluginManager.registerEvents(new BlockListener(lobbyManager), this);

        getCommand("fly").setExecutor(new FlyCommand());
        getCommand("opsword").setExecutor(new OPSwordCommand());
        getCommand("forcestart").setExecutor(new ForceStartCommand(lobbyManager));

        getServer().setDefaultGameMode(GameMode.ADVENTURE);
        getLogger().info("Bedwars_test has been enabled!");
    }

    @Override
    public void onDisable() {
        if (lobbyManager != null) lobbyManager.shutdown();
    }
}
