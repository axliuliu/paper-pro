package io.papermc.paper.fakeplayer.display;

import org.bukkit.event.server.ServerListPingEvent;

/**
 * Writes the real-player count and capacity to the server list ping response.
 */
public final class ServerListCountView {

    public void render(ServerListPingEvent event, int online, int max) {
        event.setOnlinePlayers(online);
        event.setMaxPlayers(max);
    }
}
