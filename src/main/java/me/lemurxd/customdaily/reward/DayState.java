package me.lemurxd.customdaily.reward;

public enum DayState {
    LOCKED("niedostepny"),
    AVAILABLE("dostepny"),
    CLAIMED("odebrany");

    private final String key;

    DayState(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }
}
