package com.power16.skyblockCopy.commands;

import com.power16.skyblockCopy.itemManager.ItemRegistry;
import com.power16.skyblockCopy.itemManager.SkyblockItem;
import com.power16.skyblockCopy.menus.ItemListMenu;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GetItemCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        if (args.length == 0) {
            new ItemListMenu(0).open(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("random")) {
            if (args.length > 2) {
                sendUsage(player, label);
                return true;
            }

            int amount = 1;
            if (args.length == 2) {
                try {
                    amount = Integer.parseInt(args[1]);
                } catch (NumberFormatException e) {
                    player.sendMessage(ChatColor.RED + "Amount must be a whole number.");
                    return true;
                }
            }

            if (amount < 1) {
                player.sendMessage(ChatColor.RED + "Amount must be at least 1.");
                return true;
            }

            List<SkyblockItem> items = new ArrayList<>(ItemRegistry.getItems());
            if (items.isEmpty()) {
                player.sendMessage(ChatColor.RED + "No items registered.");
                return true;
            }

            amount = Math.min(amount, items.size());
            Collections.shuffle(items);

            player.sendMessage(ChatColor.GREEN + "Gave " + amount + " random item(s):");
            for (SkyblockItem item : items.subList(0, amount)) {
                giveItem(player, item);
                player.sendMessage(ChatColor.GRAY + " - " + ChatColor.YELLOW + item.getItemID());
            }
            return true;
        }

        if (args.length != 1) {
            sendUsage(player, label);
            return true;
        }

        SkyblockItem item = ItemRegistry.get(args[0]);
        if (item == null) {
            player.sendMessage(ChatColor.RED + "Unknown item: " + args[0]);
            return true;
        }

        giveItem(player, item);
        player.sendMessage(ChatColor.GREEN + "Gave you " + ChatColor.YELLOW + item.getItemID());
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        List<String> suggestions = new ArrayList<>();

        if (args.length == 1) {
            String typed = args[0].toLowerCase();

            if ("random".startsWith(typed)) suggestions.add("random");

            for (SkyblockItem item : ItemRegistry.getItems()) {
                if (item.getItemID().toLowerCase().startsWith(typed)) {
                    suggestions.add(item.getItemID());
                }
            }
        }

        return suggestions;
    }

    private void sendUsage(Player player, String label) {
        player.sendMessage(ChatColor.RED + "Usage: /" + label);
        player.sendMessage(ChatColor.RED + "Usage: /" + label + " <id>");
        player.sendMessage(ChatColor.RED + "Usage: /" + label + " random [amount]");
    }

    public static void giveItem(Player player, SkyblockItem item) {
        for (ItemStack leftover : player.getInventory().addItem(item.createItemStack()).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
    }
}