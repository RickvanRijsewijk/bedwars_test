package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;

/**
 * Laat de generators uit config.yml items droppen. Eén taak tikt elke seconde; per generator
 * wordt bijgehouden hoe lang geleden de laatste drop was. Naarmate het potje duurt gaat een
 * generator een tier omhoog en dropt hij sneller.
 */
public class GeneratorManager {
    private static final String[] TIER_NAMES = { "I", "II", "III", "IV", "V" };

    private final Plugin plugin;
    private final List<GameConfig.GeneratorSettings> generators;
    private BukkitTask task;

    public GeneratorManager(Plugin plugin, List<GameConfig.GeneratorSettings> generators) {
        this.plugin = plugin;
        this.generators = generators;
    }

    public void start() {
        stop(); // nooit dubbele generator-taken

        int count = generators.size();
        int[] secondsSinceDrop = new int[count];
        int[] currentTier = new int[count];
        for (int i = 0; i < count; i++) {
            // Meteen bij de start een eerste drop, net als voorheen
            secondsSinceDrop[i] = generators.get(i).tiers().get(0).intervalSeconds();
        }

        task = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int elapsed = 0;

            @Override
            public void run() {
                for (int i = 0; i < count; i++) {
                    GameConfig.GeneratorSettings gen = generators.get(i);

                    int tier = tierAt(gen, elapsed);
                    if (tier > currentTier[i]) {
                        currentTier[i] = tier;
                        announceUpgrade(gen, tier);
                    }

                    if (secondsSinceDrop[i] >= gen.tiers().get(tier).intervalSeconds()) {
                        drop(gen);
                        secondsSinceDrop[i] = 0;
                    }
                    secondsSinceDrop[i]++;
                }
                elapsed++;
            }
        }, 0L, 20L); // 20 ticks = 1 seconde
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    /** De hoogste tier waarvan de starttijd al voorbij is. */
    private static int tierAt(GameConfig.GeneratorSettings gen, int elapsedSeconds) {
        int tier = 0;
        for (int t = 0; t < gen.tiers().size(); t++) {
            if (elapsedSeconds >= gen.tiers().get(t).afterSeconds()) tier = t;
        }
        return tier;
    }

    private void drop(GameConfig.GeneratorSettings gen) {
        for (Location loc : gen.locations()) {
            if (loc.getWorld() == null) continue;
            Location center = new Location(loc.getWorld(), loc.getX() + 0.5, loc.getY() + 1, loc.getZ() + 0.5);
            for (Material material : gen.drops()) {
                center.getWorld().dropItemNaturally(center, new ItemStack(material));
            }
        }
    }

    private void announceUpgrade(GameConfig.GeneratorSettings gen, int tier) {
        String name = gen.name().substring(0, 1).toUpperCase() + gen.name().substring(1);
        String tierName = tier < TIER_NAMES.length ? TIER_NAMES[tier] : String.valueOf(tier + 1);
        int interval = gen.tiers().get(tier).intervalSeconds();
        Bukkit.getServer().broadcast(Component.text(name + " generators upgraded to tier " + tierName
                + "! (every " + interval + "s)", NamedTextColor.AQUA));
    }
}
