package me.lemurxd.customdaily.gui;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;

public class Menu implements InventoryHolder {

    private final MenuLayout layout;
    private final Inventory inventory;
    private final Map<Integer, Button> buttons = new HashMap<>();

    public Menu(MenuLayout layout, int rows, Component title) {
        this.layout = layout;
        inventory = Bukkit.createInventory(this, rows * 9, title);
    }

    public void set(int slot, Button button) {
        if (slot < 0 || slot >= inventory.getSize()) {
            return;
        }
        inventory.setItem(slot, button.item());
        buttons.put(slot, button);
    }

    public void click(int slot, Audience player) {
        Button button = buttons.get(slot);
        if (button == null) {
            return;
        }
        if (button.sound() != null) {
            player.playSound(button.sound());
        }
        if (button.action() != null) {
            button.action().run();
        }
    }

    public MenuLayout layout() {
        return layout;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
