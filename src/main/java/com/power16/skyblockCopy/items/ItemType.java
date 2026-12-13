package com.power16.skyblockCopy.items;

public enum ItemType {
    Sword("SWORD"),
    Helmet("HELMET"),
    Chestplate("CHESTPLATE"),
    Leggings("LEGGINGS"),
    Boots("BOOTS"),
    Pickaxe("PICKAXE"),
    Bow("BOW"),
    Axe("AXE"),
    Hoe("HOE"),
    Shovel("Shovel"),
    Book("BOOK");

    String itemTypeName;

    ItemType(String itemTypeName) {
        this.itemTypeName = itemTypeName;
    }

    public String getItemTypeName() {
        return itemTypeName;
    }
}
