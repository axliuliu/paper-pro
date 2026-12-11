package io.papermc.paper.fakeplayer.world;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ensures each loaded world's save directories exist before the server
 * writes SavedData files or player NBT files.
 *
 * <p>Vanilla creates these directories during startup, but some restricted
 * hosting filesystems can reject that first attempt. This initializer retries
 * once after worlds are ready and records the resolved failure instead of
 * letting saves fail with NoSuchFileException.</p>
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
            ensureDirectory(dataDirectory, "world data");
        }

        if (server.playerDataStorage != null) {
            File playerDirectory = server.playerDataStorage.getPlayerDir();
            if (playerDirectory != null) {
                ensureDirectory(playerDirectory.toPath(), "player data");
            }
        }

        initialized = true;
    }

    private static void ensureDirectory(Path directory, String description) {
        try {
            Files.createDirectories(directory);
        } catch (IOException exception) {
            LOGGER.warn("Failed to create {} directory {}: {}", description, directory, exception.getMessage());
        }
    }
}
