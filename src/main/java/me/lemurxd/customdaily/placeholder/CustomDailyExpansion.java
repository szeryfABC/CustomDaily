package me.lemurxd.customdaily.placeholder;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.lemurxd.customdaily.CustomDaily;
import me.lemurxd.customdaily.Text;
import me.lemurxd.customdaily.reward.DailyRewards;
import me.lemurxd.customdaily.user.User;
import me.lemurxd.customdaily.user.UserManager;
import org.bukkit.OfflinePlayer;

public class CustomDailyExpansion extends PlaceholderExpansion {

    private final CustomDaily plugin;
    private final UserManager users;

    public CustomDailyExpansion(CustomDaily plugin, UserManager users) {
        this.plugin = plugin;
        this.users = users;
    }

    @Override
    public String getIdentifier() {
        return "customdaily";
    }

    @Override
    public String getAuthor() {
        return "lemurxd";
    }

    @Override
    public String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null) {
            return null;
        }
        if (params.equalsIgnoreCase("player")) {
            return player.getName();
        }
        User cached = users.get(player.getUniqueId());
        if (cached == null) {
            return "";
        }
        DailyRewards rewards = plugin.gui().rewards();
        User user = cached.copy();
        rewards.refresh(user, rewards.today());
        return switch (params.toLowerCase()) {
            case "strike" -> String.valueOf(user.getStrike());
            case "day" -> String.valueOf(user.getDays());
            case "lastreward" -> Text.date(user.getLastReward());
            default -> null;
        };
    }
}
