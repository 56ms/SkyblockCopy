package com.power16.skyblockCopy.enchants;

import com.power16.skyblockCopy.SkyblockCopy;
import com.power16.skyblockCopy.items.SkyblockItem;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EnchantManager {

    private final NamespacedKey enchantsKey =
            new NamespacedKey(SkyblockCopy.getInstance(), "enchants");
    private final NamespacedKey loreLinesKey =
            new NamespacedKey(SkyblockCopy.getInstance(), "enchant_lore_lines");

    public ItemStack addEnchant(ItemStack item, SkyblockEnchant enchant, int level) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        int safeLevel = Math.max(1, Math.min(level, enchant.getMaxLevel()));

        Map<String, Integer> levels = getEnchantLevels(item);
        levels.put(enchant.getEnchantID(), safeLevel);

        List<String> stored = new ArrayList<>();
        levels.forEach((id, lvl) -> stored.add(id + ":" + lvl));

        meta.getPersistentDataContainer()
                .set(enchantsKey, PersistentDataType.LIST.strings(), stored);
        updateLore(meta, levels);
        item.setItemMeta(meta);

        return item;
    }

    public Map<String, Integer> getEnchantLevels(ItemStack item) {
        Map<String, Integer> levels = new LinkedHashMap<>();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return levels;

        List<String> stored = meta.getPersistentDataContainer()
                .get(enchantsKey, PersistentDataType.LIST.strings());
        if (stored == null) return levels;

        for (String entry : stored) {
            int split = entry.lastIndexOf(':');
            if (split == -1) continue;

            levels.put(entry.substring(0, split), Integer.parseInt(entry.substring(split + 1)));
        }

        return levels;
    }

    public boolean hasEnchant(ItemStack item, SkyblockEnchant enchant) {
        if (item == null || enchant == null) return false;

        return getEnchantLevels(item).containsKey(enchant.getEnchantID());
    }

    public int getLevel(ItemStack item, SkyblockEnchant enchant) {
        if (item == null || enchant == null) return 0;

        return getEnchantLevels(item).getOrDefault(enchant.getEnchantID(), 0);
    }

    private void updateLore(ItemMeta meta, Map<String, Integer> levels) {
        List<String> lore = meta.getLore() == null ? new ArrayList<>() : new ArrayList<>(meta.getLore());

        int start = Math.min(lore.size(), meta.getPersistentDataContainer()
                .getOrDefault(SkyblockItem.ENCHANT_START_KEY, PersistentDataType.INTEGER, 0));

        int oldLines = meta.getPersistentDataContainer()
                .getOrDefault(loreLinesKey, PersistentDataType.INTEGER, 0);
        lore.subList(start, Math.min(start + oldLines, lore.size())).clear();

        List<String> enchantLines = new ArrayList<>();
        levels.forEach((id, level) -> {
            SkyblockEnchant enchant = EnchantRegistry.get(id);
            if (enchant == null) return;

            enchantLines.add(ChatColor.BLUE + enchant.getName() + " "
                    + SkyblockCopy.getInstance().getSharedMethods().toRoman(level));
            for (String line : enchant.getDescription(level)) {
                enchantLines.add(ChatColor.GRAY + line);
            }
        });
        if (!enchantLines.isEmpty()) enchantLines.add("");

        lore.addAll(start, enchantLines);
        meta.setLore(lore);
        meta.getPersistentDataContainer()
                .set(loreLinesKey, PersistentDataType.INTEGER, enchantLines.size());
    }
    private static String toRoman(int number) {
    return SkyblockCopy.getInstance().getSharedMethods().toRoman(number);
    }
}