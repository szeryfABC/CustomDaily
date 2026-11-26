package me.lemurxd.customdaily.gui;

import me.lemurxd.customdaily.Text;
import me.lemurxd.customdaily.reward.StrikeReward;
import me.lemurxd.customdaily.user.User;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class StrikeMenu {

    private StrikeMenu() {
    }

    public static void open(Gui gui, Player player, int page) {
        User user = gui.user(player);
        if (user == null) {
            return;
        }
        TagResolver placeholders = Text.placeholders(player, user);
        List<Button> content = new ArrayList<>();
        for (StrikeReward strike : gui.config().strikes()) {
            TagResolver strikePlaceholders = TagResolver.resolver(Placeholder.unparsed("required", String.valueOf(strike.required())), placeholders);
            content.add(new Button(-1, strike.look().build(player, strikePlaceholders, gui.config().display().describe(strike.rewards())),
                    () -> StrikePreviewMenu.open(gui, player, strike, 0), strike.look().sound()));
        }
        gui.config().strikeList().open(player, placeholders, page, content, List.of(),
                newPage -> open(gui, player, newPage), () -> DailyMenu.open(gui, player, 0));
    }
}
