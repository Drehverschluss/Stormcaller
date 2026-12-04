package com.drehverschluss.stormcaller.platform.services;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Server to client packets. Forge: one {@code SimpleChannel} {@code stormcaller:main} (protocol "2"), message ids in the
 * order of {@link #registerToClient}. Fabric: one channel per packet ({@code id}).
 */
public interface INetworkHelper {
    /**
     * Registers a server to client packet. Call during mod init, in the same order on every side. The handler runs on
     * the client main thread; it is a common lambda that forwards to a handler the client part sets (common code never
     * names client classes).
     *
     * @param id    channel of the packet on loaders with one channel per packet
     * @param type  class of the packet (one registration per class)
     * @param write writes the packet into the buffer
     * @param read  reads it back on the client
     */
    <T> void registerToClient(ResourceLocation id, Class<T> type, BiConsumer<T, FriendlyByteBuf> write,
                              Function<FriendlyByteBuf, T> read, Consumer<T> handler);

    /** Sends a registered packet to one player. */
    <T> void sendToPlayer(ServerPlayer player, T payload);

    /** To every player in the level within {@code radius} of the position, except {@code excluded}. */
    <T> void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, Vec3 pos, double radius, T payload);
}
