package me.lemurxd.customdaily.gui;

import me.lemurxd.customdaily.Text;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.IntConsumer;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class MenuLayout {

    private final String title;
    private final int rows;
    private final boolean border;
    private final ItemConfig filler;
    private final ItemConfig previous;
    private final ItemConfig next;
    private final ItemConfig back;
    private final Sound openSound;

    public MenuLayout(ConfigurationSection section, Logger logger) {
        openSound = Sounds.parse(section, "dzwiek-otwarcia", logger);
        title = section.getString("tytul", "");
        rows = Math.clamp(section.getInt("rzedy", 3), 1, 6);
        border = section.getBoolean("obramowanie");
        filler = item(section, "wypelnienie", logger);
        previous = item(section, "poprzednia-strona", logger);
        next = item(section, "nastepna-strona", logger);
        back = item(section, "powrot", logger);
        checkFits(previous, logger);
        checkFits(next, logger);
        checkFits(back, logger);
    }

    public void checkFits(ItemConfig button, Logger logger) {
        if (button != null && (button.slot() < 0 || button.slot() >= rows * 9)) {
            logger.warning("Przycisk " + button.path() + " nie mieści się w menu (rzedy: " + rows + "), nie będzie widoczny");
        }
    }

    public void open(Player player, TagResolver placeholders, int page, List<Button> content, List<Button> fixed,
                     IntConsumer openPage, Runnable backAction) {
        List<Button> buttons = new ArrayList<>(fixed);
        if (back != null && backAction != null) {
            buttons.add(button(back, player, placeholders, backAction));
        }
        Page shown = page(page, content.size(), buttons.stream().map(Button::slot).collect(Collectors.toSet()));

        Menu menu = new Menu(this, rows, Text.parse(title, placeholders));
        if (filler != null) {
            Button fill = button(filler, player, placeholders, null);
            for (int slot = 0; slot < rows * 9; slot++) {
                menu.set(slot, fill);
            }
        }
        for (int i = 0; i < shown.slots().size() && shown.start() + i < content.size(); i++) {
            menu.set(shown.slots().get(i), content.get(shown.start() + i));
        }
        buttons.forEach(button -> menu.set(button.slot(), button));
        if (shown.previous()) {
            menu.set(previous.slot(), button(previous, player, placeholders, () -> openPage.accept(shown.number() - 1)));
        }
        if (shown.next()) {
            menu.set(next.slot(), button(next, player, placeholders, () -> openPage.accept(shown.number() + 1)));
        }
        boolean alreadyHere = player.getOpenInventory().getTopInventory().getHolder(false) instanceof Menu current
                && current.layout() == this;
        player.openInventory(menu.getInventory());
        if (!alreadyHere && openSound != null) {
            player.playSound(openSound);
        }
    }

    private static Button button(ItemConfig config, Player player, TagResolver placeholders, Runnable action) {
        return new Button(config.slot(), config.build(player, placeholders, List.of()), action, config.sound());
    }

    Page page(int wanted, int contentSize, Set<Integer> taken) {
        List<Integer> free = new ArrayList<>();
        for (int slot = 0; slot < rows * 9; slot++) {
            if (!taken.contains(slot) && !isBorder(slot)) {
                free.add(slot);
            }
        }
        int start = 0;
        for (int number = 0; ; number++) {
            List<Integer> slots = new ArrayList<>(free);
            boolean hasPrevious = number > 0 && previous != null;
            if (hasPrevious) {
                slots.remove(Integer.valueOf(previous.slot()));
            }
            boolean hasNext = next != null && contentSize - start > slots.size();
            if (hasNext) {
                slots.remove(Integer.valueOf(next.slot()));
            }
            if (number >= wanted || !hasNext || slots.isEmpty()) {
                return new Page(number, start, slots, hasPrevious, hasNext);
            }
            start += slots.size();
        }
    }

    private boolean isBorder(int slot) {
        return border && rows >= 3 && (slot < 9 || slot >= (rows - 1) * 9 || slot % 9 == 0 || slot % 9 == 8);
    }

    private static ItemConfig item(ConfigurationSection section, String key, Logger logger) {
        ConfigurationSection item = section.getConfigurationSection(key);
        return item == null || "AIR".equalsIgnoreCase(item.getString("material")) ? null : new ItemConfig(item, logger);
    }

    record Page(int number, int start, List<Integer> slots, boolean previous, boolean next) {
    }
}
