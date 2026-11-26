package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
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
            breaker.sendMessage(Component.text("You can't break your own bed!", NamedTextColor.RED));
            return;
        }

        event.setDropItems(false);
        if (team == null) return;

        lobbyManager.markBedDestroyed(team);

        Component message = Component.text("BED DESTRUCTION > ", NamedTextColor.WHITE, TextDecoration.BOLD)
                .append(Component.text(team.displayName() + " Bed", team.color()).decoration(TextDecoration.BOLD, false))
                .append(Component.text(" was destroyed by ", NamedTextColor.GRAY).decoration(TextDecoration.BOLD, false))
                .append(lobbyManager.coloredName(breaker).decoration(TextDecoration.BOLD, false));
        Bukkit.getServer().broadcast(message);

        for (Player member : lobbyManager.getOnlineMembers(team)) {
            member.showTitle(Title.title(
                    Component.text("BED DESTROYED!", NamedTextColor.RED, TextDecoration.BOLD),
                    Component.text("You will no longer respawn!", NamedTextColor.GRAY)));
            member.playSound(member.getLocation(), Sound.ENTITY_WITHER_DEATH, 1f, 1f);
        }

        lobbyManager.scheduleWinCheck();
    }
}
