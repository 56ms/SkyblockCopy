package com.power16.skyblockCopy.items.impl;

import com.power16.skyblockCopy.items.ItemType;
import com.power16.skyblockCopy.items.Rarity;
import com.power16.skyblockCopy.items.SkyblockItem;
import com.power16.skyblockCopy.items.abilities.Ability;
import com.power16.skyblockCopy.players.Stat;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

import java.util.Map;


public class AspectOfTheEnd extends SkyblockItem {
    @Override
    protected String itemID() {
        return "aspect_of_the_end";
    }

    @Override
    protected String displayName() {
        return "Aspect of the End";
    }

    @Override
    protected Material baseItem() {
        return Material.DIAMOND_SWORD;
    }

    @Override
    protected String beforeLore() {
        return "A sword that uses wormholes to summon the player at will.";
    }

    @Override
    protected String afterLore() {
        return "";
    }

    @Override
    protected Rarity rarity() {
        return Rarity.Rare;
    }

    @Override
    protected ItemType displayItemType() {
        return ItemType.Sword;
    }

    @Override
    protected Map<Stat, Integer> baseStats() { return Map.of(
        Stat.DAMAGE, 100,
        Stat.STRENGTH, 100

    ); }

    @Override
    protected Ability[] abilities() { return new Ability[]{new
            Ability(
                    "Space Warp",
                    Ability.Trigger.RIGHT_CLICK,
                    "Teleports you forward by 8 blocks.",
            player -> {
                Location start = player.getLocation();
                Vector direction = player.getEyeLocation().getDirection().normalize();
                Location destination = null;

                for (int i = 1; i <= 8; i++) {
                    Location check = start.clone().add(direction.clone().multiply(i));

                    Block feet = check.getBlock();
                    Block head = feet.getRelative(BlockFace.UP);

                    if (!feet.isPassable() || !head.isPassable()) {
                        break;
                    }

                    destination = check;
                }

                if (destination != null) {
                    player.teleport(destination);
                }
            }
            )};
    }
}
