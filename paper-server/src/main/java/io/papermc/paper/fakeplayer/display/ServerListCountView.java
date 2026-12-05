package io.papermc.paper.fakeplayer.display;

import org.bukkit.event.server.ServerListPingEvent;

/**
 * Updates the capacity shown in the server list ping response. The displayed
 * online count is derived by the server from the real player sample; this API
 * does not expose a setter for the online count.
 */
public final class ServerListCountView {

    public void render(ServerListPingEvent event, int max) {
        event.setMaxPlayers(max);
    }
}
