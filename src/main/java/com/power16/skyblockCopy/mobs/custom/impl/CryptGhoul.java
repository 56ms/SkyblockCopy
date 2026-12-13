package com.power16.skyblockCopy.mobs.custom.impl;

import com.power16.skyblockCopy.mobs.custom.CustomMob;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

public class CryptGhoul extends CustomMob {

    @Override
    protected String mobID() {
        return "crypt_ghoul";
    }

    @Override
    protected String displayName() {
        return "Crypt Ghoul";
    }

    @Override
    protected EntityType baseType() {
        return EntityType.ZOMBIE;
    }

    @Override
    protected double maxHealth() {
        return 2000;
    }

    @Override
    protected double damage() {
        return 60;
    }

    @Override
    protected ItemStack helmet() { return gear(Material.CHAINMAIL_HELMET); }

    @Override
    protected ItemStack chestplate() { return gear(Material.CHAINMAIL_CHESTPLATE); }

    @Override
    protected ItemStack leggings() { return gear(Material.CHAINMAIL_LEGGINGS); }

    @Override
    protected ItemStack boots() { return gear(Material.CHAINMAIL_BOOTS); }

    @Override
    protected ItemStack mainHand() { return gear(Material.STONE_SWORD); }
}
