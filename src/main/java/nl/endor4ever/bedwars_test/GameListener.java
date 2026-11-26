package nl.endor4ever.bedwars_test;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class GameListener implements Listener {
    private final LobbyManager lobbyManager;

    public GameListener(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        Player player = event.getEntity();
        String team = lobbyManager.getPlayerTeam(player);

        // Dood zonder bed = definitief uit, ook als de speler niet op "respawn" klikt
        if (team != null && lobbyManager.isBedDestroyed(team)) {
            lobbyManager.eliminate(player);
            Bukkit.getServer().broadcast(net.kyori.adventure.text.Component.text(
                    player.getName() + " has been eliminated!", net.kyori.adventure.text.format.NamedTextColor.RED));
            lobbyManager.scheduleWinCheck();
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        String team = lobbyManager.getPlayerTeam(player);
        if (team == null || !lobbyManager.isGameRunning()) return;

        if (!lobbyManager.isBedDestroyed(team) && !lobbyManager.isEliminated(player)) {
            Location teamSpawn = lobbyManager.getTeamSpawn(team);
            if (teamSpawn != null) {
                event.setRespawnLocation(teamSpawn);
            }
        } else {
            event.setRespawnLocation(player.getWorld().getSpawnLocation());
            player.setGameMode(GameMode.SPECTATOR);
            lobbyManager.setSpectatorCollision(player);
            player.sendMessage("Your bed is destroyed! You are now a spectator until the game ends.");
            lobbyManager.scheduleWinCheck();
        }
    }
}
