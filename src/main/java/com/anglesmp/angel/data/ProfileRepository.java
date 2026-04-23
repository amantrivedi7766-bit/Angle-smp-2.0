package com.anglesmp.angel.data;

import com.anglesmp.angel.model.AbilityType;
import com.anglesmp.angel.model.ElementType;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ProfileRepository {
    private final JavaPlugin plugin;
    private final File folder;
    private final Map<UUID, PlayerProfile> cache = new HashMap<>();

    public ProfileRepository(JavaPlugin plugin) {
        this.plugin = plugin;
        this.folder = new File(plugin.getDataFolder(), "players");
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    public PlayerProfile load(UUID uuid) {
        PlayerProfile cached = cache.get(uuid);
        if (cached != null) {
            return cached;
        }

        File file = new File(folder, uuid + ".yml");
        PlayerProfile profile = new PlayerProfile(uuid);
        if (file.exists()) {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
            profile.setLevel(config.getInt("level", 1));
            profile.setXp(config.getDouble("xp", 0));
            String rawElement = config.getString("element");
            if (rawElement != null) {
                profile.setElement(ElementType.fromString(rawElement));
            }
            for (AbilityType ability : AbilityType.values()) {
                profile.cooldowns().put(ability, config.getLong("cooldowns." + ability.name(), 0));
                profile.toggles().put(ability, config.getBoolean("toggles." + ability.name(), true));
            }
        }
        cache.put(uuid, profile);
        return profile;
    }

    public void save(PlayerProfile profile) {
        File file = new File(folder, profile.uuid() + ".yml");
        YamlConfiguration config = new YamlConfiguration();
        config.set("level", profile.level());
        config.set("xp", profile.xp());
        config.set("element", profile.element() == null ? null : profile.element().name());
        for (AbilityType ability : AbilityType.values()) {
            config.set("cooldowns." + ability.name(), profile.cooldowns().getOrDefault(ability, 0L));
            config.set("toggles." + ability.name(), profile.toggles().getOrDefault(ability, true));
        }
        try {
            config.save(file);
        } catch (IOException ex) {
            plugin.getLogger().warning("Failed to save profile " + profile.uuid() + ": " + ex.getMessage());
        }
    }

    public void unload(UUID uuid) {
        PlayerProfile profile = cache.remove(uuid);
        if (profile != null) {
            save(profile);
        }
    }

    public void saveAll() {
        cache.values().forEach(this::save);
    }

    public void clearCache() {
        cache.clear();
    }
}
