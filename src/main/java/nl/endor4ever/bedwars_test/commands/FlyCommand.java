package nl.endor4ever.bedwars_test.commands;

import nl.endor4ever.bedwars_test.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class FlyCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Messages.error("This command can only be used by players."));
            return true;
        }

        if (player.getAllowFlight()) {
            player.setAllowFlight(false);
            player.setFlying(false);
            player.sendMessage(Messages.success("Flight mode disabled."));
        } else {
            player.setAllowFlight(true);
            player.sendMessage(Messages.success("Flight mode enabled."));
        }
        return true;
    }
}
