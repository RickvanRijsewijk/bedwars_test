package nl.endor4ever.bedwars_test;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.logging.Logger;

/** Leest config.yml in: team-spawns, generators en shop-plekken. */
public class GameConfig {
    /** Vanaf {@code afterSeconds} na de start valt er elke {@code intervalSeconds} een item. */
    public record Tier(int afterSeconds, int intervalSeconds) { }

    public record GeneratorSettings(String name, List<Material> drops, List<Tier> tiers, List<Location> locations) { }

    /** Shop-plek; de wereld wordt pas opgezocht als die geladen is. */
    public record ShopLocation(String world, double x, double y, double z, float yaw, float pitch) {
        public Location toLocation(World w) {
            return new Location(w, x, y, z, yaw, pitch);
        }
    }

    private final Logger logger;
    private final String gameWorldName;
    private final Map<String, Location> teamSpawns = new LinkedHashMap<>();
    private final List<GeneratorSettings> generators = new ArrayList<>();
    private final List<ShopLocation> shops = new ArrayList<>();

    public GameConfig(JavaPlugin plugin) {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();
        this.logger = plugin.getLogger();
        this.gameWorldName = config.getString("world", "world1");

        if (Bukkit.getWorld(gameWorldName) == null) {
            logger.warning("Game world '" + gameWorldName + "' is not loaded! Spawns and generators won't work.");
        }

        loadTeams(config.getConfigurationSection("teams"));
        loadGenerators(config.getConfigurationSection("generators"));
        loadShops(config.getMapList("shops"));
    }

    private void loadTeams(ConfigurationSection section) {
        if (section == null) {
            logger.warning("No teams found in config.yml");
            return;
        }
        for (String team : section.getKeys(false)) {
            ConfigurationSection spot = section.getConfigurationSection(team);
            if (spot != null) teamSpawns.put(team, toLocation(spot.getValues(false)));
        }
    }

    private void loadGenerators(ConfigurationSection section) {
        if (section == null) return;
        for (String name : section.getKeys(false)) {
            ConfigurationSection gen = section.getConfigurationSection(name);
            if (gen == null) continue;

            List<Material> drops = new ArrayList<>();
            for (String mat : gen.getStringList("drops")) {
                Material material = Material.matchMaterial(mat);
                if (material != null) drops.add(material);
                else logger.warning("Unknown material '" + mat + "' in generator " + name);
            }

            List<Tier> tiers = new ArrayList<>();
            for (Map<?, ?> tier : gen.getMapList("tiers")) {
                int interval = Math.max(1, toInt(tier.get("interval"), 10));
                tiers.add(new Tier(toInt(tier.get("after"), 0), interval));
            }
            if (tiers.isEmpty()) tiers.add(new Tier(0, 10));
            tiers.sort(Comparator.comparingInt(Tier::afterSeconds));

            List<Location> locations = gen.getMapList("locations").stream().map(this::toLocation).toList();
            generators.add(new GeneratorSettings(name, drops, tiers, locations));
        }
    }

    private void loadShops(List<Map<?, ?>> list) {
        for (Map<?, ?> map : list) {
            Object world = map.get("world");
            shops.add(new ShopLocation(world != null ? world.toString() : gameWorldName,
                    toDouble(map.get("x")), toDouble(map.get("y")), toDouble(map.get("z")),
                    (float) toDouble(map.get("yaw")), (float) toDouble(map.get("pitch"))));
        }
    }

    private Location toLocation(Map<?, ?> map) {
        Object worldName = map.get("world");
        World world = Bukkit.getWorld(worldName != null ? worldName.toString() : gameWorldName);
        return new Location(world, toDouble(map.get("x")), toDouble(map.get("y")), toDouble(map.get("z")),
                (float) toDouble(map.get("yaw")), (float) toDouble(map.get("pitch")));
    }

    private static double toDouble(Object value) {
        return value instanceof Number n ? n.doubleValue() : 0;
    }

    private static int toInt(Object value, int fallback) {
        return value instanceof Number n ? n.intValue() : fallback;
    }

    public String getWorldName() {
        return gameWorldName;
    }

    public Map<String, Location> getTeamSpawns() {
        return teamSpawns;
    }

    public List<GeneratorSettings> getGenerators() {
        return generators;
    }

    public List<ShopLocation> getShops() {
        return shops;
    }
}
