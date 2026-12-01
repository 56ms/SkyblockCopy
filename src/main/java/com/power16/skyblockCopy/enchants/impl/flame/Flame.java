package com.power16.skyblockCopy.enchants.impl.flame;

import com.power16.skyblockCopy.enchants.SkyblockEnchant;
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
    protected String description(int level) {
        return "Catches enemies on fire and does " + level*50 + " damager per second for 5 seconds!";
    }

    @Override
    protected Integer maxLevel() {
        return 3;
    }

    @Override
    public void onHit(Player player, EntityDamageByEntityEvent event, int level) {
        new FlameRunnable(player, event.getEntity(), level).run();
    }
}
