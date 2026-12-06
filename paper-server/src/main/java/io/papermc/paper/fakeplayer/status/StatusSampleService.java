package io.papermc.paper.fakeplayer.status;

import com.mojang.authlib.GameProfile;
import io.papermc.paper.fakeplayer.FakeProfiles;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Server;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Adds synthetic display profiles to the ping-response player sample.
 * The numeric online count remains the real connected-player count; these
 * profiles are not registered in the server player list.
 */
public final class StatusSampleService {

    private static final int MAX_SAMPLE = 12;
    private final List<FakeProfiles.Profile> fakeProfiles = FakeProfiles.all();
    private final Field statusField;

    public StatusSampleService() {
        this.statusField = locateStatusField();
    }

    public void apply(Server server) {
        if (statusField == null) {
            return;
        }

        MinecraftServer nmsServer = ((CraftServer) server).getServer();
        ServerStatus oldStatus;
        try {
            oldStatus = (ServerStatus) statusField.get(nmsServer);
        } catch (ReflectiveOperationException e) {
            return;
        }
        if (oldStatus == null) {
            return;
        }

        List<GameProfile> sample = new ArrayList<>();
        for (Player player : server.getOnlinePlayers()) {
            sample.add(((CraftPlayer) player).getHandle().getGameProfile());
        }
        for (FakeProfiles.Profile profile : fakeProfiles) {
            sample.add(profile.profile());
        }
        if (sample.size() > MAX_SAMPLE) {
            sample = new ArrayList<>(sample.subList(0, MAX_SAMPLE));
        }

        ServerStatus.Players players = new ServerStatus.Players(
                server.getMaxPlayers(),
                server.getOnlinePlayers().size(),
                sample
        );
        ServerStatus replacement = new ServerStatus(
                oldStatus.description(),
                Optional.of(players),
                oldStatus.version(),
                oldStatus.favicon(),
                oldStatus.enforcesSecureChat()
        );

        try {
            statusField.set(nmsServer, replacement);
        } catch (ReflectiveOperationException ignored) {
        }
    }

    private static Field locateStatusField() {
        try {
            Field field = MinecraftServer.class.getDeclaredField("status");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            return null;
        }
    }
}
