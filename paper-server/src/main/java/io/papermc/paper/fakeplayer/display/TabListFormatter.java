package io.papermc.paper.fakeplayer.display;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

/**
 * Renders the real-player count in each player's Tab list header/footer.
 */
public final class TabListFormatter {

    public Component formatHeader(int online, int max) {
        return Component.text("在线: " + online + "/" + max);
    }

    public Component formatFooter(int online, int max) {
        return Component.text("服务器在线人数");
    }

    public void render(Player player, int online, int max) {
        player.sendPlayerListHeaderAndFooter(
                formatHeader(online, max),
                formatFooter(online, max)
        );
    }
}
