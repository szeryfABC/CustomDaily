package me.lemurxd.customdaily.listeners;

import me.lemurxd.customdaily.Config;
import me.lemurxd.customdaily.CustomDaily;
import me.lemurxd.customdaily.database.DatabaseManager;
import me.lemurxd.customdaily.user.User;
import me.lemurxd.customdaily.user.UserManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class PlayerJoinListener implements Listener {

    private final CustomDaily plugin;
    private final UserManager userManager;
    private final DatabaseManager database;

    public PlayerJoinListener(CustomDaily plugin, UserManager userManager, DatabaseManager database) {
        this.plugin = plugin;
        this.userManager = userManager;
        this.database = database;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        // data loads on the database thread, the message is sent back on the main thread
        load(List.of(player.getUniqueId())).thenRun(() -> plugin.getServer().getScheduler().runTask(plugin, () -> {
            User user = userManager.get(player.getUniqueId());
            if (player.isOnline() && user != null) {
                plugin.gui().rewards().notifyIfWaiting(player, user, Config.MSG_REWARD_WAITING);
            }
        }));
    }

    public CompletableFuture<Void> load(Collection<UUID> uuids) {
        List<UUID> missing = uuids.stream().filter(uuid -> userManager.get(uuid) == null).toList();
        if (missing.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        return database.loadAll(missing).thenAccept(users -> missing.forEach(uuid ->
                userManager.add(uuid, users.getOrDefault(uuid, new User(0, 1, null)))));
    }
}
