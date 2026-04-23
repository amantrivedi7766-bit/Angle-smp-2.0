package com.anglesmp.angel;

import com.anglesmp.angel.command.AngelAdminCommand;
import com.anglesmp.angel.command.AngelCommand;
import com.anglesmp.angel.config.AngelConfig;
import com.anglesmp.angel.data.ProfileRepository;
import com.anglesmp.angel.gui.GuiService;
import com.anglesmp.angel.listener.PlayerListener;
import com.anglesmp.angel.service.AbilityService;
import com.anglesmp.angel.service.HudService;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class AngelPlugin extends JavaPlugin {
    private ProfileRepository repository;
    private AngelConfig angelConfig;
    private AbilityService abilityService;
    private GuiService guiService;
    private HudService hudService;
    private boolean systemEnabled;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.systemEnabled = getConfig().getBoolean("system-enabled", true);

        repository = new ProfileRepository(this);
        angelConfig = new AngelConfig(this);
        abilityService = new AbilityService(this, angelConfig);
        guiService = new GuiService(this);
        hudService = new HudService(this);
        hudService.start(uuid -> repository.load(uuid));

        PlayerListener listener = new PlayerListener(this);
        Bukkit.getPluginManager().registerEvents(listener, this);

        AngelCommand angelCommand = new AngelCommand(this);
        getCommand("angel").setExecutor(angelCommand);
        getCommand("angel").setTabCompleter(angelCommand);

        AngelAdminCommand adminCommand = new AngelAdminCommand(this);
        getCommand("angeladmin").setExecutor(adminCommand);
        getCommand("angeladmin").setTabCompleter(adminCommand);

        getLogger().info("GuardianAngel enabled.");
    }

    @Override
    public void onDisable() {
        hudService.stop();
        repository.saveAll();
        getLogger().info("GuardianAngel disabled.");
    }

    public ProfileRepository repository() { return repository; }
    public AngelConfig angelConfig() { return angelConfig; }
    public AbilityService abilityService() { return abilityService; }
    public GuiService guiService() { return guiService; }
    public HudService hudService() { return hudService; }
    public boolean isSystemEnabled() { return systemEnabled; }
    public void setSystemEnabled(boolean systemEnabled) { this.systemEnabled = systemEnabled; }
}
