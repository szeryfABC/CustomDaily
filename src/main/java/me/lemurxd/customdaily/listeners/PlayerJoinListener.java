package me.lemurxd.customdaily.listeners;

import me.lemurxd.customdaily.database.DatabaseManager;
import me.lemurxd.customdaily.user.User;
import me.lemurxd.customdaily.user.UserManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class PlayerJoinListener implements Listener {

    private final UserManager userManager;
    private final DatabaseManager database;

    public PlayerJoinListener(UserManager userManager, DatabaseManager database) {
        this.userManager = userManager;
        this.database = database;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        load(List.of(event.getPlayer().getUniqueId()));
    }

    public void load(Collection<UUID> uuids) {
        List<UUID> missing = uuids.stream().filter(uuid -> userManager.get(uuid) == null).toList();
        if (missing.isEmpty()) {
            return;
        }
        database.loadAll(missing).thenAccept(users -> missing.forEach(uuid ->
                userManager.add(uuid, users.getOrDefault(uuid, new User(0, 1, null)))));
    }
}
