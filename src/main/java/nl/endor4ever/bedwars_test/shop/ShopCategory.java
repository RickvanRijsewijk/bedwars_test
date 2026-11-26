package nl.endor4ever.bedwars_test.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import nl.endor4ever.bedwars_test.ArmorTier;
import nl.endor4ever.bedwars_test.TeamUpgrades;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public enum ShopCategory {
    BLOCKS("Blocks", Material.WHITE_WOOL),
    SWORDS("Swords", Material.GOLDEN_SWORD),
    TOOLS("Tools", Material.STONE_PICKAXE),
    ARMOR("Armor", Material.CHAINMAIL_BOOTS),
    BOWS("Bows", Material.BOW),
    TNT("TNT", Material.TNT),
    GOLDEN_APPLES("Golden Apples", Material.GOLDEN_APPLE),
    UPGRADES("Team Upgrades", Material.DIAMOND);

    private final String displayName;
    private final Material icon;

    ShopCategory(String displayName, Material icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public Component title() {
        return Component.text(displayName, NamedTextColor.GREEN);
    }

    public Material icon() {
        return icon;
    }

    public List<ShopItem> items() {
        return switch (this) {
            case BLOCKS -> List.of(
                    new ProductItem("Wool", team -> new ItemStack(team.wool(), 16), new Offer(Material.IRON_INGOT, 4)),
                    ProductItem.of("Oak Planks", Material.OAK_PLANKS, 16, Material.GOLD_INGOT, 4),
                    ProductItem.of("End Stone", Material.END_STONE, 12, Material.IRON_INGOT, 24),
                    ProductItem.of("Obsidian", Material.OBSIDIAN, 4, Material.EMERALD, 4));
            case SWORDS -> List.of(
                    ProductItem.of("Stone Sword", Material.STONE_SWORD, 1, Material.IRON_INGOT, 10),
                    ProductItem.of("Iron Sword", Material.IRON_SWORD, 1, Material.GOLD_INGOT, 7),
                    ProductItem.of("Diamond Sword", Material.DIAMOND_SWORD, 1, Material.EMERALD, 4));
            case TOOLS -> List.of(
                    ProductItem.of("Shears", Material.SHEARS, 1, Material.IRON_INGOT, 20),
                    ProductItem.of("Wooden Pickaxe", Material.WOODEN_PICKAXE, 1, Material.IRON_INGOT, 10),
                    ProductItem.of("Iron Pickaxe", Material.IRON_PICKAXE, 1, Material.GOLD_INGOT, 3),
                    ProductItem.of("Diamond Pickaxe", Material.DIAMOND_PICKAXE, 1, Material.GOLD_INGOT, 6),
                    ProductItem.of("Wooden Axe", Material.WOODEN_AXE, 1, Material.IRON_INGOT, 10),
                    ProductItem.of("Iron Axe", Material.IRON_AXE, 1, Material.GOLD_INGOT, 3));
            case ARMOR -> List.of(
                    new ArmorItem(ArmorTier.CHAINMAIL, new Offer(Material.IRON_INGOT, 24)),
                    new ArmorItem(ArmorTier.IRON, new Offer(Material.GOLD_INGOT, 12)),
                    new ArmorItem(ArmorTier.DIAMOND, new Offer(Material.EMERALD, 6)));
            case BOWS -> List.of(
                    ProductItem.of("Bow", Material.BOW, 1, Material.GOLD_INGOT, 12),
                    new ProductItem("Bow (Power I)", team -> powerBow(), new Offer(Material.GOLD_INGOT, 24)),
                    ProductItem.of("Arrows", Material.ARROW, 8, Material.GOLD_INGOT, 2));
            case TNT -> List.of(
                    ProductItem.of("TNT", Material.TNT, 1, Material.GOLD_INGOT, 4));
            case GOLDEN_APPLES -> List.of(
                    ProductItem.of("Golden Apple", Material.GOLDEN_APPLE, 1, Material.GOLD_INGOT, 3));
            case UPGRADES -> List.of(
                    new UpgradeItem(TeamUpgrades.Type.SHARPNESS),
                    new UpgradeItem(TeamUpgrades.Type.PROTECTION),
                    new UpgradeItem(TeamUpgrades.Type.FORGE));
        };
    }

    private static ItemStack powerBow() {
        ItemStack bow = ProductItem.create(Material.BOW, 1);
        bow.addEnchantment(Enchantment.POWER, 1);
        return bow;
    }
}
