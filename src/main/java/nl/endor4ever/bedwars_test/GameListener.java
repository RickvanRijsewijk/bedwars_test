package nl.endor4ever.bedwars_test;

import io.papermc.paper.event.player.AsyncChatEvent;
import nl.endor4ever.bedwars_test.shop.Offer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GameListener implements Listener {
    private static final double VOID_Y = 40;
    private static final long KILL_CREDIT_MILLIS = 10_000L;
    private static final List<Integer> ARMOR_RAW_SLOTS = List.of(5, 6, 7, 8);

    private record Hit(UUID attacker, long time) {
    }

    private final LobbyManager lobbyManager;
    private final Map<UUID, Hit> lastHits = new HashMap<>();

    public GameListener(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
        if (!lobbyManager.isGameRunning() || !(event.getEntity() instanceof Player victim)) return;
        Player attacker = resolveAttacker(event.getDamager());
        if (attacker == null || attacker.equals(victim)) return;

        GameTeam victimTeam = lobbyManager.getTeam(victim);
        if (victimTeam != null && victimTeam == lobbyManager.getTeam(attacker)) {
            event.setCancelled(true);
            return;
        }
        lastHits.put(victim.getUniqueId(), new Hit(attacker.getUniqueId(), System.currentTimeMillis()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onVoidFall(PlayerMoveEvent event) {
        if (!lobbyManager.isGameRunning() || event.getTo().getY() >= VOID_Y) return;
        Player player = event.getPlayer();
        if (player.getGameMode() != GameMode.SURVIVAL || player.isDead()) return;
        if (lobbyManager.getTeam(player) == null) return;
        player.setHealth(0);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        Player victim = event.getEntity();
        GameTeam team = lobbyManager.getTeam(victim);
        if (team == null) return;

        Player killer = findKiller(victim);
        lastHits.remove(victim.getUniqueId());
        boolean finalKill = lobbyManager.isBedDestroyed(team);
        boolean inVoid = victim.getLocation().getY() < VOID_Y;

        event.getDrops().clear();
        event.setDroppedExp(0);
        event.setKeepInventory(!finalKill);
        event.setKeepLevel(true);

        List<ItemStack> resources = PlayerKit.takeResources(victim);
        if (killer != null) rewardKiller(killer, resources);

        event.deathMessage(deathMessage(victim, killer, inVoid, finalKill));

        if (finalKill) {
            victim.getInventory().clear();
            lobbyManager.eliminate(victim);
            lobbyManager.scheduleWinCheck();
        }

        Bukkit.getScheduler().runTask(lobbyManager.getPlugin(), () -> {
            if (victim.isOnline() && victim.isDead()) victim.spigot().respawn();
        });
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        GameTeam team = lobbyManager.getTeam(player);
        if (team == null || !lobbyManager.isGameRunning()) return;

        Location spawn = lobbyManager.spawnLocation(team);
        if (spawn != null && !lobbyManager.isEliminated(player)) {
            event.setRespawnLocation(spawn.clone().add(0, 10, 0));
        } else {
            event.setRespawnLocation(player.getWorld().getSpawnLocation());
        }
        Bukkit.getScheduler().runTask(lobbyManager.getPlugin(), () -> lobbyManager.beginRespawn(player));
    }

    @EventHandler(ignoreCancelled = true)
    public void onArmorClick(InventoryClickEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        if (event.getSlotType() == InventoryType.SlotType.ARMOR) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onArmorDrag(InventoryDragEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        if (event.getView().getTopInventory().getType() != InventoryType.CRAFTING) return;
        if (event.getRawSlots().stream().anyMatch(ARMOR_RAW_SLOTS::contains)) event.setCancelled(true);
    }

    @EventHandler
    public void onArmorSwap(PlayerInteractEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = event.getItem();
        if (item != null && PlayerKit.isArmor(item.getType())) event.setCancelled(true);
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        if (!lobbyManager.isGameRunning()) return;
        GameTeam team = lobbyManager.getTeam(event.getPlayer());
        if (team == null) return;
        event.renderer((source, sourceDisplayName, message, viewer) ->
                Component.text("[" + team.displayName() + "] ", team.color())
                        .append(Component.text(source.getName(), team.color()))
                        .append(Component.text(": ", NamedTextColor.GRAY))
                        .append(message.colorIfAbsent(NamedTextColor.WHITE)));
    }

    private Player findKiller(Player victim) {
        Player killer = victim.getKiller();
        if (killer != null && !killer.equals(victim)) return killer;

        Hit hit = lastHits.get(victim.getUniqueId());
        if (hit == null || System.currentTimeMillis() - hit.time() > KILL_CREDIT_MILLIS) return null;
        Player attacker = Bukkit.getPlayer(hit.attacker());
        return attacker != null && attacker.isOnline() ? attacker : null;
    }

    private void rewardKiller(Player killer, List<ItemStack> resources) {
        if (resources.isEmpty() || killer.isDead()) return;
        Map<Material, Integer> totals = new EnumMap<>(Material.class);
        for (ItemStack item : resources) {
            totals.merge(item.getType(), item.getAmount(), Integer::sum);
            PlayerKit.give(killer, item);
        }
        Component message = Component.empty();
        for (Map.Entry<Material, Integer> entry : totals.entrySet()) {
            message = message.append(Component.text("+" + entry.getValue() + " "
                            + Offer.currencyName(entry.getKey()) + " ",
                    Offer.currencyColor(entry.getKey())));
        }
        killer.sendMessage(message);
    }

    private Component deathMessage(Player victim, Player killer, boolean inVoid, boolean finalKill) {
        Component message = lobbyManager.coloredName(victim);
        if (killer != null) {
            message = message.append(Component.text(inVoid ? " was knocked into the void by " : " was killed by ", NamedTextColor.GRAY))
                    .append(lobbyManager.coloredName(killer));
        } else {
            message = message.append(Component.text(inVoid ? " fell into the void" : " died", NamedTextColor.GRAY));
        }
        message = message.append(Component.text(".", NamedTextColor.GRAY));
        if (finalKill) {
            message = message.append(Component.text(" FINAL KILL!", NamedTextColor.AQUA, TextDecoration.BOLD));
        }
        return message;
    }

    private static Player resolveAttacker(Entity damager) {
        if (damager instanceof Player player) return player;
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) return shooter;
        if (damager instanceof TNTPrimed tnt && tnt.getSource() instanceof Player source) return source;
        return null;
    }
}
