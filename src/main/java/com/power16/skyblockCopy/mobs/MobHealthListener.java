package com.power16.skyblockCopy.mobs;

import com.power16.skyblockCopy.SkyblockCopy;
import com.power16.skyblockCopy.mobs.custom.CustomMob;
import com.power16.skyblockCopy.mobs.custom.CustomMobRegistry;
import com.power16.skyblockCopy.mobs.custom.MobDrop;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataType;

import java.util.Set;

public class MobHealthListener implements Listener {
    private static final Set<EntityDamageEvent.DamageCause> BYPASS = Set.of(
            EntityDamageEvent.DamageCause.KILL,
            EntityDamageEvent.DamageCause.VOID,
            EntityDamageEvent.DamageCause.SUICIDE,
            EntityDamageEvent.DamageCause.WORLD_BORDER
    );

    private static final double DEFAULT_MOB_DAMAGE_MULTIPLIER = 5.0;

    private static final Set<EntityDamageEvent.DamageCause> DIRECT_HITS = Set.of(
            EntityDamageEvent.DamageCause.ENTITY_ATTACK,
            EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK,
            EntityDamageEvent.DamageCause.PROJECTILE
    );

    private final MobHealth mobHealth;
    private final DamageIndicator indicators;

    public MobHealthListener(MobHealth mobHealth, DamageIndicator indicators) {
        this.mobHealth = mobHealth;
        this.indicators = indicators;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onMobHitsPlayer(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        LivingEntity attacker = null;
        Entity damager = event.getDamager();
        if (damager instanceof LivingEntity living) attacker = living;
        else if (damager instanceof Projectile projectile && projectile.getShooter() instanceof LivingEntity shooter) attacker = shooter;

        if (attacker == null || !mobHealth.isTracked(attacker)) return;

        double own = mobHealth.getDamage(attacker);
        if (own > 0 && DIRECT_HITS.contains(event.getCause())) {
            event.setDamage(own);
        } else {
            event.setDamage(event.getDamage() * DEFAULT_MOB_DAMAGE_MULTIPLIER);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        mobHealth.attach(event.getEntity());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(EntityDeathEvent event) {
        mobHealth.removeBar(event.getEntity());
    }

    @EventHandler
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        for (Entity entity : event.getEntities()) {
            if (entity instanceof LivingEntity living) mobHealth.attach(living);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof LivingEntity victim)) return;
        if (!mobHealth.isTracked(victim) || victim.isDead()) return;
        if (BYPASS.contains(event.getCause())) return;

        double damage = event.getDamage();
        if (damage <= 0) return;

        Player attacker = findPlayerAttacker(event);
        boolean crit = consumeCrit(victim, event);
        if (attacker != null) indicators.spawn(victim, damage, crit);

        double remaining = mobHealth.applyDamage(victim, damage);
        if (remaining > 0) {
            event.setDamage(0);
            return;
        }

        for (EntityDamageEvent.DamageModifier modifier : EntityDamageEvent.DamageModifier.values()) {
            if (modifier != EntityDamageEvent.DamageModifier.BASE && event.isApplicable(modifier)) {
                event.setDamage(modifier, 0);
            }
        }
        event.setDamage(EntityDamageEvent.DamageModifier.BASE, victim.getHealth() + 1);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onDrops(EntityDeathEvent event) {
        String id = event.getEntity().getPersistentDataContainer()
                .get(CustomMobRegistry.idKey(), PersistentDataType.STRING);
        if (id == null) return;

        CustomMob mob = CustomMobRegistry.get(id);
        if (mob == null) return;

        event.getDrops().clear();
        for (MobDrop drop : mob.getDrops()) {
            ItemStack stack = drop.roll();
            if (stack != null) event.getDrops().add(stack);
        }
    }

    private boolean consumeCrit(LivingEntity victim, EntityDamageEvent event) {
        boolean crit = false;
        if (event instanceof EntityDamageByEntityEvent byEntity && byEntity.getDamager() instanceof Player) {
            for (MetadataValue value : victim.getMetadata(DamageIndicator.CRIT_META)) {
                crit = value.asBoolean();
            }
        }
        victim.removeMetadata(DamageIndicator.CRIT_META, SkyblockCopy.getInstance());
        return crit;
    }

    private Player findPlayerAttacker(EntityDamageEvent event) {
        if (!(event instanceof EntityDamageByEntityEvent byEntity)) return null;

        Entity damager = byEntity.getDamager();
        if (damager instanceof Player player) return player;
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) return shooter;
        return null;
    }
}
