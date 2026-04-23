package com.anglesmp.angel.service;

import com.anglesmp.angel.config.AngelConfig;
import com.anglesmp.angel.data.PlayerProfile;
import com.anglesmp.angel.model.AbilityType;
import com.anglesmp.angel.model.ElementType;
import org.bukkit.Bukkit;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class AbilityService {
    private final JavaPlugin plugin;
    private final AngelConfig config;
    private final Map<ElementType, AbilityType> primary = new EnumMap<>(ElementType.class);
    private final Map<ElementType, AbilityType> secondary = new EnumMap<>(ElementType.class);

    public AbilityService(JavaPlugin plugin, AngelConfig config) {
        this.plugin = plugin;
        this.config = config;
        primary.put(ElementType.FIRE, AbilityType.FIRE_BLAST);
        primary.put(ElementType.ICE, AbilityType.ICE_SPIKE);
        primary.put(ElementType.LIGHTNING, AbilityType.LIGHTNING_STRIKE);
        primary.put(ElementType.WIND, AbilityType.WIND_PUSH);
        primary.put(ElementType.EARTH, AbilityType.EARTH_WALL);
        primary.put(ElementType.LIGHT, AbilityType.HEAL_WAVE);

        secondary.put(ElementType.FIRE, AbilityType.FIRE_DASH);
        secondary.put(ElementType.ICE, AbilityType.FREEZE);
        secondary.put(ElementType.LIGHTNING, AbilityType.SPEED_BOOST);
        secondary.put(ElementType.WIND, AbilityType.DOUBLE_JUMP);
        secondary.put(ElementType.EARTH, AbilityType.STOMP);
        secondary.put(ElementType.LIGHT, AbilityType.BLINDNESS_FLASH);
    }

    public void trigger(Player player, PlayerProfile profile, boolean shift) {
        if (profile.element() == null) {
            player.sendActionBar(ChatColor.RED + "Choose an element first with /angel choose");
            return;
        }
        AbilityType ability = shift ? secondary.get(profile.element()) : primary.get(profile.element());
        if (!profile.isEnabled(ability)) {
            player.sendActionBar(ChatColor.GRAY + ability.display() + " is toggled off");
            return;
        }
        long now = System.currentTimeMillis();
        long readyAt = profile.cooldowns().getOrDefault(ability, 0L);
        if (readyAt > now) {
            long left = (readyAt - now) / 1000L;
            player.sendActionBar(ChatColor.RED + ability.display() + " cooldown: " + left + "s");
            return;
        }
        applyAbility(player, ability);
        profile.cooldowns().put(ability, now + config.cooldownMillis(ability));
        gainXp(player, profile, config.xpPerUse(ability));
    }

    private void gainXp(Player player, PlayerProfile profile, int amount) {
        profile.setXp(profile.xp() + amount);
        if (profile.xp() >= profile.level() * 100D) {
            profile.setXp(profile.xp() - (profile.level() * 100D));
            profile.setLevel(profile.level() + 1);
            player.sendTitle(ChatColor.GOLD + "Level Up!", ChatColor.YELLOW + "You are now level " + profile.level(), 10, 40, 10);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);
        }
    }

    private void applyAbility(Player player, AbilityType ability) {
        switch (ability) {
            case FIRE_BLAST -> fireBlast(player);
            case FIRE_DASH -> fireDash(player);
            case ICE_SPIKE -> iceSpike(player);
            case FREEZE -> freeze(player);
            case LIGHTNING_STRIKE -> lightningStrike(player);
            case SPEED_BOOST -> speedBoost(player);
            case WIND_PUSH -> windPush(player);
            case DOUBLE_JUMP -> doubleJump(player);
            case EARTH_WALL -> earthWall(player);
            case STOMP -> stomp(player);
            case HEAL_WAVE -> healWave(player);
            case BLINDNESS_FLASH -> flash(player);
            default -> {
            }
        }
    }

    public void passiveTick(Player player, PlayerProfile profile) {
        ElementType element = profile.element();
        if (element == null) return;

        switch (element) {
            case FIRE -> damageAround(player, 2.5, 1.0, Particle.FLAME, PotionEffectType.FIRE_RESISTANCE, 40, 0, false);
            case ICE -> freezeWater(player);
            case LIGHTNING -> player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 40, 0, true, false, false));
            case EARTH -> player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 0, true, false, false));
            case LIGHT -> healNearAllies(player);
            default -> { }
        }
    }

    private void fireBlast(Player player) {
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_FIRECHARGE_USE, 1f, 1f);
        new BukkitRunnable() {
            final Vector direction = player.getLocation().getDirection().normalize();
            Location point = player.getEyeLocation().clone();
            int ticks = 0;
            public void run() {
                ticks++;
                point.add(direction.clone().multiply(1.25));
                point.getWorld().spawnParticle(Particle.FLAME, point, 10, .15, .15, .15, 0.01);
                point.getWorld().spawnParticle(Particle.SMOKE, point, 2, .05, .05, .05, 0.001);
                for (Entity nearby : point.getWorld().getNearbyEntities(point, 1.5, 1.5, 1.5)) {
                    if (nearby instanceof LivingEntity living && nearby != player) {
                        living.damage(config.damage(AbilityType.FIRE_BLAST), player);
                        living.setFireTicks(80);
                        point.getWorld().spawnParticle(Particle.EXPLOSION, point, 1);
                        cancel();
                        return;
                    }
                }
                if (ticks > 20) cancel();
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void fireDash(Player player) {
        Vector dash = player.getLocation().getDirection().normalize().multiply(1.6);
        player.setVelocity(dash);
        player.getWorld().spawnParticle(Particle.FLAME, player.getLocation(), 40, .4, .1, .4, .01);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1f, 0.7f);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            damageAround(player, 3.5, config.damage(AbilityType.FIRE_DASH), Particle.FLAME, null, 0, 0, true);
            player.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, player.getLocation(), 1);
        }, 8L);
    }

    private void iceSpike(Player player) {
        Location start = player.getLocation().clone();
        Vector direction = start.getDirection().setY(0).normalize();
        World world = player.getWorld();
        for (int i = 1; i <= 7; i++) {
            Location point = start.clone().add(direction.clone().multiply(i));
            point = world.getHighestBlockAt(point).getLocation().add(0.5, 1, 0.5);
            world.spawnParticle(Particle.SNOWFLAKE, point, 20, 0.2, 0.7, 0.2, 0);
            for (Entity entity : world.getNearbyEntities(point, 1, 1, 1)) {
                if (entity instanceof LivingEntity living && entity != player) {
                    living.damage(config.damage(AbilityType.ICE_SPIKE), player);
                    living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1));
                }
            }
        }
        world.playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 1f, 0.8f);
    }

    private void freeze(Player player) {
        RayTraceResult hit = player.getWorld().rayTraceEntities(player.getEyeLocation(), player.getLocation().getDirection(), 20,
                entity -> entity instanceof LivingEntity && entity != player);
        if (hit == null || !(hit.getHitEntity() instanceof LivingEntity living)) return;
        living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 10));
        living.getWorld().spawnParticle(Particle.BLOCK, living.getLocation().add(0, 1, 0), 25, .5, .8, .5, Material.ICE.createBlockData());
        living.getWorld().playSound(living.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1f, 1.5f);
    }

    private void lightningStrike(Player player) {
        RayTraceResult hit = player.getWorld().rayTrace(player.getEyeLocation(), player.getLocation().getDirection(), 30,
                FluidCollisionMode.NEVER, true, 0.3,
                entity -> entity instanceof LivingEntity && entity != player);
        Location fallback = player.getTargetBlockExact(30) != null ? player.getTargetBlockExact(30).getLocation() : player.getLocation().add(player.getLocation().getDirection().multiply(20));
        Location target = hit != null && hit.getHitPosition() != null ? hit.getHitPosition().toLocation(player.getWorld()) : fallback;
        player.getWorld().strikeLightningEffect(target);
        for (Entity entity : player.getWorld().getNearbyEntities(target, 2, 3, 2)) {
            if (entity instanceof LivingEntity living && entity != player) {
                living.damage(config.damage(AbilityType.LIGHTNING_STRIKE), player);
            }
        }
    }

    private void speedBoost(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 120, 2));
        player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, player.getLocation().add(0, 1, 0), 40, .4, .5, .4, .01);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, .5f, 1.6f);
    }

    private void windPush(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), 6, 3, 6)) {
            if (!(entity instanceof LivingEntity living) || entity == player) continue;
            Vector toEntity = living.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
            if (direction.dot(toEntity) > 0.5) {
                living.setVelocity(toEntity.multiply(1.3).setY(0.4));
            }
        }
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation().add(0, 1, 0), 40, 1.2, .5, 1.2, .02);
    }

    private void doubleJump(Player player) {
        player.setVelocity(player.getVelocity().setY(0.9));
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 30, .5, .2, .5, .01);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BREEZE_JUMP, 1f, 1.2f);
    }

    private void earthWall(Player player) {
        Location base = player.getLocation().add(player.getLocation().getDirection().setY(0).normalize().multiply(2));
        World world = player.getWorld();
        Vector side = new Vector(-player.getLocation().getDirection().getZ(), 0, player.getLocation().getDirection().getX()).normalize();
        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y <= 2; y++) {
                Location blockLoc = world.getHighestBlockAt(base.clone().add(side.clone().multiply(x))).getLocation().add(0, y, 0);
                world.spawnParticle(Particle.BLOCK, blockLoc.clone().add(0.5, 0.5, 0.5), 10, .2, .2, .2, Material.DIRT.createBlockData());
            }
        }
        world.playSound(player.getLocation(), Sound.BLOCK_STONE_PLACE, 1f, .8f);
    }

    private void stomp(Player player) {
        player.getWorld().spawnParticle(Particle.BLOCK, player.getLocation(), 60, 1.5, .3, 1.5, Material.COARSE_DIRT.createBlockData());
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 0.7f);
        damageAround(player, 4.0, config.damage(AbilityType.STOMP), Particle.CRIT, null, 0, 0, false);
    }

    private void healWave(Player player) {
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), 6, 3, 6)) {
            if (entity instanceof Player ally) {
                double maxHp = ally.getAttribute(Attribute.MAX_HEALTH).getValue();
                ally.setHealth(Math.min(maxHp, ally.getHealth() + 4));
                ally.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 0));
            }
        }
        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1, 0), 20, 1, .4, 1, .01);
    }

    private void flash(Player player) {
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), 6, 3, 6)) {
            if (entity instanceof LivingEntity living && entity != player) {
                living.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0));
            }
        }
        player.getWorld().spawnParticle(Particle.FLASH, player.getLocation().add(0, 1, 0), 1);
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1f, 1.4f);
    }

    private void damageAround(Player player, double range, double damage, Particle particle,
                              PotionEffectType effectType, int duration, int amplifier, boolean ignite) {
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), range, range, range)) {
            if (entity instanceof LivingEntity living && entity != player) {
                living.damage(damage, player);
                if (effectType != null) {
                    living.addPotionEffect(new PotionEffect(effectType, duration, amplifier));
                }
                if (ignite) living.setFireTicks(60);
            }
        }
        player.getWorld().spawnParticle(particle, player.getLocation().add(0, 1, 0), 30, .8, .3, .8, .01);
    }

    private void freezeWater(Player player) {
        Location loc = player.getLocation();
        if (loc.getBlock().getType() == Material.WATER) {
            loc.getBlock().setType(Material.FROSTED_ICE, false);
            Bukkit.getScheduler().runTaskLater(plugin,
                    () -> { if (loc.getBlock().getType() == Material.FROSTED_ICE) loc.getBlock().setType(Material.WATER, false); }, 40L);
        }
    }

    private void healNearAllies(Player player) {
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), 4, 2, 4)) {
            if (entity instanceof Player ally) {
                double max = ally.getAttribute(Attribute.MAX_HEALTH).getValue();
                if (ally.getHealth() < max) {
                    ally.setHealth(Math.min(max, ally.getHealth() + 0.5));
                }
            }
        }
        player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1.2, 0), 2, .3, .2, .3, 0);
    }
}
