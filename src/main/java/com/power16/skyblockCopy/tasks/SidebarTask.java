package com.power16.skyblockCopy.tasks;

import com.power16.skyblockCopy.data.ProfileManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SidebarTask extends BukkitRunnable {

    private static final int LINES = 13;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yy");

    private final ProfileManager profileManager;
    private final Map<UUID, Scoreboard> boards = new HashMap<>();

    public SidebarTask(ProfileManager profileManager) {
        this.profileManager = profileManager;
    }

    @Override
    public void run() {
        boards.keySet().removeIf(uuid -> {
            Player p = Bukkit.getPlayer(uuid);
            return p == null || !p.isOnline();
        });

        String date = LocalDate.now().format(DATE_FORMAT);

        for (Player player : Bukkit.getOnlinePlayers()) {
            Scoreboard board = boards.computeIfAbsent(player.getUniqueId(), uuid -> createBoard());

            if (player.getScoreboard() != board) {
                player.setScoreboard(board);
            }

            update(player, board, date);
        }
    }

    private Scoreboard createBoard() {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();

        Objective objective = board.registerNewObjective(
                "sidebar", "dummy",
                ChatColor.YELLOW.toString() + ChatColor.BOLD + "SKYBLOCK");
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        for (int i = 0; i < LINES; i++) {
            String entry = ChatColor.values()[i].toString();
            board.registerNewTeam("line" + i).addEntry(entry);
            objective.getScore(entry).setScore(LINES - i); // line 0 is at the top
        }

        return board;
    }

    private void update(Player player, Scoreboard board, String date) {
        long ticks = player.getWorld().getTime();
        long hour = (ticks / 1000 + 6) % 24;
        long minute = (ticks % 1000) * 60 / 1000 / 10 * 10;
        String time = String.format("%d:%02d%s",
                hour % 12 == 0 ? 12 : hour % 12, minute, hour < 12 ? "am" : "pm");

        UUID uuid = player.getUniqueId();

        setLine(board, 0, "&7" + date + " &8m1A");
        setLine(board, 1, "");
        setLine(board, 2, "&f Early Spring 1st");
        setLine(board, 3, "&7 " + time);
        setLine(board, 4, "&7 ⏣ &aYour Island");
        setLine(board, 5, "");
        setLine(board, 6, "&fPurse: &6" + formatValue(uuid, "coins"));
        setLine(board, 7, "&fBits: &b" + formatValue(uuid, "bits"));
        setLine(board, 8, "");
        setLine(board, 9, "&fObjective");
        setLine(board, 10, "&eBreak a log");
        setLine(board, 11, "");
        setLine(board, 12, "&ewww.yourserver.net");
    }

    private String formatValue(UUID uuid, String key) {
        Object value = profileManager.getPlayerDataValue(uuid, key);

        double amount = value instanceof Number number ? number.doubleValue() : 0;

        return String.format("%,.0f", amount);
    }

    private void setLine(Scoreboard board, int line, String text) {
        Team team = board.getTeam("line" + line);
        if (team != null) {
            team.setPrefix(ChatColor.translateAlternateColorCodes('&', text));
        }
    }
}