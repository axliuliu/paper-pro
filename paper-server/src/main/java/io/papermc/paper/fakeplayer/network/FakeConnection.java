package io.papermc.paper.fakeplayer.network;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;

import java.net.InetAddress;
import java.net.InetSocketAddress;

/**
 * A non-network {@link Connection} for NPC players. Packets destined for the
 * NPC are discarded because there is no real remote client.
 */
public final class FakeConnection extends Connection {

    public FakeConnection(InetAddress address) {
        super(PacketFlow.SERVERBOUND);
        this.channel = new EmbeddedChannel();
        this.address = new InetSocketAddress(address, 25565);
    }

    @Override
    public boolean isConnected() {
        return true;
    }

    @Override
    public void send(Packet<?> packet) {
        // No client exists on this connection.
    }

    @Override
    public void send(Packet<?> packet, ChannelFutureListener channelFutureListener) {
        // No client exists on this connection.
    }

    @Override
    public void send(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean flag) {
        // No client exists on this connection.
    }
}
