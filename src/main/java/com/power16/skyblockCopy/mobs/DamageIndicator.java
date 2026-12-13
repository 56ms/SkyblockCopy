package com.power16.skyblockCopy.mobs;

import com.power16.skyblockCopy.SkyblockCopy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;


public class DamageIndicator {

    public static final String CRIT_META = "skyblockcopy:last_crit";

    private static final long LIFETIME_TICKS = 30;
    private static final ChatColor[] CRIT_COLORS = {ChatColor.YELLOW, ChatColor.GOLD};

    private final SkyblockCopy plugin;
    private final Set<ArmorStand> active = new HashSet<>();

    public DamageIndicator(SkyblockCopy plugin) {
        this.plugin = plugin;
    }

    public void spawn(LivingEntity victim, double damage, boolean crit) {
        if (damage <= 0 || victim.getWorld() == null) return;

        ThreadLocalRandom random = ThreadLocalRandom.current();
        double spread = Math.max(0.6, victim.getWidth());
        Location at = victim.getLocation().add(
                (random.nextDouble() - 0.5) * spread,
                victim.getHeight() * (0.4 + random.nextDouble() * 0.5),
                (random.nextDouble() - 0.5) * spread);

        String text = format(damage, crit);
        ArmorStand stand = victim.getWorld().spawn(at, ArmorStand.class, s -> {
            s.setVisible(false);
            s.setMarker(true);
            s.setGravity(false);
            s.setInvulnerable(true);
            s.setSilent(true);
            s.setPersistent(false);
            s.setCustomName(text);
            s.setCustomNameVisible(true);
        });

        active.add(stand);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            stand.remove();
            active.remove(stand);
        }, LIFETIME_TICKS);
    }

    public void removeAll() {
        for (ArmorStand stand : new HashSet<>(active)) stand.remove();
        active.clear();
    }

    private String format(double damage, boolean crit) {
        String number = String.format("%,.0f", damage);
        if (!crit) return ChatColor.GRAY + number;

        StringBuilder text = new StringBuilder();
        text.append(ChatColor.YELLOW).append('✧');
        for (int i = 0; i < number.length(); i++) {
            text.append(CRIT_COLORS[i % CRIT_COLORS.length]).append(number.charAt(i));
        }
        text.append(ChatColor.GOLD).append('✧');
        return text.toString();
    }
}
