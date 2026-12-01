package com.power16.skyblockCopy.tasks;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

public class SidebarTask extends BukkitRunnable {


    private Player player;
    SidebarTask(Player player) {

        this.player = player;
    }


    @Override
    public void run() {
//        Scoreboard sidebar = new ScoreboardManager().getNewScoreboard().
//
//
//        player.setScoreboard();
    }
}
