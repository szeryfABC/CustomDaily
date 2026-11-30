package me.lemurxd.customdaily.reward;

public enum DayState {
    LOCKED("unavailable"),
    AVAILABLE("available"),
    CLAIMED("claimed");

    private final String key;

    DayState(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }
}
