package me.lemurxd.customdaily;

import me.lemurxd.customdaily.command.CustomDailyCommand;
import me.lemurxd.customdaily.database.DatabaseManager;
import me.lemurxd.customdaily.gui.Gui;
import me.lemurxd.customdaily.gui.GuiConfig;
import me.lemurxd.customdaily.gui.Menu;
import me.lemurxd.customdaily.listeners.MenuListener;
import me.lemurxd.customdaily.listeners.PlayerJoinListener;
import me.lemurxd.customdaily.placeholder.CustomDailyExpansion;
import me.lemurxd.customdaily.reward.CustomItems;
import me.lemurxd.customdaily.reward.DailyRewards;
import me.lemurxd.customdaily.reward.RewardGiver;
import me.lemurxd.customdaily.user.User;
import me.lemurxd.customdaily.user.UserManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.time.LocalDate;
import java.util.Objects;
import java.util.logging.Level;

public class CustomDaily extends JavaPlugin {

    private static final long FIVE_MINUTES = 5 * 60 * 20L;

    private final UserManager userManager = new UserManager();
    private DatabaseManager database;
    private SaveTask saveTask;
    private CustomItems customItems;
    private volatile Gui gui;
    private LocalDate rewardDay;

    @Override
    public void onEnable() {
        getDataFolder().mkdirs();
        try {
            Config.load(configFile(), getLogger());
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Failed to load config.yml, using default values", e);
        }
        try {
            database = new DatabaseManager(new File(getDataFolder(), "database.db"), getLogger());
            loadGui();
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Failed to start the plugin, disabling it", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saveTask = new SaveTask(userManager, database);

        PlayerJoinListener joinListener = new PlayerJoinListener(this, userManager, database);
        getServer().getPluginManager().registerEvents(joinListener, this);
        getServer().getPluginManager().registerEvents(new MenuListener(this), this);
        CustomDailyCommand command = new CustomDailyCommand(this);
        PluginCommand pluginCommand = Objects.requireNonNull(getCommand("customdaily"));
        pluginCommand.setExecutor(command);
        pluginCommand.setTabCompleter(command);
        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new CustomDailyExpansion(this, userManager).register();
        }
        getServer().getScheduler().runTaskTimer(this, saveTask, FIVE_MINUTES, FIVE_MINUTES);
        rewardDay = gui.rewards().today();
        getServer().getScheduler().runTaskTimer(this, this::checkNewDay, 20L, 20L);
        joinListener.load(getServer().getOnlinePlayers().stream().map(Player::getUniqueId).toList());
    }

    @Override
    public void onDisable() {
        if (saveTask != null) {
            saveTask.run();
        }
        if (database != null) {
            database.close();
        }
    }

    public void reload() throws Exception {
        Config.load(configFile(), getLogger());
        loadGui();
    }

    public Gui gui() {
        return gui;
    }

    public CustomItems customItems() {
        return customItems;
    }

    private void loadGui() throws Exception {
        CustomItems items = new CustomItems(new File(getDataFolder(), "items.yml"), getLogger());
        GuiConfig guiConfig = GuiConfig.load(this, items);
        customItems = items;
        gui = new Gui(guiConfig, userManager, new DailyRewards(guiConfig.days(), guiConfig.strikes(),
                guiConfig.strikeEnabled(), new RewardGiver(items, getLogger())), database);
        for (Player player : getServer().getOnlinePlayers()) {
            if (player.getOpenInventory().getTopInventory().getHolder(false) instanceof Menu) {
                player.closeInventory();
            }
        }
    }

    private void checkNewDay() {
        LocalDate today = gui.rewards().today();
        if (today.equals(rewardDay)) {
            return;
        }
        rewardDay = today;
        for (Player player : getServer().getOnlinePlayers()) {
            User user = userManager.get(player.getUniqueId());
            if (user != null) {
                gui.rewards().notifyIfWaiting(player, user, Config.MSG_NEW_DAY);
            }
        }
    }

    private File configFile() {
        return new File(getDataFolder(), "config.yml");
    }
}
