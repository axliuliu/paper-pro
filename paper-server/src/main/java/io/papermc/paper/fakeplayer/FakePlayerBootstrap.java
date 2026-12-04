package io.papermc.paper.fakeplayer;

import io.papermc.paper.fakeplayer.display.OnlineCommand;
import io.papermc.paper.fakeplayer.display.ScoreboardCountView;
import io.papermc.paper.fakeplayer.display.ServerListCountView;
import io.papermc.paper.fakeplayer.display.TabListFormatter;
import io.papermc.paper.fakeplayer.online.OnlineCountService;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;

/**
 * Lifecycle entry for the online-count display layer.
 *
 * The server startup hook should call {@link #start(Server)} after worlds and
 * the player list are ready, and {@link #stopping()} during shutdown.
 */
public final class FakePlayerBootstrap {

    private final OnlineCountService countService = new OnlineCountService();
    private final TabListFormatter tabListFormatter = new TabListFormatter();
    private final ScoreboardCountView scoreboardView = new ScoreboardCountView();
    private final ServerListCountView serverListView = new ServerListCountView();

    private OnlineCommand onlineCommand;

    public void start(Server server) {
        countService.start(server);

        Scoreboard scoreboard = server.getScoreboardManager() == null
                ? null
                : server.getScoreboardManager().getNewScoreboard();
        if (scoreboard != null) {
            scoreboardView.init(scoreboard);
        }

        onlineCommand = new OnlineCommand(countService);

        countService.addRefreshListener(() -> {
            int online = countService.getOnlineCount();
            int max = countService.getMaxPlayers();
            for (Player player : server.getOnlinePlayers()) {
                tabListFormatter.render(player, online, max);
            }
            scoreboardView.render(online, max);
        });
    }

    public OnlineCountService countService() {
        return countService;
    }

    public ServerListCountView serverListView() {
        return serverListView;
    }

    public OnlineCommand onlineCommand() {
        return onlineCommand;
    }

    public void stopping() {
        scoreboardView.shutdown();
        countService.shutdown();
    }
}
