package me.lemurxd.customdaily.database;

import me.lemurxd.customdaily.user.User;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseManager {

    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> new Thread(r, "CustomDaily-Database"));
    private final Logger logger;
    private final Connection connection;
    private final PreparedStatement select;
    private final PreparedStatement upsert;

    public DatabaseManager(File file, Logger logger) throws SQLException, ClassNotFoundException {
        this.logger = logger;
        Class.forName("org.sqlite.JDBC");
        connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA journal_mode=WAL");
            statement.execute("PRAGMA synchronous=NORMAL");
            statement.execute("PRAGMA busy_timeout=5000");
            statement.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "uuid TEXT PRIMARY KEY, " +
                    "strike INTEGER NOT NULL, " +
                    "days INTEGER NOT NULL, " +
                    "last_reward TEXT" +
                    ") WITHOUT ROWID");
        }
        select = connection.prepareStatement("SELECT strike, days, last_reward FROM users WHERE uuid = ?");
        upsert = connection.prepareStatement("INSERT INTO users (uuid, strike, days, last_reward) VALUES (?, ?, ?, ?) " +
                "ON CONFLICT(uuid) DO UPDATE SET strike = excluded.strike, days = excluded.days, last_reward = excluded.last_reward");
    }

    public CompletableFuture<User> load(UUID uuid) {
        return loadAll(List.of(uuid)).thenApply(users -> users.get(uuid));
    }

    public CompletableFuture<Map<UUID, User>> loadAll(Collection<UUID> uuids) {
        return CompletableFuture.supplyAsync(() -> {
            Map<UUID, User> users = new HashMap<>();
            try {
                for (UUID uuid : uuids) {
                    select.setString(1, uuid.toString());
                    try (ResultSet result = select.executeQuery()) {
                        if (result.next()) {
                            String lastReward = result.getString("last_reward");
                            users.put(uuid, new User(result.getInt("strike"), result.getInt("days"),
                                    lastReward == null ? null : LocalDate.parse(lastReward)));
                        }
                    }
                }
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Could not load users " + uuids, e);
                throw new CompletionException(e);
            }
            return users;
        }, executor);
    }

    public CompletableFuture<Void> save(UUID uuid, User user) {
        return saveAll(Map.of(uuid, user));
    }

    public CompletableFuture<Void> saveAll(Map<UUID, User> users) {
        return CompletableFuture.runAsync(() -> {
            try {
                connection.setAutoCommit(false);
                for (Map.Entry<UUID, User> entry : users.entrySet()) {
                    User user = entry.getValue();
                    upsert.setString(1, entry.getKey().toString());
                    upsert.setInt(2, user.getStrike());
                    upsert.setInt(3, user.getDays());
                    upsert.setString(4, user.getLastReward() == null ? null : user.getLastReward().toString());
                    upsert.addBatch();
                }
                upsert.executeBatch();
                connection.commit();
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Could not save " + users.size() + " users", e);
                throw new CompletionException(e);
            } finally {
                try {
                    upsert.clearBatch();
                    connection.setAutoCommit(true);
                } catch (SQLException e) {
                    logger.log(Level.SEVERE, "Could not reset the database connection", e);
                }
            }
        }, executor);
    }

    public void close() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                logger.severe("Database queue did not finish in 30 seconds, some data may not be saved");
            }
            connection.close();
        } catch (InterruptedException | SQLException e) {
            logger.log(Level.SEVERE, "Could not close the database", e);
        }
    }
}
