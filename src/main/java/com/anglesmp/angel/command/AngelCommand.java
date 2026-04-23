package com.anglesmp.angel.command;

import com.anglesmp.angel.AngelPlugin;
import com.anglesmp.angel.data.PlayerProfile;
import com.anglesmp.angel.model.AbilityType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class AngelCommand implements CommandExecutor, TabCompleter {
    private final AngelPlugin plugin;

    public AngelCommand(AngelPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }
        if (!player.hasPermission("angel.use")) {
            player.sendMessage(ChatColor.RED + "No permission.");
            return true;
        }

        PlayerProfile profile = plugin.repository().load(player.getUniqueId());
        if (args.length == 0) {
            plugin.guiService().openPlayerGui(player, profile);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "info" -> player.sendMessage(ChatColor.GOLD + "Element: " + (profile.element() == null ? "None" : profile.element().name())
                    + ChatColor.GRAY + " | Level: " + profile.level() + ChatColor.GRAY + " | XP: " + (int) profile.xp());
            case "abilities" -> {
                if (profile.element() == null) {
                    player.sendMessage(ChatColor.RED + "Select an element first.");
                } else {
                    Bukkit.getScheduler().runTask(plugin, () -> plugin.guiService().openPlayerGui(player, profile));
                }
            }
            case "choose" -> {
                if (!player.hasPermission("angel.choose")) {
                    player.sendMessage(ChatColor.RED + "No permission to choose.");
                    return true;
                }
                plugin.guiService().openChooseGui(player);
            }
            case "toggle" -> {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "Usage: /angel toggle <ability>");
                    return true;
                }
                AbilityType target = null;
                for (AbilityType type : AbilityType.values()) {
                    if (type.name().equalsIgnoreCase(args[1])) {
                        target = type;
                        break;
                    }
                }
                if (target == null || (profile.element() != null && target.element() != profile.element())) {
                    player.sendMessage(ChatColor.RED + "Invalid ability for your element.");
                    return true;
                }
                boolean newState = !profile.isEnabled(target);
                profile.setEnabled(target, newState);
                player.sendMessage((newState ? ChatColor.GREEN : ChatColor.RED) + target.display() + (newState ? " enabled" : " disabled"));
                plugin.guiService().openPlayerGui(player, profile);
            }
            default -> player.sendMessage(ChatColor.YELLOW + "Subcommands: info, abilities, choose, toggle");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("info", "abilities", "choose", "toggle");
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("toggle") && sender instanceof Player player) {
            PlayerProfile profile = plugin.repository().load(player.getUniqueId());
            if (profile.element() == null) return List.of();
            List<String> options = new ArrayList<>();
            for (AbilityType type : AbilityType.values()) {
                if (type.element() == profile.element()) options.add(type.name());
            }
            return options;
        }
        return List.of();
    }
}
