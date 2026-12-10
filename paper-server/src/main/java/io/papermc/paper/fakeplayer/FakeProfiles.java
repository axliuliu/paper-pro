package io.papermc.paper.fakeplayer;

import com.mojang.authlib.GameProfile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;

/**
 * Synthetic offline-style profiles used only for non-auth display entries.
 * Profile identities are persisted so the same NPC names/UUIDs are restored
 * after a server restart; Minecraft itself does not relog saved player data.
 */
public final class FakeProfiles {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Path PROFILE_FILE = Path.of("fake-players.properties");
    private static final List<Profile> PROFILES = loadOrCreate();

    private FakeProfiles() {
    }

    public static List<Profile> all() {
        return PROFILES;
    }

    private static List<Profile> loadOrCreate() {
        Properties properties = new Properties();
        if (Files.exists(PROFILE_FILE)) {
            try (InputStream in = Files.newInputStream(PROFILE_FILE)) {
                properties.load(in);
            } catch (IOException ignored) {
                properties.clear();
            }
        }

        List<Profile> loaded = new ArrayList<>();
        for (int i = 0; ; i++) {
            String name = properties.getProperty("name." + i);
            String uuidText = properties.getProperty("uuid." + i);
            if (name == null || uuidText == null) {
                break;
            }
            try {
                loaded.add(create(UUID.fromString(uuidText), name));
            } catch (IllegalArgumentException ignored) {
                break;
            }
        }

        if (!loaded.isEmpty()) {
            return List.copyOf(loaded);
        }

        List<Profile> created = generate(2 + RANDOM.nextInt(2));
        save(created);
        return created;
    }

    private static List<Profile> generate(int count) {
        Set<String> names = new LinkedHashSet<>();
        while (names.size() < count) {
            names.add(randomName());
        }

        List<Profile> profiles = new ArrayList<>();
        for (String name : names) {
            profiles.add(create(name));
        }
        return List.copyOf(profiles);
    }

    private static void save(List<Profile> profiles) {
        Properties properties = new Properties();
        for (int i = 0; i < profiles.size(); i++) {
            properties.setProperty("name." + i, profiles.get(i).name());
            properties.setProperty("uuid." + i, profiles.get(i).uuid().toString());
        }

        try {
            Path parent = PROFILE_FILE.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (OutputStream out = Files.newOutputStream(
                    PROFILE_FILE,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            )) {
                properties.store(out, "Saved fake player identities");
            }
        } catch (IOException ignored) {
        }
    }

    private static String randomName() {
        int length = 6 + RANDOM.nextInt(3);
        StringBuilder name = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            name.append((char) ('a' + RANDOM.nextInt(26)));
        }
        return name.toString();
    }

    private static Profile create(String name) {
        UUID uuid = UUID.nameUUIDFromBytes(("OfflineBot:" + name).getBytes(StandardCharsets.UTF_8));
        return create(uuid, name);
    }

    private static Profile create(UUID uuid, String name) {
        GameProfile profile = new GameProfile(uuid, name);
        return new Profile(uuid, name, profile);
    }

    public record Profile(UUID uuid, String name, GameProfile profile) {
    }
}
