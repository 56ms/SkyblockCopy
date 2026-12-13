package com.power16.skyblockCopy.commands;

import com.power16.skyblockCopy.SkyblockCopy;
import com.power16.skyblockCopy.mobs.MobHealth;
import com.power16.skyblockCopy.mobs.custom.CustomMob;
import com.power16.skyblockCopy.mobs.custom.CustomMobRegistry;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SummonCommand implements CommandExecutor, TabCompleter {

    private static final String PERMISSION = "PowerSkyblock.commands.summon";
    private static final String USAGE = "Usage: /summon <mob> [x y z] [health:<amount>] [damage:<amount>] [name...]";

    private final MobHealth mobHealth;

    public SummonCommand(MobHealth mobHealth) {
        this.mobHealth = mobHealth;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        SkyblockCopy plugin = SkyblockCopy.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
            return true;
        }
        if (!player.hasPermission(PERMISSION)) {
            player.sendMessage(plugin.getMessage("messages.no-permission"));
            return true;
        }
        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + USAGE);
            return true;
        }

        String id = args[0].toLowerCase(Locale.ROOT);
        if (id.startsWith("minecraft:")) id = id.substring("minecraft:".length());

        CustomMob custom = CustomMobRegistry.get(id);
        EntityType type = custom == null ? findMobType(id) : null;
        if (custom == null && type == null) {
            player.sendMessage(ChatColor.RED + "Unknown mob: " + args[0]);
            return true;
        }

        // Optional coordinates: three numbers (or ~ offsets) right after the mob.
        Location location = player.getLocation();
        int next = 1;
        if (args.length >= 4) {
            Double x = parseCoordinate(args[1], location.getX());
            Double y = parseCoordinate(args[2], location.getY());
            Double z = parseCoordinate(args[3], location.getZ());
            if (x != null && y != null && z != null) {
                location = new Location(location.getWorld(), x, y, z);
                next = 4;
            }
        }

        // Remaining words: health:<amount> options and the name.
        Double health = null;
        Double damage = null;
        List<String> nameWords = new ArrayList<>();
        for (int i = next; i < args.length; i++) {
            if (args[i].toLowerCase(Locale.ROOT).startsWith("health:")) {
                health = parseHealth(args[i].substring("health:".length()));
                if (health == null) {
                    player.sendMessage(ChatColor.RED + "Health must be a number of at least 1 (e.g. health:5000000000 or health:5e9).");
                    return true;
                }
            } else if (args[i].toLowerCase(Locale.ROOT).startsWith("damage:")) {
                damage = parseHealth(args[i].substring("damage:".length()));
                if (damage == null) {
                    player.sendMessage(ChatColor.RED + "Damage must be a number of at least 1.");
                    return true;
                }
            } else {
                nameWords.add(args[i]);
            }
        }
        String name = nameWords.isEmpty() ? null : ChatColor.translateAlternateColorCodes('&', String.join(" ", nameWords));

        if (custom != null) {
            custom.spawn(location, name, health, damage);
            player.sendMessage(ChatColor.GREEN + "Summoned " + ChatColor.translateAlternateColorCodes('&', custom.getDisplayName()) + ChatColor.GREEN + ".");
            return true;
        }

        final String finalName = name;
        final Double finalHealth = health;
        final Double finalDamage = damage;
        location.getWorld().spawn(location, type.getEntityClass(), entity -> {
            if (!(entity instanceof LivingEntity living)) return;
            if (finalName != null) living.setCustomName(finalName);
            if (finalHealth != null) mobHealth.init(living, finalHealth);
            if (finalDamage != null) mobHealth.setDamage(living, finalDamage);
        });
        player.sendMessage(ChatColor.GREEN + "Summoned " + type.name().toLowerCase(Locale.ROOT).replace('_', ' ') + ".");
        return true;
    }

    private EntityType findMobType(String id) {
        EntityType type;
        try {
            type = EntityType.valueOf(id.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
        return isSummonable(type) ? type : null;
    }

    private boolean isSummonable(EntityType type) {
        Class<? extends Entity> cls = type.getEntityClass();
        return cls != null
                && LivingEntity.class.isAssignableFrom(cls)
                && type != EntityType.PLAYER
                && type != EntityType.ARMOR_STAND;
    }

    private Double parseCoordinate(String raw, double base) {
        try {
            if (raw.startsWith("~")) {
                return raw.length() == 1 ? base : base + Double.parseDouble(raw.substring(1));
            }
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double parseHealth(String raw) {
        try {
            double value = Double.parseDouble(raw.replace(",", "").replace("_", ""));
            return Double.isNaN(value) || Double.isInfinite(value) || value < 1 ? null : value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String @NotNull [] args) {
        List<String> out = new ArrayList<>();
        if (args.length != 1) return out;

        String typed = args[0].toLowerCase(Locale.ROOT);
        for (CustomMob mob : CustomMobRegistry.getMobs()) {
            if (mob.getMobID().startsWith(typed)) out.add(mob.getMobID());
        }
        for (EntityType type : EntityType.values()) {
            String name = type.name().toLowerCase(Locale.ROOT);
            if (isSummonable(type) && name.startsWith(typed)) out.add(name);
        }
        return out;
    }
}
