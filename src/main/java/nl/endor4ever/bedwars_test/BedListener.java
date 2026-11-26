package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Tag;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class BedListener implements Listener {
    private final LobbyManager lobbyManager;

    public BedListener(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @EventHandler
    public void onBedBreak(BlockBreakEvent event) {
        if (!Tag.BEDS.isTagged(event.getBlock().getType())) return;

        // Buiten een potje mogen bedden niet gebroken worden
        if (!lobbyManager.isGameRunning()) {
            event.setCancelled(true);
            return;
        }

        String team = null;
        Component bedName = null;

        switch (event.getBlock().getType()) {
            case RED_BED -> { team = "Red"; bedName = Component.text("Red Bed", NamedTextColor.RED); }
            case LIGHT_BLUE_BED -> { team = "Blue"; bedName = Component.text("Blue Bed", NamedTextColor.BLUE); }
            case GREEN_BED -> { team = "Green"; bedName = Component.text("Green Bed", NamedTextColor.GREEN); }
            case YELLOW_BED -> { team = "Yellow"; bedName = Component.text("Yellow Bed", NamedTextColor.YELLOW); }
            default -> { }
        }

        // Je eigen bed kun je niet breken
        String playerTeam = lobbyManager.getPlayerTeam(event.getPlayer());
        if (team != null && team.equals(playerTeam)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Component.text("You can't break your own bed!", NamedTextColor.RED));
            return;
        }

        event.setDropItems(false);

        if (team != null) {
            lobbyManager.markBedDestroyed(team);

            Component message = Component.text("BED DESTRUCTION > ", NamedTextColor.WHITE, TextDecoration.BOLD)
                    .append(bedName)
                    .append(Component.text(" was destroyed by ", NamedTextColor.GRAY))
                    .append(Component.text(event.getPlayer().getName(), NamedTextColor.YELLOW));

            Bukkit.getServer().broadcast(message);

            // Een team zonder levende spelers is nu meteen uit
            lobbyManager.scheduleWinCheck();
        }
    }
}
