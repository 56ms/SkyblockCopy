package com.power16.skyblockCopy.itemManager.itemImpl;

import com.power16.skyblockCopy.itemManager.Rarity;
import com.power16.skyblockCopy.itemManager.SkyblockItem;
import org.bukkit.Material;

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
        return "This is a very powerful pickaxe!";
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
    protected String displayItemType() {
        return "PICKAXE";
    }
}
