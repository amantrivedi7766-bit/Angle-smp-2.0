package com.anglesmp.angel.listener;

import com.anglesmp.angel.AngelPlugin;
import com.anglesmp.angel.data.PlayerProfile;
import com.anglesmp.angel.model.AbilityType;
import com.anglesmp.angel.model.ElementType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

public class PlayerListener implements Listener {
    private final AngelPlugin plugin;
    private final Random random = new Random();

    public PlayerListener(AngelPlugin plugin) {
        this.plugin = plugin;
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                PlayerProfile profile = plugin.repository().load(player.getUniqueId());
                plugin.abilityService().passiveTick(player, profile);
            }
        }, 20L, 20L);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = plugin.repository().load(player.getUniqueId());
        if (profile.element() == null) {
            if (plugin.angelConfig().randomOnFirstJoin()) {
                ElementType chosen = ElementType.values()[random.nextInt(ElementType.values().length)];
                profile.setElement(chosen);
                player.sendTitle(chosen.color() + chosen.name(), ChatColor.WHITE + "Element awakened!", 10, 40, 10);
            } else {
                Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.guiService().openChooseGui(player), 20L);
            }
        }
        player.sendMessage(ChatColor.GOLD + "Guardian Angel system active. Use /angel.");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.hudService().remove(event.getPlayer());
        plugin.repository().unload(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onUseAbility(PlayerInteractEvent event) {
        if (!plugin.isSystemEnabled()) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player player = event.getPlayer();
        if (!player.hasPermission("angel.use")) return;

        PlayerProfile profile = plugin.repository().load(player.getUniqueId());
        plugin.abilityService().trigger(player, profile, player.isSneaking());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();
        if (title.contains("Guardian Angel") || title.contains("Choose Element")) {
            event.setCancelled(true);
        } else {
            return;
        }

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;
        PlayerProfile profile = plugin.repository().load(player.getUniqueId());

        if (title.contains("Choose Element")) {
            ElementType found = null;
            for (ElementType element : ElementType.values()) {
                if (clicked.getType() == element.icon()) {
                    found = element;
                    break;
                }
            }
            if (found != null) {
                profile.setElement(found);
                player.sendTitle(found.color() + found.name(), ChatColor.WHITE + "Element selected", 10, 30, 10);
                player.closeInventory();
            }
            return;
        }

        if (clicked.getType() == Material.BARRIER) {
            player.closeInventory();
            return;
        }

        for (AbilityType ability : AbilityType.values()) {
            if (clicked.getType() == ability.icon() && profile.element() == ability.element()) {
                boolean state = !profile.isEnabled(ability);
                profile.setEnabled(ability, state);
                player.sendActionBar((state ? ChatColor.GREEN : ChatColor.RED) + ability.display() + (state ? " enabled" : " disabled"));
                plugin.guiService().openPlayerGui(player, profile);
                return;
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        PlayerProfile profile = plugin.repository().load(event.getPlayer().getUniqueId());
        if (profile.element() == ElementType.WIND && event.getPlayer().isOnGround()) {
            event.getPlayer().setAllowFlight(true);
        }
    }

    @EventHandler
    public void onFallDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) return;

        PlayerProfile profile = plugin.repository().load(player.getUniqueId());
        if (profile.element() == ElementType.WIND) {
            event.setCancelled(true);
        }
    }
}
