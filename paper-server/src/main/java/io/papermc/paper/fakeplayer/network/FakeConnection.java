package io.papermc.paper.fakeplayer.network;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.server.level.ServerPlayer;

import java.net.InetAddress;
import java.net.InetSocketAddress;

/**
 * A non-network {@link Connection} for NPC players. Packets destined for the
 * NPC are discarded because there is no real remote client.
 */
public final class FakeConnection extends Connection {

    private ServerPlayer boundPlayer;

    public FakeConnection(InetAddress address) {
        super(PacketFlow.SERVERBOUND);
        this.channel = new EmbeddedChannel();
        this.address = new InetSocketAddress(address, 25565);
    }

    public void bindPlayer(ServerPlayer player) {
        this.boundPlayer = player;
    }

    @Override
    public boolean isConnected() {
        return true;
    }

    @Override
    public void send(Packet<?> packet) {
        answerKeepAlive(packet);
    }

    @Override
    public void send(Packet<?> packet, ChannelFutureListener channelFutureListener) {
        answerKeepAlive(packet);
    }

    @Override
    public void send(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean flag) {
        answerKeepAlive(packet);
    }

    private void answerKeepAlive(Packet<?> packet) {
        if (!(packet instanceof ClientboundKeepAlivePacket keepAlive) || boundPlayer == null || boundPlayer.connection == null) {
            return;
        }
        boundPlayer.connection.handleKeepAlive(new ServerboundKeepAlivePacket(keepAlive.getId()));
    }
}
