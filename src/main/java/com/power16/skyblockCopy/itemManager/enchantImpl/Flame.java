package com.power16.skyblockCopy.itemManager.enchantImpl;

import com.power16.skyblockCopy.itemManager.SkyblockEnchant;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class Flame extends SkyblockEnchant {
    @Override
    protected String enchantID() {
        return "flame";
    }

    @Override
    protected String enchantName() {
        return "Flame";
    }

    @Override
    protected String description() {
        return "Catches enemies on fire for 5 seconds when hit.";
    }

    @Override
    protected Integer maxLevel() {
        return 1;
    }

    @Override
    public void onHit(Player player, EntityDamageByEntityEvent event, int level) {
        event.getEntity().setFireTicks(100);
    }
}
