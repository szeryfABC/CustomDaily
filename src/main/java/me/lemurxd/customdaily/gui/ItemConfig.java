package me.lemurxd.customdaily.gui;

import me.lemurxd.customdaily.Text;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class ItemConfig {

    private static final String PLAYER_HEAD = "PHEAD";
    private static final String REWARDS = "<rewards>";

    private final Material material;
    private final boolean playerHead;
    private final String amount;
    private final String name;
    private final List<String> lore;
    private final boolean glowing;
    private final int slot;
    private final String path;
    private final Sound sound;

    public ItemConfig(ConfigurationSection section, Logger logger) {
        path = section.getCurrentPath();
        String type = section.getString("material", "STONE");
        playerHead = type.equalsIgnoreCase(PLAYER_HEAD);
        Material parsed = playerHead ? Material.PLAYER_HEAD : Material.matchMaterial(type);
        if (parsed == null || !parsed.isItem()) {
            logger.warning("Nieznany przedmiot '" + type + "' w " + section.getCurrentPath() + ", używam BARRIER");
            parsed = Material.BARRIER;
        }
        material = parsed;
        amount = section.getString("ilosc", "1");
        name = section.getString("nazwa");
        lore = section.getStringList("opis");
        glowing = section.getBoolean("swiecenie");
        int row = section.getInt("wiersz");
        int column = section.getInt("slot");
        if (section.contains("wiersz") && (row < 1 || column < 0 || column > 8)) {
            logger.warning("Zła pozycja w " + path + " (wiersz " + row + ", slot " + column + "): wiersz od 1, slot od 0 do 8");
        }
        slot = section.contains("wiersz") && row >= 1 && column >= 0 && column <= 8 ? (row - 1) * 9 + column : -1;
        sound = Sounds.parse(section, "dzwiek", logger);
    }

    public static ItemConfig merged(ConfigurationSection base, ConfigurationSection override, String path, Logger logger) {
        ConfigurationSection merged = new MemoryConfiguration().createSection(path);
        if (base != null) {
            base.getValues(false).forEach(merged::set);
        }
        if (override != null) {
            override.getValues(false).forEach(merged::set);
        }
        return new ItemConfig(merged, logger);
    }

    public int slot() {
        return slot;
    }

    public String path() {
        return path;
    }

    public Sound sound() {
        return sound;
    }

    public ItemStack build(Player player, TagResolver placeholders, List<Component> rewards) {
        ItemStack item = ItemStack.of(material, amount(placeholders));
        item.editMeta(meta -> {
            if (playerHead && meta instanceof SkullMeta skull) {
                skull.setPlayerProfile(player.getPlayerProfile());
            }
            if (name != null) {
                meta.displayName(Text.item(name, placeholders));
            }
            if (!lore.isEmpty()) {
                meta.lore(lore(placeholders, rewards));
            }
            if (glowing) {
                meta.setEnchantmentGlintOverride(true);
            }
        });
        return item;
    }

    private List<Component> lore(TagResolver placeholders, List<Component> rewards) {
        List<Component> lines = new ArrayList<>();
        for (String line : lore) {
            if (line.trim().equals(REWARDS)) {
                lines.addAll(rewards);
            } else {
                lines.add(Text.item(line, placeholders));
            }
        }
        return lines;
    }

    private int amount(TagResolver placeholders) {
        String text = PlainTextComponentSerializer.plainText().serialize(Text.parse(amount, placeholders)).trim();
        try {
            return Math.clamp(Integer.parseInt(text), 1, 99);
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
