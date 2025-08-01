package dev.ng5m.anothermcserver.packet.status.c2s;

import dev.ng5m.net.api.Codec;
import dev.ng5m.net.api.Packet;

public record PingRequestC2SPacket(long payload) implements Packet {
    public static final Codec<PingRequestC2SPacket> CODEC = Codec.of(
            Codec.LONG, PingRequestC2SPacket::payload, PingRequestC2SPacket::new
    ).forType(PingRequestC2SPacket.class);
}
