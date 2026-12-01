package com.power16.skyblockCopy.enchants.impl.flame;

import com.power16.skyblockCopy.SkyblockCopy;
import com.power16.skyblockCopy.enchants.SkyblockEnchant;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class Flame extends SkyblockEnchant {

    public Integer getDamagePerLevel() {return 50;}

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
        return "Catches enemies on fire and does " + (level*getDamagePerLevel()) + " damager per second for 5 seconds!";
    }

    @Override
    protected Integer maxLevel() {
        return 3;
    }

    @Override
    public void onHit(Player player, EntityDamageByEntityEvent event, int level) {
        if (!(event.getEntity() instanceof LivingEntity target)) return;
        FlameRunnable.apply(player, target, level);
    }
}
