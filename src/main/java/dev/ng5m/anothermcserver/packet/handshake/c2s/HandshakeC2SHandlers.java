package dev.ng5m.anothermcserver.packet.handshake.c2s;

import dev.ng5m.anothermcserver.MinecraftConnection;
import dev.ng5m.anothermcserver.MinecraftServer;
import dev.ng5m.anothermcserver.ProtocolState;

public class HandshakeC2SHandlers implements HandshakeC2S {
    public static final HandshakeC2SHandlers INSTANCE = new HandshakeC2SHandlers();

    private HandshakeC2SHandlers() {}

    @Override
    public void handshake(MinecraftConnection connection, HandshakeC2SPacket packet) {
        if (packet.protocolVersion() != MinecraftServer.PROTOCOL) {
            if (MinecraftServer.getInstance().strictDisconnect())
                connection.close();

            System.out.printf("Received unknown protocol version: %d%n", packet.protocolVersion());
        }

        switch (packet.intention()) {
            case STATUS -> {
                connection.setProtocolState(ProtocolState.STATUS);
            }
        }
    }
}
