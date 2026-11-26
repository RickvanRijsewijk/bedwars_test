package nl.endor4ever.bedwars_test.commands;

import nl.endor4ever.bedwars_test.LobbyManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ForceStartCommand implements CommandExecutor {
    private final LobbyManager lobbyManager;

    public ForceStartCommand(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Only allow console, ops or those with permission
        if (sender instanceof Player) {
            Player p = (Player) sender;
            if (!p.isOp() && !p.hasPermission("bedwars.forcestart")) {
                p.sendMessage("You don't have permission to use this command.");
                return true;
            }
        }

        switch (lobbyManager.forceStart()) {
            case STARTED -> sender.sendMessage("Game force-started.");
            case ALREADY_RUNNING -> sender.sendMessage("A game is already running.");
            case NOT_ENOUGH_PLAYERS -> sender.sendMessage("You need at least 2 players to start a game.");
        }
        return true;
    }
}