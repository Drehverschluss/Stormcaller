package com.drehverschluss.stormcaller.platform.services;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** Server to client packets (protocol version "1"). */
public interface INetworkHelper {
    /**
     * Registers a server to client packet. Call during mod init. The handler runs on the client main thread; it is a
     * common lambda that forwards to a handler the client part sets (common code never names client classes).
     */
    <T extends CustomPacketPayload> void registerToClient(CustomPacketPayload.Type<T> type,
                                                          StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                          Consumer<T> handler);

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    /** To every player in the level within {@code radius} of the position, except {@code excluded}. */
    void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, Vec3 pos, double radius, CustomPacketPayload payload);
}
