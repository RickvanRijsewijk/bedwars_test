package nl.endor4ever.bedwars_test;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Item;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Onthoudt hoe elk blok eruitzag vóórdat het tijdens een potje voor het eerst veranderde
 * (geplaatst of gebroken), zodat de map na het potje teruggezet kan worden.
 */
public class MapResetter {
    private final Map<Location, BlockState> originalStates = new LinkedHashMap<>();

    /** Slaat de originele staat van een blok op, alleen de eerste keer dat het verandert. */
    public void recordOriginal(BlockState state) {
        originalStates.putIfAbsent(state.getLocation(), state);
    }

    /** Zet alle veranderde blokken terug (geplaatste blokken worden weer lucht, bedden komen terug). */
    public void reset() {
        Set<World> worlds = new HashSet<>();
        for (BlockState state : originalStates.values()) {
            state.update(true, false);
            worlds.add(state.getWorld());
        }
        originalStates.clear();

        // Losse items (generator-drops, gedropte spullen) weghalen
        for (World world : worlds) {
            world.getEntitiesByClass(Item.class).forEach(Item::remove);
        }
    }
}
