package me.lemurxd.customdaily.reward;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

public class CustomItems {

    private final File file;
    private final YamlConfiguration yml = new YamlConfiguration();
    private final Map<String, ItemStack> items = new HashMap<>();

    public CustomItems(File file, Logger logger) throws IOException, InvalidConfigurationException {
        this.file = file;
        if (file.exists()) {
            yml.load(file);
        }
        for (String id : yml.getKeys(false)) {
            try {
                items.put(id, ItemStack.deserializeBytes(Base64.getDecoder().decode(yml.getString(id, ""))));
            } catch (RuntimeException e) {
                logger.warning("Nie udało się wczytać przedmiotu '" + id + "' z items.yml: " + e.getMessage());
            }
        }
    }

    public ItemStack get(String id) {
        ItemStack item = items.get(id);
        return item == null ? null : item.clone();
    }

    public Set<String> ids() {
        return items.keySet();
    }

    public boolean contains(String id) {
        return yml.contains(id);
    }

    public void save(String id, ItemStack item) throws IOException {
        yml.set(id, Base64.getEncoder().encodeToString(item.serializeAsBytes()));
        try {
            yml.save(file);
        } catch (IOException e) {
            yml.set(id, null);
            throw e;
        }
        items.put(id, item.clone());
    }
}
