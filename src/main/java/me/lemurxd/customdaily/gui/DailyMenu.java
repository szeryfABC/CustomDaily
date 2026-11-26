package me.lemurxd.customdaily.gui;

import me.lemurxd.customdaily.Config;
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

        List<Button> content = new ArrayList<>();
        for (Day day : config.days()) {
            TagResolver dayPlaceholders = TagResolver.resolver(Placeholder.unparsed("day", String.valueOf(day.number())), placeholders);
            ItemConfig look = day.looks().get(gui.rewards().state(user, day.number(), today));
            content.add(new Button(-1, look.build(player, dayPlaceholders, config.display().describe(day.rewards())),
                    () -> claim(gui, player, user, day, page), null));
        }

        List<Button> fixed = new ArrayList<>();
        if (config.head() != null) {
            fixed.add(new Button(config.head().slot(), config.head().build(player, placeholders, List.of()), null, config.head().sound()));
        }
        if (config.strikeEnabled()) {
            fixed.add(new Button(config.strikeButton().slot(), config.strikeButton().build(player, placeholders, List.of()),
                    () -> StrikeMenu.open(gui, player, 0), config.strikeButton().sound()));
        }
        config.main().open(player, placeholders, page, content, fixed, newPage -> open(gui, player, newPage), null);
    }

    private static void claim(Gui gui, Player player, User user, Day day, int page) {
        boolean claimed = gui.rewards().claim(player, user, day.number());
        DayState state = claimed ? DayState.AVAILABLE : gui.rewards().state(user, day.number(), gui.rewards().today());
        Sound sound = day.looks().get(state).sound();
        if (sound != null) {
            player.playSound(sound);
        }
        if (claimed) {
            gui.save(player, user);
            open(gui, player, page);
        } else {
            player.sendMessage(Config.MSG_NOT_AVAILABLE.getComponent());
        }
    }
}
