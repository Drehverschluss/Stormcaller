package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.INetworkHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Payload types through {@link PayloadTypeRegistry#playS2C()} (both sides, mod init). The client handlers are kept in
 * {@link #CLIENT_RECEIVERS}; the Fabric client entry ({@code StormcallerFabricClient})
 * registers them with {@code ClientPlayNetworking}. The handler
 * then runs on the client main thread, like on NeoForge.
 */
public class FabricNetworkHelper implements INetworkHelper {
    /** Every payload type with its client handler, in the order of registration. */
    public static final List<Receiver<?>> CLIENT_RECEIVERS = new ArrayList<>();

    @Override
    public <T extends CustomPacketPayload> void registerToClient(CustomPacketPayload.Type<T> type,
                                                                 StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                 Consumer<T> handler) {
        PayloadTypeRegistry.playS2C().register(type, codec);
        CLIENT_RECEIVERS.add(new Receiver<>(type, handler));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    /** Same as NeoForge's {@code PacketDistributor.sendToPlayersNear}: vanilla {@code PlayerList#broadcast}. */
    @Override
    public void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, Vec3 pos, double radius, CustomPacketPayload payload) {
        level.getServer().getPlayerList().broadcast(excluded, pos.x, pos.y, pos.z, radius, level.dimension(),
                ServerPlayNetworking.createS2CPacket(payload));
    }

    /** A payload type and the common handler for it. */
    public record Receiver<T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type, Consumer<T> handler) {}
}
