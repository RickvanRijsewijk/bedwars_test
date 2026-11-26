package nl.endor4ever.bedwars_test;

import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Bed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

/** Houdt alle blokveranderingen tijdens een potje bij voor de map-reset. */
public class BlockListener implements Listener {
    private final LobbyManager lobbyManager;

    public BlockListener(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        lobbyManager.getMapResetter().recordOriginal(event.getBlockReplacedState());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        Block block = event.getBlock();
        MapResetter resetter = lobbyManager.getMapResetter();
        resetter.recordOriginal(block.getState());

        // Een bed bestaat uit twee blokken; de andere helft verdwijnt zonder eigen event
        if (Tag.BEDS.isTagged(block.getType()) && block.getBlockData() instanceof Bed bed) {
            Block otherHalf = bed.getPart() == Bed.Part.HEAD
                    ? block.getRelative(bed.getFacing().getOppositeFace())
                    : block.getRelative(bed.getFacing());
            resetter.recordOriginal(otherHalf.getState());
        }
    }
}
