package com.power16.skyblockCopy.listeners;

import com.power16.skyblockCopy.SkyblockCopy;
import com.power16.skyblockCopy.commands.GetItemCommand;
import com.power16.skyblockCopy.items.abilities.Ability;
import com.power16.skyblockCopy.items.abilities.AbilityCost;
import com.power16.skyblockCopy.items.abilities.AbilityHooks;
import com.power16.skyblockCopy.enchants.EnchantRegistry;
import com.power16.skyblockCopy.items.ItemRegistry;
import com.power16.skyblockCopy.enchants.SkyblockEnchant;
import com.power16.skyblockCopy.items.SkyblockItem;
import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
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
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;
import java.util.function.ObjIntConsumer;

public class AbilityListener implements Listener {

    private static final String LAST_HIT_KEY = "skyblockcopy:last_hit";

    private record LastHit(UUID attacker, ItemStack weapon) {}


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
        if (event.getDamager() instanceof Player player) {
            ItemStack weapon = player.getInventory().getItemInMainHand().clone();
            event.getEntity().setMetadata(LAST_HIT_KEY, new FixedMetadataValue(
                    SkyblockCopy.getInstance(), new LastHit(player.getUniqueId(), weapon)));

            forEachAbility(weapon, (hooks, level) -> hooks.onHit(player, event, level));
        } else if (event.getDamager() instanceof Projectile projectile
                && projectile.getShooter() instanceof Player) {
            event.getEntity().removeMetadata(LAST_HIT_KEY, SkyblockCopy.getInstance());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onKill(EntityDeathEvent event) {
        Player player = event.getEntity().getKiller();
        if (player == null) return;

        ItemStack weapon = getWeaponUsed(event.getEntity(), player);
        forEachAbility(weapon, (hooks, level) -> hooks.onKill(player, event, level));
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

    private ItemStack getWeaponUsed(LivingEntity entity, Player killer) {
        for (MetadataValue value : entity.getMetadata(LAST_HIT_KEY)) {
            if (value.value() instanceof LastHit hit && hit.attacker().equals(killer.getUniqueId())) {
                return hit.weapon();
            }
        }
        return killer.getInventory().getItemInMainHand();
    }

    private void forEachHeld(Player player, ObjIntConsumer<AbilityHooks> action) {
        forEachAbility(player.getInventory().getItemInMainHand(), action);
    }

    private void forEachAbility(ItemStack stack, ObjIntConsumer<AbilityHooks> action) {
        if (stack.getType().isAir() || !stack.hasItemMeta()) return;

        SkyblockItem item = getSkyblockItem(stack);
        if (item != null && item.getItemID().equals(GetItemCommand.BOOK_ID)) return;

        SkyblockCopy.getInstance().getEnchantManager().getEnchantLevels(stack).forEach((id, level) -> {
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