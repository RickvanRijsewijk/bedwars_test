package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Bed;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.inventory.ItemStack;

/** Blokbescherming tijdens een potje, TNT en het bijhouden van blokveranderingen voor de map-reset. */
public class BlockListener implements Listener {
    private static final int TNT_FUSE_TICKS = 50;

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

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTntPlace(BlockPlaceEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        Block block = event.getBlockPlaced();
        if (block.getType() != Material.TNT) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItem(event.getHand());
        if (item.getType() == Material.TNT) {
            item.setAmount(item.getAmount() - 1);
            player.getInventory().setItem(event.getHand(), item.getAmount() > 0 ? item : null);
        }

        Location location = block.getLocation().add(0.5, 0, 0.5);
        location.getWorld().spawn(location, TNTPrimed.class, tnt -> {
            tnt.setSource(player);
            tnt.setFuseTicks(TNT_FUSE_TICKS);
        });
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        MapResetter resetter = lobbyManager.getMapResetter();
        event.blockList().removeIf(block -> !resetter.isPlacedByPlayer(block));
        event.setYield(0);
        for (Block block : event.blockList()) {
            resetter.recordOriginal(block.getState());
            resetter.unmarkPlaced(block);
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

        if (Tag.BEDS.isTagged(block.getType()) && block.getBlockData() instanceof Bed bed) {
            Block otherHalf = bed.getPart() == Bed.Part.HEAD
                    ? block.getRelative(bed.getFacing().getOppositeFace())
                    : block.getRelative(bed.getFacing());
            resetter.recordOriginal(otherHalf.getState());
        }
    }
}
