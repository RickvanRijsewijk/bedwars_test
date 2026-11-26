package nl.endor4ever.bedwars_test;

import org.bukkit.Material;

public enum ArmorTier {
    LEATHER("Leather", Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS),
    CHAINMAIL("Chainmail", Material.CHAINMAIL_LEGGINGS, Material.CHAINMAIL_BOOTS),
    IRON("Iron", Material.IRON_LEGGINGS, Material.IRON_BOOTS),
    DIAMOND("Diamond", Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS);

    private final String displayName;
    private final Material leggings;
    private final Material boots;

    ArmorTier(String displayName, Material leggings, Material boots) {
        this.displayName = displayName;
        this.leggings = leggings;
        this.boots = boots;
    }

    public String displayName() {
        return displayName;
    }

    public Material leggings() {
        return leggings;
    }

    public Material boots() {
        return boots;
    }
}
