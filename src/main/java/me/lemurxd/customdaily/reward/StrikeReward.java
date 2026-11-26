package me.lemurxd.customdaily.reward;

import me.lemurxd.customdaily.gui.ItemConfig;

import java.util.List;

public record StrikeReward(int required, List<Reward> rewards, ItemConfig look, List<ItemConfig> additional) {
}
