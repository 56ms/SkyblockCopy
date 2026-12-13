package com.power16.skyblockCopy.mobs.custom;

import com.power16.skyblockCopy.SkyblockCopy;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public abstract class CustomMob {
    protected abstract String mobID();

    protected abstract String displayName();

    protected abstract EntityType baseType();

    protected double maxHealth() { return 0; }

    protected double damage() { return 0; }

    protected List<MobDrop> drops() { return List.of(); }

    protected ItemStack helmet() { return null; }
    protected ItemStack chestplate() { return null; }
    protected ItemStack leggings() { return null; }
    protected ItemStack boots() { return null; }
    protected ItemStack mainHand() { return null; }
    protected ItemStack offHand() { return null; }

    protected void setup(LivingEntity entity) {}

    public String getMobID() { return mobID(); }

    public List<MobDrop> getDrops() { return drops(); }

    public String getDisplayName() { return displayName(); }

    public EntityType getBaseType() { return baseType(); }

    public LivingEntity spawn(Location location) {
        return spawn(location, null, null);
    }

    public LivingEntity spawn(Location location, String nameOverride, Double healthOverride) {
        return spawn(location, nameOverride, healthOverride, null);
    }

    public LivingEntity spawn(Location location, String nameOverride, Double healthOverride, Double damageOverride) {
        Class<? extends Entity> type = baseType().getEntityClass();
        if (type == null || !LivingEntity.class.isAssignableFrom(type) || location.getWorld() == null) return null;

        String name = ChatColor.translateAlternateColorCodes('&', nameOverride != null ? nameOverride : displayName());
        double health = healthOverride != null ? healthOverride : maxHealth();
        double damage = damageOverride != null ? damageOverride : damage();

        Entity spawned = location.getWorld().spawn(location, type, entity -> {
            if (!(entity instanceof LivingEntity living)) return;

            living.setCustomName(name);
            living.setCustomNameVisible(false);

            EntityEquipment equipment = living.getEquipment();
            if (equipment != null) {
                equip(equipment, EquipmentSlot.HEAD, helmet());
                equip(equipment, EquipmentSlot.CHEST, chestplate());
                equip(equipment, EquipmentSlot.LEGS, leggings());
                equip(equipment, EquipmentSlot.FEET, boots());
                equip(equipment, EquipmentSlot.HAND, mainHand());
                equip(equipment, EquipmentSlot.OFF_HAND, offHand());
            }

            living.getPersistentDataContainer().set(CustomMobRegistry.idKey(), PersistentDataType.STRING, mobID());

            setup(living);

            if (health > 0) {
                SkyblockCopy.getInstance().getMobHealth().init(living, health);
            }
            if (damage > 0) {
                SkyblockCopy.getInstance().getMobHealth().setDamage(living, damage);
            }
        });

        return spawned instanceof LivingEntity living ? living : null;
    }

    private static void equip(EntityEquipment equipment, EquipmentSlot slot, ItemStack item) {
        if (item == null) return;
        equipment.setItem(slot, item);
        switch (slot) {
            case HEAD -> equipment.setHelmetDropChance(0f);
            case CHEST -> equipment.setChestplateDropChance(0f);
            case LEGS -> equipment.setLeggingsDropChance(0f);
            case FEET -> equipment.setBootsDropChance(0f);
            case HAND -> equipment.setItemInMainHandDropChance(0f);
            case OFF_HAND -> equipment.setItemInOffHandDropChance(0f);
            default -> {}
        }
    }

    protected static ItemStack gear(Material material) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setUnbreakable(true);
            stack.setItemMeta(meta);
        }
        return stack;
    }
}