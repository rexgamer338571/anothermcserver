package dev.ng5m.anothermcserver.packet.status.c2s;

import dev.ng5m.anothermcserver.MinecraftConnection;
import dev.ng5m.anothermcserver.MinecraftServer;
import dev.ng5m.anothermcserver.packet.status.s2c.PongResponseS2CPacket;
import dev.ng5m.anothermcserver.packet.status.s2c.StatusResponseS2CPacket;

public class StatusC2SHandlers implements StatusC2S {
    public static final StatusC2SHandlers INSTANCE = new StatusC2SHandlers();

    private StatusC2SHandlers() {}

    @Override
    public void statusRequest(MinecraftConnection connection, StatusRequestC2SPacket packet) {
        System.out.println("handling status request");
        connection.sendPacket(new StatusResponseS2CPacket(MinecraftServer.getInstance().getStatusResponse()));
    }

    @Override
    public void pingRequest(MinecraftConnection connection, PingRequestC2SPacket packet) {
        connection.sendPacket(new PongResponseS2CPacket(packet.payload()));
        connection.close();
    }
}
