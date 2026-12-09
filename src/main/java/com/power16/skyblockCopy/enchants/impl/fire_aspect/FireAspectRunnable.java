package com.power16.skyblockCopy.enchants.impl.fire_aspect;

import com.power16.skyblockCopy.SkyblockCopy;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FireAspectRunnable extends BukkitRunnable implements Listener {

    private static final Map<UUID, FireAspectRunnable> ACTIVE = new HashMap<>();
    private static final int SECONDS = 5;

    private Player player;
    private final LivingEntity target;
    private int damagePerSecond;
    private int secondsLeft;

    private FireAspectRunnable(LivingEntity target) {
        this.target = target;
    }

    public static void apply(Player player, LivingEntity target, int level) {
        FireAspectRunnable task = ACTIVE.get(target.getUniqueId());

        if (task == null) {
            task = new FireAspectRunnable(target);
            ACTIVE.put(target.getUniqueId(), task);
            Bukkit.getPluginManager().registerEvents(task, SkyblockCopy.getInstance());
            task.runTaskTimer(SkyblockCopy.getInstance(), 20L, 20L);
        }

        task.player = player;
        task.damagePerSecond = level * new FireAspect().getDamagePerLevel();
        task.secondsLeft = SECONDS;
        target.setFireTicks(SECONDS * 20);
    }

    @Override
    public void run() {
        if (!target.isValid() || target.isInWater()) {
            stop();
            return;
        }

        // Keeps kill credit for Telekinesis
        if (target.getKiller() == null) target.setKiller(player);

        target.damage(damagePerSecond);
        secondsLeft--;

        if (secondsLeft <= 0) stop();
    }

    private void stop() {
        cancel();
        HandlerList.unregisterAll(this);
        ACTIVE.remove(target.getUniqueId());
        target.setFireTicks(0);
    }

    @EventHandler
    public void onFireTicks(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FIRE_TICK) return;
        if (!event.getEntity().equals(target)) return;

        event.setCancelled(true);
    }
}