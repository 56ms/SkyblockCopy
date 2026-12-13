package com.power16.skyblockCopy.mobs.custom;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public record MobDrop(ItemStack item, double chance, int min, int max) {
    public static MobDrop of(Material material, double chance, int min, int max) {
        return new MobDrop(new ItemStack(material), chance, min, max);
    }

    public static MobDrop of(ItemStack item, double chance, int min, int max) {
        return new MobDrop(item, chance, min, max);
    }

    public ItemStack roll() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (random.nextDouble() >= chance) return null;

        int low = Math.max(1, Math.min(min, max));
        int high = Math.max(low, Math.max(min, max));
        ItemStack stack = item.clone();
        stack.setAmount(random.nextInt(low, high + 1));
        return stack;
    }
}
