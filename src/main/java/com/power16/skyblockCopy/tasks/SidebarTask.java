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

public class SidebarTask extends BukkitRunnable {

    private static final int LINES = 13;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yy");

    private final Player player;
    private final ProfileManager profileManager;
    private final Scoreboard board;

    public SidebarTask(Player player, ProfileManager profileManager) {
        this.player = player;
        this.profileManager = profileManager;
        this.board = Bukkit.getScoreboardManager().getNewScoreboard();

        Objective objective = board.registerNewObjective(
                "sidebar", "dummy",
                ChatColor.YELLOW.toString() + ChatColor.BOLD + "SKYBLOCK");
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        for (int i = 0; i < LINES; i++) {
            String entry = ChatColor.values()[i].toString();
            board.registerNewTeam("line" + i).addEntry(entry);
            objective.getScore(entry).setScore(LINES - i); // line 0 is at the top
        }

        player.setScoreboard(board);
    }

    @Override
    public void run() {
        if (!player.isOnline()) {
            cancel();
            return;
        }

        String date = LocalDate.now().format(DATE_FORMAT);

        long ticks = player.getWorld().getTime();
        long hour = (ticks / 1000 + 6) % 24;
        long minute = (ticks % 1000) * 60 / 1000 / 10 * 10; // 10-minute steps
        String time = String.format("%d:%02d%s",
                hour % 12 == 0 ? 12 : hour % 12, minute, hour < 12 ? "am" : "pm");

        setLine(0, "&7" + date + " &8m1A");
        setLine(1, "");
        setLine(2, "&f Early Spring 1st");
        setLine(3, "&7 " + time);
        setLine(4, "&7 ⏣ &aYour Island");
        setLine(5, "");
        setLine(6, "&fPurse: &6" + formatValue("coins"));
        setLine(7, "&fBits: &b" + formatValue("bits"));
        setLine(8, "");
        setLine(9, "&fObjective");
        setLine(10, "&eBreak a log");
        setLine(11, "");
        setLine(12, "&ewww.yourserver.net");
    }

    private String formatValue(String key) {
        Object value = profileManager.getPlayerDataValue(player.getUniqueId(), key);

        double amount = value instanceof Number number ? number.doubleValue() : 0;

        return String.format("%,.0f", amount);
    }

    private void setLine(int line, String text) {
        Team team = board.getTeam("line" + line);
        if (team != null) {
            team.setPrefix(ChatColor.translateAlternateColorCodes('&', text));
        }
    }
}