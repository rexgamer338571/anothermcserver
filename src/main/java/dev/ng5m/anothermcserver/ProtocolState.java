package dev.ng5m.anothermcserver;

import dev.ng5m.anothermcserver.packet.handshake.c2s.HandshakeC2SHandlers;
import dev.ng5m.anothermcserver.packet.handshake.c2s.HandshakeC2SPacket;
import dev.ng5m.anothermcserver.packet.status.c2s.PingRequestC2SPacket;
import dev.ng5m.anothermcserver.packet.status.c2s.StatusC2SHandlers;
import dev.ng5m.anothermcserver.packet.status.c2s.StatusRequestC2SPacket;
import dev.ng5m.anothermcserver.packet.status.s2c.PongResponseS2CPacket;
import dev.ng5m.anothermcserver.packet.status.s2c.StatusResponseS2CPacket;
import dev.ng5m.net.Util;
import dev.ng5m.net.api.Codec;
import dev.ng5m.net.api.Packet;
import dev.ng5m.net.util.DoubleMap;
import dev.ng5m.net.util.PacketFlow;
import dev.ng5m.net.util.function.PacketHandler;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ProtocolState {
    public static final ProtocolState HANDSHAKE = new ProtocolState()
            .strictErrorHandling(true)

            .register(0x00, HandshakeC2SPacket.class)
            .immediateHandling()
            .handler(HandshakeC2SHandlers.INSTANCE::handshake);

    public static final ProtocolState STATUS = new ProtocolState()
            .strictErrorHandling(true)

            .register(0x00, StatusRequestC2SPacket.class).handler(StatusC2SHandlers.INSTANCE::statusRequest)
            .register(0x01, PingRequestC2SPacket.class).handler(StatusC2SHandlers.INSTANCE::pingRequest)

            .packetFlow(PacketFlow.CLIENTBOUND)

            .register(0x00, StatusResponseS2CPacket.class)
            .register(0x01, PongResponseS2CPacket.class)

            ;

    public static final ProtocolState PLAY = new ProtocolState();

    private final Set<Class<? extends Packet>> requiresImmediateHandle = new HashSet<>();
    private final DoubleMap<HashMap<?, ?>, Integer, Class<? extends Packet>> c2sPacketIdToTypeMap = new DoubleMap<>(HashMap::new);
    private final DoubleMap<HashMap<?, ?>, Integer, Class<? extends Packet>> s2cPacketIdToTypeMap = new DoubleMap<>(HashMap::new);
    private final Map<Class<? extends Packet>, PacketHandler<MinecraftConnection, ? extends Packet>> handlers = new HashMap<>();
    private Class<? extends Packet> lastRegisteredClass;
    private boolean strictErrorHandling = false;
    private PacketFlow packetFlow = PacketFlow.SERVERBOUND;

    public <T extends Packet> ProtocolState register(int id, Class<T> clazz) {
        try {
            Field f = clazz.getDeclaredField("CODEC");
            f.setAccessible(true);

            if (Modifier.isStatic(f.getModifiers()) && Modifier.isPublic(f.getModifiers())) {
                Object o = f.get(null);
                Util.noop(o);
            }
        } catch (Exception ignored) {
        }

        getMap().put(id, clazz);
        lastRegisteredClass = clazz;
        return this;
    }

    public ProtocolState immediateHandling() {
        requiresImmediateHandle.add(lastRegisteredClass);
        return this;
    }

    public <T extends Packet> boolean shouldHandleImmediately(Class<T> clazz) {
        return requiresImmediateHandle.contains(clazz);
    }

    public <T extends Packet> ProtocolState handler(PacketHandler<MinecraftConnection, T> handler) {
        handlers.put(lastRegisteredClass, handler);
        return this;
    }

    public ProtocolState strictErrorHandling(boolean bl) {
        this.strictErrorHandling = bl;
        return this;
    }

    public ProtocolState packetFlow(PacketFlow flow) {
        this.packetFlow = flow;
        return this;
    }

    private DoubleMap<? extends Map<?, ?>, Integer, Class<? extends Packet>> getMap(PacketFlow flow) {
        return flow == PacketFlow.SERVERBOUND ?
                c2sPacketIdToTypeMap : s2cPacketIdToTypeMap;
    }

    private DoubleMap<? extends Map<?, ?>, Integer, Class<? extends Packet>> getMap() {
        return getMap(this.packetFlow);
    }

    public Class<? extends Packet> typeForId(PacketFlow flow, int id) {
        var type = getMap(flow).getA(id);

        if (type == null) {
            String message = "Packet ID %d not registered.".formatted(id);
            if (strictErrorHandling) {
                throw new RuntimeException(message);
            } else {
                System.out.println(message);
                return null;
            }
        }

        return type;
    }

    public <T extends Packet> int idForType(PacketFlow flow, Class<T> clazz) {
        return getMap(flow).getB(clazz);
    }

    @SuppressWarnings("unchecked")
    public <T extends Packet> PacketHandler<MinecraftConnection, T> handlerFor(Class<T> clazz) {
        return (PacketHandler<MinecraftConnection, T>) handlers.get(clazz);
    }

}
