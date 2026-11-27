package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BedListener implements Listener {
    private final LobbyManager lobbyManager;

    public BedListener(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @EventHandler
    public void onBedBreak(BlockBreakEvent event) {
        if (!Tag.BEDS.isTagged(event.getBlock().getType())) return;

        if (!lobbyManager.isGameRunning()) {
            event.setCancelled(true);
            return;
        }

        GameTeam team = GameTeam.byBed(event.getBlock().getType());
        Player breaker = event.getPlayer();

        if (team != null && team == lobbyManager.getTeam(breaker)) {
            event.setCancelled(true);
            breaker.sendMessage(Messages.error("You can't break your own bed!"));
            return;
        }

        event.setDropItems(false);
        if (team == null) return;

        lobbyManager.markBedDestroyed(team);

        Bukkit.getServer().broadcast(Messages.announce("BED DESTRUCTION", Messages.info(
                Component.text(team.displayName() + " Bed", team.color()),
                " was destroyed by ", lobbyManager.coloredName(breaker), "!")));

        for (Player member : lobbyManager.getOnlineMembers(team)) {
            member.showTitle(Messages.title("BED DESTROYED!", Messages.ERROR,
                    Messages.info("You will no longer respawn!")));
            member.playSound(member.getLocation(), Sound.ENTITY_WITHER_DEATH, 1f, 1f);
        }

        lobbyManager.scheduleWinCheck();
    }
}
