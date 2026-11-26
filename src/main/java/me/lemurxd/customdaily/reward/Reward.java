package me.lemurxd.customdaily.reward;

import org.bukkit.Material;

public record Reward(Type type, String value, int amount) {

    public enum Type {
        ITEM, CUSTOM_ITEM, MONEY, COMMAND
    }

    public static Reward parse(String line) {
        String[] parts = line.split(":", 2);
        if (parts.length < 2 || parts[1].isBlank()) {
            throw new IllegalArgumentException("brak wartości po dwukropku");
        }
        String value = parts[1].trim();
        return switch (parts[0].trim().toLowerCase()) {
            case "item" -> item(value);
            case "customitem" -> new Reward(Type.CUSTOM_ITEM, value.split(":")[0], amount(value, 0));
            case "money" -> money(value);
            case "command" -> new Reward(Type.COMMAND, value, 0);
            default -> throw new IllegalArgumentException("nieznany typ nagrody " + parts[0]);
        };
    }

    public int amountOr(int saved) {
        return amount > 0 ? amount : saved;
    }

    private static Reward item(String value) {
        String name = value.split(":")[0];
        Material material = Material.matchMaterial(name);
        if (material == null || !material.isItem()) {
            throw new IllegalArgumentException("nieznany przedmiot " + name);
        }
        return new Reward(Type.ITEM, material.name(), amount(value, 1));
    }

    private static Reward money(String value) {
        try {
            double amount = Double.parseDouble(value);
            if (amount > 0 && Double.isFinite(amount)) {
                return new Reward(Type.MONEY, value, 0);
            }
        } catch (NumberFormatException ignored) {
        }
        throw new IllegalArgumentException("zła kwota " + value);
    }

    private static int amount(String value, int fallback) {
        String[] parts = value.split(":");
        if (parts.length < 2) {
            return fallback;
        }
        try {
            int amount = Integer.parseInt(parts[1].trim());
            if (amount > 0) {
                return amount;
            }
        } catch (NumberFormatException ignored) {
        }
        throw new IllegalArgumentException("zła ilość " + parts[1]);
    }
}
