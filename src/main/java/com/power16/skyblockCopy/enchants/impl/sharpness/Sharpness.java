package com.power16.skyblockCopy.enchants.impl.sharpness;

import com.power16.skyblockCopy.enchants.SkyblockEnchant;
import com.power16.skyblockCopy.items.ItemType;

public class Sharpness extends SkyblockEnchant {

    @Override
    protected String enchantID() {
        return "sharpness";
    }

    @Override
    protected String enchantName() {
        return "Sharpness";
    }

    @Override
    protected String description(int level) {
        return "Does " + (level*20) + "% more damage on every hit.";
    }

    @Override
    protected Integer maxLevel() {
        return 7;
    }

    @Override
    protected ItemType[] allowedItemTypes() {
        return new ItemType[]{ItemType.Sword};
    }
}
