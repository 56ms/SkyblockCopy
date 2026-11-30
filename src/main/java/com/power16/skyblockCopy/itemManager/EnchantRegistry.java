package com.power16.skyblockCopy.itemManager;

import java.util.HashMap;
import java.util.Map;

public class EnchantRegistry {

    private static final Map<String, SkyblockEnchant> ENCHANTS = new HashMap<>();
    private static final Map<String, Integer> ENCHANT_NUMBERS = new HashMap<>();

    public static void register(SkyblockEnchant enchant) {
        String id = enchant.getEnchantID();

        ENCHANTS.put(id, enchant);
        ENCHANT_NUMBERS.putIfAbsent(id, ENCHANT_NUMBERS.size() + 1);
    }

    public static SkyblockEnchant get(String id) {
        return ENCHANTS.get(id);
    }

    public static Integer getNumber(String id) {
        return ENCHANT_NUMBERS.get(id);
    }

    public static Map<String, SkyblockEnchant> getEnchants() {
        return ENCHANTS;
    }
}