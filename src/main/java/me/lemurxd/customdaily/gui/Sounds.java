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
        String name = config == null ? "" : config.getString("nazwa", "").trim().toLowerCase();
        if (name.isEmpty()) {
            return null;
        }
        try {
            Key sound = Key.key(name);
            if (sound.namespace().equals(Key.MINECRAFT_NAMESPACE) && Registry.SOUND_EVENT.get(NamespacedKey.minecraft(sound.value())) == null) {
                logger.warning("Nieznany dźwięk '" + name + "' w " + config.getCurrentPath());
            }
            return Sound.sound(sound, Sound.Source.MASTER, (float) config.getDouble("glosnosc", 1), (float) config.getDouble("ton", 1));
        } catch (InvalidKeyException e) {
            logger.warning("Zła nazwa dźwięku '" + name + "' w " + config.getCurrentPath() + ": dozwolone są małe litery, cyfry oraz . _ - / i jeden :");
            return null;
        }
    }
}
