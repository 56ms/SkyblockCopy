package com.power16.skyblockCopy.itemManager.itemImpl;

import com.power16.skyblockCopy.itemManager.AppliedEnchant;
import com.power16.skyblockCopy.itemManager.Rarity;
import com.power16.skyblockCopy.itemManager.SkyblockItem;
import com.power16.skyblockCopy.itemManager.enchantImpl.Flame;
import org.bukkit.Material;

public class FlamingSword extends SkyblockItem {
    @Override
    protected String itemID() {
        return "flaming_sword";
    }

    @Override
    protected String displayName() {
        return "Flaming Sword";
    }

    @Override
    protected Material baseItem() {
        return Material.GOLDEN_SWORD;
    }

    @Override
    protected String beforeLore() {
        return "This powerful sword catches enemies on fire when hit!";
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
    protected String displayItemType() {
        return "SWORD";
    }

    @Override
    protected AppliedEnchant[] enchants() { return new AppliedEnchant[]{new AppliedEnchant(new Flame(), 1)}; }
}
