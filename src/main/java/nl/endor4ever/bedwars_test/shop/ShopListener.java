package nl.endor4ever.bedwars_test.shop;

import nl.endor4ever.bedwars_test.GameTeam;
import nl.endor4ever.bedwars_test.LobbyManager;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public class ShopListener implements Listener {
    private final LobbyManager lobbyManager;

    public ShopListener(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @EventHandler
    public void onShopkeeperInteract(PlayerInteractEntityEvent event) {
        if (!lobbyManager.getShopManager().isShopkeeper(event.getRightClicked())) return;
        event.setCancelled(true);
        if (event.getHand() != EquipmentSlot.HAND) return;

        if (!lobbyManager.isGameRunning()) {
            event.getRightClicked().remove();
            return;
        }

        Player player = event.getPlayer();
        GameTeam team = lobbyManager.getTeam(player);
        if (team == null || player.getGameMode() != GameMode.SURVIVAL) return;

        player.openInventory(new ShopMenu(new ShopContext(player, team, lobbyManager)).getInventory());
    }

    @EventHandler
    public void onShopkeeperDamage(EntityDamageEvent event) {
        if (lobbyManager.getShopManager().isShopkeeper(event.getEntity())) event.setCancelled(true);
    }

    @EventHandler
    public void onShopClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof ShopMenu menu)) return;
        event.setCancelled(true);
        if (event.getRawSlot() < 0 || event.getRawSlot() >= event.getView().getTopInventory().getSize()) return;
        menu.click(event.getRawSlot());
    }

    @EventHandler
    public void onShopDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof ShopMenu) event.setCancelled(true);
    }
}
