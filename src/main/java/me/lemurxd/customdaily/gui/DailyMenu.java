package me.lemurxd.customdaily.gui;

import me.lemurxd.customdaily.Config;
import me.lemurxd.customdaily.Permissions;
import me.lemurxd.customdaily.Text;
import me.lemurxd.customdaily.reward.Day;
import me.lemurxd.customdaily.reward.DayState;
import me.lemurxd.customdaily.user.User;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class DailyMenu {

    private DailyMenu() {
    }

    public static void open(Gui gui, Player player, int page) {
        User user = gui.user(player);
        if (user == null) {
            return;
        }
        GuiConfig config = gui.config();
        LocalDate today = gui.rewards().today();
        gui.rewards().refresh(user, today);
        TagResolver placeholders = Text.placeholders(player, user);
        boolean canClaim = player.hasPermission(Permissions.CLAIM);

        List<Button> content = new ArrayList<>();
        for (Day day : config.days()) {
            // last resolver wins: this tile's <day> must override the player's current <day> from Text.placeholders
            TagResolver dayPlaceholders = TagResolver.resolver(placeholders, Placeholder.unparsed("day", String.valueOf(day.number())));
            DayState state = gui.rewards().state(user, day.number(), today);
            ItemConfig look = day.looks().get(state == DayState.AVAILABLE && !canClaim ? DayState.LOCKED : state);
            content.add(new Button(-1, look.build(player, dayPlaceholders, config.display().describe(day.rewards())),
                    () -> claim(gui, player, user, day, page), null));
        }

        List<Button> fixed = new ArrayList<>();
        if (config.head() != null) {
            fixed.add(new Button(config.head().slot(), config.head().build(player, placeholders, List.of()), null, config.head().sound()));
        }
        if (config.strikeEnabled() && player.hasPermission(Permissions.STRIKE)) {
            fixed.add(new Button(config.strikeButton().slot(), config.strikeButton().build(player, placeholders, List.of()),
                    () -> StrikeMenu.open(gui, player, 0), config.strikeButton().sound()));
        }
        config.main().open(player, placeholders, page, content, fixed, newPage -> open(gui, player, newPage), null);
    }

    private static void claim(Gui gui, Player player, User user, Day day, int page) {
        if (!player.hasPermission(Permissions.CLAIM)) {
            play(player, day.looks().get(DayState.LOCKED).sound());
            player.sendMessage(Config.MSG_NO_PERMISSION.getComponent());
            return;
        }
        boolean claimed = gui.rewards().claim(player, user, day.number());
        DayState state = claimed ? DayState.AVAILABLE : gui.rewards().state(user, day.number(), gui.rewards().today());
        play(player, day.looks().get(state).sound());
        if (claimed) {
            gui.save(player, user);
            open(gui, player, page);
        } else {
            player.sendMessage(Config.MSG_NOT_AVAILABLE.getComponent());
        }
    }

    private static void play(Player player, Sound sound) {
        if (sound != null) {
            player.playSound(sound);
        }
    }
}
