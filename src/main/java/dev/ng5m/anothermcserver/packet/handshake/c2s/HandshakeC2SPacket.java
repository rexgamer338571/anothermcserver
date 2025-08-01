package dev.ng5m.anothermcserver.packet.handshake.c2s;

import dev.ng5m.net.api.Codec;
import dev.ng5m.net.api.Packet;
import dev.ng5m.net.util.annotation.Shift;

public record HandshakeC2SPacket(
        int protocolVersion, String serverHost,
        short serverPort, Intention intention
) implements Packet {

    public static final Codec<HandshakeC2SPacket> CODEC = Codec.of(
            Codec.VARINT, HandshakeC2SPacket::protocolVersion,
            Codec.STRING, HandshakeC2SPacket::serverHost,
            Codec.SHORT, HandshakeC2SPacket::serverPort,
            Codec.ofEnum(Intention.class), HandshakeC2SPacket::intention,
            HandshakeC2SPacket::new
    ).forType(HandshakeC2SPacket.class);

    @Shift(-1)
    public enum Intention {
        STATUS,
        LOGIN,
        TRANSFER;
    }

}
