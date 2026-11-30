package com.power16.skyblockCopy.listeners;

import com.power16.skyblockCopy.menus.ItemListMenu;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class ItemListMenuListener implements Listener {

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        ItemListMenu menu = ItemListMenu.getMenu(event.getView().getTopInventory());
        if (menu == null) return;

        event.setCancelled(true);

        if (event.getWhoClicked() instanceof Player player) {
            menu.handleClick(player, event.getRawSlot());
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (ItemListMenu.getMenu(event.getView().getTopInventory()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        ItemListMenu.remove(event.getInventory());
    }
}