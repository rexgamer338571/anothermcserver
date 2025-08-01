package dev.ng5m.anothermcserver.packet.status.c2s;

import dev.ng5m.net.api.Codec;
import dev.ng5m.net.api.Packet;

public record StatusRequestC2SPacket() implements Packet {
    public static final Codec<StatusRequestC2SPacket> CODEC = Codec.empty(StatusRequestC2SPacket::new)
            .forType(StatusRequestC2SPacket.class);
}
