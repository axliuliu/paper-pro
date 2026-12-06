package io.papermc.paper.fakeplayer;

import com.mojang.authlib.GameProfile;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Synthetic offline-style profiles used only for non-auth display entries.
 */
public final class FakeProfiles {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int FAKE_PLAYER_COUNT = 8;
    private static final List<String> FAKE_NAMES = generateNames(FAKE_PLAYER_COUNT);

    private static final List<Profile> PROFILES = FAKE_NAMES.stream()
            .map(FakeProfiles::create)
            .toList();

    private FakeProfiles() {
    }

    public static List<Profile> all() {
        return PROFILES;
    }

    private static List<String> generateNames(int count) {
        Set<String> names = new LinkedHashSet<>();
        while (names.size() < count) {
            names.add(randomName());
        }
        return List.copyOf(names);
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
        GameProfile profile = new GameProfile(uuid, name);
        return new Profile(uuid, name, profile);
    }

    public record Profile(UUID uuid, String name, GameProfile profile) {
    }
}
