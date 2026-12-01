package me.lemurxd.customdaily.reward;

import me.lemurxd.customdaily.Config;
import me.lemurxd.customdaily.Permissions;
import me.lemurxd.customdaily.user.User;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class DailyRewards {

    private final List<Day> days;
    private final List<StrikeReward> strikes;
    private final boolean strikeEnabled;
    private final RewardGiver giver;

    public DailyRewards(List<Day> days, List<StrikeReward> strikes, boolean strikeEnabled, RewardGiver giver) {
        this.days = days;
        this.strikes = strikes;
        this.strikeEnabled = strikeEnabled;
        this.giver = giver;
    }

    public LocalDate today() {
        return LocalDateTime.now().minusHours(Math.floorMod(Config.NEW_DAY_HOUR.getInt(), 24)).toLocalDate();
    }

    public void refresh(User user, LocalDate today) {
        LocalDate last = user.getLastReward();
        if (last == null || !last.isBefore(today)) {
            return;
        }
        if (last.isBefore(today.minusDays(1))) {
            user.setDays(1);
            user.setStrike(0);
        } else if (user.getDays() > days.size() && Config.RESET_AFTER_LAST_DAY.getBoolean()) {
            user.setDays(1);
        }
    }

    public DayState state(User user, int day, LocalDate today) {
        if (day < user.getDays()) {
            return DayState.CLAIMED;
        }
        boolean claimedToday = user.getLastReward() != null && !user.getLastReward().isBefore(today);
        return day == user.getDays() && day <= days.size() && !claimedToday ? DayState.AVAILABLE : DayState.LOCKED;
    }

    public void unlockToday(User user, LocalDate today) {
        if (user.getLastReward() != null) {
            user.setLastReward(today.minusDays(1));
        }
    }

    public boolean available(User user, LocalDate today) {
        return state(user, user.getDays(), today) == DayState.AVAILABLE;
    }

    public void notifyIfWaiting(Player player, User user, Config message) {
        LocalDate today = today();
        User refreshed = user.copy();
        refresh(refreshed, today);
        if (!message.getString().isBlank() && player.hasPermission(Permissions.CLAIM) && available(refreshed, today)) {
            player.sendMessage(message.getComponent());
        }
    }

    public boolean claim(Player player, User user, int day) {
        LocalDate today = today();
        refresh(user, today);
        if (state(user, day, today) != DayState.AVAILABLE) {
            return false;
        }
        user.setDays(day + 1);
        user.setStrike(user.getStrike() + 1);
        user.setLastReward(today);

        giver.give(player, days.get(day - 1).rewards());
        player.sendMessage(Config.MSG_CLAIMED.getComponent(Placeholder.unparsed("day", String.valueOf(day))));
        if (!strikeEnabled || !player.hasPermission(Permissions.STRIKE)) {
            return true;
        }
        for (StrikeReward strike : strikes) {
            if (strike.required() == user.getStrike()) {
                giver.give(player, strike.rewards());
                player.sendMessage(Config.MSG_STRIKE_REWARD.getComponent(Placeholder.unparsed("strike", String.valueOf(user.getStrike()))));
            }
        }
        return true;
    }
}
