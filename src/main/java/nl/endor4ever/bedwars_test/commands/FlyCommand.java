package nl.endor4ever.bedwars_test.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class FlyCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof org.bukkit.entity.Player) {
            org.bukkit.entity.Player player = (org.bukkit.entity.Player) sender;
            if (player.getAllowFlight()) {
                player.setAllowFlight(false);
                player.setFlying(false);
                player.sendMessage("Flight mode disabled.");
            } else {
                player.setAllowFlight(true);
                player.sendMessage("Flight mode enabled.");
            }
            return true;
        } else {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }
    }
}
