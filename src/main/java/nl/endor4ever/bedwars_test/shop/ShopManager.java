package nl.endor4ever.bedwars_test.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.endor4ever.bedwars_test.GameConfig;
import nl.endor4ever.bedwars_test.GameTeam;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Villager;
import org.bukkit.plugin.Plugin;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class ShopManager {
    private final NamespacedKey shopkeeperKey;
    private final List<GameConfig.ShopLocation> configuredShops;

    public ShopManager(Plugin plugin, List<GameConfig.ShopLocation> configuredShops) {
        this.shopkeeperKey = new NamespacedKey(plugin, "shopkeeper");
        this.configuredShops = configuredShops;
    }

    /** Shop-plekken uit config.yml (midden op het blok); staan er geen in, dan de standaardplek bij elk team. */
    private List<Location> shopLocations() {
        List<Location> locations = new ArrayList<>();
        if (configuredShops.isEmpty()) {
            for (GameTeam team : GameTeam.values()) {
                Location location = team.shopLocation();
                if (location != null) locations.add(location);
            }
            return locations;
        }
        for (GameConfig.ShopLocation shop : configuredShops) {
            World world = Bukkit.getWorld(shop.world());
            if (world != null) locations.add(shop.toLocation(world).add(0.5, 0, 0.5));
        }
        return locations;
    }

    public void spawnShopkeepers() {
        List<Location> locations = shopLocations();
        for (Location location : locations) {
            location.getChunk().load();
        }
        removeShopkeepers();

        for (Location location : locations) {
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
