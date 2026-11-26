package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class LobbyManager {
    public enum StartResult { STARTED, ALREADY_RUNNING, NOT_ENOUGH_PLAYERS }

    private static final int MIN_PLAYERS = 2;

    private final Set<Player> lobbyPlayers = new HashSet<>();
    private final Map<String, Set<UUID>> teams = new HashMap<>();
    private final Map<String, Location> teamSpawns = new HashMap<>();
    private final Map<UUID, String> playerTeams = new HashMap<>();
    private final Set<String> destroyedBeds = new HashSet<>();
    private final Set<UUID> eliminatedPlayers = new HashSet<>();
    private final MapResetter mapResetter = new MapResetter();
    private final Plugin plugin;

    private final List<Location> ironGoldSpawners = new ArrayList<>();
    private final List<Location> diamondSpawners = new ArrayList<>();
    private final List<Location> emeraldSpawners = new ArrayList<>();
    private final List<BukkitTask> generatorTasks = new ArrayList<>();
    private BukkitTask countdownTask;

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

        if (lobbyPlayers.size() >= MIN_PLAYERS && !countdownStarted && !gameRunning) {
            startCountdown();
        }
    }

    public void removePlayer(Player player) {
        lobbyPlayers.remove(player);

        // Tijdens een potje blijft de teamindeling (op UUID) bewaard, zodat de speler kan terugkomen.
        if (!gameRunning) {
            String team = playerTeams.remove(player.getUniqueId());
            if (team != null) {
                Set<UUID> members = teams.get(team);
                if (members != null) members.remove(player.getUniqueId());
            }
        }
    }

    /**
     * Wordt aangeroepen als een speler joint. Buiten een potje gaat de speler de lobby in.
     * Tijdens een potje: een speler die al in een team zat en wiens bed nog staat, doet weer mee;
     * alle anderen worden spectator.
     */
    public void handleJoin(Player player) {
        if (!gameRunning) {
            addPlayer(player);
            player.teleport(player.getWorld().getSpawnLocation());
            player.setGameMode(GameMode.ADVENTURE);
            player.sendMessage("Welcome to the Bedwars lobby!");
            return;
        }

        String team = getPlayerTeam(player);
        if (team != null && !isBedDestroyed(team) && !isEliminated(player)) {
            Location spawn = teamSpawns.get(team);
            if (spawn != null) player.teleport(spawn);
            player.setGameMode(GameMode.SURVIVAL);
            player.sendMessage("Welcome back! You are on team " + team + ".");
            Bukkit.getServer().broadcast(Component.text(player.getName() + " rejoined the game.", NamedTextColor.GRAY));
            return;
        }

        makeSpectator(player);
        if (team != null) {
            player.sendMessage("Your bed was destroyed while you were away. You are now a spectator.");
        } else {
            player.sendMessage("A game is in progress. You are spectating until it ends.");
        }
    }

    /** Wordt aangeroepen als een speler de server verlaat. */
    public void handleQuit(Player player) {
        boolean wasInGame = gameRunning && getPlayerTeam(player) != null
                && player.getGameMode() == GameMode.SURVIVAL;
        removePlayer(player);

        if (wasInGame) {
            String team = getPlayerTeam(player);
            String extra = isBedDestroyed(team) ? " and is eliminated." : ". They can rejoin while their bed stands.";
            Bukkit.getServer().broadcast(Component.text(player.getName() + " left the game" + extra, NamedTextColor.GRAY));
        }

        // Tijdens het quit-event is de speler nog online, dus pas een tick later controleren
        scheduleWinCheck();
    }

    /* =========================
       Eliminatie en win-conditie
       ========================= */
    public void eliminate(Player player) {
        eliminatedPlayers.add(player.getUniqueId());
    }

    public boolean isEliminated(Player player) {
        return eliminatedPlayers.contains(player.getUniqueId());
    }

    /** Een speler leeft als hij online is, in survival speelt en niet definitief dood is. */
    private boolean isAlive(UUID uuid) {
        Player p = Bukkit.getPlayer(uuid);
        return p != null && p.isOnline() && p.getGameMode() == GameMode.SURVIVAL
                && !eliminatedPlayers.contains(uuid);
    }

    /** Een team is pas uit als het geen bed meer heeft én geen levende spelers. */
    private boolean isTeamAlive(String team) {
        if (!isBedDestroyed(team)) return true;
        return teams.getOrDefault(team, Set.of()).stream().anyMatch(this::isAlive);
    }

    /**
     * Controleert de win-conditie een tick later, zodat het lopende event (bed breken,
     * respawnen, leaven) eerst helemaal afgehandeld is.
     */
    public void scheduleWinCheck() {
        if (gameRunning) Bukkit.getScheduler().runTask(plugin, this::checkWinCondition);
    }

    /** Beëindigt het potje als er nog maar één team over is (of niemand meer meespeelt). */
    public void checkWinCondition() {
        if (!gameRunning) return;

        boolean anyoneOnline = playerTeams.keySet().stream().anyMatch(this::isAlive);
        if (!anyoneOnline) {
            endGame(null);
            return;
        }

        List<String> aliveTeams = teams.keySet().stream().filter(this::isTeamAlive).toList();
        if (aliveTeams.size() <= 1) {
            endGame(aliveTeams.isEmpty() ? null : aliveTeams.get(0));
        }
    }

    public MapResetter getMapResetter() {
        return mapResetter;
    }

    public void makeSpectator(Player player) {
        Location spectate = teamSpawns.values().stream().filter(Objects::nonNull).findFirst()
                .map(l -> l.getWorld().getSpawnLocation()).orElse(player.getWorld().getSpawnLocation());
        player.teleport(spectate);
        player.setGameMode(GameMode.SPECTATOR);
        setSpectatorCollision(player);
    }

    public void setSpectatorCollision(Player player) {
        org.bukkit.scoreboard.Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        org.bukkit.scoreboard.Team team = scoreboard.getTeam("spectators");
        if (team == null) {
            team = scoreboard.registerNewTeam("spectators");
            team.setOption(org.bukkit.scoreboard.Team.Option.COLLISION_RULE, org.bukkit.scoreboard.Team.OptionStatus.NEVER);
        }
        team.addEntry(player.getName());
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

    public StartResult forceStart() {
        if (gameRunning) return StartResult.ALREADY_RUNNING;
        if (lobbyPlayers.size() < MIN_PLAYERS) return StartResult.NOT_ENOUGH_PLAYERS;

        cancelCountdown();
        assignTeamsAndTeleport();
        return StartResult.STARTED;
    }

    /* =========================
       Game flow
       ========================= */
    private void startCountdown() {
        countdownStarted = true;

        countdownTask = new BukkitRunnable() {
            int seconds = 30;

            @Override
            public void run() {
                if (lobbyPlayers.size() < MIN_PLAYERS) {
                    Bukkit.getServer().broadcast(Component.text("Not enough players. Countdown stopped."));
                    cancelCountdown();
                    return;
                }

                if (seconds <= 0) {
                    cancelCountdown();
                    assignTeamsAndTeleport();
                    return;
                }

                if (seconds % 10 == 0 || seconds <= 5) {
                    Bukkit.getServer().broadcast(Component.text("Game starts in " + seconds + " seconds!"));
                }
                seconds--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void cancelCountdown() {
        if (countdownTask != null) {
            countdownTask.cancel();
            countdownTask = null;
        }
        countdownStarted = false;
    }

    private void assignTeamsAndTeleport() {
        // reset round state
        teams.clear();
        playerTeams.clear();
        destroyedBeds.clear();
        eliminatedPlayers.clear();

        List<Player> players = new ArrayList<>(lobbyPlayers);
        Collections.shuffle(players);

        List<String> teamNames = new ArrayList<>(teamSpawns.keySet());
        int idx = 0;

        for (Player p : players) {
            String team = teamNames.get(idx % teamNames.size());
            playerTeams.put(p.getUniqueId(), team);
            teams.computeIfAbsent(team, k -> new HashSet<>()).add(p.getUniqueId());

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

    /** Beëindigt het potje: winnaar melden, map resetten en iedereen terug naar de lobby. */
    public void endGame(String winner) {
        if (!gameRunning) return;

        cancelCountdown();
        stopOreSpawning();
        gameRunning = false;

        announceWinner(winner);
        mapResetter.reset();

        teams.clear();
        playerTeams.clear();
        destroyedBeds.clear();
        eliminatedPlayers.clear();
        lobbyPlayers.clear();

        org.bukkit.scoreboard.Team spectators =
                Bukkit.getScoreboardManager().getMainScoreboard().getTeam("spectators");

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.isDead()) p.spigot().respawn();
            if (spectators != null) spectators.removeEntry(p.getName());
            p.getInventory().clear();
            p.setHealth(p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue());
            p.setFoodLevel(20);
            p.setFireTicks(0);
            p.teleport(p.getWorld().getSpawnLocation());
            p.setGameMode(GameMode.ADVENTURE);
            addPlayer(p); // start automatisch een nieuwe countdown bij genoeg spelers
        }
    }

    /** Bij het uitschakelen van de plugin de map netjes terugzetten. */
    public void shutdown() {
        cancelCountdown();
        stopOreSpawning();
        mapResetter.reset();
    }

    private void announceWinner(String winner) {
        Component message;
        Component title;
        if (winner == null) {
            message = Component.text("The game has ended without a winner.", NamedTextColor.GRAY);
            title = Component.text("Game over", NamedTextColor.GRAY);
        } else {
            message = Component.text("GAME OVER > ", NamedTextColor.WHITE, net.kyori.adventure.text.format.TextDecoration.BOLD)
                    .append(Component.text("Team " + winner + " has won the game!", NamedTextColor.GOLD));
            title = Component.text("Team " + winner + " wins!", NamedTextColor.GOLD);
        }
        Bukkit.getServer().broadcast(message);
        Bukkit.getServer().showTitle(net.kyori.adventure.title.Title.title(title, Component.empty()));
    }

    public void setupOreSpawners() {
        ironGoldSpawners.clear();
        diamondSpawners.clear();
        emeraldSpawners.clear();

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
        stopOreSpawning(); // nooit dubbele generator-taken

        // Iron & Gold elke 5 seconds
        generatorTasks.add(new BukkitRunnable() {
            @Override
            public void run() {
                for (Location loc : ironGoldSpawners) {
                    Location center = new Location(loc.getWorld(), loc.getX() + 0.5, loc.getY() + 1, loc.getZ() + 0.5);
                    center.getWorld().dropItemNaturally(center, new ItemStack(Material.IRON_INGOT));
                    center.getWorld().dropItemNaturally(center, new ItemStack(Material.GOLD_INGOT));
                }
            }
        }.runTaskTimer(plugin, 0L, 100L)); // 100 ticks = 5 seconds

        // Diamond every 15 seconds
        generatorTasks.add(new BukkitRunnable() {
            @Override
            public void run() {
                for (Location loc : diamondSpawners) {
                    Location center = new Location(loc.getWorld(), loc.getX() + 0.5, loc.getY() + 1, loc.getZ() + 0.5);
                    center.getWorld().dropItemNaturally(center, new ItemStack(Material.DIAMOND));
                }
            }
        }.runTaskTimer(plugin, 0L, 300L)); // 300 ticks = 15 seconds

        // Emerald every 30 seconds
        generatorTasks.add(new BukkitRunnable() {
            @Override
            public void run() {
                for (Location loc : emeraldSpawners) {
                    Location center = new Location(loc.getWorld(), loc.getX() + 0.5, loc.getY() + 1, loc.getZ() + 0.5);
                    center.getWorld().dropItemNaturally(center, new ItemStack(Material.EMERALD));
                }
            }
        }.runTaskTimer(plugin, 0L, 600L)); // 600 ticks = 30 seconds
    }

    public void stopOreSpawning() {
        for (BukkitTask task : generatorTasks) {
            task.cancel();
        }
        generatorTasks.clear();
    }
}
