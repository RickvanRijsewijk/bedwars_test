package nl.endor4ever.bedwars_test.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShopMenu implements InventoryHolder {
    private static final int SIZE = 54;
    private static final int[] ITEM_SLOTS = {
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final ShopContext context;
    private final Inventory inventory;
    private final Map<Integer, ShopItem> slotItems = new HashMap<>();
    private ShopCategory category = ShopCategory.BLOCKS;

    public ShopMenu(ShopContext context) {
        this.context = context;
        this.inventory = Bukkit.createInventory(this, SIZE, Component.text("Item Shop", NamedTextColor.DARK_GRAY));
        render();
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void click(int slot) {
        ShopCategory[] categories = ShopCategory.values();
        if (slot >= 0 && slot < categories.length) {
            category = categories[slot];
            render();
            context.player().playSound(context.player().getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1f);
            return;
        }

        ShopItem item = slotItems.get(slot);
        if (item != null) buy(item);
    }

    private void buy(ShopItem item) {
        Player player = context.player();
        if (!context.game().isGameRunning() || context.game().getTeam(player) != context.team()) {
            player.closeInventory();
            return;
        }

        Offer offer = item.offer(context);
        if (offer == null) {
            player.sendMessage(Component.text("You already have this!", NamedTextColor.RED));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        int missing = offer.price() - offer.owned(player);
        if (missing > 0) {
            player.sendMessage(Component.text("You need ", NamedTextColor.RED)
                    .append(offer.describe(missing))
                    .append(Component.text(" more!", NamedTextColor.RED)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        Component name = item.name(context);
        offer.take(player);
        item.deliver(context);
        player.sendMessage(Component.text("You purchased ", NamedTextColor.GREEN).append(name));
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
        render();
    }

    private void render() {
        inventory.clear();
        slotItems.clear();

        ShopCategory[] categories = ShopCategory.values();
        for (int i = 0; i < categories.length; i++) {
            ShopCategory current = categories[i];
            ItemStack icon = new ItemStack(current.icon());
            ItemMeta meta = icon.getItemMeta();
            meta.displayName(current.title().decoration(TextDecoration.ITALIC, false));
            meta.setEnchantmentGlintOverride(current == category);
            icon.setItemMeta(meta);
            inventory.setItem(i, icon);
        }

        for (int i = 0; i < 9; i++) {
            boolean selected = i == category.ordinal();
            inventory.setItem(9 + i, pane(selected ? Material.LIME_STAINED_GLASS_PANE : Material.GRAY_STAINED_GLASS_PANE));
        }

        List<ShopItem> items = category.items();
        for (int i = 0; i < items.size() && i < ITEM_SLOTS.length; i++) {
            ShopItem item = items.get(i);
            inventory.setItem(ITEM_SLOTS[i], display(item));
            slotItems.put(ITEM_SLOTS[i], item);
        }
    }

    private ItemStack display(ShopItem item) {
        ItemStack icon = item.icon(context).clone();
        Offer offer = item.offer(context);
        ItemMeta meta = icon.getItemMeta();
        meta.displayName(item.name(context).decoration(TextDecoration.ITALIC, false));

        List<Component> lore = new ArrayList<>();
        if (offer == null) {
            lore.add(Component.text("Unlocked", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
        } else {
            lore.add(Component.text("Cost: ", NamedTextColor.GRAY).append(offer.describe())
                    .decoration(TextDecoration.ITALIC, false));
            lore.add(Component.empty());
            lore.add((offer.affordable(context.player())
                    ? Component.text("Click to purchase!", NamedTextColor.YELLOW)
                    : Component.text("You don't have enough " + Offer.currencyName(offer.currency()) + "!", NamedTextColor.RED))
                    .decoration(TextDecoration.ITALIC, false));
        }
        meta.lore(lore);
        icon.setItemMeta(meta);
        return icon;
    }

    private static ItemStack pane(Material material) {
        ItemStack pane = new ItemStack(material);
        ItemMeta meta = pane.getItemMeta();
        meta.displayName(Component.text(" "));
        pane.setItemMeta(meta);
        return pane;
    }
}
