package com.anglesmp.angel.gui;

import com.anglesmp.angel.data.PlayerProfile;
import com.anglesmp.angel.model.AbilityType;
import com.anglesmp.angel.model.ElementType;
import com.anglesmp.angel.util.ItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class GuiService {
    public static final String PLAYER_GUI = "angel_player_gui";
    public static final String CHOOSE_GUI = "angel_choose_gui";
    public static final String ADMIN_GUI = "angel_admin_gui";

    private final JavaPlugin plugin;
    private final Map<UUID, UUID> adminTargets = new HashMap<>();

    public GuiService(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void openPlayerGui(Player player, PlayerProfile profile) {
        Inventory inv = Bukkit.createInventory(player, 54, ChatColor.DARK_AQUA + "Guardian Angel");
        fill(inv, Material.GRAY_STAINED_GLASS_PANE, " ");

        ElementType element = profile.element();
        ItemStack elementItem = element == null
                ? ItemFactory.create(Material.BARRIER, "&cNo Element", List.of("&7Use /angel choose"), false)
                : ItemFactory.create(element.icon(), element.color() + element.name(), List.of("&7" + element.description()), true);
        inv.setItem(4, elementItem);

        List<AbilityType> abilities = Arrays.stream(AbilityType.values()).filter(a -> element != null && a.element() == element).toList();
        int slot = 20;
        for (AbilityType ability : abilities) {
            List<String> lore = new ArrayList<>();
            lore.add("&7Trigger: &f" + ability.trigger());
            for (String line : ability.description()) lore.add("&8- &7" + line);
            lore.add("&7Cooldown: &f" + plugin.getConfig().getLong("abilities." + ability.name() + ".cooldown-ms", 5000) / 1000 + "s");
            lore.add(profile.isEnabled(ability) ? "&aEnabled" : "&cDisabled");
            inv.setItem(slot++, ItemFactory.create(ability.icon(), "&b" + ability.display(), lore, profile.isEnabled(ability)));
        }

        inv.setItem(45, ItemFactory.create(Material.ARROW, "&7Back", List.of("&8Return"), false));
        inv.setItem(49, ItemFactory.create(Material.BARRIER, "&cClose", List.of("&8Close GUI"), false));
        inv.setItem(53, ItemFactory.create(Material.LEVER, "&eToggle Ability", List.of("&7Click an ability to toggle"), false));

        inv.setItem(8, ItemFactory.create(Material.EXPERIENCE_BOTTLE, "&eLevel: &f" + profile.level(), List.of("&7XP: &f" + (int) profile.xp()), false));
        player.openInventory(inv);
    }

    public void openChooseGui(Player player) {
        Inventory inv = Bukkit.createInventory(player, 27, ChatColor.DARK_PURPLE + "Choose Element");
        fill(inv, Material.BLACK_STAINED_GLASS_PANE, " ");
        int slot = 10;
        for (ElementType element : ElementType.values()) {
            inv.setItem(slot++, ItemFactory.create(element.icon(), element.color() + element.name(), List.of("&7" + element.description(), "&aClick to select"), true));
        }
        inv.setItem(22, ItemFactory.create(Material.BARRIER, "&cClose", List.of("&7Cancel selection"), false));
        player.openInventory(inv);
    }

    public void openAdminGui(Player player, List<Player> targets) {
        Inventory inv = Bukkit.createInventory(player, 54, ChatColor.DARK_RED + "Guardian Angel Admin");
        fill(inv, Material.RED_STAINED_GLASS_PANE, " ");
        int slot = 10;
        for (Player target : targets.stream().limit(21).toList()) {
            inv.setItem(slot++, ItemFactory.create(Material.PLAYER_HEAD, "&f" + target.getName(), List.of("&7Select player", "&8UUID: " + target.getUniqueId()), true));
        }
        inv.setItem(45, ItemFactory.create(Material.COMMAND_BLOCK, "&eReload", List.of("&7Reload config"), false));
        inv.setItem(49, ItemFactory.create(Material.BARRIER, "&cClose", List.of("&8Close GUI"), false));
        inv.setItem(53, ItemFactory.create(Material.REDSTONE_TORCH, "&eToggle System", List.of("&7Enable/disable abilities globally"), false));
        player.openInventory(inv);
    }

    public void setAdminTarget(UUID admin, UUID target) {
        adminTargets.put(admin, target);
    }

    public UUID getAdminTarget(UUID admin) {
        return adminTargets.get(admin);
    }

    private void fill(Inventory inv, Material material, String name) {
        ItemStack pane = ItemFactory.create(material, name, Collections.emptyList(), false);
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, pane);
        }
    }
}
