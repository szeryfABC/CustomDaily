package me.lemurxd.customdaily;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public enum Config {
    PREFIX("prefix", "&6&lCustomDaily &8| "),

    NEW_DAY_HOUR("new-day-hour", 0,
            "Hour (0-23) when a new reward day begins."),
    RESET_AFTER_LAST_DAY("reset-after-last-day", true,
            "true - after claiming the last day on the list, the player starts back at day 1 the next day.",
            "false - after claiming the last day, no more daily rewards can be claimed."),
    DATE_FORMAT("date-format", "dd.MM.yyyy",
            "Date format used for the <lastreward> placeholder."),
    NEVER_CLAIMED("never-claimed", "never",
            "Value of <lastreward> when the player has not claimed any rewards yet."),

    MSG_ONLY_PLAYER("messages.only-player", "<prefix>&cOnly players can use this command."),
    MSG_NO_PERMISSION("messages.no-permission", "<prefix>&cYou do not have permission."),
    MSG_DATA_LOADING("messages.data-loading", "<prefix>&cYour data is still loading, please try again in a moment."),
    MSG_NOT_AVAILABLE("messages.not-available", "<prefix>&cYou cannot claim this reward right now."),
    MSG_CLAIMED("messages.claimed", "<prefix>&aClaimed reward for day &e<day>&a!"),
    MSG_STRIKE_REWARD("messages.strike-reward", "<prefix>&6Strike &e<strike>&6! You received bonus rewards."),
    MSG_REWARD_WAITING("messages.reward-waiting", "<prefix>&aYour daily reward is waiting! Type &e/daily&a to claim it.",
            "Sent on join when a reward can be claimed. Empty \"\" = disabled."),
    MSG_NEW_DAY("messages.new-day", "<prefix>&aA new day has begun! Your reward is waiting: &e/daily",
            "Sent to online players at new-day-hour when a reward can be claimed. Empty \"\" = disabled."),

    MSG_USAGE("messages.usage", "<prefix>&eCommands:"
            + "<newline>&7/customdaily reload"
            + "<newline>&7/customdaily reset [player]"
            + "<newline>&7/customdaily setday|addday|removeday [player] [amount]"
            + "<newline>&7/customdaily setstrike|addstrike|removestrike [player] [amount]"
            + "<newline>&7/customdaily item save|get [id]"),
    MSG_RELOADED("messages.reloaded", "<prefix>&aConfiguration reloaded."),
    MSG_RELOAD_FAILED("messages.reload-failed", "<prefix>&cFailed to reload configuration, check the console for details. Previous configuration remains active."),
    MSG_PLAYER_NOT_FOUND("messages.player-not-found", "<prefix>&cPlayer &e<player> &cis not online or their data is still loading."),
    MSG_WRONG_NUMBER("messages.wrong-number", "<prefix>&cAmount must be a number of 0 or greater."),
    MSG_RESET("messages.reset", "<prefix>&aReset statistics for player &e<player>&a."),
    MSG_STATS_CHANGED("messages.stats-changed", "<prefix>&aPlayer &e<player>&a: day &e<day>&a, strike &e<strike>&a."),
    MSG_ITEM_WRONG_ID("messages.item.wrong-id", "<prefix>&cID may only contain letters, numbers, _ and -."),
    MSG_ITEM_EMPTY_HAND("messages.item.empty-hand", "<prefix>&cHold an item in your hand first."),
    MSG_ITEM_TAKEN_ID("messages.item.taken-id", "<prefix>&cAn item with ID &e<id> &calready exists."),
    MSG_ITEM_SAVED("messages.item.saved", "<prefix>&aSaved item &e<id>&a."),
    MSG_ITEM_SAVE_FAILED("messages.item.save-failed", "<prefix>&cFailed to save items.yml, check the console for details."),
    MSG_ITEM_MISSING("messages.item.missing", "<prefix>&cNo item found with ID &e<id>&c."),
    MSG_ITEM_GIVEN("messages.item.given", "<prefix>&aReceived item &e<id>&a.");

    private final String path;
    private final Object defaultValue;
    private final List<String> comments;
    private Object value;

    Config(String path, Object value, String... comments) {
        this.path = path;
        this.defaultValue = value;
        this.value = value;
        this.comments = List.of(comments);
    }

    public String getString() {
        return value.toString();
    }

    public int getInt() {
        return (Integer) value;
    }

    public boolean getBoolean() {
        return (Boolean) value;
    }

    public Component getComponent(TagResolver... placeholders) {
        return Text.parse(getString(), Placeholder.component("prefix", Text.parse(PREFIX.getString())), TagResolver.resolver(placeholders));
    }

    public static void load(File file, Logger logger) throws IOException, InvalidConfigurationException {
        YamlConfiguration yml = new YamlConfiguration();
        if (file.exists()) {
            yml.load(file);
        }
        boolean missing = false;
        for (Config entry : values()) {
            Object loaded = yml.get(entry.path);
            if (loaded == null) {
                yml.set(entry.path, entry.defaultValue);
                if (!entry.comments.isEmpty()) {
                    List<String> lines = new ArrayList<>();
                    lines.add(null);
                    lines.addAll(entry.comments);
                    yml.setComments(entry.path, lines);
                }
                entry.value = entry.defaultValue;
                missing = true;
            } else if (entry.defaultValue.getClass().isInstance(loaded)) {
                entry.value = loaded;
            } else {
                entry.value = entry.defaultValue;
                logger.warning("Invalid value '" + loaded + "' in config.yml (" + entry.path + "), using default: " + entry.defaultValue);
            }
        }
        if (missing) {
            yml.save(file);
        }
    }
}
