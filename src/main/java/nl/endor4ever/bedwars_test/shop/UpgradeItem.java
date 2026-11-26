package nl.endor4ever.bedwars_test.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import nl.endor4ever.bedwars_test.TeamUpgrades;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public record UpgradeItem(TeamUpgrades.Type type) implements ShopItem {
    private static final String[] NUMERALS = {"I", "II", "III", "IV", "V"};

    @Override
    public Component name(ShopContext context) {
        int level = currentLevel(context);
        String suffix = level >= type.maxLevel() ? " (max)" : " " + NUMERALS[level];
        return Component.text(type.displayName() + suffix, NamedTextColor.AQUA);
    }

    @Override
    public ItemStack icon(ShopContext context) {
        return new ItemStack(type.icon());
    }

    @Override
    public Offer offer(ShopContext context) {
        int level = currentLevel(context);
        if (level >= type.maxLevel()) return null;
        return new Offer(Material.DIAMOND, type.costForLevel(level));
    }

    @Override
    public void deliver(ShopContext context) {
        context.game().purchaseUpgrade(context.team(), type, context.player());
    }

    private int currentLevel(ShopContext context) {
        return context.game().getUpgrades().level(context.team(), type);
    }
}
