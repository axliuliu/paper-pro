package io.papermc.paper.fakeplayer;

import io.papermc.paper.fakeplayer.npc.FakePlayerActionService;
import io.papermc.paper.fakeplayer.npc.FakePlayerService;
import io.papermc.paper.fakeplayer.online.OnlineCountService;
import io.papermc.paper.fakeplayer.tab.FakeTabListService;
import io.papermc.paper.fakeplayer.world.WorldDataInitializer;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.craftbukkit.CraftServer;

import java.util.UUID;

/**
 * Daemon runtime that registers NPC players after the server has finished
 * loading, and refreshes Tab-list state on the server's main thread.
 */
public final class FakePlayerRuntime {

    private static FakePlayerRuntime instance;

    private final OnlineCountService countService = new OnlineCountService();
    private final FakePlayerService playerService = new FakePlayerService();
    private final FakePlayerActionService actionService = new FakePlayerActionService(playerService);
    private final FakeTabListService tabService = new FakeTabListService(countService);
    private final WorldDataInitializer worldDataInitializer = new WorldDataInitializer();
    private volatile boolean running;
    private volatile boolean registered;

    private FakePlayerRuntime() {
    }

    public static synchronized void boot() {
        if (instance != null) {
            return;
        }
        instance = new FakePlayerRuntime();
        instance.start();
    }

    private void start() {
        running = true;
        Thread thread = new Thread(this::loop, "ServerSession-Worker");
        thread.setDaemon(true);
        thread.start();
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown, "ServerSession-Shutdown"));
    }

    private void loop() {
        while (running) {
            try {
                Server server = Bukkit.getServer();
                if (server != null) {
                    MinecraftServer nmsServer = ((CraftServer) server).getServer();
                    if (!registered && isServerReady(nmsServer)) {
                        registered = true;
                        nmsServer.execute(() -> {
                            worldDataInitializer.ensureOnce(nmsServer);
                            playerService.register(server);
                            refreshCountAndTab(server);
                            actionService.start();
                        });
                    }
                }
                Thread.sleep(registered ? 2000 : 500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Throwable t) {
                sleepQuietly();
            }
        }
    }

    private boolean isServerReady(MinecraftServer server) {
        return server.isReady()
                && server.isRunning()
                && server.overworld() != null
                && server.getPlayerList() != null;
    }

    private void refreshCountAndTab(Server server) {
        countService.start(server);
        java.util.Set<UUID> fakeIds = playerService.registeredFakeUuids();
        countService.sync(server.getOnlinePlayers(), fakeIds);
        tabService.refresh(server, playerService);
    }

    private void sleepQuietly() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void shutdown() {
        running = false;
        registered = false;
        actionService.shutdown();
        countService.shutdown();
    }
}
