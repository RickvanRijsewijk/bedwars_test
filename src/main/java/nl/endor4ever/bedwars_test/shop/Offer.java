package nl.endor4ever.bedwars_test.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public record Offer(Material currency, int price) {

    public int owned(Player player) {
        int total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == currency) total += item.getAmount();
        }
        return total;
    }

    public boolean affordable(Player player) {
        return owned(player) >= price;
    }

    public void take(Player player) {
        player.getInventory().removeItem(new ItemStack(currency, price));
    }

    public Component describe() {
        return describe(price);
    }

    public Component describe(int amount) {
        return Component.text(amount + " " + currencyName(currency), currencyColor(currency));
    }

    public static String currencyName(Material material) {
        return switch (material) {
            case IRON_INGOT -> "Iron";
            case GOLD_INGOT -> "Gold";
            case DIAMOND -> "Diamond";
            case EMERALD -> "Emerald";
            default -> material.name();
        };
    }

    public static NamedTextColor currencyColor(Material material) {
        return switch (material) {
            case IRON_INGOT -> NamedTextColor.WHITE;
            case GOLD_INGOT -> NamedTextColor.GOLD;
            case DIAMOND -> NamedTextColor.AQUA;
            case EMERALD -> NamedTextColor.DARK_GREEN;
            default -> NamedTextColor.GRAY;
        };
    }
}
