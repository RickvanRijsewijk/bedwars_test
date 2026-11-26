package nl.endor4ever.bedwars_test.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import nl.endor4ever.bedwars_test.ArmorTier;
import org.bukkit.inventory.ItemStack;

public record ArmorItem(ArmorTier tier, Offer price) implements ShopItem {

    @Override
    public Component name(ShopContext context) {
        return Component.text("Permanent " + tier.displayName() + " Armor", NamedTextColor.WHITE);
    }

    @Override
    public ItemStack icon(ShopContext context) {
        return new ItemStack(tier.boots());
    }

    @Override
    public Offer offer(ShopContext context) {
        return context.game().getArmorTier(context.player()).ordinal() >= tier.ordinal() ? null : price;
    }

    @Override
    public void deliver(ShopContext context) {
        context.game().setArmorTier(context.player(), tier);
        context.game().equip(context.player());
    }
}
