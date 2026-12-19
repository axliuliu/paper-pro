package io.papermc.paper.fakeplayer.npc;

import io.papermc.paper.fakeplayer.FakeProfiles;
import io.papermc.paper.fakeplayer.network.FakeConnection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerConnectionListener;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import org.bukkit.Server;
import org.bukkit.craftbukkit.CraftServer;

import java.net.InetAddress;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Creates NMS player objects and registers them through the normal
 * {@link PlayerList#placeNewPlayer} join path. These NPCs enter the server
 * player collection, but remain memory-only and do not create a real TCP or
 * proxy/Via session, so network-session-based panels may still hide them.
 */
public final class FakePlayerService {

    private static final Logger LOGGER = Logger.getLogger("FakePlayerService");

    private final List<FakeProfiles.Profile> profiles = FakeProfiles.all();
    private final Map<UUID, ServerPlayer> fakePlayers = new ConcurrentHashMap<>();
    private final Set<UUID> fakeUuids = ConcurrentHashMap.newKeySet();

    private static ClientInformation listedClientInformation() {
        ClientInformation defaults = ClientInformation.createDefault();
        return new ClientInformation(
                defaults.language(),
                defaults.viewDistance(),
                defaults.chatVisibility(),
                defaults.chatColors(),
                defaults.modelCustomisation(),
                defaults.mainHand(),
                defaults.textFilteringEnabled(),
                true,
                defaults.particleStatus()
        );
    }

    public Set<UUID> registeredFakeUuids() {
        return java.util.Collections.unmodifiableSet(fakeUuids);
    }

    public Collection<ServerPlayer> registeredPlayers() {
        return Collections.unmodifiableCollection(fakePlayers.values());
    }

    public void register(Server bukkitServer) {
        MinecraftServer server = ((CraftServer) bukkitServer).getServer();
        ServerLevel level = server.overworld();
        if (level == null) {
            return;
        }

        PlayerList playerList = server.getPlayerList();
        for (FakeProfiles.Profile profile : profiles) {
            if (fakePlayers.containsKey(profile.uuid()) || playerList.getPlayer(profile.uuid()) != null) {
                continue;
            }

            try {
                ClientInformation clientInformation = listedClientInformation();
                ServerPlayer npc = new ServerPlayer(
                        server,
                        level,
                        profile.profile(),
                        clientInformation
                );
                FakeConnection connection = new FakeConnection(InetAddress.getLoopbackAddress());
                CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile.profile(), false);

                playerList.placeNewPlayer(connection, npc, cookie);
                if (npc.connection == null) {
                    new ServerGamePacketListenerImpl(server, connection, npc, cookie);
                }
                ServerConnectionListener connectionListener = server.getConnection();
                if (connectionListener != null) {
                    connectionListener.getConnections().add(connection);
                }
                npc.moonrise$setRealPlayer(false);
                npc.getBukkitEntity().setPersistent(true);
                int activeConnections = connectionListener == null ? -1 : connectionListener.getConnections().size();
                LOGGER.info("Registered fake player " + profile.name() + " with game connection=" + (npc.connection != null)
                        + " activeConnections=" + activeConnections);
                fakePlayers.put(profile.uuid(), npc);
                fakeUuids.add(profile.uuid());
            } catch (Throwable t) {
                LOGGER.warning("Failed to register fake player " + profile.name() + ": " + t.getMessage());
            }
        }
    }
}
