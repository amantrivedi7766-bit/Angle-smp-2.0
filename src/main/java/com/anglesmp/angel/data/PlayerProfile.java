package com.anglesmp.angel.data;

import com.anglesmp.angel.model.AbilityType;
import com.anglesmp.angel.model.ElementType;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public class PlayerProfile {
    private final UUID uuid;
    private ElementType element;
    private int level;
    private double xp;
    private final Map<AbilityType, Long> cooldowns = new EnumMap<>(AbilityType.class);
    private final Map<AbilityType, Boolean> toggles = new EnumMap<>(AbilityType.class);

    public PlayerProfile(UUID uuid) {
        this.uuid = uuid;
        this.level = 1;
    }

    public UUID uuid() { return uuid; }
    public ElementType element() { return element; }
    public void setElement(ElementType element) { this.element = element; }
    public int level() { return level; }
    public void setLevel(int level) { this.level = Math.max(1, level); }
    public double xp() { return xp; }
    public void setXp(double xp) { this.xp = Math.max(0, xp); }
    public Map<AbilityType, Long> cooldowns() { return cooldowns; }
    public Map<AbilityType, Boolean> toggles() { return toggles; }

    public boolean isEnabled(AbilityType ability) {
        return toggles.getOrDefault(ability, true);
    }

    public void setEnabled(AbilityType ability, boolean enabled) {
        toggles.put(ability, enabled);
    }
}
