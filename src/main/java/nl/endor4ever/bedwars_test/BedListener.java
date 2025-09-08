package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.logging.Logger;

public class BedListener implements Listener {
    private final LobbyManager lobbyManager;

    public BedListener(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @EventHandler
    public void onBedBreak(BlockBreakEvent event) {
        if (event.getBlock().getType().toString().endsWith("BED")) {
            event.setDropItems(false);

            String team = null;
            Component bedName = null;

            switch (event.getBlock().getType()) {
                case RED_BED -> { team = "Red"; bedName = Component.text("Red Bed", NamedTextColor.RED); }
                case LIGHT_BLUE_BED -> { team = "Blue"; bedName = Component.text("Blue Bed", NamedTextColor.BLUE); }
                case GREEN_BED -> { team = "Green"; bedName = Component.text("Green Bed", NamedTextColor.GREEN); }
                case YELLOW_BED -> { team = "Yellow"; bedName = Component.text("Yellow Bed", NamedTextColor.YELLOW); }
            }

            if (team != null) {
                lobbyManager.markBedDestroyed(team);

                Component message = Component.text("BED DESTRUCTION > ", NamedTextColor.WHITE, TextDecoration.BOLD)
                        .append(bedName)
                        .append(Component.text(" was destroyed by ", NamedTextColor.GRAY))
                        .append(Component.text(event.getPlayer().getName(), NamedTextColor.YELLOW));

                Bukkit.getServer().broadcast(message);
            }
        }
    }
}
