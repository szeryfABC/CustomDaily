package me.lemurxd.customdaily.gui;

import me.lemurxd.customdaily.reward.CustomItems;
import me.lemurxd.customdaily.reward.Day;
import me.lemurxd.customdaily.reward.RewardConfig;
import me.lemurxd.customdaily.reward.StrikeReward;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

public record GuiConfig(MenuLayout main, MenuLayout strikeList, MenuLayout preview,
                        ItemConfig head, ItemConfig strikeButton, RewardDisplay display,
                        List<Day> days, List<StrikeReward> strikes, boolean strikeEnabled) {

    public static GuiConfig load(JavaPlugin plugin, CustomItems customItems) throws IOException, InvalidConfigurationException {
        Logger logger = plugin.getLogger();
        YamlConfiguration gui = read(plugin, "gui.yml");
        try (Reader defaults = new InputStreamReader(Objects.requireNonNull(plugin.getResource("gui.yml")), StandardCharsets.UTF_8)) {
            gui.setDefaults(YamlConfiguration.loadConfiguration(defaults));
        }
        gui.options().copyDefaults(true);
        YamlConfiguration rewards = read(plugin, "nagrody.yml");

        MenuLayout main = new MenuLayout(gui.getConfigurationSection("menu-glowne"), logger);
        ItemConfig head = gui.getBoolean("menu-glowne.ikona-gracza.wlaczona")
                ? new ItemConfig(gui.getConfigurationSection("menu-glowne.ikona-gracza"), logger) : null;
        ItemConfig strikeButton = new ItemConfig(gui.getConfigurationSection("menu-glowne.przycisk-strike"), logger);
        main.checkFits(head, logger);
        main.checkFits(strikeButton, logger);
        return new GuiConfig(
                main,
                new MenuLayout(gui.getConfigurationSection("menu-strike"), logger),
                new MenuLayout(gui.getConfigurationSection("menu-podglad"), logger),
                head,
                strikeButton,
                new RewardDisplay(gui.getConfigurationSection("wyswietlanie-nagrod"),
                        new ItemConfig(gui.getConfigurationSection("podglad-pieniedzy"), logger), customItems),
                RewardConfig.days(rewards, gui.getConfigurationSection("menu-glowne.dni"), customItems, logger),
                RewardConfig.strikes(rewards, gui.getConfigurationSection("menu-strike.wpis"), customItems, logger),
                rewards.getBoolean("strike.wlaczony", true));
    }

    private static YamlConfiguration read(JavaPlugin plugin, String name) throws IOException, InvalidConfigurationException {
        File file = new File(plugin.getDataFolder(), name);
        if (!file.exists()) {
            plugin.saveResource(name, false);
        }
        YamlConfiguration yml = new YamlConfiguration();
        yml.load(file);
        return yml;
    }
}
