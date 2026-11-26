package nl.endor4ever.bedwars_test.shop;

import nl.endor4ever.bedwars_test.GameTeam;
import nl.endor4ever.bedwars_test.LobbyManager;
import org.bukkit.entity.Player;

public record ShopContext(Player player, GameTeam team, LobbyManager game) {
}
