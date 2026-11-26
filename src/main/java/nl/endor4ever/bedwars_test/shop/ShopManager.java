package nl.endor4ever.bedwars_test.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.endor4ever.bedwars_test.GameTeam;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Villager;
import org.bukkit.plugin.Plugin;
import org.bukkit.persistence.PersistentDataType;

public class ShopManager {
    private final NamespacedKey shopkeeperKey;

    public ShopManager(Plugin plugin) {
        this.shopkeeperKey = new NamespacedKey(plugin, "shopkeeper");
    }

    public void spawnShopkeepers() {
        for (GameTeam team : GameTeam.values()) {
            Location location = team.shopLocation();
            if (location != null) location.getChunk().load();
        }
        removeShopkeepers();

        for (GameTeam team : GameTeam.values()) {
            Location location = team.shopLocation();
            if (location == null) continue;
            location.getWorld().spawn(location, Villager.class, villager -> {
                villager.customName(Component.text("Item Shop", NamedTextColor.GOLD, TextDecoration.BOLD));
                villager.setCustomNameVisible(true);
                villager.setProfession(Villager.Profession.WEAPONSMITH);
                villager.setAI(false);
                villager.setInvulnerable(true);
                villager.setSilent(true);
                villager.setCollidable(false);
                villager.setPersistent(true);
                villager.setRemoveWhenFarAway(false);
                villager.getPersistentDataContainer().set(shopkeeperKey, PersistentDataType.BYTE, (byte) 1);
            });
        }
    }

    public void removeShopkeepers() {
        for (World world : Bukkit.getWorlds()) {
            for (Villager villager : world.getEntitiesByClass(Villager.class)) {
                if (isShopkeeper(villager)) villager.remove();
            }
        }
    }

    public boolean isShopkeeper(Entity entity) {
        return entity.getPersistentDataContainer().has(shopkeeperKey, PersistentDataType.BYTE);
    }
}
