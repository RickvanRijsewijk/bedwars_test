package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Bed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

/** Blokbescherming tijdens een potje en het bijhouden van blokveranderingen voor de map-reset. */
public class BlockListener implements Listener {
    private final LobbyManager lobbyManager;

    public BlockListener(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    /** Tijdens een potje mogen spelers alleen blokken breken die door spelers geplaatst zijn (en bedden). */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreakProtect(BlockBreakEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        Block block = event.getBlock();
        if (Tag.BEDS.isTagged(block.getType())) return; // bedden regelt de BedListener

        if (!lobbyManager.getMapResetter().isPlacedByPlayer(block)) {
            event.setCancelled(true);
            event.getPlayer().sendActionBar(Component.text("You can only break blocks placed by players!", NamedTextColor.RED));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        MapResetter resetter = lobbyManager.getMapResetter();
        resetter.recordOriginal(event.getBlockReplacedState());
        resetter.markPlaced(event.getBlockPlaced());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        Block block = event.getBlock();
        MapResetter resetter = lobbyManager.getMapResetter();
        resetter.recordOriginal(block.getState());
        resetter.unmarkPlaced(block);

        // Een bed bestaat uit twee blokken; de andere helft verdwijnt zonder eigen event
        if (Tag.BEDS.isTagged(block.getType()) && block.getBlockData() instanceof Bed bed) {
            Block otherHalf = bed.getPart() == Bed.Part.HEAD
                    ? block.getRelative(bed.getFacing().getOppositeFace())
                    : block.getRelative(bed.getFacing());
            resetter.recordOriginal(otherHalf.getState());
        }
    }
}
