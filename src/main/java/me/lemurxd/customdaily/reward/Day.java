package me.lemurxd.customdaily.reward;

import me.lemurxd.customdaily.gui.ItemConfig;

import java.util.List;
import java.util.Map;

public record Day(int number, List<Reward> rewards, Map<DayState, ItemConfig> looks) {
}
