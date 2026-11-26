package me.lemurxd.customdaily.user;

import java.time.LocalDate;

public class User {

    private int strike;
    private int days;
    private LocalDate lastReward;

    public User(int strike, int days, LocalDate lastReward) {
        this.strike = strike;
        this.days = days;
        this.lastReward = lastReward;
    }

    public int getStrike() {
        return strike;
    }

    public void setStrike(int strike) {
        this.strike = strike;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public LocalDate getLastReward() {
        return lastReward;
    }

    public void setLastReward(LocalDate lastReward) {
        this.lastReward = lastReward;
    }

    public User copy() {
        return new User(strike, days, lastReward);
    }

    @Override
    public String toString() {
        return "User{" +
                "strike=" + strike +
                ", days=" + days +
                ", lastReward=" + lastReward +
                '}';
    }
}
