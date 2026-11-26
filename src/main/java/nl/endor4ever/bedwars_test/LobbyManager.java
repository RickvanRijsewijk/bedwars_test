package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import nl.endor4ever.bedwars_test.shop.ShopManager;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LobbyManager {
    public enum StartResult { STARTED, ALREADY_RUNNING, NOT_ENOUGH_PLAYERS }

    private static final int MIN_PLAYERS = 2;
    private static final int RESPAWN_SECONDS = 5;
    private static final long GENERATOR_STEP_TICKS = 10L;
    private static final int[] FORGE_INTERVAL_TICKS = {100, 70, 50, 30};

    private final Plugin plugin;
    private final Set<Player> lobbyPlayers = new HashSet<>();
    private final Map<GameTeam, Set<UUID>> teams = new EnumMap<>(GameTeam.class);
    private final Map<GameTeam, Location> teamSpawns = new EnumMap<>(GameTeam.class);
    private final Map<UUID, GameTeam> playerTeams = new ConcurrentHashMap<>();
    private final Set<GameTeam> destroyedBeds = EnumSet.noneOf(GameTeam.class);
    private final Set<UUID> eliminatedPlayers = new HashSet<>();
    private final Set<UUID> respawningPlayers = new HashSet<>();
    private final Map<UUID, ArmorTier> armorTiers = new HashMap<>();
    private final TeamUpgrades upgrades = new TeamUpgrades();
    private final MapResetter mapResetter = new MapResetter();
    private final GameScoreboard scoreboard = new GameScoreboard();
    private final ShopManager shopManager;

    private final GeneratorManager generatorManager;
    private final List<BukkitTask> gameTasks = new ArrayList<>();
    private BukkitTask countdownTask;

    private boolean countdownStarted = false;
    /** Testmodus (/forcestart solo): het potje eindigt niet vanzelf als er maar één team over is. */
    private boolean testMode = false;
    private GameTeam testTeam;
    private volatile boolean gameRunning = false;

    public LobbyManager(Plugin plugin, GameConfig config) {
        this.plugin = plugin;

        // Wereld, team-spawns, generators en shop-plekken komen uit config.yml
        GameTeam.useWorld(config.getWorldName());
        config.getTeamSpawns().forEach((name, location) -> {
            GameTeam team = GameTeam.byName(name);
            if (team != null) teamSpawns.put(team, location);
            else plugin.getLogger().warning("Unknown team '" + name + "' in config.yml (use Red, Blue, Green or Yellow)");
        });
        this.generatorManager = new GeneratorManager(plugin, config.getGenerators());
        this.shopManager = new ShopManager(plugin, config.getShops());
    }

    public Plugin getPlugin() {
        return plugin;
    }

    public ShopManager getShopManager() {
        return shopManager;
    }

    public MapResetter getMapResetter() {
        return mapResetter;
    }

    public TeamUpgrades getUpgrades() {
        return upgrades;
    }

    public boolean isGameRunning() {
        return gameRunning;
    }

    /** Spawnplek van een team: uit config.yml (midden op het blok), anders de standaardplek van het team. */
    public Location spawnLocation(GameTeam team) {
        Location configured = teamSpawns.get(team);
        if (configured == null || configured.getWorld() == null) return team.spawnLocation();
        return configured.clone().add(0.5, 0, 0.5);
    }

    public void addPlayer(Player player) {
        lobbyPlayers.add(player);
        if (lobbyPlayers.size() >= MIN_PLAYERS && !countdownStarted && !gameRunning) {
            startCountdown();
        }
    }

    public void removePlayer(Player player) {
        lobbyPlayers.remove(player);
        if (!gameRunning) {
            GameTeam team = playerTeams.remove(player.getUniqueId());
            if (team != null) {
                Set<UUID> members = teams.get(team);
                if (members != null) members.remove(player.getUniqueId());
            }
        }
    }

    public void handleJoin(Player player) {
        if (!gameRunning) {
            addPlayer(player);
            player.teleport(player.getWorld().getSpawnLocation());
            player.setGameMode(GameMode.ADVENTURE);
            player.sendMessage("Welcome to the Bedwars lobby!");
            return;
        }

        GameTeam team = getTeam(player);
        if (team != null && !isBedDestroyed(team) && !isEliminated(player)) {
            scoreboard.joinTeam(player, team);
            spawnIntoGame(player, team);
            player.sendMessage(Component.text("Welcome back! You are on team ", NamedTextColor.GRAY)
                    .append(team.coloredName()).append(Component.text(".", NamedTextColor.GRAY)));
            Bukkit.getServer().broadcast(coloredName(player).append(Component.text(" rejoined the game.", NamedTextColor.GRAY)));
            return;
        }

        makeSpectator(player);
        if (team != null) {
            player.sendMessage("Your bed was destroyed while you were away. You are now a spectator.");
        } else {
            player.sendMessage("A game is in progress. You are spectating until it ends.");
        }
    }

    public void handleQuit(Player player) {
        GameTeam team = getTeam(player);
        boolean wasInGame = gameRunning && team != null && isAlive(player.getUniqueId());
        respawningPlayers.remove(player.getUniqueId());
        removePlayer(player);

        if (wasInGame) {
            String extra = isBedDestroyed(team) ? " and is eliminated." : ". They can rejoin while their bed stands.";
            Bukkit.getServer().broadcast(coloredName(player).append(Component.text(" left the game" + extra, NamedTextColor.GRAY)));
        }

        scheduleWinCheck();
    }

    public GameTeam getTeam(Player player) {
        return playerTeams.get(player.getUniqueId());
    }

    public Component coloredName(Player player) {
        GameTeam team = getTeam(player);
        return Component.text(player.getName(), team == null ? NamedTextColor.GRAY : team.color());
    }

    public List<Player> getOnlineMembers(GameTeam team) {
        List<Player> members = new ArrayList<>();
        for (UUID uuid : teams.getOrDefault(team, Set.of())) {
            Player member = Bukkit.getPlayer(uuid);
            if (member != null && member.isOnline()) members.add(member);
        }
        return members;
    }

    public boolean isBedDestroyed(GameTeam team) {
        return destroyedBeds.contains(team);
    }

    public void markBedDestroyed(GameTeam team) {
        destroyedBeds.add(team);
        updateScoreboard();
    }

    public void eliminate(Player player) {
        eliminatedPlayers.add(player.getUniqueId());
    }

    public boolean isEliminated(Player player) {
        return eliminatedPlayers.contains(player.getUniqueId());
    }

    public ArmorTier getArmorTier(Player player) {
        return armorTiers.getOrDefault(player.getUniqueId(), ArmorTier.LEATHER);
    }

    public void setArmorTier(Player player, ArmorTier tier) {
        armorTiers.put(player.getUniqueId(), tier);
    }

    public void equip(Player player) {
        GameTeam team = getTeam(player);
        if (team != null) PlayerKit.equip(player, team, getArmorTier(player), upgrades);
    }

    public void applyUpgrades(Player player) {
        GameTeam team = getTeam(player);
        if (team != null) PlayerKit.applyUpgrades(player, team, upgrades);
    }

    public void purchaseUpgrade(GameTeam team, TeamUpgrades.Type type, Player buyer) {
        upgrades.upgrade(team, type);
        int level = upgrades.level(team, type);
        Component message = coloredName(buyer)
                .append(Component.text(" purchased ", NamedTextColor.GRAY))
                .append(Component.text(type.displayName() + " " + level, NamedTextColor.AQUA));
        for (Player member : getOnlineMembers(team)) {
            PlayerKit.applyUpgrades(member, team, upgrades);
            member.sendMessage(message);
        }
    }

    private boolean isAlive(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null || !player.isOnline() || eliminatedPlayers.contains(uuid)) return false;
        return player.getGameMode() == GameMode.SURVIVAL || respawningPlayers.contains(uuid);
    }

    private long countAlive(GameTeam team) {
        return teams.getOrDefault(team, Set.of()).stream().filter(this::isAlive).count();
    }

    private boolean isTeamAlive(GameTeam team) {
        if (!isBedDestroyed(team)) return true;
        return countAlive(team) > 0;
    }

    public void scheduleWinCheck() {
        if (gameRunning) Bukkit.getScheduler().runTask(plugin, this::checkWinCondition);
    }

    public void checkWinCondition() {
        if (!gameRunning) return;

        boolean anyoneOnline = playerTeams.keySet().stream().anyMatch(this::isAlive);
        if (!anyoneOnline) {
            endGame(null);
            return;
        }

        // In de testmodus speelt maar één team; het potje stopt via /endgame of als niemand meer leeft
        if (testMode) return;

        List<GameTeam> aliveTeams = teams.keySet().stream().filter(this::isTeamAlive).toList();
        if (aliveTeams.size() <= 1) {
            endGame(aliveTeams.isEmpty() ? null : aliveTeams.get(0));
        }
    }

    public void makeSpectator(Player player) {
        World world = GameTeam.world();
        player.teleport(world != null ? world.getSpawnLocation() : player.getWorld().getSpawnLocation());
        player.setGameMode(GameMode.SPECTATOR);
        scoreboard.joinSpectators(player);
    }

    public void beginRespawn(Player player) {
        if (!gameRunning || !player.isOnline()) return;
        GameTeam team = getTeam(player);
        if (team == null) return;

        if (isEliminated(player)) {
            player.getInventory().clear();
            makeSpectator(player);
            player.showTitle(Title.title(
                    Component.text("ELIMINATED!", NamedTextColor.RED, TextDecoration.BOLD),
                    Component.text("You are now a spectator", NamedTextColor.GRAY)));
            player.sendMessage(Component.text("Your bed is destroyed! You are now a spectator until the game ends.", NamedTextColor.RED));
            scheduleWinCheck();
            return;
        }

        UUID uuid = player.getUniqueId();
        respawningPlayers.add(uuid);
        player.setGameMode(GameMode.SPECTATOR);

        new BukkitRunnable() {
            int seconds = RESPAWN_SECONDS;

            @Override
            public void run() {
                if (!gameRunning || !player.isOnline() || !respawningPlayers.contains(uuid)) {
                    respawningPlayers.remove(uuid);
                    cancel();
                    return;
                }
                if (seconds <= 0) {
                    respawningPlayers.remove(uuid);
                    cancel();
                    spawnIntoGame(player, team);
                    player.showTitle(Title.title(Component.text("RESPAWNED!", NamedTextColor.GREEN, TextDecoration.BOLD), Component.empty()));
                    return;
                }
                player.showTitle(Title.title(
                        Component.text("YOU DIED!", NamedTextColor.RED, TextDecoration.BOLD),
                        Component.text("Respawning in " + seconds + "...", NamedTextColor.YELLOW),
                        Title.Times.times(Duration.ZERO, Duration.ofMillis(1200), Duration.ZERO)));
                seconds--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void spawnIntoGame(Player player, GameTeam team) {
        Location spawn = spawnLocation(team);
        if (spawn != null) player.teleport(spawn);
        player.setGameMode(GameMode.SURVIVAL);
        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth != null) player.setHealth(maxHealth.getValue());
        player.setFoodLevel(20);
        player.setSaturation(5f);
        player.setFireTicks(0);
        player.setFallDistance(0);
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
        PlayerKit.equip(player, team, getArmorTier(player), upgrades);
    }

    public StartResult forceStart() {
        if (gameRunning) return StartResult.ALREADY_RUNNING;
        if (lobbyPlayers.size() < MIN_PLAYERS) return StartResult.NOT_ENOUGH_PLAYERS;

        cancelCountdown();
        startGame();
        return StartResult.STARTED;
    }

    /**
     * Start een testpotje dat ook met 1 speler werkt (alleen voor ontwikkelaars).
     * Met {@code team} kies je in welk team de spelers komen, zodat je ook de bedden van
     * andere teams kunt slopen. Het potje eindigt met /endgame of als niemand meer leeft.
     */
    public StartResult forceStartTest(GameTeam team) {
        if (gameRunning) return StartResult.ALREADY_RUNNING;
        if (lobbyPlayers.isEmpty()) return StartResult.NOT_ENOUGH_PLAYERS;

        cancelCountdown();
        testMode = true;
        testTeam = team;
        startGame();
        Bukkit.getServer().broadcast(Component.text("TEST MODE: the game won't end by itself. Use /endgame to stop it.",
                NamedTextColor.LIGHT_PURPLE));
        return StartResult.STARTED;
    }

    /** Beëindigt het lopende potje zonder winnaar (/endgame). */
    public boolean forceEnd() {
        if (!gameRunning) return false;
        endGame(null);
        return true;
    }

    public boolean isTestMode() {
        return testMode;
    }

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
                    startGame();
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

    private void clearRoundState() {
        teams.clear();
        playerTeams.clear();
        destroyedBeds.clear();
        eliminatedPlayers.clear();
        respawningPlayers.clear();
        armorTiers.clear();
        upgrades.reset();
    }

    private void startGame() {
        clearRoundState();

        List<Player> players = new ArrayList<>(lobbyPlayers);
        Collections.shuffle(players);
        GameTeam[] order = GameTeam.values();

        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            GameTeam team = testMode && testTeam != null ? testTeam : order[i % order.length];
            playerTeams.put(player.getUniqueId(), team);
            teams.computeIfAbsent(team, k -> new HashSet<>()).add(player.getUniqueId());
        }

        gameRunning = true;

        for (Player player : players) {
            GameTeam team = getTeam(player);
            player.getInventory().clear();
            scoreboard.joinTeam(player, team);
            spawnIntoGame(player, team);
            player.sendMessage(Component.text("You are on team ", NamedTextColor.GRAY)
                    .append(team.coloredName()).append(Component.text("!", NamedTextColor.GRAY)));
        }
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (getTeam(online) == null) makeSpectator(online);
        }

        shopManager.spawnShopkeepers();
        startGameTasks();
        Bukkit.getServer().broadcast(Component.text("Bedwars has begun!"));
    }

    public void endGame(GameTeam winner) {
        if (!gameRunning) return;

        cancelCountdown();
        stopGameTasks();
        gameRunning = false;
        testMode = false;
        testTeam = null;

        announceWinner(winner);
        mapResetter.reset();
        shopManager.removeShopkeepers();
        scoreboard.reset();

        clearRoundState();
        lobbyPlayers.clear();

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.isDead()) player.spigot().respawn();
            player.closeInventory();
            player.getInventory().clear();
            AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
            if (maxHealth != null) player.setHealth(maxHealth.getValue());
            player.setFoodLevel(20);
            player.setFireTicks(0);
            player.teleport(player.getWorld().getSpawnLocation());
            player.setGameMode(GameMode.ADVENTURE);
            addPlayer(player);
        }
    }

    public void shutdown() {
        cancelCountdown();
        stopGameTasks();
        mapResetter.reset();
        shopManager.removeShopkeepers();
        if (gameRunning) scoreboard.reset();
        gameRunning = false;
    }

    private void announceWinner(GameTeam winner) {
        Component message;
        Component title;
        if (winner == null) {
            message = Component.text("The game has ended without a winner.", NamedTextColor.GRAY);
            title = Component.text("Game over", NamedTextColor.GRAY);
        } else {
            message = Component.text("GAME OVER > ", NamedTextColor.WHITE, TextDecoration.BOLD)
                    .append(Component.text("Team " + winner.displayName() + " has won the game!", winner.color())
                            .decoration(TextDecoration.BOLD, false));
            title = Component.text("Team " + winner.displayName() + " wins!", winner.color());
        }
        Bukkit.getServer().broadcast(message);
        Bukkit.getServer().showTitle(Title.title(title, Component.empty()));
    }

    private void updateScoreboard() {
        if (!gameRunning) return;
        List<Component> lines = new ArrayList<>();
        lines.add(Component.empty());
        for (GameTeam team : GameTeam.values()) {
            if (!teams.containsKey(team)) continue;
            Component status = isBedDestroyed(team)
                    ? Component.text("✘", NamedTextColor.RED, TextDecoration.BOLD)
                    : Component.text("✔", NamedTextColor.GREEN, TextDecoration.BOLD);
            lines.add(Component.text(team.letter() + " ", team.color(), TextDecoration.BOLD)
                    .append(Component.text(team.displayName() + ": ", NamedTextColor.WHITE).decoration(TextDecoration.BOLD, false))
                    .append(status)
                    .append(Component.text(" " + countAlive(team) + " alive", NamedTextColor.GRAY).decoration(TextDecoration.BOLD, false)));
        }
        lines.add(Component.text(" "));
        scoreboard.setLines(lines);
    }

    private void startGameTasks() {
        stopGameTasks();

        // Diamond en emerald (met tiers) komen uit config.yml; ijzer en goud uit de team-forge hieronder
        generatorManager.start();

        Map<GameTeam, Integer> forgeProgress = new EnumMap<>(GameTeam.class);
        gameTasks.add(new BukkitRunnable() {
            @Override
            public void run() {
                for (GameTeam team : GameTeam.values()) {
                    int progress = forgeProgress.merge(team, (int) GENERATOR_STEP_TICKS, Integer::sum);
                    if (progress < FORGE_INTERVAL_TICKS[upgrades.level(team, TeamUpgrades.Type.FORGE)]) continue;
                    forgeProgress.put(team, 0);
                    Location generator = team.generatorLocation();
                    drop(generator, Material.IRON_INGOT);
                    drop(generator, Material.GOLD_INGOT);
                }
            }
        }.runTaskTimer(plugin, 0L, GENERATOR_STEP_TICKS));

        gameTasks.add(new BukkitRunnable() {
            @Override
            public void run() {
                updateScoreboard();
            }
        }.runTaskTimer(plugin, 0L, 10L));
    }

    private void drop(Location location, Material material) {
        if (location == null || location.getWorld() == null) return;
        Location center = location.clone().add(0.5, 1, 0.5);
        center.getWorld().dropItemNaturally(center, new ItemStack(material));
    }

    private void stopGameTasks() {
        generatorManager.stop();
        for (BukkitTask task : gameTasks) {
            task.cancel();
        }
        gameTasks.clear();
    }
}
