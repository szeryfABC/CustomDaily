package me.lemurxd.customdaily.gui;

import net.kyori.adventure.sound.Sound;
import org.bukkit.inventory.ItemStack;

public record Button(int slot, ItemStack item, Runnable action, Sound sound) {
}
