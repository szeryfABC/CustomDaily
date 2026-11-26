package me.lemurxd.customdaily.user;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class UserManager {

    // ConcurrentHashMap: O(1) lookups, safe to write from the database thread
    private final Map<UUID, User> users = new ConcurrentHashMap<>();

    /** Returns the cached user, or null when the player's data is not loaded. Edit it through its setters, on the main thread. */
    public User get(UUID uuid) {
        return users.get(uuid);
    }

    /** Adds the user only if the player has none cached yet, so a late load never overwrites newer data. */
    public void add(UUID uuid, User user) {
        users.putIfAbsent(uuid, user);
    }

    public User remove(UUID uuid) {
        return users.remove(uuid);
    }

    public Map<UUID, User> getUsers() {
        return users;
    }
}
