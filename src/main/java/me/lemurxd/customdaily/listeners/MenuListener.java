package me.lemurxd.customdaily.listeners;

import me.lemurxd.customdaily.gui.Menu;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MenuListener implements Listener {

    private static final int COOLDOWN_TICKS = 4;

    private final Plugin plugin;
    private final Map<UUID, Integer> lastClick = new HashMap<>();

    public MenuListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder(false) instanceof Menu menu)) {
            return;
        }
        event.setCancelled(true);
        HumanEntity player = event.getWhoClicked();
        if (event.getClickedInventory() == null || event.getClickedInventory().getHolder(false) != menu
                || onCooldown(player.getUniqueId())) {
            return;
        }
        int slot = event.getSlot();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.getOpenInventory().getTopInventory().getHolder(false) == menu) {
                menu.click(slot, player);
            }
        });
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder(false) instanceof Menu) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastClick.remove(event.getPlayer().getUniqueId());
    }

    private boolean onCooldown(UUID uuid) {
        int tick = Bukkit.getCurrentTick();
        Integer last = lastClick.get(uuid);
        if (last != null && tick - last < COOLDOWN_TICKS) {
            return true;
        }
        lastClick.put(uuid, tick);
        return false;
    }
}
