package me.lemurxd.customdaily.reward;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RewardGiver {

    private final CustomItems customItems;
    private final Logger logger;

    public RewardGiver(CustomItems customItems, Logger logger) {
        this.customItems = customItems;
        this.logger = logger;
    }

    public void give(Player player, List<Reward> rewards) {
        for (Reward reward : rewards) {
            try {
                give(player, reward);
            } catch (RuntimeException e) {
                logger.log(Level.SEVERE, "Nie udało się dać nagrody " + reward + " graczowi " + player.getName(), e);
            }
        }
    }

    public static void giveItem(Player player, ItemStack item, int amount) {
        int max = item.getMaxStackSize();
        for (int left = amount; left > 0; left -= max) {
            player.getInventory().addItem(item.asQuantity(Math.min(left, max))).values()
                    .forEach(rest -> player.getWorld().dropItem(player.getLocation(), rest));
        }
    }

    private void give(Player player, Reward reward) {
        switch (reward.type()) {
            case ITEM -> giveItem(player, ItemStack.of(Material.valueOf(reward.value())), reward.amount());
            case CUSTOM_ITEM -> {
                ItemStack item = customItems.get(reward.value());
                if (item == null) {
                    logger.warning("Brak przedmiotu '" + reward.value() + "' w items.yml, " + player.getName() + " go nie dostał");
                    return;
                }
                giveItem(player, item, reward.amountOr(item.getAmount()));
            }
            case MONEY -> giveMoney(player, Double.parseDouble(reward.value()));
            case COMMAND -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), reward.value().replace("<player>", player.getName()));
        }
    }

    private void giveMoney(Player player, double amount) {
        Economy economy = Bukkit.getPluginManager().isPluginEnabled("Vault") ? Bukkit.getServicesManager().load(Economy.class) : null;
        if (economy == null) {
            logger.warning("Brak Vault albo pluginu ekonomii, " + player.getName() + " nie dostał " + amount + " pieniędzy");
            return;
        }
        if (!economy.depositPlayer(player, amount).transactionSuccess()) {
            logger.warning("Ekonomia odrzuciła wypłatę " + amount + " dla " + player.getName());
        }
    }
}
