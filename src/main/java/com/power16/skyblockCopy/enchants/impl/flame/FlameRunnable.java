package com.power16.skyblockCopy.enchants.impl.flame;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class FlameRunnable extends BukkitRunnable {

    public Player player;
    public Entity entity;
    public Integer level;

    FlameRunnable(Player player, Entity entity, Integer level) {
        this.player = player;
        this.entity = entity;
        this.level = level;
        Integer damagePerSecond = level*50;
    }
//            event.getEntity().setFireTicks(100);




    @Override
    public void run() {
    }
}
