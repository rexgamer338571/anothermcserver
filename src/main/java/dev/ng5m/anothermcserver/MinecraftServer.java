package dev.ng5m.anothermcserver;

import com.google.gson.*;
import dev.ng5m.anothermcserver.entity.Entity;
import dev.ng5m.anothermcserver.entity.player.Player;
import dev.ng5m.net.Connection;
import dev.ng5m.net.TCPServer;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.json.JSONComponentSerializer;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Accessors(fluent = true)
public class MinecraftServer extends TCPServer {
    private static MinecraftServer INSTANCE;

    public static final int PROTOCOL = 767;
    public static final String MINECRAFT_VERSION = "1.21";
    public static final Gson GSON = new Gson();

    @Getter
    @Setter
    private int ticksPerSecond = 20;

    @Getter
    @Setter
    private int maxPlayers = 20;
    @Getter
    @Setter
    private Component motd = Component.text("A Minecraft server");
    @Getter
    @Setter
    private boolean enforcesSecureChat = false;

    private static final Set<Entity> entities = new HashSet<>();
    private static final Set<Tickable> tickables = new HashSet<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    /**
     * if true, the server will disconnect the client when a
     * protocol version not matching {@code PROTOCOL} is received.
     */
    @Getter
    @Setter
    private boolean strictDisconnect = true;

    public MinecraftServer() {
        super(MinecraftConnection::new);
        INSTANCE = this;

        tickables.add(() -> entities.forEach(Tickable::tick));
    }

    public void tick() {
        tickables.forEach(Tickable::tick);
    }

    public List<Player> getPlayers() {
        return entities.stream()
                .filter(entity -> entity instanceof Player)
                .map(entity -> (Player) entity)
                .collect(Collectors.toList());
    }

    @Override
    public void run(int port) {
        super.run(port);

        double mspt = 1000d / ticksPerSecond;

        scheduler.scheduleAtFixedRate(this::tick, 0L, (long) mspt, TimeUnit.MILLISECONDS);
    }

    @Override
    public void onAccept(Connection connection) {
        if (connection instanceof MinecraftConnection minecraftConnection) {
            tickables.add(minecraftConnection);
        }
    }

    @Override
    public void stop() {
        super.stop();

        scheduler.shutdown();
    }

    public String getStatusResponse() {
        JsonObject root = new JsonObject();

        JsonObject version = new JsonObject();
        version.add("name", new JsonPrimitive(MINECRAFT_VERSION));
        version.add("protocol", new JsonPrimitive(PROTOCOL));

        JsonObject players = new JsonObject();
        var playersOnline = getPlayers();
        players.add("max", new JsonPrimitive(maxPlayers));
        players.add("online", new JsonPrimitive(playersOnline.size()));
        JsonArray sample = new JsonArray();
        for (int i = 0; i < Math.min(playersOnline.size(), 10); i++) {
            JsonObject o = new JsonObject();
            Identity identity = playersOnline.get(i).getIdentity();
            o.add("name", new JsonPrimitive(identity.username()));
            o.add("id", new JsonPrimitive(identity.uuid().toString()));

            sample.add(o);
        }

        players.add("sample", sample);

        JsonElement description = JsonParser.parseString(
                JSONComponentSerializer.json().serialize(motd)
        );

        root.add("version", version);
        root.add("players", players);
        root.add("description", description);
        root.add("enforcesSecureChat", new JsonPrimitive(enforcesSecureChat));

        return GSON.toJson(root);
    }

    public static MinecraftServer getInstance() {
        return INSTANCE;
    }


}
