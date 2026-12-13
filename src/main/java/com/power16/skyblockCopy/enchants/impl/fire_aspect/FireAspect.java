package com.power16.skyblockCopy.enchants.impl.fire_aspect;

import com.power16.skyblockCopy.enchants.SkyblockEnchant;
import com.power16.skyblockCopy.items.ItemType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class FireAspect extends SkyblockEnchant {

    public Integer getDamagePerLevel() {return 50;}

    @Override
    protected String enchantID() {
        return "fire_aspect";
    }

    @Override
    protected String enchantName() {
        return "Fire Aspect";
    }

    @Override
    protected String description(int level) {
        return "Catches enemies on fire and does " + (level*getDamagePerLevel()) + " damage per second for 5 seconds!";
    }

    @Override
    protected Integer maxLevel() {
        return 3;
    }

    @Override
    protected ItemType[] allowedItemTypes() {
        return new ItemType[]{ItemType.Sword};
    }

    @Override
    public void onHit(Player player, EntityDamageByEntityEvent event, int level) {
        if (!(event.getEntity() instanceof LivingEntity target)) return;
        FireAspectRunnable.apply(player, target, level);
    }
}
