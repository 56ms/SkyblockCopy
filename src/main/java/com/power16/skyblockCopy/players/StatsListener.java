package com.power16.skyblockCopy.players;

import com.power16.skyblockCopy.SkyblockCopy;
import com.power16.skyblockCopy.mobs.DamageIndicator;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.Set;

public class StatsListener implements Listener {

    private static final Set<EntityDamageEvent.DamageCause> IGNORES_DEFENSE = Set.of(
            EntityDamageEvent.DamageCause.VOID,
            EntityDamageEvent.DamageCause.KILL,
            EntityDamageEvent.DamageCause.SUICIDE
    );

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        StatsManager.fill(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        StatsManager.clear(event.getPlayer());
    }

    @EventHandler
    public void onSwap(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTask(SkyblockCopy.getInstance(), () -> StatsManager.refresh(player));
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;

        boolean[] crit = new boolean[1];
        double damage = StatsManager.rollDamage(StatsManager.calculate(player), crit);
        event.setDamage(damage);
        event.getEntity().setMetadata(DamageIndicator.CRIT_META,
                new FixedMetadataValue(SkyblockCopy.getInstance(), crit[0]));

        if (crit[0]) {
            event.getEntity().getWorld().spawnParticle(Particle.CRIT,
                    event.getEntity().getLocation().add(0, 1, 0), 20, 0.3, 0.4, 0.3, 0.1);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDamaged(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (IGNORES_DEFENSE.contains(event.getCause())) return;

        double defense = StatsManager.calculate(player).get(Stat.DEFENSE);
        event.setDamage(StatsManager.applyDefense(event.getDamage(), defense));
    }

    @EventHandler
    public void onRegen(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        if (event.getRegainReason() == EntityRegainHealthEvent.RegainReason.SATIATED
                || event.getRegainReason() == EntityRegainHealthEvent.RegainReason.REGEN) {
            event.setCancelled(true);
        }
    }
}