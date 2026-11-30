package com.power16.skyblockCopy.itemManager;

import com.power16.skyblockCopy.SkyblockCopy;
import org.bukkit.event.Listener;

import java.util.List;

public abstract class SkyblockEnchant implements Listener {

    protected abstract String enchantID();

    protected abstract String enchantName();

    protected abstract String description();

    protected abstract Integer maxLevel();

    public String getEnchantID() { return enchantID(); }

    public String getName() { return enchantName(); }

    public List<String> getDescription() { return SkyblockCopy.getInstance().getSharedMethods().wrap(description()); }

    public Integer getMaxLevel() { return maxLevel(); }
}