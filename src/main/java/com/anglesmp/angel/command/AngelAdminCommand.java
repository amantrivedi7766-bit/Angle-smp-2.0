package com.anglesmp.angel.command;

import com.anglesmp.angel.AngelPlugin;
import com.anglesmp.angel.data.PlayerProfile;
import com.anglesmp.angel.model.ElementType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class AngelAdminCommand implements CommandExecutor, TabCompleter {
    private final AngelPlugin plugin;

    public AngelAdminCommand(AngelPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("angel.admin")) {
            sender.sendMessage(ChatColor.RED + "No permission.");
            return true;
        }
        if (args.length == 0) {
            if (sender instanceof Player player) {
                plugin.guiService().openAdminGui(player, List.copyOf(Bukkit.getOnlinePlayers()));
            }
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "set" -> {
                if (args.length < 3) return false;
                Player target = Bukkit.getPlayerExact(args[1]);
                ElementType element = ElementType.fromString(args[2]);
                if (target == null || element == null) {
                    sender.sendMessage(ChatColor.RED + "Invalid target/element.");
                    return true;
                }
                PlayerProfile profile = plugin.repository().load(target.getUniqueId());
                profile.setElement(element);
                sender.sendMessage(ChatColor.GREEN + "Set " + target.getName() + " element to " + element.name());
            }
            case "reset" -> {
                if (args.length < 2) return false;
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) return true;
                PlayerProfile profile = plugin.repository().load(target.getUniqueId());
                profile.setElement(null);
                profile.setXp(0);
                profile.setLevel(1);
                sender.sendMessage(ChatColor.YELLOW + "Reset profile for " + target.getName());
            }
            case "givexp" -> {
                if (args.length < 3) return false;
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) return true;
                int amount;
                try {
                    amount = Integer.parseInt(args[2]);
                } catch (NumberFormatException ex) {
                    sender.sendMessage(ChatColor.RED + "Invalid amount.");
                    return true;
                }
                PlayerProfile profile = plugin.repository().load(target.getUniqueId());
                profile.setXp(profile.xp() + amount);
                sender.sendMessage(ChatColor.GREEN + "Gave " + amount + " XP to " + target.getName());
            }
            case "reload" -> {
                plugin.angelConfig().reload();
                sender.sendMessage(ChatColor.GREEN + "GuardianAngel config reloaded.");
            }
            case "debug" -> sender.sendMessage(ChatColor.GRAY + "System Enabled: " + plugin.isSystemEnabled()
                    + " | Cached Profiles: active");
            default -> sender.sendMessage(ChatColor.YELLOW + "Use: /angeladmin set/reset/givexp/reload/debug");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("set", "reset", "givexp", "reload", "debug");
        }
        if (args.length == 2 && List.of("set", "reset", "givexp").contains(args[0].toLowerCase())) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            return Arrays.stream(ElementType.values()).map(Enum::name).toList();
        }
        return List.of();
    }
}
