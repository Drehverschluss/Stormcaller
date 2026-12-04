package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.services.INetworkHelper;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.jetbrains.annotations.Nullable;

/**
 * One {@link SimpleChannel} {@code stormcaller:main} for all packets, message ids in the order of registration (fx 0,
 * ball fx 1, class lock 2 as in 0.4.1+1.20.1, server config 3). Forge checks the protocol version when a client joins.
 */
public class ForgeNetworkHelper implements INetworkHelper {
    /**
     * Protocol version of the channel; client and server must match. "2" since the server config message (id 3): a
     * client or server with "1" (0.4.1+1.20.1) is turned away at the handshake with Forge's "mismatched mod channel
     * list" instead of dropping the unknown message (Forge only logs an invalid discriminator then).
     */
    private static final String PROTOCOL = "2";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(Stormcaller.id("main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private int nextId;

    @Override
    public <T> void registerToClient(ResourceLocation id, Class<T> type, BiConsumer<T, FriendlyByteBuf> write,
                                     Function<FriendlyByteBuf, T> read, Consumer<T> handler) {
        CHANNEL.messageBuilder(type, nextId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(write).decoder(read)
                .consumerMainThread((payload, context) -> handler.accept(payload)).add();
    }

    @Override
    public <T> void sendToPlayer(ServerPlayer player, T payload) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }

    @Override
    public <T> void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, Vec3 pos, double radius, T payload) {
        CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(excluded, pos.x, pos.y, pos.z,
                radius, level.dimension())), payload);
    }
}
