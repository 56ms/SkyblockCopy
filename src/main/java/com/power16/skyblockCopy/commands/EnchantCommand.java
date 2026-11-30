package com.power16.skyblockCopy.commands;

import com.power16.skyblockCopy.itemManager.EnchantManager;
import com.power16.skyblockCopy.itemManager.EnchantRegistry;
import com.power16.skyblockCopy.itemManager.SkyblockEnchant;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class EnchantCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        if (args.length != 2) {
            player.sendMessage(ChatColor.RED + "Usage: /" + label + " <id> <level>");
            return true;
        }

        SkyblockEnchant enchant = EnchantRegistry.get(args[0]);
        if (enchant == null) {
            player.sendMessage(ChatColor.RED + "Unknown enchant: " + args[0]);
            return true;
        }

        int level;
        try {
            level = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + "Level must be a whole number.");
            return true;
        }

        if (level < 1 || level > enchant.getMaxLevel()) {
            player.sendMessage(ChatColor.RED + "Level must be between 1 and " + enchant.getMaxLevel() + ".");
            return true;
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Hold an item first.");
            return true;
        }

        new EnchantManager().addEnchant(item, enchant, level);
        player.getInventory().setItemInMainHand(item);
        player.sendMessage(ChatColor.GREEN + "Added " + enchant.getName() + " " + level + " to your item.");

        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        List<String> suggestions = new ArrayList<>();

        if (args.length == 1) {
            String typed = args[0].toLowerCase();

            for (String id : EnchantRegistry.getEnchants().keySet()) {
                if (id.toLowerCase().startsWith(typed)) {
                    suggestions.add(id);
                }
            }
        } else if (args.length == 2) {
            SkyblockEnchant enchant = EnchantRegistry.get(args[0]);

            if (enchant != null) {
                for (int level = 1; level <= enchant.getMaxLevel(); level++) {
                    String text = String.valueOf(level);
                    if (text.startsWith(args[1])) {
                        suggestions.add(text);
                    }
                }
            }
        }
        return suggestions;
    }
}