package com.anglesmp.angel.model;

import org.bukkit.Material;

import java.util.List;

public enum AbilityType {
    FIRE_BLAST(ElementType.FIRE, "Fire Blast", Material.FIRE_CHARGE, "Right Click", List.of("Fast projectile", "Burn damage on impact")),
    FIRE_DASH(ElementType.FIRE, "Fire Dash", Material.BLAZE_ROD, "Shift + Right Click", List.of("Dash forward", "AoE burst at end")),
    FLAME_AURA(ElementType.FIRE, "Flame Aura", Material.CAMPFIRE, "Passive", List.of("Burns nearby enemies")),

    ICE_SPIKE(ElementType.ICE, "Ice Spike", Material.ICE, "Right Click", List.of("Forward spike line", "Applies slow")),
    FREEZE(ElementType.ICE, "Freeze", Material.SNOWBALL, "Shift + Right Click", List.of("Roots target briefly")),
    WATER_WALK(ElementType.ICE, "Water Walk", Material.FROSTED_ICE, "Passive", List.of("Freezes water while walking")),

    LIGHTNING_STRIKE(ElementType.LIGHTNING, "Lightning Strike", Material.TRIDENT, "Right Click", List.of("Instant strike", "Flash + thunder")),
    SPEED_BOOST(ElementType.LIGHTNING, "Speed Boost", Material.SUGAR, "Shift + Right Click", List.of("Temporary movement boost")),
    STATIC_SWINGS(ElementType.LIGHTNING, "Static Swings", Material.IRON_SWORD, "Passive", List.of("Attack speed buff")),

    WIND_PUSH(ElementType.WIND, "Wind Push", Material.GHAST_TEAR, "Right Click", List.of("Cone knockback", "Utility disengage")),
    DOUBLE_JUMP(ElementType.WIND, "Double Jump", Material.RABBIT_FOOT, "Shift + Right Click", List.of("Mid-air jump burst")),
    FEATHER_FALL(ElementType.WIND, "Feather Fall", Material.PHANTOM_MEMBRANE, "Passive", List.of("Cancels fall damage")),

    EARTH_WALL(ElementType.EARTH, "Earth Wall", Material.COBBLESTONE_WALL, "Right Click", List.of("Creates temporary wall")),
    STOMP(ElementType.EARTH, "Stomp", Material.NETHERITE_BOOTS, "Shift + Right Click", List.of("AoE shockwave", "Knock-up")),
    STONE_SKIN(ElementType.EARTH, "Stone Skin", Material.SHIELD, "Passive", List.of("Permanent resistance")),

    HEAL_WAVE(ElementType.LIGHT, "Heal Wave", Material.GHAST_TEAR, "Right Click", List.of("Gradual ally heal")),
    BLINDNESS_FLASH(ElementType.LIGHT, "Blindness Flash", Material.END_ROD, "Shift + Right Click", List.of("Blinds nearby enemies")),
    HOLY_AURA(ElementType.LIGHT, "Holy Aura", Material.BEACON, "Passive", List.of("Regeneration aura"));

    private final ElementType element;
    private final String display;
    private final Material icon;
    private final String trigger;
    private final List<String> description;

    AbilityType(ElementType element, String display, Material icon, String trigger, List<String> description) {
        this.element = element;
        this.display = display;
        this.icon = icon;
        this.trigger = trigger;
        this.description = description;
    }

    public ElementType element() {
        return element;
    }

    public String display() {
        return display;
    }

    public Material icon() {
        return icon;
    }

    public String trigger() {
        return trigger;
    }

    public List<String> description() {
        return description;
    }
}
