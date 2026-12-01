package com.power16.skyblockCopy.listeners;

import com.power16.skyblockCopy.SkyblockCopy;
import com.power16.skyblockCopy.itemManager.Ability;
import com.power16.skyblockCopy.itemManager.AbilityCost;
import com.power16.skyblockCopy.itemManager.AbilityHooks;
import com.power16.skyblockCopy.itemManager.EnchantRegistry;
import com.power16.skyblockCopy.itemManager.ItemRegistry;
import com.power16.skyblockCopy.itemManager.SkyblockEnchant;
import com.power16.skyblockCopy.itemManager.SkyblockItem;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.function.ObjIntConsumer;


public class AbilityListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onStartBreak(BlockDamageEvent event) {
        Player player = event.getPlayer();
        forEachHeld(player, (hooks, level) -> hooks.onStartBreak(player, event, level));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        forEachHeld(player, (hooks, level) -> hooks.onBlockBreak(player, event, level));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockDrop(BlockDropItemEvent event) {
        Player player = event.getPlayer();
        forEachHeld(player, (hooks, level) -> hooks.onBlockDrop(player, event, level));
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        forEachHeld(player, (hooks, level) -> hooks.onHit(player, event, level));
    }

    @EventHandler(ignoreCancelled = true)
    public void onKill(EntityDeathEvent event) {
        if (!(event.getDamageSource().getCausingEntity() instanceof Player player)) return;
        forEachHeld(player, (hooks, level) -> hooks.onKill(player, event, level));
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Action action = event.getAction();
        if (action == Action.PHYSICAL) return;

        Player player = event.getPlayer();
        SkyblockItem item = getSkyblockItem(player.getInventory().getItemInMainHand());
        if (item == null) return;

        Ability.Trigger trigger = toTrigger(action, player.isSneaking());
        if (trigger == null) return;

        for (Ability ability : item.getAbilities()) {
            if (ability.trigger() != trigger) continue;

            if (ability.costs() != null) {
                for (AbilityCost cost : ability.costs()) {
                    if (!cost.canAfford(player)) {
                        player.sendMessage(ChatColor.RED + "You can't afford " + ability.name() + "!");
                        return;
                    }
                }
                for (AbilityCost cost : ability.costs()) {
                    cost.deduct(player);
                }
            }

            ability.action().accept(player);
            event.setCancelled(true);
            return;
        }
    }


    private void forEachHeld(Player player, ObjIntConsumer<AbilityHooks> action) {
        ItemStack held = player.getInventory().getItemInMainHand();
        if (held.getType().isAir() || !held.hasItemMeta()) return;

        SkyblockItem item = getSkyblockItem(held);
        if (item != null) action.accept(item, 1);

        SkyblockCopy.getInstance().getEnchantManager().getEnchantLevels(held).forEach((id, level) -> {
            SkyblockEnchant enchant = EnchantRegistry.get(id);
            if (enchant != null) action.accept(enchant, level);
        });
    }

    private SkyblockItem getSkyblockItem(ItemStack stack) {
        if (stack.getType().isAir()) return null;

        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return null;

        String id = meta.getPersistentDataContainer()
                .get(SkyblockItem.ID_KEY, PersistentDataType.STRING);
        return id == null ? null : ItemRegistry.get(id);
    }

    private Ability.Trigger toTrigger(Action action, boolean sneaking) {
        boolean right = action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK;
        boolean left = action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK;

        if (right && sneaking) return Ability.Trigger.SHIFT_RIGHT_CLICK;
        if (right) return Ability.Trigger.RIGHT_CLICK;
        if (left) return Ability.Trigger.LEFT_CLICK;
        return null;
    }
}
