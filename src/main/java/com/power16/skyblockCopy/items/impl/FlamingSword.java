package com.power16.skyblockCopy.items.impl;

import com.power16.skyblockCopy.enchants.AppliedEnchant;
import com.power16.skyblockCopy.items.ItemType;
import com.power16.skyblockCopy.items.Rarity;
import com.power16.skyblockCopy.items.SkyblockItem;
import com.power16.skyblockCopy.enchants.impl.fire_aspect.FireAspect;
import com.power16.skyblockCopy.players.Stat;
import org.bukkit.Material;

import java.util.Map;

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
    protected Map<Stat, Integer> baseStats() { return Map.of(Stat.DAMAGE, 67, Stat.DEFENSE, 12); }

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
    protected ItemType displayItemType() {
        return ItemType.Sword;
    }

    @Override
    protected AppliedEnchant[] enchants() { return new AppliedEnchant[]{new AppliedEnchant(new FireAspect(), 1)}; }
}
