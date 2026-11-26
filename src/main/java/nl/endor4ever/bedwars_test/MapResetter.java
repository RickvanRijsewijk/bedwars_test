package nl.endor4ever.bedwars_test;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Item;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Onthoudt hoe elk blok eruitzag vóórdat het tijdens een potje voor het eerst veranderde
 * (geplaatst of gebroken), zodat de map na het potje teruggezet kan worden.
 * Houdt ook bij welke blokken door spelers geplaatst zijn (alleen die mogen gebroken worden).
 */
public class MapResetter {
    private final Map<Location, BlockState> originalStates = new LinkedHashMap<>();
    private final Set<Location> placedBlocks = new HashSet<>();

    /** Slaat de originele staat van een blok op, alleen de eerste keer dat het verandert. */
    public void recordOriginal(BlockState state) {
        originalStates.putIfAbsent(state.getLocation(), state);
    }

    public void markPlaced(Block block) {
        placedBlocks.add(block.getLocation());
    }

    public void unmarkPlaced(Block block) {
        placedBlocks.remove(block.getLocation());
    }

    public boolean isPlacedByPlayer(Block block) {
        return placedBlocks.contains(block.getLocation());
    }

    /** Zet alle veranderde blokken terug (geplaatste blokken worden weer lucht, bedden komen terug). */
    public void reset() {
        Set<World> worlds = new HashSet<>();
        for (BlockState state : originalStates.values()) {
            state.update(true, false);
            worlds.add(state.getWorld());
        }
        originalStates.clear();
        placedBlocks.clear();

        // Losse items (generator-drops, gedropte spullen) weghalen
        for (World world : worlds) {
            world.getEntitiesByClass(Item.class).forEach(Item::remove);
        }
    }
}
