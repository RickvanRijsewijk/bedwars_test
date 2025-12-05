package nl.endor4ever.bedwars_test;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.entity.Player;
import org.bukkit.Location;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class GameListener implements Listener {
    private final LobbyManager lobbyManager;

    public GameListener(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        String team = lobbyManager.getPlayerTeam(player);


        if (team != null) {
            if (!lobbyManager.isBedDestroyed(team)) {
                Location teamSpawn = lobbyManager.getTeamSpawn(team);
                if (teamSpawn != null) {
                    event.setRespawnLocation(teamSpawn);
                }
            } else {

                event.setRespawnLocation(player.getWorld().getSpawnLocation());
                player.setGameMode(org.bukkit.GameMode.SPECTATOR);
                setSpectatorCollision(player);
                player.sendMessage("Your bed is destroyed! You are now a spectator until the game ends.");
            }
        } else if (team != null && lobbyManager.isBedDestroyed(team)) {
            player.setGameMode(org.bukkit.GameMode.SPECTATOR);
            player.sendMessage("Your bed is destroyed! You are now in spectator mode.");
        }
    }

    public void setSpectatorCollision(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Team team = scoreboard.getTeam("spectators");
        if (team == null) {
            team = scoreboard.registerNewTeam("spectators");
            team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
        }
        team.addEntry(player.getName());
    }
}
