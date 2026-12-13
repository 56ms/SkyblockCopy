package com.power16.skyblockCopy.mobs;

import com.power16.skyblockCopy.SkyblockCopy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class MobHealth {

    private static final double NAME_OFFSET = 0.0;

    private static final long TEXT_REFRESH_TICKS = 20;

    private static final int MAX_UNSEEN_TICKS = 100;

    private static final class Bar {
        final LivingEntity mob;
        ArmorStand stand;
        boolean seenValid;
        int unseenTicks;

        Bar(LivingEntity mob) {
            this.mob = mob;
        }
    }

    private final SkyblockCopy plugin;
    private final NamespacedKey healthKey;
    private final NamespacedKey maxHealthKey;
    private final NamespacedKey damageKey;
    private final Map<UUID, Bar> bars = new HashMap<>();
    private BukkitTask task;
    private long tickCount;

    public MobHealth(SkyblockCopy plugin) {
        this.plugin = plugin;
        this.healthKey = new NamespacedKey(plugin, "mob_health");
        this.maxHealthKey = new NamespacedKey(plugin, "mob_max_health");
        this.damageKey = new NamespacedKey(plugin, "mob_damage");
    }

    // ------------------------------------------------------------------ lifecycle

    public void start() {
        if (task != null) return;
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
    }

    public void stop() {
        if (task != null) task.cancel();
        task = null;
        for (Bar bar : new ArrayList<>(bars.values())) removeStand(bar);
        bars.clear();
    }

    public boolean isTracked(Entity entity) {
        return entity instanceof LivingEntity
                && !(entity instanceof Player)
                && !(entity instanceof ArmorStand);
    }

    public boolean isManaged(LivingEntity entity) {
        return entity.getPersistentDataContainer().has(maxHealthKey, PersistentDataType.DOUBLE);
    }


    public void attach(LivingEntity entity) {
        if (!isTracked(entity)) return;

        init(entity);
        entity.setCustomNameVisible(false); // the armor stand shows the name instead
        bars.putIfAbsent(entity.getUniqueId(), new Bar(entity));
    }

    public void removeBar(LivingEntity entity) {
        Bar bar = bars.remove(entity.getUniqueId());
        if (bar != null) removeStand(bar);
    }

    // ------------------------------------------------------------------ health data

    public void init(LivingEntity entity) {
        if (!isTracked(entity) || isManaged(entity)) return;

        AttributeInstance attribute = entity.getAttribute(Attribute.MAX_HEALTH);
        double max = attribute != null ? attribute.getValue() : entity.getHealth();
        max = sanitizeMax(max);
        double health = Math.max(0, Math.min(entity.getHealth(), max));

        write(entity, health, max);
    }

    public void init(LivingEntity entity, double maxHealth) {
        if (!isTracked(entity)) return;

        maxHealth = sanitizeMax(maxHealth);
        write(entity, maxHealth, maxHealth);
    }

    public double getMaxHealth(LivingEntity entity) {
        init(entity);
        return entity.getPersistentDataContainer().getOrDefault(maxHealthKey, PersistentDataType.DOUBLE, 1.0);
    }

    public double getHealth(LivingEntity entity) {
        init(entity);
        double max = getMaxHealth(entity);
        return Math.min(entity.getPersistentDataContainer().getOrDefault(healthKey, PersistentDataType.DOUBLE, max), max);
    }

    public int getLevel(LivingEntity entity) {
        return levelOf(getMaxHealth(entity));
    }

    public void setHealth(LivingEntity entity, double health) {
        init(entity);
        health = Math.max(0, health);
        write(entity, health, Math.max(getMaxHealth(entity), health));
    }

    public void setMaxHealth(LivingEntity entity, double maxHealth, boolean refill) {
        init(entity);
        maxHealth = sanitizeMax(maxHealth);
        write(entity, refill ? maxHealth : Math.min(getHealth(entity), maxHealth), maxHealth);
    }

    public void heal(LivingEntity entity, double amount) {
        if (amount <= 0) return;
        setHealth(entity, Math.min(getMaxHealth(entity), getHealth(entity) + amount));
    }

    // ------------------------------------------------------------------ attack damage

    public void setDamage(LivingEntity entity, double damage) {
        entity.getPersistentDataContainer().set(damageKey, PersistentDataType.DOUBLE, Math.max(0, damage));
    }

    public double getDamage(LivingEntity entity) {
        return entity.getPersistentDataContainer().getOrDefault(damageKey, PersistentDataType.DOUBLE, -1.0);
    }

    // ------------------------------------------------------------------ damage

    public double applyDamage(LivingEntity entity, double amount) {
        double remaining = Math.max(0, getHealth(entity) - Math.max(0, amount));
        setHealth(entity, remaining);
        return remaining;
    }

    public boolean damage(LivingEntity entity, double amount, Player attacker) {
        if (entity.isDead() || !isTracked(entity)) return false;

        if (applyDamage(entity, amount) > 0) return false;

        kill(entity, attacker);
        return true;
    }

    public void kill(LivingEntity entity, Player attacker) {
        if (entity.isDead()) return;

        entity.getPersistentDataContainer().set(healthKey, PersistentDataType.DOUBLE, 0.0);
        if (attacker != null) entity.setKiller(attacker);
        entity.setHealth(0);
    }

    // ------------------------------------------------------------------ name bar

    public String barText(LivingEntity entity) {
        double max = getMaxHealth(entity);
        double health = getHealth(entity);
        double fraction = max <= 0 ? 0 : health / max;
        ChatColor healthColor = fraction > 0.5 ? ChatColor.GREEN : fraction > 0.25 ? ChatColor.YELLOW : ChatColor.RED;

        var shared = plugin.getSharedMethods();
        return ChatColor.GRAY + "[Lvl " + levelOf(max) + "] "
                + ChatColor.WHITE + nameOf(entity) + " "
                + healthColor + shared.formatCompact(health, true)
                + ChatColor.WHITE + "/"
                + ChatColor.GREEN + shared.formatCompact(max, false);
    }

    private void tick() {
        tickCount++;
        boolean refreshText = tickCount % TEXT_REFRESH_TICKS == 0;

        // Iterate over a copy: spawning a stand fires events that other plugins may react to.
        for (Bar bar : new ArrayList<>(bars.values())) {
            LivingEntity mob = bar.mob;

            if (!mob.isValid()) {
                // Dead, despawned or its chunk unloaded. A brand-new mob is not valid until it is added to the world.
                if (bar.seenValid || ++bar.unseenTicks > MAX_UNSEEN_TICKS) {
                    removeStand(bar);
                    bars.remove(mob.getUniqueId());
                }
                continue;
            }
            bar.seenValid = true;

            Location target = mob.getLocation().add(0, mob.getHeight() + NAME_OFFSET, 0);

            if (bar.stand == null || !bar.stand.isValid()) {
                bar.stand = spawnStand(target, barText(mob));
                continue;
            }

            if (refreshText) bar.stand.setCustomName(barText(mob));

            Location current = bar.stand.getLocation();
            if (current.getWorld() != target.getWorld() || current.distanceSquared(target) > 1.0E-4) {
                bar.stand.teleport(target);
            }
        }
    }

    private void refresh(LivingEntity entity) {
        Bar bar = bars.get(entity.getUniqueId());
        if (bar != null && bar.stand != null && bar.stand.isValid()) {
            bar.stand.setCustomName(barText(entity));
        }
    }

    private ArmorStand spawnStand(Location location, String text) {
        return location.getWorld().spawn(location, ArmorStand.class, stand -> {
            stand.setVisible(false);
            stand.setMarker(true);        // no hitbox, so players hit the mob behind it
            stand.setGravity(false);
            stand.setInvulnerable(true);
            stand.setSilent(true);
            stand.setPersistent(false);   // never saved, recreated when the mob loads
            stand.setCustomName(text);
            stand.setCustomNameVisible(true);
        });
    }

    private void removeStand(Bar bar) {
        if (bar.stand != null) {
            bar.stand.remove();
            bar.stand = null;
        }
    }

    // ------------------------------------------------------------------ helpers

    private void write(LivingEntity entity, double health, double max) {
        PersistentDataContainer data = entity.getPersistentDataContainer();
        data.set(maxHealthKey, PersistentDataType.DOUBLE, max);
        data.set(healthKey, PersistentDataType.DOUBLE, health);
        refresh(entity);
    }

    private static int levelOf(double max) {
        return Math.max(0, Math.getExponent(Math.max(1.0, max)));
    }

    private static double sanitizeMax(double value) {
        if (Double.isNaN(value) || value < 1) return 1;
        if (Double.isInfinite(value)) return Double.MAX_VALUE;
        return value;
    }

    private String nameOf(LivingEntity entity) {
        String custom = entity.getCustomName();
        if (custom != null && !custom.isBlank()) return custom;

        StringBuilder pretty = new StringBuilder();
        for (String word : entity.getType().name().toLowerCase(Locale.ROOT).split("_")) {
            if (word.isEmpty()) continue;
            if (pretty.length() > 0) pretty.append(' ');
            pretty.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return pretty.toString();
    }
}
