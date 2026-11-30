package com.power16.skyblockCopy.menus;

import com.power16.skyblockCopy.SkyblockCopy;
import com.power16.skyblockCopy.commands.GetItemCommand;
import com.power16.skyblockCopy.itemManager.ItemRegistry;
import com.power16.skyblockCopy.itemManager.SkyblockItem;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ItemListMenu {

    private static final Map<Inventory, ItemListMenu> OPEN_MENUS = new HashMap<>();

    private static final int SIZE = 54;
    private static final int ITEMS_PER_PAGE = 45;
    private static final int PREVIOUS_SLOT = 45;
    private static final int CLOSE_SLOT = 49;
    private static final int NEXT_SLOT = 53;

    private final List<SkyblockItem> items = new ArrayList<>(ItemRegistry.getItems());
    private final int page;
    private final int totalPages;
    private final Inventory inventory;

    public ItemListMenu(int requestedPage) {
        totalPages = Math.max(1, (items.size() + ITEMS_PER_PAGE - 1) / ITEMS_PER_PAGE);
        page = Math.max(0, Math.min(requestedPage, totalPages - 1));
        inventory = Bukkit.createInventory(null, SIZE, "Items (" + (page + 1) + "/" + totalPages + ")");
        fill();
    }

    public static ItemListMenu getMenu(Inventory inventory) {
        return OPEN_MENUS.get(inventory);
    }

    public static void remove(Inventory inventory) {
        OPEN_MENUS.remove(inventory);
    }

    private void fill() {
        int start = page * ITEMS_PER_PAGE;

        for (int slot = 0; slot < ITEMS_PER_PAGE && start + slot < items.size(); slot++) {
            inventory.setItem(slot, items.get(start + slot).createItemStack());
        }

        if (page > 0) {
            inventory.setItem(PREVIOUS_SLOT, button(Material.ARROW, ChatColor.YELLOW + "Previous Page"));
        }
        if (page < totalPages - 1) {
            inventory.setItem(NEXT_SLOT, button(Material.ARROW, ChatColor.YELLOW + "Next Page"));
        }
        inventory.setItem(CLOSE_SLOT, button(Material.BARRIER, ChatColor.RED + "Close"));
    }

    private ItemStack button(Material material, String name) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    public void open(Player player) {
        if (player.openInventory(inventory) != null) {
            OPEN_MENUS.put(inventory, this);
        }
    }

    public void handleClick(Player player, int slot) {
        if (slot == PREVIOUS_SLOT && page > 0) {
            Bukkit.getScheduler().runTask(SkyblockCopy.getInstance(),
                    () -> new ItemListMenu(page - 1).open(player));
        } else if (slot == NEXT_SLOT && page < totalPages - 1) {
            Bukkit.getScheduler().runTask(SkyblockCopy.getInstance(),
                    () -> new ItemListMenu(page + 1).open(player));
        } else if (slot == CLOSE_SLOT) {
            Bukkit.getScheduler().runTask(SkyblockCopy.getInstance(), () -> player.closeInventory());
        } else if (slot >= 0 && slot < ITEMS_PER_PAGE) {
            int index = page * ITEMS_PER_PAGE + slot;
            if (index >= items.size()) return;

            SkyblockItem item = items.get(index);
            GetItemCommand.giveItem(player, item);
            player.sendMessage(ChatColor.GREEN + "Gave you " + ChatColor.YELLOW + item.getItemID());
        }
    }
}