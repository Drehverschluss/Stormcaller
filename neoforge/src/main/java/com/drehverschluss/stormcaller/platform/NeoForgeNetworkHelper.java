package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.INetworkHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** Payloads through {@link RegisterPayloadHandlersEvent} (registrar version "1", handler on the main thread). */
public class NeoForgeNetworkHelper implements INetworkHelper {
    private static final String VERSION = "1";

    @Override
    public <T extends CustomPacketPayload> void registerToClient(CustomPacketPayload.Type<T> type,
                                                                 StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                 Consumer<T> handler) {
        NeoForgeMod.modBus().addListener(RegisterPayloadHandlersEvent.class, event ->
                event.registrar(VERSION).playToClient(type, codec, (payload, context) -> handler.accept(payload)));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
    public void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, Vec3 pos, double radius, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersNear(level, excluded, pos.x, pos.y, pos.z, radius, payload);
    }
}
