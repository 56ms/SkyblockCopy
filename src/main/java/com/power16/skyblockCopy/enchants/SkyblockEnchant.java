package com.power16.skyblockCopy.enchants;

import com.power16.skyblockCopy.SkyblockCopy;
import com.power16.skyblockCopy.items.ItemType;
import com.power16.skyblockCopy.items.abilities.AbilityHooks;

import java.util.List;

public abstract class SkyblockEnchant implements AbilityHooks {

    protected abstract String enchantID();

    protected abstract String enchantName();

    protected abstract String description(int level);

    protected abstract Integer maxLevel();

    protected abstract ItemType[] allowedItemTypes();

    public String getEnchantID() { return enchantID(); }

    public String getName() { return enchantName(); }

    public List<String> getDescription(int level) { return SkyblockCopy.getInstance().getSharedMethods().wrap(description(level)); }

    public Integer getMaxLevel() { return maxLevel(); }
}
