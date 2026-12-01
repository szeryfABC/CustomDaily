package me.lemurxd.customdaily.gui;

import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;

import java.util.logging.Logger;

public final class Sounds {

    private Sounds() {
    }

    public static Sound parse(ConfigurationSection section, String key, Logger logger) {
        ConfigurationSection config = section.getConfigurationSection(key);
        String name = config == null ? "" : config.getString("name", "").trim().toLowerCase();
        if (name.isEmpty()) {
            return null;
        }
        try {
            Key sound = Key.key(name);
            // SOUNDS, not SOUND_EVENT: SOUND_EVENT is missing on 1.21.0
            if (sound.namespace().equals(Key.MINECRAFT_NAMESPACE) && Registry.SOUNDS.get(NamespacedKey.minecraft(sound.value())) == null) {
                logger.warning("Unknown sound '" + name + "' in " + config.getCurrentPath());
            }
            return Sound.sound(sound, Sound.Source.MASTER, (float) config.getDouble("volume", 1), (float) config.getDouble("pitch", 1));
        } catch (InvalidKeyException e) {
            logger.warning("Invalid sound name '" + name + "' in " + config.getCurrentPath() + ": allowed are lowercase letters, digits, . _ - / and one :");
            return null;
        }
    }
}
