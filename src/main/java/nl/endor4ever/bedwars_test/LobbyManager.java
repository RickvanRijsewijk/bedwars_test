package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class LobbyManager {
    private final Set<Player> lobbyPlayers = new HashSet<>();
    private final Map<String, List<Player>> teams = new HashMap<>();
    private final Map<String, Location> teamSpawns = new HashMap<>();
    private final Map<UUID, String> playerTeams = new HashMap<>();
    private final Set<String> destroyedBeds = new HashSet<>();
    private final Plugin plugin;

    private final List<Location> ironGoldSpawners = new ArrayList<>();
    private final List<Location> diamondSpawners = new ArrayList<>();
    private final List<Location> emeraldSpawners = new ArrayList<>();

    private boolean countdownStarted = false;
    private boolean gameRunning = false;

    public LobbyManager(Plugin plugin) {
        this.plugin = plugin;

        // Configure your team spawns here
        teamSpawns.put("Red",    new Location(Bukkit.getWorld("world1"), 0, 66, -79));
        teamSpawns.put("Blue",   new Location(Bukkit.getWorld("world1"), 0, 66, 79));
        teamSpawns.put("Green",  new Location(Bukkit.getWorld("world1"),  79, 66, 0));
        teamSpawns.put("Yellow", new Location(Bukkit.getWorld("world1"),   -79, 66, 0));
    }

    /* =========================
       Public API for listeners
       ========================= */
    public void addPlayer(Player player) {
        lobbyPlayers.add(player);

        if (lobbyPlayers.size() >= 2 && !countdownStarted && !gameRunning) {
            startCountdown();
        }
    }

    public void removePlayer(Player player) {
        lobbyPlayers.remove(player);

        String team = playerTeams.remove(player.getUniqueId());
        if (team != null) {
            List<Player> list = teams.get(team);
            if (list != null) list.remove(player);
        }
    }

    public String getPlayerTeam(Player player) {
        return playerTeams.get(player.getUniqueId());
    }

    public Location getTeamSpawn(String team) {
        return teamSpawns.get(team);
    }

    public boolean isBedDestroyed(String team) {
        return destroyedBeds.contains(team);
    }

    public void markBedDestroyed(String team) {
        destroyedBeds.add(team);
    }

    public boolean isGameRunning() {
        return gameRunning;
    }

    public boolean forceStart() {
        if (gameRunning) return false;

        countdownStarted = false;

        assignTeamsAndTeleport();
        return true;
    }

    /* =========================
       Game flow
       ========================= */
    private void startCountdown() {
        countdownStarted = true;

        new BukkitRunnable() {
            int seconds = 30;

            @Override
            public void run() {
                if (lobbyPlayers.size() < 2) {
                    countdownStarted = false;
                    Bukkit.getServer().broadcast(Component.text("Not enough players. Countdown stopped."));
                    cancel();
                    return;
                }

                if (seconds <= 0) {
                    assignTeamsAndTeleport();
                    cancel();
                    return;
                }

                if (seconds % 10 == 0 || seconds <= 5) {
                    Bukkit.getServer().broadcast(Component.text("Game starts in " + seconds + " seconds!"));
                }
                seconds--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void assignTeamsAndTeleport() {
        // reset round state
        teams.clear();
        playerTeams.clear();
        destroyedBeds.clear();

        List<Player> players = new ArrayList<>(lobbyPlayers);
        Collections.shuffle(players);

        List<String> teamNames = new ArrayList<>(teamSpawns.keySet());
        int idx = 0;

        for (Player p : players) {
            String team = teamNames.get(idx % teamNames.size());
            playerTeams.put(p.getUniqueId(), team);
            teams.computeIfAbsent(team, k -> new ArrayList<>()).add(p);

            Location spawn = teamSpawns.get(team);
            if (spawn != null) p.teleport(spawn);
            p.sendMessage("You are on team " + team + "!");
            p.setGameMode(GameMode.SURVIVAL);
            idx++;
        }

        gameRunning = true;
        setupOreSpawners();
        startOreSpawning();
        Bukkit.getServer().broadcast(Component.text("Bedwars has begun!"));
    }

    public void endGame() {
        gameRunning = false;
        countdownStarted = false;
        teams.clear();
        playerTeams.clear();
        destroyedBeds.clear();
    }

    public void setupOreSpawners() {
        World world = Bukkit.getWorld("world1");

        // Iron & Gold
        ironGoldSpawners.add(new Location(world, 82, 65, 0));
        ironGoldSpawners.add(new Location(world, 0, 65, 82));
        ironGoldSpawners.add(new Location(world, -82, 65, 0));
        ironGoldSpawners.add(new Location(world, 0, 65, -82));

        // Diamond
        diamondSpawners.add(new Location(world, 31, 67, 29));
        diamondSpawners.add(new Location(world, -29, 67, 31));
        diamondSpawners.add(new Location(world, -31, 67, -29));
        diamondSpawners.add(new Location(world, 29, 67, -31));

        // Emerald
        emeraldSpawners.add(new Location(world, 8, 71, 12));
        emeraldSpawners.add(new Location(world, -7, 71, -11));
    }

    public void startOreSpawning() {
        // Iron & Gold elke 5 seconds
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Location loc : ironGoldSpawners) {
                    Location center = new Location(loc.getWorld(), loc.getX() + 0.5, loc.getY() + 1, loc.getZ() + 0.5);
                    center.getWorld().dropItemNaturally(center, new ItemStack(Material.IRON_INGOT));
                    center.getWorld().dropItemNaturally(center, new ItemStack(Material.GOLD_INGOT));
                }
            }
        }.runTaskTimer(plugin, 0L, 100L); // 100 ticks = 5 seconds

        // Diamond every 15 seconds
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Location loc : diamondSpawners) {
                    Location center = new Location(loc.getWorld(), loc.getX() + 0.5, loc.getY() + 1, loc.getZ() + 0.5);
                    center.getWorld().dropItemNaturally(center, new ItemStack(Material.DIAMOND));
                }
            }
        }.runTaskTimer(plugin, 0L, 300L); // 300 ticks = 15 seconds

        // Emerald every 30 seconds
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Location loc : emeraldSpawners) {
                    Location center = new Location(loc.getWorld(), loc.getX() + 0.5, loc.getY() + 1, loc.getZ() + 0.5);
                    center.getWorld().dropItemNaturally(center, new ItemStack(Material.EMERALD));
                }
            }
        }.runTaskTimer(plugin, 0L, 600L); // 600 ticks = 30 seconds
    }
}
