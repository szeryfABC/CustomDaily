package me.lemurxd.customdaily;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

public enum Config {
    PREFIX("prefix", "&6&lCustomDaily &8| "),

    NEW_DAY_HOUR("nowy-dzien-godzina", 0,
            "Godzina (0-23), o której zaczyna się nowy dzień nagród."),
    RESET_AFTER_LAST_DAY("reset-po-ostatnim-dniu", true,
            "true - po odebraniu ostatniego dnia z listy gracz następnego dnia zaczyna od dnia 1.",
            "false - po ostatnim dniu nie ma już czego odbierać."),
    DATE_FORMAT("format-daty", "dd.MM.yyyy",
            "Format daty w zmiennej <lastreward>."),
    NEVER_CLAIMED("brak-odbioru", "nigdy",
            "Wartość <lastreward>, gdy gracz jeszcze niczego nie odebrał."),

    MSG_ONLY_PLAYER("wiadomosci.tylko-gracz", "<prefix>&cTej komendy może użyć tylko gracz."),
    MSG_NO_PERMISSION("wiadomosci.brak-uprawnien", "<prefix>&cNie masz uprawnień."),
    MSG_DATA_LOADING("wiadomosci.dane-sie-wczytuja", "<prefix>&cTwoje dane jeszcze się wczytują, spróbuj za chwilę."),
    MSG_NOT_AVAILABLE("wiadomosci.nagroda-niedostepna", "<prefix>&cTej nagrody nie możesz teraz odebrać."),
    MSG_CLAIMED("wiadomosci.nagroda-odebrana", "<prefix>&aOdebrano nagrodę za dzień &e<day>&a!"),
    MSG_STRIKE_REWARD("wiadomosci.nagroda-za-serie", "<prefix>&6Seria &e<strike>&6! Dostajesz dodatkowe nagrody."),

    MSG_USAGE("wiadomosci.uzycie", "<prefix>&eKomendy:"
            + "<newline>&7/customdaily reload"
            + "<newline>&7/customdaily reset [gracz]"
            + "<newline>&7/customdaily setday|addday|removeday [gracz] [ilość]"
            + "<newline>&7/customdaily setstrike|addstrike|removestrike [gracz] [ilość]"
            + "<newline>&7/customdaily item save|get [id]"),
    MSG_RELOADED("wiadomosci.przeladowano", "<prefix>&aKonfiguracja przeładowana."),
    MSG_RELOAD_FAILED("wiadomosci.blad-przeladowania", "<prefix>&cNie udało się przeładować, szczegóły są w konsoli. Działa poprzednia konfiguracja."),
    MSG_PLAYER_NOT_FOUND("wiadomosci.brak-gracza", "<prefix>&cGracz &e<player> &cnie jest online albo jego dane jeszcze się wczytują."),
    MSG_WRONG_NUMBER("wiadomosci.zla-liczba", "<prefix>&cIlość musi być liczbą od 0 w górę."),
    MSG_RESET("wiadomosci.zresetowano", "<prefix>&aZresetowano statystyki gracza &e<player>&a."),
    MSG_STATS_CHANGED("wiadomosci.zmieniono", "<prefix>&aGracz &e<player>&a: dzień &e<day>&a, seria &e<strike>&a."),
    MSG_ITEM_WRONG_ID("wiadomosci.item.zle-id", "<prefix>&cId może zawierać tylko litery, cyfry, _ i -."),
    MSG_ITEM_EMPTY_HAND("wiadomosci.item.pusta-reka", "<prefix>&cWeź przedmiot do ręki."),
    MSG_ITEM_TAKEN_ID("wiadomosci.item.zajete-id", "<prefix>&cPrzedmiot o id &e<id> &cjuż istnieje."),
    MSG_ITEM_SAVED("wiadomosci.item.zapisano", "<prefix>&aZapisano przedmiot &e<id>&a."),
    MSG_ITEM_SAVE_FAILED("wiadomosci.item.blad-zapisu", "<prefix>&cNie udało się zapisać items.yml, szczegóły są w konsoli."),
    MSG_ITEM_MISSING("wiadomosci.item.brak", "<prefix>&cNie ma przedmiotu o id &e<id>&c."),
    MSG_ITEM_GIVEN("wiadomosci.item.wydano", "<prefix>&aOtrzymujesz przedmiot &e<id>&a.");

    private final String path;
    private final Object defaultValue;
    private final List<String> comments;
    private Object value;

    Config(String path, Object value, String... comments) {
        this.path = path;
        this.defaultValue = value;
        this.value = value;
        this.comments = List.of(comments);
    }

    public String getString() {
        return value.toString();
    }

    public int getInt() {
        return (Integer) value;
    }

    public boolean getBoolean() {
        return (Boolean) value;
    }

    public Component getComponent(TagResolver... placeholders) {
        return Text.parse(getString(), Placeholder.component("prefix", Text.parse(PREFIX.getString())), TagResolver.resolver(placeholders));
    }

    public static void load(File file, Logger logger) throws IOException, InvalidConfigurationException {
        YamlConfiguration yml = new YamlConfiguration();
        if (file.exists()) {
            yml.load(file);
        }
        boolean missing = false;
        for (Config entry : values()) {
            Object loaded = yml.get(entry.path);
            if (loaded == null) {
                yml.set(entry.path, entry.defaultValue);
                yml.setComments(entry.path, entry.comments);
                entry.value = entry.defaultValue;
                missing = true;
            } else if (entry.defaultValue.getClass().isInstance(loaded)) {
                entry.value = loaded;
            } else {
                entry.value = entry.defaultValue;
                logger.warning("Zła wartość '" + loaded + "' w config.yml (" + entry.path + "), używam domyślnej: " + entry.defaultValue);
            }
        }
        if (missing) {
            yml.save(file);
        }
    }
}
