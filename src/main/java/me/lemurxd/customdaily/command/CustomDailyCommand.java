package me.lemurxd.customdaily.command;

import me.lemurxd.customdaily.Config;
import me.lemurxd.customdaily.CustomDaily;
import me.lemurxd.customdaily.Permissions;
import me.lemurxd.customdaily.Text;
import me.lemurxd.customdaily.gui.DailyMenu;
import me.lemurxd.customdaily.reward.CustomItems;
import me.lemurxd.customdaily.reward.RewardGiver;
import me.lemurxd.customdaily.user.User;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.logging.Level;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class CustomDailyCommand implements TabExecutor {

    private static final Pattern ID = Pattern.compile("[\\p{L}0-9_-]+");
    private static final List<String> STATS = List.of("setday", "addday", "removeday", "setstrike", "addstrike", "removestrike");
    private static final List<String> SUBCOMMANDS = Stream.concat(Stream.of("reload", "reset", "item"), STATS.stream()).toList();

    private final CustomDaily plugin;

    public CustomDailyCommand(CustomDaily plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Config.MSG_ONLY_PLAYER.getComponent());
            } else if (!player.hasPermission(Permissions.USE)) {
                player.sendMessage(Config.MSG_NO_PERMISSION.getComponent());
            } else {
                DailyMenu.open(plugin.gui(), player, 0);
            }
            return true;
        }
        if (!sender.hasPermission(Permissions.ADMIN)) {
            sender.sendMessage(Config.MSG_NO_PERMISSION.getComponent());
            return true;
        }
        String sub = args[0].toLowerCase();
        if (sub.equals("reload") && args.length == 1) {
            reload(sender);
        } else if (sub.equals("reset") && args.length == 2) {
            reset(sender, args[1]);
        } else if (STATS.contains(sub) && args.length == 3) {
            changeStat(sender, sub, args[1], args[2]);
        } else if (sub.equals("item") && args.length == 3) {
            item(sender, args[1].toLowerCase(), args[2]);
        } else {
            sender.sendMessage(Config.MSG_USAGE.getComponent());
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(Permissions.ADMIN)) {
            return List.of();
        }
        String sub = args[0].toLowerCase();
        Collection<String> options = switch (args.length) {
            case 1 -> SUBCOMMANDS;
            case 2 -> sub.equals("item") ? List.of("save", "get")
                    : sub.equals("reset") || STATS.contains(sub) ? Bukkit.getOnlinePlayers().stream().map(Player::getName).toList()
                    : List.of();
            case 3 -> sub.equals("item") && args[1].equalsIgnoreCase("get") ? plugin.customItems().ids() : List.of();
            default -> List.of();
        };
        String typed = args[args.length - 1].toLowerCase();
        return options.stream().filter(option -> option.toLowerCase().startsWith(typed)).toList();
    }

    public static int change(String sub, int current, int amount) {
        long value = sub.equals("setstrike") ? amount - 1L
                : sub.startsWith("set") ? amount
                : sub.startsWith("add") ? (long) current + amount
                : (long) current - amount;
        return Math.clamp(value, sub.endsWith("day") ? 1 : 0, Integer.MAX_VALUE);
    }

    private void reload(CommandSender sender) {
        try {
            plugin.reload();
            sender.sendMessage(Config.MSG_RELOADED.getComponent());
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to reload the configuration", e);
            sender.sendMessage(Config.MSG_RELOAD_FAILED.getComponent());
        }
    }

    private void reset(CommandSender sender, String name) {
        Player target = target(sender, name);
        if (target == null) {
            return;
        }
        User user = plugin.gui().users().get(target.getUniqueId());
        user.setStrike(0);
        user.setDays(1);
        user.setLastReward(null);
        plugin.gui().updateUser(target);
        sender.sendMessage(Config.MSG_RESET.getComponent(Text.placeholders(target, user)));
    }

    private void changeStat(CommandSender sender, String sub, String name, String number) {
        Player target = target(sender, name);
        if (target == null) {
            return;
        }
        int amount;
        try {
            amount = Integer.parseInt(number);
        } catch (NumberFormatException e) {
            amount = -1;
        }
        if (amount < 0) {
            sender.sendMessage(Config.MSG_WRONG_NUMBER.getComponent());
            return;
        }
        User user = plugin.gui().users().get(target.getUniqueId());
        if (sub.endsWith("day")) {
            user.setDays(change(sub, user.getDays(), amount));
        } else {
            user.setStrike(change(sub, user.getStrike(), amount));
        }
        plugin.gui().updateUser(target);
        sender.sendMessage(Config.MSG_STATS_CHANGED.getComponent(Text.placeholders(target, user)));
    }

    private Player target(CommandSender sender, String name) {
        Player target = Bukkit.getPlayerExact(name);
        if (target == null || plugin.gui().users().get(target.getUniqueId()) == null) {
            sender.sendMessage(Config.MSG_PLAYER_NOT_FOUND.getComponent(Placeholder.unparsed("player", name)));
            return null;
        }
        return target;
    }

    private void item(CommandSender sender, String action, String id) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Config.MSG_ONLY_PLAYER.getComponent());
            return;
        }
        TagResolver placeholder = Placeholder.unparsed("id", id);
        switch (action) {
            case "save" -> save(player, id, placeholder);
            case "get" -> get(player, id, placeholder);
            default -> player.sendMessage(Config.MSG_USAGE.getComponent());
        }
    }

    private void save(Player player, String id, TagResolver placeholder) {
        CustomItems customItems = plugin.customItems();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (!ID.matcher(id).matches()) {
            player.sendMessage(Config.MSG_ITEM_WRONG_ID.getComponent());
        } else if (item.isEmpty()) {
            player.sendMessage(Config.MSG_ITEM_EMPTY_HAND.getComponent());
        } else if (customItems.contains(id)) {
            player.sendMessage(Config.MSG_ITEM_TAKEN_ID.getComponent(placeholder));
        } else {
            try {
                customItems.save(id, item);
                player.sendMessage(Config.MSG_ITEM_SAVED.getComponent(placeholder));
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to save items.yml", e);
                player.sendMessage(Config.MSG_ITEM_SAVE_FAILED.getComponent());
            }
        }
    }

    private void get(Player player, String id, TagResolver placeholder) {
        ItemStack item = plugin.customItems().get(id);
        if (item == null) {
            player.sendMessage(Config.MSG_ITEM_MISSING.getComponent(placeholder));
            return;
        }
        RewardGiver.giveItem(player, item, item.getAmount());
        player.sendMessage(Config.MSG_ITEM_GIVEN.getComponent(placeholder));
    }
}
