package com.power16.skyblockCopy.commands;

import com.power16.skyblockCopy.SkyblockCopy;
import com.power16.skyblockCopy.enchants.EnchantRegistry;
import com.power16.skyblockCopy.enchants.SkyblockEnchant;
import com.power16.skyblockCopy.items.ItemRegistry;
import com.power16.skyblockCopy.items.SkyblockItem;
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
import java.util.Locale;

public class GetItemCommand implements CommandExecutor, TabCompleter {

    public static final String BOOK_ID = "enchanted_book";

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
            items.removeIf(i -> i.getItemID().equals(BOOK_ID));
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

        SkyblockItem item = ItemRegistry.get(args[0]);
        if (item == null) {
            player.sendMessage(ChatColor.RED + "Unknown item: " + args[0]);
            return true;
        }

        if (item.getItemID().equals(BOOK_ID)) {
            giveBook(player, label, item, args);
            return true;
        }

        if (args.length != 1) {
            sendUsage(player, label);
            return true;
        }

        giveItem(player, item);
        player.sendMessage(ChatColor.GREEN + "Gave you " + ChatColor.YELLOW + item.getItemID());
        return true;
    }

    private void giveBook(Player player, String label, SkyblockItem book, String[] args) {
        if (args.length < 2 || args.length > 3) {
            player.sendMessage(ChatColor.RED + "Usage: /" + label + " " + BOOK_ID + " <enchant> [level]");
            return;
        }

        SkyblockEnchant enchant = EnchantRegistry.get(args[1].toLowerCase(Locale.ROOT));
        if (enchant == null) {
            player.sendMessage(ChatColor.RED + "Unknown enchant: " + args[1]);
            return;
        }

        int level = 1;
        if (args.length == 3) {
            try {
                level = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                player.sendMessage(ChatColor.RED + "Level must be a whole number.");
                return;
            }
        }

        if (level < 1 || level > enchant.getMaxLevel()) {
            player.sendMessage(ChatColor.RED + "Level must be between 1 and " + enchant.getMaxLevel() + ".");
            return;
        }

        ItemStack stack = book.createItemStack();
        SkyblockCopy.getInstance().getEnchantManager().addEnchant(stack, enchant, level);
        giveStack(player, stack);
        player.sendMessage(ChatColor.GREEN + "Gave you a " + enchant.getName() + " " + level + " book.");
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
        } else if (args.length == 2 && args[0].equalsIgnoreCase(BOOK_ID)) {
            String typed = args[1].toLowerCase();

            for (String id : EnchantRegistry.getEnchants().keySet()) {
                if (id.startsWith(typed)) suggestions.add(id);
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase(BOOK_ID)) {
            SkyblockEnchant enchant = EnchantRegistry.get(args[1].toLowerCase(Locale.ROOT));

            if (enchant != null) {
                for (int level = 1; level <= enchant.getMaxLevel(); level++) {
                    String text = String.valueOf(level);
                    if (text.startsWith(args[2])) suggestions.add(text);
                }
            }
        }

        return suggestions;
    }

    private void sendUsage(Player player, String label) {
        player.sendMessage(ChatColor.RED + "Usage: /" + label);
        player.sendMessage(ChatColor.RED + "Usage: /" + label + " <id>");
        player.sendMessage(ChatColor.RED + "Usage: /" + label + " " + BOOK_ID + " <enchant> [level]");
        player.sendMessage(ChatColor.RED + "Usage: /" + label + " random [amount]");
    }

    public static void giveItem(Player player, SkyblockItem item) {
        giveStack(player, item.createItemStack());
    }

    private static void giveStack(Player player, ItemStack stack) {
        for (ItemStack leftover : player.getInventory().addItem(stack).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
    }
}