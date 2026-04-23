package com.anglesmp.angel.config;

import com.anglesmp.angel.model.AbilityType;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class AngelConfig {
    private final JavaPlugin plugin;

    public AngelConfig(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        plugin.reloadConfig();
    }

    public boolean randomOnFirstJoin() {
        return plugin.getConfig().getBoolean("first-join.random-element", false);
    }

    public long cooldownMillis(AbilityType ability) {
        return plugin.getConfig().getLong("abilities." + ability.name() + ".cooldown-ms", 5000L);
    }

    public double damage(AbilityType ability) {
        return plugin.getConfig().getDouble("abilities." + ability.name() + ".damage", 4.0D);
    }

    public int xpPerUse(AbilityType ability) {
        return plugin.getConfig().getInt("abilities." + ability.name() + ".xp", 5);
    }

    public FileConfiguration raw() {
        return plugin.getConfig();
    }
}
