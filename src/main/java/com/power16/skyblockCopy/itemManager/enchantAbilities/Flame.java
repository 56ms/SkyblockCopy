package com.power16.skyblockCopy.itemManager.enchantAbilities;

import com.power16.skyblockCopy.SkyblockCopy;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

public class Flame implements Listener {

    private boolean hasEnchant(ItemStack item) {
        return SkyblockCopy.getInstance().getEnchantManager().hasEnchant(item, new com.power16.skyblockCopy.itemManager.enchantImpl.Flame());
    }


    @EventHandler
    public void entityHitListener(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (!(hasEnchant(player.getItemInHand()))) return;

        event.getEntity().setFireTicks(100);

    }

}


