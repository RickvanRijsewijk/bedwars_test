package nl.endor4ever.bedwars_test;

import org.bukkit.Material;

import java.util.EnumMap;
import java.util.Map;

public class TeamUpgrades {
    public enum Type {
        SHARPNESS("Sharpened Swords", Material.IRON_SWORD, new int[]{4}),
        PROTECTION("Reinforced Armor", Material.IRON_CHESTPLATE, new int[]{2, 4, 8, 16}),
        FORGE("Faster Forge", Material.FURNACE, new int[]{2, 4, 6});

        private final String displayName;
        private final Material icon;
        private final int[] costs;

        Type(String displayName, Material icon, int[] costs) {
            this.displayName = displayName;
            this.icon = icon;
            this.costs = costs;
        }

        public String displayName() {
            return displayName;
        }

        public Material icon() {
            return icon;
        }

        public int maxLevel() {
            return costs.length;
        }

        public int costForLevel(int currentLevel) {
            return costs[currentLevel];
        }
    }

    private final Map<GameTeam, Map<Type, Integer>> levels = new EnumMap<>(GameTeam.class);

    public int level(GameTeam team, Type type) {
        Map<Type, Integer> teamLevels = levels.get(team);
        return teamLevels == null ? 0 : teamLevels.getOrDefault(type, 0);
    }

    public void upgrade(GameTeam team, Type type) {
        Map<Type, Integer> teamLevels = levels.computeIfAbsent(team, t -> new EnumMap<>(Type.class));
        teamLevels.put(type, Math.min(type.maxLevel(), teamLevels.getOrDefault(type, 0) + 1));
    }

    public void reset() {
        levels.clear();
    }
}
