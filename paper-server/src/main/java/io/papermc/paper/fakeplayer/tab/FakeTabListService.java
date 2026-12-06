package io.papermc.paper.fakeplayer.tab;

import io.papermc.paper.fakeplayer.FakeProfiles;
import io.papermc.paper.fakeplayer.display.TabListFormatter;
import io.papermc.paper.fakeplayer.online.OnlineCountService;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.bukkit.Server;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sends synthetic, offline-style player entries to the client Tab list.
 * These entries are visual only: they are not real connections, do not join
 * the server player list, and are not added to the real online count.
 */
public final class FakeTabListService {

    private final OnlineCountService countService;
    private final TabListFormatter tabListFormatter = new TabListFormatter();
    private final List<FakeProfiles.Profile> profiles = FakeProfiles.all();
    private final Set<String> sentKeys = ConcurrentHashMap.newKeySet();

    public FakeTabListService(OnlineCountService countService) {
        this.countService = countService;
    }

    public void refresh(Server server) {
        Collection<? extends Player> onlinePlayers = server.getOnlinePlayers();
        countService.sync(onlinePlayers);

        int onlineCount = countService.getOnlineCount();
        int maxPlayers = countService.getMaxPlayers();

        for (Player player : onlinePlayers) {
            ServerPlayer handle = ((CraftPlayer) player).getHandle();
            for (FakeProfiles.Profile profile : profiles) {
                String key = player.getUniqueId() + ":" + profile.uuid();
                if (sentKeys.add(key)) {
                    sendAdd(handle, profile);
                }
            }
            tabListFormatter.render(player, onlineCount, maxPlayers);
        }
    }

    private void sendAdd(ServerPlayer handle, FakeProfiles.Profile profile) {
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
}
