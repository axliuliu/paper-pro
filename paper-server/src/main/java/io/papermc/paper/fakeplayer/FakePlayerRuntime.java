package io.papermc.paper.fakeplayer;

import io.papermc.paper.fakeplayer.npc.FakePlayerService;
import io.papermc.paper.fakeplayer.online.OnlineCountService;
import io.papermc.paper.fakeplayer.tab.FakeTabListService;
import io.papermc.paper.fakeplayer.world.WorldDataInitializer;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.craftbukkit.CraftServer;

/**
 * Daemon runtime that registers NPC players in the normal server player list
 * and refreshes the Tab-list count without a separate Bukkit plugin.
 */
public final class FakePlayerRuntime {

    private static FakePlayerRuntime instance;

    private final OnlineCountService countService = new OnlineCountService();
    private final FakePlayerService playerService = new FakePlayerService();
    private final FakeTabListService tabService = new FakeTabListService(countService);
    private final WorldDataInitializer worldDataInitializer = new WorldDataInitializer();
    private volatile boolean running;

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
        Thread thread = new Thread(this::loop, "FakePlayer-Runtime");
        thread.setDaemon(true);
        thread.start();
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown, "FakePlayer-Shutdown"));
    }

    private void loop() {
        while (running) {
            try {
                Server server = Bukkit.getServer();
                if (server != null) {
                    MinecraftServer nmsServer = ((CraftServer) server).getServer();
                    nmsServer.execute(() -> {
                        worldDataInitializer.ensureOnce(nmsServer);
                        playerService.register(server);
                    });
                    tabService.refresh(server);
                }
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Throwable t) {
                sleepQuietly();
            }
        }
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
        countService.shutdown();
    }
}
