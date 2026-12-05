package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.INetworkHelper;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Fabric API 0.92 networking (the channel system of 1.20.1, no payload types): one channel per packet
 * ({@code stormcaller:fx}, {@code ball_fx}, {@code class_lock}, {@code server_config}), the packet written into a
 * {@link FriendlyByteBuf} by the common write function. A packet only goes to players whose client registered the channel
 * ({@link ServerPlayNetworking#canSend}): a vanilla client or one without Stormcaller simply gets nothing.
 * <p>
 * The client handlers are kept in {@link #CLIENT_RECEIVERS}; the Fabric client entry ({@code StormcallerFabricClient})
 * registers them with {@code ClientPlayNetworking}, the handler then runs on the client main thread like on Forge.
 */
public class FabricNetworkHelper implements INetworkHelper {
    /** Every packet with its reader and client handler, in the order of registration. */
    public static final List<Receiver<?>> CLIENT_RECEIVERS = new ArrayList<>();
    private static final Map<Class<?>, Sender<?>> SENDERS = new HashMap<>();

    @Override
    public <T> void registerToClient(ResourceLocation id, Class<T> type, BiConsumer<T, FriendlyByteBuf> write,
                                     Function<FriendlyByteBuf, T> read, Consumer<T> handler) {
        if (SENDERS.put(type, new Sender<>(id, write)) != null) {
            throw new IllegalStateException("Stormcaller: packet " + type.getName() + " registered twice");
        }
        CLIENT_RECEIVERS.add(new Receiver<>(id, read, handler));
    }

    @Override
    public <T> void sendToPlayer(ServerPlayer player, T payload) {
        Sender<T> sender = sender(payload);
        if (ServerPlayNetworking.canSend(player, sender.id())) {
            ServerPlayNetworking.send(player, sender.id(), sender.write(payload));
        }
    }

    /**
     * Same players as Forge's {@code PacketDistributor.NEAR} (and vanilla {@code PlayerList#broadcast}): same dimension,
     * closer than {@code radius}, not {@code excluded}; only those with the channel.
     */
    @Override
    public <T> void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, Vec3 pos, double radius, T payload) {
        Sender<T> sender = sender(payload);
        Packet<?> packet = null;
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            if (player == excluded || player.level().dimension() != level.dimension()) {
                continue;
            }
            double dx = pos.x - player.getX();
            double dy = pos.y - player.getY();
            double dz = pos.z - player.getZ();
            if (dx * dx + dy * dy + dz * dz < radius * radius && ServerPlayNetworking.canSend(player, sender.id())) {
                if (packet == null) {
                    packet = ServerPlayNetworking.createS2CPacket(sender.id(), sender.write(payload));
                }
                player.connection.send(packet);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> Sender<T> sender(T payload) {
        Sender<T> sender = (Sender<T>) SENDERS.get(payload.getClass());
        if (sender == null) {
            throw new IllegalArgumentException("Stormcaller: packet " + payload.getClass().getName() + " is not registered");
        }
        return sender;
    }

    private record Sender<T>(ResourceLocation id, BiConsumer<T, FriendlyByteBuf> writer) {
        FriendlyByteBuf write(T payload) {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            writer.accept(payload, buf);
            return buf;
        }
    }

    /** A channel, the reader of its packet and the common handler for it. */
    public record Receiver<T>(ResourceLocation id, Function<FriendlyByteBuf, T> read, Consumer<T> handler) {}
}
