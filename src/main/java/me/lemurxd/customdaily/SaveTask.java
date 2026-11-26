package me.lemurxd.customdaily;

import me.lemurxd.customdaily.database.DatabaseManager;
import me.lemurxd.customdaily.user.User;
import me.lemurxd.customdaily.user.UserManager;
import org.bukkit.Bukkit;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class SaveTask implements Runnable {

    private final UserManager userManager;
    private final DatabaseManager database;

    public SaveTask(UserManager userManager, DatabaseManager database) {
        this.userManager = userManager;
        this.database = database;
    }

    @Override
    public void run() {
        Map<UUID, User> snapshot = new HashMap<>();
        Map<UUID, User> evicted = new HashMap<>();
        Iterator<Map.Entry<UUID, User>> iterator = userManager.getUsers().entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, User> entry = iterator.next();
            User user = entry.getValue();
            snapshot.put(entry.getKey(), user.copy());
            if (Bukkit.getPlayer(entry.getKey()) == null) {
                evicted.put(entry.getKey(), user);
                iterator.remove();
            }
        }
        if (!snapshot.isEmpty()) {
            database.saveAll(snapshot).exceptionally(e -> {
                evicted.forEach(userManager::add);
                return null;
            });
        }
    }
}
