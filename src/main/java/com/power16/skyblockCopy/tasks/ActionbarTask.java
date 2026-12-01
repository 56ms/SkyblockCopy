package com.power16.skyblockCopy.tasks;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ActionbarTask extends BukkitRunnable {

    @Override
    public void run() {
        String gap = "       ";

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendActionBar(ChatColor.RED + "Health: 100/100" + gap
                    + ChatColor.GREEN + "Defense: 0" + gap
                    + ChatColor.AQUA + "Mana: 100/100");
        }
    }
}