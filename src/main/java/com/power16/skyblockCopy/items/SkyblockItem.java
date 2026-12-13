package com.power16.skyblockCopy.items;

import com.power16.skyblockCopy.SkyblockCopy;
import com.power16.skyblockCopy.items.abilities.AbilityCost;
import com.power16.skyblockCopy.items.abilities.AbilityHooks;
import com.power16.skyblockCopy.enchants.AppliedEnchant;
import com.power16.skyblockCopy.enchants.EnchantManager;
import com.power16.skyblockCopy.items.abilities.Ability;
import com.power16.skyblockCopy.players.Stat;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class SkyblockItem implements AbilityHooks {

    public static final NamespacedKey ID_KEY = NamespacedKey.fromString("skyblockcopy:item_id");

    public static final NamespacedKey ENCHANT_START_KEY = NamespacedKey.fromString("skyblockcopy:enchant_lore_start");

    protected abstract String itemID();
    protected abstract String displayName();      // e.g. "Aspect of the End"
    protected abstract Material baseItem();
    protected abstract String beforeLore();
    protected abstract String afterLore();
    protected abstract Rarity rarity();
    protected abstract ItemType displayItemType();  // e.g. "SWORD"
    protected Ability[] abilities() { return new Ability[]{}; }
    protected AppliedEnchant[] enchants() { return new AppliedEnchant[]{}; }
    protected Map<Stat, Integer> baseStats() { return Map.of(); }
    protected void editMeta(ItemMeta meta) {}

    protected EquipmentSlot equipmentSlot() {return EquipmentSlot.HAND;}

    public String getItemID() {
        return itemID();
    }

    public Material getBaseItem() {
        return baseItem();
    }

    public Rarity getRarity() {
        return rarity();
    }

    public ItemType getDisplayItemType() {
        return displayItemType();
    }

    public String getBeforeLore() {
        return beforeLore();
    }

    public String getAfterLore() {
        return afterLore();
    }

    public Ability[] getAbilities() {
        return abilities();
    }

    public AppliedEnchant[] getEnchants() {
        return enchants();
    }

    public ItemStack createItemStack() {
        ItemStack stack = new ItemStack(baseItem());
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return stack;

        meta.setDisplayName(rarity().getChatColor() + displayName());

        List<String> lines = new ArrayList<>();

        Map<Stat, Integer> stats = baseStats();
        boolean hasStats = false;
        for (Stat stat : Stat.values()) {
            Integer value = stats.get(stat);
            if (value == null || value == 0) continue;
            lines.add(stat.loreLine(value));
            hasStats = true;
        }
        if (hasStats) lines.add("");

        addLore(lines, beforeLore());
        int enchantStart = lines.size();
        addLore(lines, afterLore());

        Ability[] abilities = abilities();
        if (abilities != null && abilities.length > 0) {
            for (Ability ability : abilities) {
                lines.add(ChatColor.GOLD + "Item Ability: " + ability.name() + " " + ChatColor.YELLOW + "" + ChatColor.BOLD + ability.trigger().getLabel());
                if (ability.description() != null && !ability.description().isEmpty()) {
                    lines.addAll(SkyblockCopy.getInstance().getSharedMethods().wrap(ability.description()));
                }
                if (ability.costs() != null) {
                    for (AbilityCost cost : ability.costs()) {
                        lines.add(cost.getLoreLine());
                    }
                }
                lines.add("");
            }
        }

        lines.add(rarity().getChatColor() + "" + ChatColor.BOLD + rarity().name().toUpperCase() + " " + displayItemType().getItemTypeName());

        meta.setLore(lines);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE);
        meta.setUnbreakable(true);

        meta.getPersistentDataContainer().set(ID_KEY, PersistentDataType.STRING, itemID());
        meta.getPersistentDataContainer().set(ENCHANT_START_KEY, PersistentDataType.INTEGER, enchantStart);

        editMeta(meta);

        stack.setItemMeta(meta);

        AppliedEnchant[] enchants = enchants();
        if (enchants != null) {
            EnchantManager enchantManager = new EnchantManager();
            for (AppliedEnchant applied : enchants) {
                if (applied.enchant() == null) continue;
                enchantManager.addEnchant(stack, applied.enchant(), applied.level());
            }
        }

        return stack;
    }

    private void addLore(List<String> lines, String lore) {
        if (lore == null || lore.isEmpty()) return;

        String colored = ChatColor.translateAlternateColorCodes('&', lore);
        lines.addAll(SkyblockCopy.getInstance().getSharedMethods().wrap(colored));
        lines.add("");
    }

    public Map<Stat, Integer> getBaseStats() { return baseStats(); }

    public EquipmentSlot getEquipmentSlot() {return equipmentSlot();}
}