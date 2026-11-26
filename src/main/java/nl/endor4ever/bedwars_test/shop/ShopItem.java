package nl.endor4ever.bedwars_test.shop;

import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemStack;

public interface ShopItem {
    Component name(ShopContext context);

    ItemStack icon(ShopContext context);

    Offer offer(ShopContext context);

    void deliver(ShopContext context);
}
