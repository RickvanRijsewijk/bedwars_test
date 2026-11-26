package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.util.Vector;

public enum GameTeam {
    // Basissen volgen de bedden in de map: rood zuid (+z), blauw oost (+x), groen west (-x), geel noord (-z)
    RED("Red", NamedTextColor.RED, Color.RED, Material.RED_BED, Material.RED_WOOL,
            new Vector(0, 66, 79), new Vector(0, 65, 82), new Vector(6, 66, 79)),
    BLUE("Blue", NamedTextColor.BLUE, Color.BLUE, Material.LIGHT_BLUE_BED, Material.BLUE_WOOL,
            new Vector(79, 66, 0), new Vector(82, 65, 0), new Vector(79, 66, 6)),
    GREEN("Green", NamedTextColor.GREEN, Color.LIME, Material.LIME_BED, Material.LIME_WOOL,
            new Vector(-79, 66, 0), new Vector(-82, 65, 0), new Vector(-79, 66, 6)),
    YELLOW("Yellow", NamedTextColor.YELLOW, Color.YELLOW, Material.YELLOW_BED, Material.YELLOW_WOOL,
            new Vector(0, 66, -79), new Vector(0, 65, -82), new Vector(6, 66, -79));

    private static String worldName = "world1";

    private final String displayName;
    private final NamedTextColor color;
    private final Color armorColor;
    private final Material bed;
    private final Material wool;
    private final Vector spawn;
    private final Vector generator;
    private final Vector shop;

    GameTeam(String displayName, NamedTextColor color, Color armorColor, Material bed, Material wool,
             Vector spawn, Vector generator, Vector shop) {
        this.displayName = displayName;
        this.color = color;
        this.armorColor = armorColor;
        this.bed = bed;
        this.wool = wool;
        this.spawn = spawn;
        this.generator = generator;
        this.shop = shop;
    }

    public String displayName() {
        return displayName;
    }

    public NamedTextColor color() {
        return color;
    }

    public Color armorColor() {
        return armorColor;
    }

    public Material wool() {
        return wool;
    }

    public String letter() {
        return displayName.substring(0, 1);
    }

    public Component coloredName() {
        return Component.text(displayName, color);
    }

    public Location spawnLocation() {
        Location location = at(spawn);
        return location == null ? null : location.add(0.5, 0, 0.5);
    }

    public Location generatorLocation() {
        return at(generator);
    }

    public Location shopLocation() {
        Location location = at(shop);
        return location == null ? null : location.add(0.5, 0, 0.5);
    }

    /** Stelt de spelwereld in (uit config.yml). */
    public static void useWorld(String name) {
        worldName = name;
    }

    public static World world() {
        return Bukkit.getWorld(worldName);
    }

    public static GameTeam byName(String name) {
        for (GameTeam team : values()) {
            if (team.displayName.equalsIgnoreCase(name)) return team;
        }
        return null;
    }

    public static GameTeam byBed(Material material) {
        for (GameTeam team : values()) {
            if (team.bed == material) return team;
        }
        return null;
    }

    private static Location at(Vector vector) {
        World world = world();
        return world == null ? null : vector.toLocation(world);
    }
}
