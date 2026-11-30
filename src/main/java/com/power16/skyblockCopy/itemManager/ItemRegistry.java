package com.power16.skyblockCopy.itemManager;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class ItemRegistry {

    private static final Map<String, SkyblockItem> ITEMS = new LinkedHashMap<>();

    public static void register(SkyblockItem item) {
        ITEMS.put(item.getItemID().toLowerCase(Locale.ROOT), item);
    }

    public static SkyblockItem get(String id) {
        return ITEMS.get(id.toLowerCase(Locale.ROOT));
    }

    public static Collection<SkyblockItem> getItems() {
        return ITEMS.values();
    }
}