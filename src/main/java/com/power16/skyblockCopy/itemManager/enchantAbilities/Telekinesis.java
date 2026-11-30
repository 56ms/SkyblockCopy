package com.power16.skyblockCopy.itemManager.enchantAbilities;

import com.power16.skyblockCopy.SkyblockCopy;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

public class Telekinesis implements Listener {

    private boolean hasEnchant(ItemStack item) {
        return SkyblockCopy.getInstance().getEnchantManager().hasEnchant(item, new com.power16.skyblockCopy.itemManager.enchantImpl.Telekinesis());
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (!(hasEnchant(event.getPlayer().getItemInHand()))) return;

        for (ItemStack item : event.getBlock().getDrops()) {
            event.getPlayer().getInventory().addItem(item);
        }
        event.setDropItems(false);

    }

    @EventHandler
    public void onMobKill(EntityDeathEvent event ) {

        Player player = (Player) event.getDamageSource().getCausingEntity();

        if (!(event.getDamageSource().getCausingEntity() instanceof Player) || (!(hasEnchant(player.getItemInHand())))) return;

        for (ItemStack item : event.getDrops()) {
            player.getInventory().addItem(item);
        }

        event.getDrops().clear();


    }


}
