package me.lemurxd.customdaily.gui;

import me.lemurxd.customdaily.Text;
import me.lemurxd.customdaily.reward.StrikeReward;
import me.lemurxd.customdaily.user.User;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class StrikePreviewMenu {

    private StrikePreviewMenu() {
    }

    public static void open(Gui gui, Player player, StrikeReward strike, int page) {
        User user = gui.user(player);
        if (user == null) {
            return;
        }
        TagResolver placeholders = TagResolver.resolver(Placeholder.unparsed("required", String.valueOf(strike.required())),
                Text.placeholders(player, user));
        List<Button> content = new ArrayList<>();
        gui.config().display().preview(player, strike.rewards(), placeholders)
                .forEach(item -> content.add(new Button(-1, item, null, null)));
        strike.additional().forEach(extra -> content.add(new Button(-1, extra.build(player, placeholders, List.of()), null, extra.sound())));
        gui.config().preview().open(player, placeholders, page, content, List.of(),
                newPage -> open(gui, player, strike, newPage), () -> StrikeMenu.open(gui, player, 0));
    }
}
