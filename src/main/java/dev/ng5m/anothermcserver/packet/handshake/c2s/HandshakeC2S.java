package dev.ng5m.anothermcserver.packet.handshake.c2s;

import dev.ng5m.anothermcserver.MinecraftConnection;

public interface HandshakeC2S {

    default void handshake(MinecraftConnection connection, HandshakeC2SPacket packet) {}

}
