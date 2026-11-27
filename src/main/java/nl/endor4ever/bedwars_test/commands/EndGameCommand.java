package nl.endor4ever.bedwars_test.commands;

import nl.endor4ever.bedwars_test.LobbyManager;
import nl.endor4ever.bedwars_test.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

/** /endgame - beëindigt het lopende potje zonder winnaar (handig in de testmodus). */
public class EndGameCommand implements CommandExecutor {
    private final LobbyManager lobbyManager;

    public EndGameCommand(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (lobbyManager.forceEnd()) {
            sender.sendMessage(Messages.success("Game ended."));
        } else {
            sender.sendMessage(Messages.error("There is no game running."));
        }
        return true;
    }
}
