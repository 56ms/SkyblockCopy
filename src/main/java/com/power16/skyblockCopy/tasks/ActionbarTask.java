package com.power16.skyblockCopy.tasks;

import com.power16.skyblockCopy.players.Stat;
import com.power16.skyblockCopy.players.StatsManager;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ActionbarTask extends BukkitRunnable {

    @Override
    public void run() {
        String gap = "       ";

        for (Player player : Bukkit.getOnlinePlayers()) {
            StatsManager.PlayerStats stats = StatsManager.calculate(player);
            int health = (int) Math.ceil(player.getHealth());
            int maxHealth = (int) player.getAttribute(Attribute.MAX_HEALTH).getValue();

            String message = ChatColor.RED + "" + health + "/" + maxHealth + "❤" + gap
                    + ChatColor.GREEN + (int) stats.get(Stat.DEFENSE) + "❈ Defense" + gap
                    + ChatColor.AQUA + (int) StatsManager.getMana(player) + "/"
                    + (int) stats.get(Stat.INTELLIGENCE) + "✎ Mana";

            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(message));
        }
    }
}