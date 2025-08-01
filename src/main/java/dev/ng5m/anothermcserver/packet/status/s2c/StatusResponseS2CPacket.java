package dev.ng5m.anothermcserver.packet.status.s2c;

import dev.ng5m.net.api.Codec;
import dev.ng5m.net.api.Packet;

public record StatusResponseS2CPacket(String json) implements Packet {
    public static final Codec<StatusResponseS2CPacket> CODEC = Codec.of(
            Codec.STRING, StatusResponseS2CPacket::json,
            StatusResponseS2CPacket::new
    ).forType(StatusResponseS2CPacket.class);
}
