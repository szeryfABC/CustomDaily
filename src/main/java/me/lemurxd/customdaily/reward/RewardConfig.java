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
        for (Map<?, ?> map : file.getMapList("dni")) {
            int number = days.size() + 1;
            ConfigurationSection day = new MemoryConfiguration().createSection("dni." + number, map);
            Map<DayState, ItemConfig> dayLooks = new EnumMap<>(DayState.class);
            for (DayState state : DayState.values()) {
                String path = "wyglad." + state.key();
                dayLooks.put(state, ItemConfig.merged(looks.getConfigurationSection(state.key()),
                        day.getConfigurationSection(path), day.getCurrentPath() + "." + path, logger));
            }
            days.add(new Day(number, rewards(day, customItems, logger), dayLooks));
        }
        return days;
    }

    public static List<StrikeReward> strikes(ConfigurationSection file, ConfigurationSection look, CustomItems customItems, Logger logger) {
        List<StrikeReward> strikes = new ArrayList<>();
        ConfigurationSection entries = file.getConfigurationSection("strike.nagrody");
        if (entries == null) {
            return strikes;
        }
        for (String key : entries.getKeys(false)) {
            ConfigurationSection entry = entries.getConfigurationSection(key);
            int required = required(key);
            if (entry == null || required < 1) {
                logger.warning("Pomijam strike.nagrody." + key + ": klucz musi być długością serii większą od 0");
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
        for (String line : section.getStringList("nagrody")) {
            try {
                Reward reward = Reward.parse(line);
                if (reward.type() == Reward.Type.CUSTOM_ITEM && customItems.get(reward.value()) == null) {
                    logger.warning("Nagroda '" + line + "' w " + section.getCurrentPath() + " wskazuje przedmiot, którego nie ma w items.yml");
                }
                rewards.add(reward);
            } catch (IllegalArgumentException e) {
                logger.warning("Pomijam nagrodę '" + line + "' w " + section.getCurrentPath() + ": " + e.getMessage());
            }
        }
        return rewards;
    }
}
