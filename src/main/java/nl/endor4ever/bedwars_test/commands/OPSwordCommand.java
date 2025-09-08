package nl.endor4ever.bedwars_test.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class OPSwordCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof org.bukkit.entity.Player) {
            org.bukkit.entity.Player player = (org.bukkit.entity.Player) sender;
            if (player.isOp()) {
                org.bukkit.inventory.ItemStack sword = new org.bukkit.inventory.ItemStack(org.bukkit.Material.DIAMOND_SWORD);
                org.bukkit.inventory.meta.ItemMeta meta = sword.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName("§b§lOP Sword");
                    java.util.List<String> lore = new java.util.ArrayList<>();
                    lore.add("§7A sword with OP powers!");
                    meta.setLore(lore);
                    sword.setItemMeta(meta);
                }
                player.getInventory().addItem(sword);
                player.sendMessage("You have been given an OP Sword!");
            } else {
                player.sendMessage("You must be an operator to use this command.");
            }
            return true;
        } else {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }
    }
}
