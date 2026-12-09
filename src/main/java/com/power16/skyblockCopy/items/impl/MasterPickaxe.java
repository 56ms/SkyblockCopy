package com.power16.skyblockCopy.items.impl;

import com.power16.skyblockCopy.items.ItemType;
import com.power16.skyblockCopy.items.Rarity;
import com.power16.skyblockCopy.items.SkyblockItem;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.meta.ItemMeta;

public class MasterPickaxe extends SkyblockItem {
    @Override
    protected String itemID() {
        return "master_pickaxe";
    }

    @Override
    protected String displayName() {
        return "Master Pickaxe";
    }

    @Override
    protected Material baseItem() {
        return Material.DIAMOND_PICKAXE;
    }

    @Override
    protected String beforeLore() {
        return "This is a very powerful pickaxe that allows you to break blocks at " + ChatColor.WHITE + "2x Speed" + ChatColor.GRAY + ".";
    }

    @Override
    protected String afterLore() {
        return "";
    }

    @Override
    protected Rarity rarity() {
        return Rarity.Legendary;
    }

    @Override
    protected ItemType displayItemType() {
        return ItemType.Pickaxe;
    }

    @Override
    protected void editMeta(ItemMeta meta) {

        baseItem().getDefaultAttributeModifiers(EquipmentSlot.HAND)
                .forEach(meta::addAttributeModifier);

        meta.addAttributeModifier(Attribute.BLOCK_BREAK_SPEED, new AttributeModifier(
                NamespacedKey.fromString("skyblockcopy:master_pickaxe_speed"),
                1.0,
                AttributeModifier.Operation.MULTIPLY_SCALAR_1,
                EquipmentSlotGroup.MAINHAND
        ));
    }
}
