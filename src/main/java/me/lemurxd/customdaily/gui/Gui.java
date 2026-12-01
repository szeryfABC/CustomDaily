package me.lemurxd.customdaily.gui;

import me.lemurxd.customdaily.Config;
import me.lemurxd.customdaily.database.DatabaseManager;
import me.lemurxd.customdaily.reward.DailyRewards;
import me.lemurxd.customdaily.user.User;
import me.lemurxd.customdaily.user.UserManager;
import org.bukkit.entity.Player;

public record Gui(GuiConfig config, UserManager users, DailyRewards rewards, DatabaseManager database) {

    public User user(Player player) {
        User user = users.get(player.getUniqueId());
        if (user == null) {
            player.sendMessage(Config.MSG_DATA_LOADING.getComponent());
        }
        return user;
    }

    public void save(Player player, User user) {
        database.save(player.getUniqueId(), user.copy());
    }

    public void updateUser(Player player) {
        User user = users.get(player.getUniqueId());
        if (user == null) {
            return;
        }
        rewards.unlockToday(user, rewards.today());
        save(player, user);
        rewards.notifyIfWaiting(player, user, Config.MSG_REWARD_WAITING);
    }
}
