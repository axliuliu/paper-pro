package io.papermc.paper.fakeplayer.tab;

import io.papermc.paper.fakeplayer.display.TabListFormatter;
import io.papermc.paper.fakeplayer.online.OnlineCountService;
import org.bukkit.Server;
import org.bukkit.entity.Player;

import java.util.Collection;

/**
 * Refreshes the Tab-list header/footer count. NPC players are registered in
 * the normal server player list by {@code FakePlayerService}, so they appear
 * through the vanilla player-list synchronization instead of packet-only
 * synthetic entries.
 */
public final class FakeTabListService {

    private final OnlineCountService countService;
    private final TabListFormatter tabListFormatter = new TabListFormatter();

    public FakeTabListService(OnlineCountService countService) {
        this.countService = countService;
    }

    public void refresh(Server server) {
        Collection<? extends Player> onlinePlayers = server.getOnlinePlayers();
        countService.sync(onlinePlayers);

        int onlineCount = countService.getOnlineCount();
        int maxPlayers = countService.getMaxPlayers();

        for (Player player : onlinePlayers) {
            tabListFormatter.render(player, onlineCount, maxPlayers);
        }
    }
}
