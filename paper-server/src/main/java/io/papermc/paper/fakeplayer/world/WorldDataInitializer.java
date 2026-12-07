package io.papermc.paper.fakeplayer.world;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ensures each loaded world's dimension data directory exists before the
 * server saves SavedData files such as raids.dat and chunk ticket data.
 *
 * <p>The vanilla chunk cache already attempts to create this directory, but
 * some restricted hosting filesystems can reject that first attempt. This
 * initializer retries once after worlds are ready and records the failure
 * instead of letting dimension-data saves fail with NoSuchFileException.</p>
 */
public final class WorldDataInitializer {

    private static final Logger LOGGER = LoggerFactory.getLogger("WorldDataInitializer");

    private boolean initialized;

    public synchronized void ensureOnce(MinecraftServer server) {
        if (initialized) {
            return;
        }

        for (ServerLevel level : server.getAllLevels()) {
            Path dataDirectory = level.levelStorageAccess
                    .getDimensionPath(level.dimension())
                    .resolve("data");

            try {
                Files.createDirectories(dataDirectory);
            } catch (IOException exception) {
                LOGGER.warn("Failed to create world data directory {}: {}", dataDirectory, exception.getMessage());
            }
        }

        initialized = true;
    }
}
