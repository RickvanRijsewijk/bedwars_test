package nl.endor4ever.bedwars_test;

import nl.endor4ever.bedwars_test.commands.FlyCommand;
import nl.endor4ever.bedwars_test.commands.ForceStartCommand;
import nl.endor4ever.bedwars_test.commands.OPSwordCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class Bedwars_test extends JavaPlugin {
    private LobbyManager lobbyManager;

    @Override
    public void onEnable() {
        // Plugin startup logic
        GameConfig gameConfig = new GameConfig(this);
        lobbyManager = new LobbyManager(this, gameConfig);

        // This line registers your shop listener
        getServer().getPluginManager().registerEvents(new shop(this, gameConfig), this);

        getServer().getPluginManager().registerEvents(new LobbyListener(lobbyManager), this);
        getServer().getPluginManager().registerEvents(new BedListener(lobbyManager), this);
        getServer().getPluginManager().registerEvents(new GameListener(lobbyManager), this);
        getServer().getPluginManager().registerEvents(new BlockListener(lobbyManager), this);
        getLogger().info("Bedwars_test has been enabled!");
        getCommand("fly").setExecutor(new FlyCommand());
        getCommand("opsword").setExecutor(new OPSwordCommand());
        getCommand("forcestart").setExecutor(new ForceStartCommand(lobbyManager));

        getServer().setDefaultGameMode(org.bukkit.GameMode.ADVENTURE);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic: map terugzetten als er nog een potje bezig was
        if (lobbyManager != null) lobbyManager.shutdown();
    }
}