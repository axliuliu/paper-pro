package io.papermc.paper.fakeplayer.tab;

import com.mojang.authlib.GameProfile;
import io.papermc.paper.fakeplayer.display.TabListFormatter;
import io.papermc.paper.fakeplayer.online.OnlineCountService;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.bukkit.Server;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sends synthetic, offline-style player entries to the client Tab list.
 * These entries are visual only: they are not real connections, do not join
 * the server player list, and are not added to the real online count.
 */
public final class FakeTabListService {

    private static final List<String> FAKE_NAMES = List.of(
            "ServerBot_01", "ServerBot_02", "ServerBot_03", "ServerBot_04",
            "ServerBot_05", "ServerBot_06", "ServerBot_07", "ServerBot_08"
    );

    private final OnlineCountService countService;
    private final TabListFormatter tabListFormatter = new TabListFormatter();
    private final List<FakeProfile> profiles;
    private final Set<String> sentKeys = ConcurrentHashMap.newKeySet();

    public FakeTabListService(OnlineCountService countService) {
        this.countService = countService;
        this.profiles = FAKE_NAMES.stream()
                .map(FakeTabListService::createProfile)
                .toList();
    }

    public void refresh(Server server) {
        Collection<? extends Player> onlinePlayers = server.getOnlinePlayers();
        countService.sync(onlinePlayers);

        int onlineCount = countService.getOnlineCount();
        int maxPlayers = countService.getMaxPlayers();

        for (Player player : onlinePlayers) {
            ServerPlayer handle = ((CraftPlayer) player).getHandle();
            for (FakeProfile profile : profiles) {
                String key = player.getUniqueId() + ":" + profile.uuid();
                if (sentKeys.add(key)) {
                    sendAdd(handle, profile);
                }
            }
            tabListFormatter.render(player, onlineCount, maxPlayers);
        }
    }

    private void sendAdd(ServerPlayer handle, FakeProfile profile) {
        Component displayName = Component.literal(profile.name());
        ClientboundPlayerInfoUpdatePacket.Entry entry = new ClientboundPlayerInfoUpdatePacket.Entry(
                profile.uuid(),
                profile.profile(),
                true,
                0,
                GameType.SURVIVAL,
                displayName,
                true,
                0,
                null
        );

        ClientboundPlayerInfoUpdatePacket packet = new ClientboundPlayerInfoUpdatePacket(
                EnumSet.of(
                        ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER,
                        ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LISTED,
                        ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE,
                        ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY,
                        ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME,
                        ClientboundPlayerInfoUpdatePacket.Action.UPDATE_HAT,
                        ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LIST_ORDER
                ),
                entry
        );
        handle.connection.send(packet);
    }

    private static FakeProfile createProfile(String name) {
        UUID uuid = UUID.nameUUIDFromBytes(("OfflineBot:" + name).getBytes(StandardCharsets.UTF_8));
        GameProfile profile = new GameProfile(uuid, name);
        return new FakeProfile(uuid, name, profile);
    }

    private record FakeProfile(UUID uuid, String name, GameProfile profile) {
    }
}
