package com.power16.skyblockCopy.items.abilities;

import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;

public interface AbilityHooks {


    default void onStartBreak(Player player, BlockDamageEvent event, int level) {}

    default void onBlockBreak(Player player, BlockBreakEvent event, int level) {}

    default void onBlockDrop(Player player, BlockDropItemEvent event, int level) {}

    default void onHit(Player player, EntityDamageByEntityEvent event, int level) {}

    default void onKill(Player player, EntityDeathEvent event, int level) {}

}
