package nl.endor4ever.bedwars_test.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import nl.endor4ever.bedwars_test.GameTeam;
import nl.endor4ever.bedwars_test.PlayerKit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.function.Function;

public record ProductItem(String displayName, Function<GameTeam, ItemStack> product, Offer price) implements ShopItem {

    public static ProductItem of(String displayName, Material material, int amount, Material currency, int price) {
        return new ProductItem(displayName, team -> create(material, amount), new Offer(currency, price));
    }

    public static ItemStack create(Material material, int amount) {
        ItemStack item = new ItemStack(material, amount);
        return material.getMaxDurability() > 0 ? PlayerKit.unbreakable(item) : item;
    }

    @Override
    public Component name(ShopContext context) {
        return Component.text(displayName, NamedTextColor.WHITE);
    }

    @Override
    public ItemStack icon(ShopContext context) {
        return product.apply(context.team());
    }

    @Override
    public Offer offer(ShopContext context) {
        return price;
    }

    @Override
    public void deliver(ShopContext context) {
        PlayerKit.give(context.player(), product.apply(context.team()));
        context.game().applyUpgrades(context.player());
    }
}
