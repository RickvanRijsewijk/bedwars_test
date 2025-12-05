package nl.endor4ever.bedwars_test;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.entity.Player;
import org.bukkit.Location;

public class GameListener implements Listener {
    private final LobbyManager lobbyManager;

    public GameListener(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        String team = lobbyManager.getPlayerTeam(player);

        if (team != null && !lobbyManager.isBedDestroyed(team)) {
            Location teamSpawn = lobbyManager.getTeamSpawn(team);
            if (teamSpawn != null) {
                event.setRespawnLocation(teamSpawn);
            }
        } else if (team != null && lobbyManager.isBedDestroyed(team)) {
            player.setGameMode(org.bukkit.GameMode.SPECTATOR);
            player.sendMessage("Your bed is destroyed! You are now in spectator mode.");
        }
    }
}
