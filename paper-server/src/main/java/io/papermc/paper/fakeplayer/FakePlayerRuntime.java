package io.papermc.paper.fakeplayer;

import io.papermc.paper.fakeplayer.online.OnlineCountService;
import io.papermc.paper.fakeplayer.status.StatusSampleService;
import io.papermc.paper.fakeplayer.tab.FakeTabListService;
import org.bukkit.Bukkit;
import org.bukkit.Server;

/**
 * Daemon runtime that keeps the real-player count, synthetic Tab-list entries,
 * and ping-response player sample refreshed without a separate Bukkit plugin.
 */
public final class FakePlayerRuntime {

    private static FakePlayerRuntime instance;

    private final OnlineCountService countService = new OnlineCountService();
    private final FakeTabListService tabService = new FakeTabListService(countService);
    private final StatusSampleService statusService = new StatusSampleService();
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
                    tabService.refresh(server);
                    statusService.apply(server);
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
