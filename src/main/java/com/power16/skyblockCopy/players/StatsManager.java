package com.power16.skyblockCopy.players;

import com.power16.skyblockCopy.items.ItemRegistry;
import com.power16.skyblockCopy.items.SkyblockItem;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StatsManager {

    private static final double HEALTH_REGEN_PER_SECOND = 0.015; // 1.5% of max health
    private static final double MANA_REGEN_PER_SECOND = 0.02;    // 2% of max mana
    private static final Map<UUID, Double> MANA = new HashMap<>();

    public static class PlayerStats {
        private final EnumMap<Stat, Double> values = new EnumMap<>(Stat.class);

        PlayerStats() {
            for (Stat stat : Stat.values()) values.put(stat, (double) stat.getBase());
        }

        public double get(Stat stat) { return values.get(stat); }

        void add(Stat stat, double amount) { values.merge(stat, amount, Double::sum); }
    }

    /** Base stats + the held item + worn armor. */
    public static PlayerStats calculate(Player player) {
        PlayerStats stats = new PlayerStats();
        PlayerInventory inv = player.getInventory();

        addItem(stats, inv.getItemInMainHand(), EquipmentSlot.HAND);
        addItem(stats, inv.getHelmet(), EquipmentSlot.HEAD);
        addItem(stats, inv.getChestplate(), EquipmentSlot.CHEST);
        addItem(stats, inv.getLeggings(), EquipmentSlot.LEGS);
        addItem(stats, inv.getBoots(), EquipmentSlot.FEET);

        return stats;
    }

    private static void addItem(PlayerStats stats, ItemStack stack, EquipmentSlot slot) {
        if (stack == null || stack.getType().isAir() || !stack.hasItemMeta()) return;

        String id = stack.getItemMeta().getPersistentDataContainer()
                .get(SkyblockItem.ID_KEY, PersistentDataType.STRING);
        if (id == null) return;

        SkyblockItem item = ItemRegistry.get(id);
        if (item == null || item.getEquipmentSlot() != slot) return;

        item.getBaseStats().forEach(stats::add);
    }

    /** Hypixel formula: (5 + weapon damage) * (1 + strength/100) * (1 + crit damage/100 on a crit). */
    public static double rollDamage(PlayerStats stats, boolean[] critOut) {
        double damage = (5 + stats.get(Stat.DAMAGE)) * (1 + stats.get(Stat.STRENGTH) / 100.0);

        boolean crit = Math.random() * 100 < stats.get(Stat.CRIT_CHANCE);
        if (crit) damage *= 1 + stats.get(Stat.CRIT_DAMAGE) / 100.0;

        if (critOut != null && critOut.length > 0) critOut[0] = crit;
        return damage;
    }

    /** Hypixel formula: damage taken is multiplied by 100 / (100 + defense). */
    public static double applyDefense(double damage, double defense) {
        return damage * 100.0 / (100.0 + Math.max(0, defense));
    }

    /** Applies max health, health bar scaling and walk speed. Returns the fresh stats. */
    public static PlayerStats refresh(Player player) {
        PlayerStats stats = calculate(player);

        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        double health = Math.max(1, stats.get(Stat.HEALTH));
        if (maxHealth != null && maxHealth.getBaseValue() != health) {
            maxHealth.setBaseValue(health);
        }
        if (maxHealth != null && player.getHealth() > maxHealth.getValue()) {
            player.setHealth(maxHealth.getValue());
        }

        player.setHealthScaled(true);
        player.setHealthScale(20.0);
        player.setWalkSpeed((float) Math.min(1.0, 0.2 * stats.get(Stat.SPEED) / 100.0));

        return stats;
    }

    /** Called once per second for every online player. */
    public static void tick(Player player) {
        PlayerStats stats = refresh(player);

        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth != null && !player.isDead() && player.getHealth() < maxHealth.getValue()) {
            double healed = player.getHealth() + maxHealth.getValue() * HEALTH_REGEN_PER_SECOND;
            player.setHealth(Math.min(maxHealth.getValue(), healed));
        }

        double maxMana = stats.get(Stat.INTELLIGENCE);
        double mana = MANA.getOrDefault(player.getUniqueId(), maxMana);
        MANA.put(player.getUniqueId(), Math.min(maxMana, mana + maxMana * MANA_REGEN_PER_SECOND));
    }

    /** Heals to full health and mana, used on join. */
    public static void fill(Player player) {
        PlayerStats stats = refresh(player);
        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth != null) player.setHealth(maxHealth.getValue());
        MANA.put(player.getUniqueId(), stats.get(Stat.INTELLIGENCE));
    }

    public static double getMana(Player player) {
        double max = calculate(player).get(Stat.INTELLIGENCE);
        return Math.min(MANA.getOrDefault(player.getUniqueId(), max), max);
    }

    /** Takes the mana if the player has enough. */
    public static boolean removeMana(Player player, double amount) {
        double current = getMana(player);
        if (current < amount) return false;
        MANA.put(player.getUniqueId(), current - amount);
        return true;
    }

    public static void clear(Player player) {
        MANA.remove(player.getUniqueId());
    }
}