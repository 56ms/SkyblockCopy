package com.power16.skyblockCopy.enchants.impl.telekinesis;

import com.power16.skyblockCopy.enchants.SkyblockEnchant;
import com.power16.skyblockCopy.items.ItemType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class Telekinesis extends SkyblockEnchant {
    @Override
    protected String enchantID() {
        return "telekinesis";
    }

    @Override
    protected String enchantName() {
        return "Telekinesis";
    }

    @Override
    protected String description(int level) {
        return "Allows you to automatically pickup blocks when broken and mob drops when killed.";
    }

    @Override
    protected Integer maxLevel() {
        return 1;
    }

    @Override
    protected ItemType[] allowedItemTypes() {
        return ItemType.values();
    }

    @Override
    public void onBlockDrop(Player player, BlockDropItemEvent event, int level) {
        for (Item drop : event.getItems()) {
            give(player, drop.getItemStack());
        }
        event.getItems().clear();
    }

    @Override
    public void onKill(Player player, EntityDeathEvent event, int level) {
        if (event.getEntity() instanceof Player) return; // mob drops only

        for (ItemStack item : event.getDrops()) {
            give(player, item);
        }
        event.getDrops().clear();
    }

    private void give(Player player, ItemStack item) {
        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item.clone());
        leftovers.values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
    }
}
