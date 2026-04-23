package com.anglesmp.angel.service;

import com.anglesmp.angel.data.PlayerProfile;
import com.anglesmp.angel.model.ElementType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HudService {
    private final JavaPlugin plugin;
    private final Map<UUID, BossBar> bars = new HashMap<>();
    private BukkitTask task;

    public HudService(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void start(ProfileAccessor accessor) {
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                PlayerProfile profile = accessor.profile(player.getUniqueId());
                if (profile == null) {
                    continue;
                }
                updateScoreboard(player, profile);
                updateBossBar(player, profile);
            }
        }, 20L, 20L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
        }
        bars.values().forEach(BossBar::removeAll);
        bars.clear();
    }

    private void updateScoreboard(Player player, PlayerProfile profile) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) {
            return;
        }
        Scoreboard board = manager.getNewScoreboard();
        Objective objective = board.registerNewObjective("angel", "dummy", ChatColor.GOLD + "Guardian Angel");
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        String element = profile.element() == null ? "None" : profile.element().name();
        objective.getScore(ChatColor.YELLOW + "Element: " + ChatColor.WHITE + element).setScore(4);
        objective.getScore(ChatColor.YELLOW + "Level: " + ChatColor.WHITE + profile.level()).setScore(3);
        objective.getScore(ChatColor.YELLOW + "XP: " + ChatColor.WHITE + (int) profile.xp()).setScore(2);
        objective.getScore(ChatColor.DARK_GRAY + "----------------").setScore(1);
        objective.getScore(ChatColor.GREEN + "/angel").setScore(0);
        player.setScoreboard(board);
    }

    private void updateBossBar(Player player, PlayerProfile profile) {
        BossBar bar = bars.computeIfAbsent(player.getUniqueId(), uuid -> Bukkit.createBossBar("", BarColor.PURPLE, BarStyle.SEGMENTED_10));
        if (!bar.getPlayers().contains(player)) {
            bar.addPlayer(player);
        }
        ElementType element = profile.element();
        bar.setTitle(ChatColor.LIGHT_PURPLE + "Element: " + (element == null ? "None" : element.color() + element.name()));
        double progress = (profile.xp() % 100D) / 100D;
        bar.setProgress(Math.max(0.0D, Math.min(1.0D, progress)));
    }

    public void remove(Player player) {
        BossBar bar = bars.remove(player.getUniqueId());
        if (bar != null) {
            bar.removeAll();
        }
    }

    @FunctionalInterface
    public interface ProfileAccessor {
        PlayerProfile profile(UUID uuid);
    }
}
