package dev.ng5m;

import dev.ng5m.anothermcserver.MinecraftServer;
import net.kyori.adventure.text.Component;

public class Main {
    public static void main(String[] args) {
        MinecraftServer minecraftServer = new MinecraftServer();
        minecraftServer.maxPlayers(42);
        minecraftServer.motd(Component.text("A custom Minecraft server"));

        Runtime.getRuntime().addShutdownHook(new Thread(minecraftServer::stop));

        minecraftServer.run(25565);
    }
}