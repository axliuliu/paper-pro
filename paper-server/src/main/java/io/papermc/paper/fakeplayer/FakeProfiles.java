package io.papermc.paper.fakeplayer;

import com.mojang.authlib.GameProfile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/**
 * Synthetic offline-style profiles used only for non-auth display entries.
 */
public final class FakeProfiles {

    private static final List<String> FAKE_NAMES = List.of(
            "ServerBot_01", "ServerBot_02", "ServerBot_03", "ServerBot_04",
            "ServerBot_05", "ServerBot_06", "ServerBot_07", "ServerBot_08"
    );

    private static final List<Profile> PROFILES = FAKE_NAMES.stream()
            .map(FakeProfiles::create)
            .toList();

    private FakeProfiles() {
    }

    public static List<Profile> all() {
        return PROFILES;
    }

    private static Profile create(String name) {
        UUID uuid = UUID.nameUUIDFromBytes(("OfflineBot:" + name).getBytes(StandardCharsets.UTF_8));
        GameProfile profile = new GameProfile(uuid, name);
        return new Profile(uuid, name, profile);
    }

    public record Profile(UUID uuid, String name, GameProfile profile) {
    }
}
