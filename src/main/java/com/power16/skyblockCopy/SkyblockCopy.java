package com.power16.skyblockCopy;

import com.power16.skyblockCopy.commands.EnchantCommand;
import com.power16.skyblockCopy.commands.GamemodeCommand;
import com.power16.skyblockCopy.commands.GodCommand;
import com.power16.skyblockCopy.data.ProfileManager;
import com.power16.skyblockCopy.enchants.EnchantManager;
import com.power16.skyblockCopy.enchants.EnchantRegistry;
import com.power16.skyblockCopy.enchants.impl.sharpness.Sharpness;
import com.power16.skyblockCopy.items.ItemRegistry;
import com.power16.skyblockCopy.enchants.impl.fire_aspect.FireAspect;
import com.power16.skyblockCopy.enchants.impl.telekinesis.Telekinesis;
import com.power16.skyblockCopy.items.impl.*;
import com.power16.skyblockCopy.listeners.AbilityListener;
import com.power16.skyblockCopy.listeners.PlayerConnectionListener;
import com.power16.skyblockCopy.mobs.DamageIndicator;
import com.power16.skyblockCopy.mobs.MobHealth;
import com.power16.skyblockCopy.mobs.MobHealthListener;
import com.power16.skyblockCopy.commands.SummonCommand;
import com.power16.skyblockCopy.mobs.custom.CustomMobRegistry;
import com.power16.skyblockCopy.mobs.custom.impl.CryptGhoul;
import com.power16.skyblockCopy.players.StatsListener;
import com.power16.skyblockCopy.tasks.ActionbarTask;
import com.power16.skyblockCopy.tasks.SidebarTask;
import com.power16.skyblockCopy.tasks.StatsTask;
import com.power16.skyblockCopy.utils.SharedConfig;
import com.power16.skyblockCopy.utils.SharedMethods;
import org.bukkit.ChatColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class SkyblockCopy extends JavaPlugin {

    private static SkyblockCopy instance;
    private ProfileManager profileManager;
    private SharedConfig sharedConfig;
    private SharedMethods sharedMethods;
    private EnchantRegistry enchantRegistry;
    private EnchantManager enchantManager;
    private MobHealth mobHealth;
    private DamageIndicator damageIndicator;

    @Override
    public void onEnable() {
        instance = this;
        sharedConfig = new SharedConfig();
        sharedMethods = new SharedMethods();
        enchantRegistry = new EnchantRegistry();
        enchantManager = new EnchantManager();


        saveDefaultConfig();

        profileManager = new ProfileManager();

        for (Player online : getServer().getOnlinePlayers()) {
            profileManager.loadProfile(online.getUniqueId());
        }

        getServer().getPluginManager().registerEvents(new PlayerConnectionListener(), this);
        getCommand("god").setExecutor(new GodCommand());


        EnchantCommand enchantCommand = new EnchantCommand();
        getCommand("sbenchant").setExecutor(enchantCommand);
        getCommand("sbenchant").setTabCompleter(enchantCommand);


        getCommand("getitem").setExecutor(new com.power16.skyblockCopy.commands.GetItemCommand());


        GamemodeCommand gamemodeCommand = new GamemodeCommand();
        for (String cmd : new String[]{"gmc", "gms", "gma", "gmsp"}) {
            getCommand(cmd).setExecutor(gamemodeCommand);
        }

        registerItems();
        registerEnchants();
        getServer().getPluginManager().registerEvents(new AbilityListener(), this);
        getServer().getPluginManager().registerEvents(new com.power16.skyblockCopy.listeners.ItemListMenuListener(), this);


        getServer().getScheduler().runTaskTimer(this, () -> profileManager.saveAll(), 6000L, 6000L);

        mobHealth = new MobHealth(this);
        damageIndicator = new DamageIndicator(this);
        registerMobs();
        getServer().getPluginManager().registerEvents(new MobHealthListener(mobHealth, damageIndicator), this);
        PluginCommand summonCommand = getCommand("summon");
        if (summonCommand != null) {
            SummonCommand executor = new SummonCommand(mobHealth);
            summonCommand.setExecutor(executor);
            summonCommand.setTabCompleter(executor);
        } else {
            getLogger().warning("Command 'summon' is missing from plugin.yml; /summon is disabled.");
        }
        mobHealth.start();
        // Mobs that were already loaded (e.g. after /reload) get health and a name bar too.
        for (org.bukkit.World world : getServer().getWorlds()) {
            for (LivingEntity living : world.getLivingEntities()) mobHealth.attach(living);
        }



        getLogger().info("SkyblockCopy Enabled!");

        new ActionbarTask().runTaskTimer(this, 0l, 20l);
        getServer().getPluginManager().registerEvents(new StatsListener(), this);
        new StatsTask().runTaskTimer(this, 0L, 20L);
        new SidebarTask(profileManager).runTaskTimer(this, 0L, 20L);
    }

    @Override
    public void onDisable() {
        if (damageIndicator != null) {
            damageIndicator.removeAll();
        }
        if (mobHealth != null) {
            mobHealth.stop();
        }
        if (profileManager != null) {
            profileManager.saveAll();
        }
        getLogger().info("SkyblockCopy Disabled!");
    }

    public String getMessage(String path) {
        String raw = getConfig().getString(path, "&cMissing config message: " + path);
        return ChatColor.translateAlternateColorCodes('&', raw);
    }

    public static SkyblockCopy getInstance() {
        return instance;
    }

    public ProfileManager getProfileManager() {
        return profileManager;
    }

    public SharedConfig getSharedConfig() {
        return sharedConfig;
    }

    public SharedMethods getSharedMethods() {
        return sharedMethods;
    }

    public EnchantRegistry getEnchantRegistry() {
        return enchantRegistry;
    }

    public EnchantManager getEnchantManager() {
        return enchantManager;
    }

    public MobHealth getMobHealth() {
        return mobHealth;
    }

    public void registerItems() {
        ItemRegistry.register(new DefaultItem());
        ItemRegistry.register(new FlamingSword());
        ItemRegistry.register(new MasterPickaxe());
        ItemRegistry.register(new EnchantedBook());
        ItemRegistry.register(new AspectOfTheEnd());
    }

    public void registerMobs() {
        CustomMobRegistry.register(new CryptGhoul());
    }

    public void registerEnchants() {
        EnchantRegistry.register(new Telekinesis());
        EnchantRegistry.register(new FireAspect());
        EnchantRegistry.register(new Sharpness());
    }

}
