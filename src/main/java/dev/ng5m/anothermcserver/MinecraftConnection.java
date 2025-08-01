package dev.ng5m.anothermcserver;

import dev.ng5m.net.Connection;
import dev.ng5m.net.api.ByteIO;
import dev.ng5m.net.api.ByteInput;
import dev.ng5m.net.api.Codec;
import dev.ng5m.net.api.Packet;
import dev.ng5m.net.impl.ByteBuf;
import dev.ng5m.net.util.PacketFlow;
import dev.ng5m.net.util.function.PacketHandler;
import lombok.Getter;
import lombok.Setter;

import java.nio.channels.SocketChannel;
import java.util.LinkedList;
import java.util.Queue;

public class MinecraftConnection extends Connection implements Tickable {
    private final Queue<Packet> queuedPackets = new LinkedList<>();
    private final Queue<Packet> receivedPackets = new LinkedList<>();
    private ByteIO pendingPacketByteBuf = null;
    private int nOfAwaitedBytes = -1;

    @Getter
    @Setter
    private ProtocolState protocolState = ProtocolState.HANDSHAKE;

    protected MinecraftConnection(SocketChannel socketChannel) {
        super(socketChannel);
    }

    @Override
    public void onRead(ByteInput in) {
        while (in.remaining() > 0) {
            if (nOfAwaitedBytes == -1) {
                int length = Codec.VARINT.read(in);
                nOfAwaitedBytes = length;

                if (in.remaining() < length) {
                    pendingPacketByteBuf = new ByteBuf(length);
                    pendingPacketByteBuf.writeBytes(in.readBytes(in.remaining()));
                    return;
                }
            }

            if (nOfAwaitedBytes > 0) {
                int toRead = Math.min(nOfAwaitedBytes, in.remaining());

                if (pendingPacketByteBuf != null) {
                    pendingPacketByteBuf.writeBytes(in.readBytes(toRead));
                    nOfAwaitedBytes -= toRead;

                    if (nOfAwaitedBytes == 0) {
                        parsePacket(pendingPacketByteBuf);
                        pendingPacketByteBuf = null;
                        nOfAwaitedBytes = -1;
                    }
                } else {
                    byte[] data = in.readBytes(toRead);
                    ByteInput dataBuf = new ByteBuf(data);
                    nOfAwaitedBytes -= toRead;

                    if (nOfAwaitedBytes == 0) {
                        parsePacket(dataBuf);
                        nOfAwaitedBytes = -1;
                    } else {
                        pendingPacketByteBuf = new ByteBuf(nOfAwaitedBytes);
                        pendingPacketByteBuf.writeBytes(data);
                    }
                }
            }
        }
    }

    private void parsePacket(ByteInput in) {
        System.out.println(in);
        int packetID = Codec.VARINT.read(in);
        Class<? extends Packet> clazz = protocolState.typeForId(PacketFlow.SERVERBOUND, packetID);
        Packet packet = Codec.codecFor(clazz).read(in);

        if (protocolState.shouldHandleImmediately(clazz)) {
            handlePacket(packet);
        } else {
            synchronized (receivedPackets) {
                receivedPackets.add(packet);
            }
        }
    }

    public void sendPacket(Packet packet) {
        System.out.println("sending packet");
        queuedPackets.add(packet);
    }

    @SuppressWarnings("unchecked")
    private void handlePacket(Packet packet) {
        PacketHandler<MinecraftConnection, Packet> handler = (PacketHandler<MinecraftConnection, Packet>)
                protocolState.handlerFor(packet.getClass());

        handler.handle(this, packet);
    }

    @Override
    @SuppressWarnings("ALL")
    public void tick() {
        synchronized (receivedPackets) {
            while (!receivedPackets.isEmpty()) {
                Packet packet = receivedPackets.poll();
                handlePacket(packet);
            }

            while (!queuedPackets.isEmpty()) {
                Packet packet = queuedPackets.poll();
                Codec<Packet> codec = Codec.codecFor(packet);

                ByteIO io = new ByteBuf(0);
                Codec.VARINT.write(io, protocolState.idForType(PacketFlow.CLIENTBOUND, packet.getClass()));
                codec.write(io, packet);

                System.out.println(io);

                sendBytes(out -> {
                    byte[] array = io.array();
                    Codec.VARINT.write(out, array.length);
                    out.writeBytes(array);
                });
            }
        }
    }
}
