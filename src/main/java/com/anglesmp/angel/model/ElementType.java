package com.anglesmp.angel.model;

import org.bukkit.ChatColor;
import org.bukkit.Material;

public enum ElementType {
    FIRE(ChatColor.RED, Material.BLAZE_POWDER, "Aggressive burst damage"),
    ICE(ChatColor.AQUA, Material.PACKED_ICE, "Control and immobilize enemies"),
    LIGHTNING(ChatColor.YELLOW, Material.LIGHTNING_ROD, "Fast burst with mobility"),
    WIND(ChatColor.GREEN, Material.FEATHER, "Movement and knockback specialist"),
    EARTH(ChatColor.DARK_GREEN, Material.MOSS_BLOCK, "Tank and frontline utility"),
    LIGHT(ChatColor.GOLD, Material.GLOWSTONE_DUST, "Healing and support aura");

    private final ChatColor color;
    private final Material icon;
    private final String description;

    ElementType(ChatColor color, Material icon, String description) {
        this.color = color;
        this.icon = icon;
        this.description = description;
    }

    public ChatColor color() {
        return color;
    }

    public Material icon() {
        return icon;
    }

    public String description() {
        return description;
    }

    public static ElementType fromString(String raw) {
        for (ElementType value : values()) {
            if (value.name().equalsIgnoreCase(raw)) {
                return value;
            }
        }
        return null;
    }
}
