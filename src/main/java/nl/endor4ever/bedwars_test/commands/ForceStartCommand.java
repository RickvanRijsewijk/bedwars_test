package nl.endor4ever.bedwars_test.commands;

import nl.endor4ever.bedwars_test.GameTeam;
import nl.endor4ever.bedwars_test.LobbyManager;
import nl.endor4ever.bedwars_test.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * /forcestart              - start een normaal potje (minstens 2 spelers)
 * /forcestart solo [team]  - testmodus: werkt met 1 speler, eindigt pas met /endgame
 */
public class ForceStartCommand implements CommandExecutor, TabCompleter {
    private final LobbyManager lobbyManager;

    public ForceStartCommand(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player) {
            Player p = (Player) sender;
            if (!p.isOp() && !p.hasPermission("bedwars.forcestart")) {
                p.sendMessage(Messages.error("You don't have permission to use this command."));
                return true;
            }
        }

        LobbyManager.StartResult result;
        boolean solo = args.length > 0 && args[0].equalsIgnoreCase("solo");
        if (solo) {
            GameTeam team = null;
            if (args.length > 1) {
                team = GameTeam.byName(args[1]);
                if (team == null) {
                    sender.sendMessage(Messages.error("Unknown team '" + args[1]
                            + "'. Use Red, Blue, Green or Yellow."));
                    return true;
                }
            }
            result = lobbyManager.forceStartTest(team);
        } else {
            result = lobbyManager.forceStart();
        }

        switch (result) {
            case STARTED -> sender.sendMessage(Messages.success(solo ? "Test game started." : "Game force-started."));
            case ALREADY_RUNNING -> sender.sendMessage(Messages.error("A game is already running."));
            case NOT_ENOUGH_PLAYERS -> sender.sendMessage(Messages.error(solo
                    ? "There are no players in the lobby."
                    : "You need at least 2 players to start a game. Use /forcestart solo to test alone."));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> options = new ArrayList<>();
        if (args.length == 1) {
            options.add("solo");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("solo")) {
            for (GameTeam team : GameTeam.values()) options.add(team.displayName());
        }
        String typed = args[args.length - 1].toLowerCase();
        options.removeIf(option -> !option.toLowerCase().startsWith(typed));
        return options;
    }
}
