package me.lemurxd.customdaily.reward;

import me.lemurxd.customdaily.gui.ItemConfig;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public final class RewardConfig {

    private RewardConfig() {
    }

    public static List<Day> days(ConfigurationSection file, ConfigurationSection looks, CustomItems customItems, Logger logger) {
        List<Day> days = new ArrayList<>();
        for (Map<?, ?> map : file.getMapList("days")) {
            int number = days.size() + 1;
            ConfigurationSection day = new MemoryConfiguration().createSection("days." + number, map);
            Map<DayState, ItemConfig> dayLooks = new EnumMap<>(DayState.class);
            for (DayState state : DayState.values()) {
                String path = "appearance." + state.key();
                dayLooks.put(state, ItemConfig.merged(looks.getConfigurationSection(state.key()),
                        day.getConfigurationSection(path), day.getCurrentPath() + "." + path, logger));
            }
            days.add(new Day(number, rewards(day, customItems, logger), dayLooks));
        }
        return days;
    }

    public static List<StrikeReward> strikes(ConfigurationSection file, ConfigurationSection look, CustomItems customItems, Logger logger) {
        List<StrikeReward> strikes = new ArrayList<>();
        ConfigurationSection entries = file.getConfigurationSection("strike.rewards");
        if (entries == null) {
            return strikes;
        }
        for (String key : entries.getKeys(false)) {
            ConfigurationSection entry = entries.getConfigurationSection(key);
            int required = required(key);
            if (entry == null || required < 1) {
                logger.warning("Skipping strike.rewards." + key + ": the key must be a strike length greater than 0");
                continue;
            }
            List<ItemConfig> additional = new ArrayList<>();
            for (Map<?, ?> map : entry.getMapList("additional")) {
                additional.add(new ItemConfig(new MemoryConfiguration().createSection(entry.getCurrentPath() + ".additional", map), logger));
            }
            strikes.add(new StrikeReward(required, rewards(entry, customItems, logger),
                    ItemConfig.merged(look, entry, entry.getCurrentPath(), logger), additional));
        }
        strikes.sort(Comparator.comparingInt(StrikeReward::required));
        return strikes;
    }

    private static int required(String key) {
        try {
            return Integer.parseInt(key);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static List<Reward> rewards(ConfigurationSection section, CustomItems customItems, Logger logger) {
        List<Reward> rewards = new ArrayList<>();
        for (String line : section.getStringList("rewards")) {
            try {
                Reward reward = Reward.parse(line);
                if (reward.type() == Reward.Type.CUSTOM_ITEM && customItems.get(reward.value()) == null) {
                    logger.warning("Reward '" + line + "' in " + section.getCurrentPath() + " points to an item that is not in items.yml");
                }
                rewards.add(reward);
            } catch (IllegalArgumentException e) {
                logger.warning("Skipping reward '" + line + "' in " + section.getCurrentPath() + ": " + e.getMessage());
            }
        }
        return rewards;
    }
}
