package nl.endor4ever.bedwars_test;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class PlayerKit {
    public static final Set<Material> RESOURCES =
            Set.of(Material.IRON_INGOT, Material.GOLD_INGOT, Material.DIAMOND, Material.EMERALD);

    private PlayerKit() {
    }

    public static void equip(Player player, GameTeam team, ArmorTier tier, TeamUpgrades upgrades) {
        PlayerInventory inventory = player.getInventory();
        inventory.setHelmet(leather(Material.LEATHER_HELMET, team));
        inventory.setChestplate(leather(Material.LEATHER_CHESTPLATE, team));
        if (tier == ArmorTier.LEATHER) {
            inventory.setLeggings(leather(Material.LEATHER_LEGGINGS, team));
            inventory.setBoots(leather(Material.LEATHER_BOOTS, team));
        } else {
            inventory.setLeggings(unbreakable(new ItemStack(tier.leggings())));
            inventory.setBoots(unbreakable(new ItemStack(tier.boots())));
        }
        applyUpgrades(player, team, upgrades);
    }

    public static void applyUpgrades(Player player, GameTeam team, TeamUpgrades upgrades) {
        int sharpness = upgrades.level(team, TeamUpgrades.Type.SHARPNESS);
        int protection = upgrades.level(team, TeamUpgrades.Type.PROTECTION);
        if (sharpness == 0 && protection == 0) return;

        PlayerInventory inventory = player.getInventory();
        ItemStack[] contents = inventory.getContents();
        for (ItemStack item : contents) {
            if (item == null) continue;
            if (sharpness > 0 && isMelee(item.getType())) {
                item.addUnsafeEnchantment(Enchantment.SHARPNESS, sharpness);
            }
            if (protection > 0 && isArmor(item.getType())) {
                item.addUnsafeEnchantment(Enchantment.PROTECTION, protection);
            }
        }
        inventory.setContents(contents);
    }

    public static void give(Player player, ItemStack item) {
        player.getInventory().addItem(item).values()
                .forEach(leftover -> player.getWorld().dropItem(player.getLocation(), leftover));
    }

    public static List<ItemStack> takeResources(Player player) {
        List<ItemStack> taken = new ArrayList<>();
        PlayerInventory inventory = player.getInventory();
        ItemStack[] contents = inventory.getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (item != null && RESOURCES.contains(item.getType())) {
                taken.add(item.clone());
                contents[i] = null;
            }
        }
        inventory.setContents(contents);
        return taken;
    }

    public static ItemStack unbreakable(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setUnbreakable(true);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static boolean isArmor(Material material) {
        String name = material.name();
        return name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE")
                || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS");
    }

    private static boolean isMelee(Material material) {
        String name = material.name();
        return name.endsWith("_SWORD") || name.endsWith("_AXE");
    }

    private static ItemStack leather(Material material, GameTeam team) {
        ItemStack item = new ItemStack(material);
        if (item.getItemMeta() instanceof LeatherArmorMeta meta) {
            meta.setColor(team.armorColor());
            meta.setUnbreakable(true);
            item.setItemMeta(meta);
        }
        return item;
    }
}
