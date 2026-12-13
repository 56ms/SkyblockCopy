package com.power16.skyblockCopy.mobs.custom;

import com.power16.skyblockCopy.SkyblockCopy;
import org.bukkit.NamespacedKey;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class CustomMobRegistry {
    private static final Map<String, CustomMob> MOBS = new LinkedHashMap<>();
    private static NamespacedKey idKey;

    public static NamespacedKey idKey() {
        if (idKey == null) idKey = new NamespacedKey(SkyblockCopy.getInstance(), "custom_mob");
        return idKey;
    }

    public static void register(CustomMob mob) {
        MOBS.put(mob.getMobID().toLowerCase(Locale.ROOT), mob);
    }

    public static CustomMob get(String id) {
        return MOBS.get(id.toLowerCase(Locale.ROOT));
    }

    public static Collection<CustomMob> getMobs() {
        return MOBS.values();
    }
}
