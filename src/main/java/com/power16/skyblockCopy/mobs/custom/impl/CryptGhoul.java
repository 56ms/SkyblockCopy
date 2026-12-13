package com.power16.skyblockCopy.mobs.custom.impl;

import com.power16.skyblockCopy.mobs.custom.CustomMob;
import com.power16.skyblockCopy.mobs.custom.MobDrop;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.util.List;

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
    protected List<MobDrop> drops() {
        return List.of(
                MobDrop.of(Material.ROTTEN_FLESH, 1.0, 1, 3),
                MobDrop.of(Material.BONE, 0.5, 1, 2),
                MobDrop.of(Material.IRON_INGOT, 0.1, 1, 1)
        );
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
