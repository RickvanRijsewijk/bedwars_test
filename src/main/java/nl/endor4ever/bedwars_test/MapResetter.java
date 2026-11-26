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

public class MapResetter {
    private final Map<Location, BlockState> originalStates = new LinkedHashMap<>();
    private final Set<Location> placedBlocks = new HashSet<>();

    public void recordOriginal(BlockState state) {
        originalStates.putIfAbsent(state.getLocation(), state);
    }

    public void markPlaced(Block block) {
        placedBlocks.add(block.getLocation());
    }

    public void unmarkPlaced(Block block) {
        placedBlocks.remove(block.getLocation());
    }

    public boolean isPlaced(Block block) {
        return placedBlocks.contains(block.getLocation());
    }

    public void reset() {
        Set<World> worlds = new HashSet<>();
        for (BlockState state : originalStates.values()) {
            state.update(true, false);
            worlds.add(state.getWorld());
        }
        originalStates.clear();
        placedBlocks.clear();

        for (World world : worlds) {
            world.getEntitiesByClass(Item.class).forEach(Item::remove);
        }
    }
}
