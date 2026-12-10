package io.papermc.paper.fakeplayer.online;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Counts only real connected players. NPC/fake-player entries must not be
 * added to {@link #realPlayers}.
 */
public final class OnlineCountService {

    private final Set<UUID> realPlayers = ConcurrentHashMap.newKeySet();
    private final java.util.List<Runnable> refreshListeners = new CopyOnWriteArrayList<>();
    private Server server;

    public void start(Server server) {
        this.server = server;
    }

    public void sync(Collection<? extends Player> players, Set<UUID> fakePlayerIds) {
        realPlayers.clear();
        Set<UUID> fakeIds = fakePlayerIds == null ? Collections.emptySet() : fakePlayerIds;
        for (Player player : players) {
            if (!fakeIds.contains(player.getUniqueId())) {
                realPlayers.add(player.getUniqueId());
            }
        }
        refresh();
    }

    public void handleJoin(Player player) {
        realPlayers.add(player.getUniqueId());
        refresh();
    }

    public void handleQuit(Player player) {
        realPlayers.remove(player.getUniqueId());
        refresh();
    }

    public int getOnlineCount() {
        return realPlayers.size();
    }

    public int getMaxPlayers() {
        return server == null ? 0 : server.getMaxPlayers();
    }

    public void addRefreshListener(Runnable listener) {
        refreshListeners.add(listener);
    }

    public void shutdown() {
        realPlayers.clear();
        refreshListeners.clear();
        server = null;
    }

    private void refresh() {
        for (Runnable listener : refreshListeners) {
            listener.run();
        }
    }
}
