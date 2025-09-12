package nl.endor4ever.bedwars_test;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class shop extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        // Register event listener
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onWorldLoad(WorldLoadEvent event) {
        World world = event.getWorld();

        // Only spawn in the overworld (change name if needed)
        if (!world.getName().equalsIgnoreCase("world")) return;

        // Fixed location (change coords to your desired spot)
        Location loc = new Location(world, 100.5, 65, -200.5);

        // Spawn villager
        Villager villager = (Villager) world.spawnEntity(loc, EntityType.VILLAGER);
        villager.setCustomName(ChatColor.GOLD + "Bricked");
        villager.setCustomNameVisible(true);
        villager.setProfession(Villager.Profession.WEAPONSMITH);
        villager.setAI(true);
        villager.setInvulnerable(true);
        villager.setPersistent(true);

        // Give custom trades
        villager.setRecipes(makeTrades());
    }

    private List<MerchantRecipe> makeTrades() {
        List<MerchantRecipe> trades = new ArrayList<>();

        // Result item
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD, 1);

        // Merchant recipe: sword, maxUses = unlimited
        MerchantRecipe recipe = new MerchantRecipe(sword, Integer.MAX_VALUE);
        recipe.setExperienceReward(true);

        // Ingredient: 27 iron ingots
        ItemStack iron = new ItemStack(Material.IRON_INGOT, 27);
        recipe.addIngredient(iron);

        trades.add(recipe);
        return trades;
    }
}
