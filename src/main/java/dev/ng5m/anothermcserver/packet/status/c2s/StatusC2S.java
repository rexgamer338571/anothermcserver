package dev.ng5m.anothermcserver.packet.status.c2s;

import dev.ng5m.anothermcserver.MinecraftConnection;

public interface StatusC2S {

    default void statusRequest(MinecraftConnection connection, StatusRequestC2SPacket packet) {}
    default void pingRequest(MinecraftConnection connection, PingRequestC2SPacket packet) {}

}
