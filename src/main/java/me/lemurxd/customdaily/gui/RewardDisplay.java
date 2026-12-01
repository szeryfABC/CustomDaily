package me.lemurxd.customdaily.gui;

import me.lemurxd.customdaily.Text;
import me.lemurxd.customdaily.reward.CustomItems;
import me.lemurxd.customdaily.reward.Reward;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class RewardDisplay {

    private final Map<Reward.Type, String> formats = new EnumMap<>(Reward.Type.class);
    private final ItemConfig money;
    private final CustomItems customItems;

    public RewardDisplay(ConfigurationSection formats, ItemConfig money, CustomItems customItems) {
        this.formats.put(Reward.Type.ITEM, formats.getString("item", ""));
        this.formats.put(Reward.Type.CUSTOM_ITEM, formats.getString("customItem", ""));
        this.formats.put(Reward.Type.MONEY, formats.getString("money", ""));
        this.formats.put(Reward.Type.COMMAND, formats.getString("command", ""));
        this.money = money;
        this.customItems = customItems;
    }

    public List<Component> describe(List<Reward> rewards) {
        List<Component> lines = new ArrayList<>();
        for (Reward reward : rewards) {
            String format = formats.get(reward.type());
            if (format.isBlank()) {
                continue;
            }
            ItemStack item = item(reward);
            lines.add(Text.item(format,
                    Placeholder.component("name", item == null ? Component.text(reward.value()) : name(item)),
                    Placeholder.unparsed("amount", item == null ? reward.value() : String.valueOf(reward.amountOr(item.getAmount()))),
                    Placeholder.unparsed("command", reward.value())));
        }
        return lines;
    }

    public List<ItemStack> preview(Player player, List<Reward> rewards, TagResolver placeholders) {
        List<ItemStack> items = new ArrayList<>();
        for (Reward reward : rewards) {
            if (reward.type() == Reward.Type.MONEY) {
                items.add(money.build(player, TagResolver.resolver(Placeholder.unparsed("amount", reward.value()), placeholders), List.of()));
                continue;
            }
            ItemStack item = item(reward);
            if (item != null) {
                items.add(item.asQuantity(Math.clamp(reward.amountOr(item.getAmount()), 1, 99)));
            }
        }
        return items;
    }

    // not item.effectiveName(): it is missing on 1.21.0; meta is null for AIR
    private static Component name(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null && meta.hasDisplayName()) {
            return meta.displayName();
        }
        return meta != null && meta.hasItemName() ? meta.itemName() : Component.translatable(item);
    }

    private ItemStack item(Reward reward) {
        return switch (reward.type()) {
            case ITEM -> ItemStack.of(Material.valueOf(reward.value()));
            case CUSTOM_ITEM -> customItems.get(reward.value());
            case MONEY, COMMAND -> null;
        };
    }
}
