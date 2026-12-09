package com.power16.skyblockCopy.items.impl;

import com.power16.skyblockCopy.items.ItemType;
import com.power16.skyblockCopy.items.Rarity;
import com.power16.skyblockCopy.items.SkyblockItem;
import org.bukkit.Material;

public class EnchantedBook extends SkyblockItem {
    @Override
    protected String itemID() {
        return "enchanted_book";
    }

    @Override
    protected String displayName() {
        return "Enchanted Book";
    }

    @Override
    protected Material baseItem() {
        return Material.ENCHANTED_BOOK;
    }

    @Override
    protected String beforeLore() {
        return "";
    }

    @Override
    protected String afterLore() {
        return "";
    }

    @Override
    protected Rarity rarity() {
        return Rarity.Rare;
    }

    @Override
    protected ItemType displayItemType() {
        return ItemType.Book;
    }
}
