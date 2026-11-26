package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.List;

public class GameScoreboard {
    private static final String SPECTATORS = "spectators";
    private static final String LINE_CODES = "0123456789abcdef";
    private static final int MAX_LINES = 15;

    private final Scoreboard board;
    private final Objective sidebar;

    public GameScoreboard() {
        board = Bukkit.getScoreboardManager().getNewScoreboard();

        for (GameTeam gameTeam : GameTeam.values()) {
            Team team = board.registerNewTeam(gameTeam.name());
            team.color(gameTeam.color());
            team.prefix(Component.text("[" + gameTeam.letter() + "] ", gameTeam.color()));
            team.setAllowFriendlyFire(false);
        }

        Team spectators = board.registerNewTeam(SPECTATORS);
        spectators.color(NamedTextColor.GRAY);
        spectators.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);

        sidebar = board.registerNewObjective("bedwars", Criteria.DUMMY,
                Component.text("BED WARS", NamedTextColor.YELLOW, TextDecoration.BOLD));
        sidebar.setDisplaySlot(DisplaySlot.SIDEBAR);

        for (int i = 0; i < MAX_LINES; i++) {
            board.registerNewTeam("line" + i).addEntry(entry(i));
        }
    }

    public void show(Player player) {
        player.setScoreboard(board);
    }

    public void joinTeam(Player player, GameTeam gameTeam) {
        show(player);
        Team team = board.getTeam(gameTeam.name());
        if (team != null) team.addEntry(player.getName());
        player.playerListName(Component.text("[" + gameTeam.letter() + "] " + player.getName(), gameTeam.color()));
    }

    public void joinSpectators(Player player) {
        show(player);
        Team team = board.getTeam(SPECTATORS);
        if (team != null) team.addEntry(player.getName());
        player.playerListName(Component.text(player.getName(), NamedTextColor.GRAY));
    }

    public void setLines(List<Component> lines) {
        int count = Math.min(lines.size(), MAX_LINES);
        for (int i = 0; i < MAX_LINES; i++) {
            String entry = entry(i);
            if (i < count) {
                Team line = board.getTeam("line" + i);
                if (line != null) line.prefix(lines.get(i));
                sidebar.getScore(entry).setScore(count - i);
            } else {
                board.resetScores(entry);
            }
        }
    }

    public void reset() {
        for (Team team : board.getTeams()) {
            if (team.getName().startsWith("line")) continue;
            for (String entry : team.getEntries()) {
                team.removeEntry(entry);
            }
        }
        for (int i = 0; i < MAX_LINES; i++) {
            board.resetScores(entry(i));
        }
        Scoreboard main = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.setScoreboard(main);
            player.playerListName(null);
        }
    }

    private static String entry(int index) {
        return "§" + LINE_CODES.charAt(index) + "§r";
    }
}
