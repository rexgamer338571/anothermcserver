package dev.ng5m.anothermcserver.packet.status.s2c;

import dev.ng5m.net.api.Codec;
import dev.ng5m.net.api.Packet;

public record PongResponseS2CPacket(long payload) implements Packet {
    public static final Codec<PongResponseS2CPacket> CODEC = Codec.of(
            Codec.LONG, PongResponseS2CPacket::payload, PongResponseS2CPacket::new
    ).forType(PongResponseS2CPacket.class);

}
