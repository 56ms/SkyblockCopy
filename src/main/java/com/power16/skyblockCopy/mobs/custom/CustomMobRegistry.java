package com.power16.skyblockCopy.mobs.custom;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class CustomMobRegistry {

    private static final Map<String, CustomMob> MOBS = new LinkedHashMap<>();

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
