package me.lemurxd.customdaily;

import me.lemurxd.customdaily.user.User;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.ParsingException;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.regex.Pattern;

public final class Text {

    private static final Pattern LEGACY = Pattern.compile("[&§]([0-9a-fk-orA-FK-OR])");
    private static final Map<Character, String> TAGS = Map.ofEntries(
            Map.entry('0', "black"), Map.entry('1', "dark_blue"), Map.entry('2', "dark_green"),
            Map.entry('3', "dark_aqua"), Map.entry('4', "dark_red"), Map.entry('5', "dark_purple"),
            Map.entry('6', "gold"), Map.entry('7', "gray"), Map.entry('8', "dark_gray"),
            Map.entry('9', "blue"), Map.entry('a', "green"), Map.entry('b', "aqua"),
            Map.entry('c', "red"), Map.entry('d', "light_purple"), Map.entry('e', "yellow"),
            Map.entry('f', "white"), Map.entry('k', "obfuscated"), Map.entry('l', "bold"),
            Map.entry('m', "strikethrough"), Map.entry('n', "underlined"), Map.entry('o', "italic"),
            Map.entry('r', "reset"));

    private Text() {
    }

    public static Component parse(String text, TagResolver... placeholders) {
        String miniMessage = LEGACY.matcher(text).replaceAll(match -> {
            char code = Character.toLowerCase(match.group(1).charAt(0));
            String tag = "<" + TAGS.get(code) + ">";
            return Character.digit(code, 16) >= 0 ? "<reset>" + tag : tag;
        });
        try {
            return MiniMessage.miniMessage().deserialize(miniMessage, placeholders);
        } catch (ParsingException e) {
            return Component.text(text);
        }
    }

    public static Component item(String text, TagResolver... placeholders) {
        return parse(text, placeholders).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    public static TagResolver placeholders(Player player, User user) {
        return TagResolver.resolver(
                Placeholder.unparsed("player", player.getName()),
                Placeholder.unparsed("strike", String.valueOf(user.getStrike())),
                Placeholder.unparsed("day", String.valueOf(user.getDays())),
                Placeholder.unparsed("lastreward", date(user.getLastReward())));
    }

    public static String date(LocalDate date) {
        if (date == null) {
            return Config.NEVER_CLAIMED.getString();
        }
        try {
            return DateTimeFormatter.ofPattern(Config.DATE_FORMAT.getString()).format(date);
        } catch (IllegalArgumentException | DateTimeException e) {
            return date.toString();
        }
    }
}
