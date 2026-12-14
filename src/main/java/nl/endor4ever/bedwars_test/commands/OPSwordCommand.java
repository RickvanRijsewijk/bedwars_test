package nl.endor4ever.bedwars_test.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.endor4ever.bedwars_test.Messages;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class OPSwordCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Messages.error("This command can only be used by players."));
            return true;
        }
        if (!player.isOp()) {
            player.sendMessage(Messages.error("You must be an operator to use this command."));
            return true;
        }

        player.getInventory().addItem(createOpSword());
        player.sendMessage(Messages.success("You have been given an OP Sword!"));
        return true;
    }

    private static ItemStack createOpSword() {
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = sword.getItemMeta();
        if (meta == null) return sword;

        meta.displayName(Component.text("OP Sword", NamedTextColor.AQUA, TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(Component.text("A sword with OP powers!", NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false)));

        // Hoger dan het normale maximum, daarom ignoreLevelRestriction = true
        meta.addEnchant(Enchantment.SHARPNESS, 10, true);
        meta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
        meta.addEnchant(Enchantment.KNOCKBACK, 2, true);
        meta.addEnchant(Enchantment.LOOTING, 3, true);
        meta.setUnbreakable(true);

        sword.setItemMeta(meta);
        return sword;
    }
}
