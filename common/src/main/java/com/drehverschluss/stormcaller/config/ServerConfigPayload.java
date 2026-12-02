package com.drehverschluss.stormcaller.config;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.Services;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: all values of {@code server.json} that are in effect on the server (without comments), sent on
 * login and after every {@code /reload}. The client uses them for tooltips and item attributes instead of its own
 * file. Single player and the LAN host ignore it: they read the same values directly.
 *
 * @param json the values as compact JSON, same layout as the file
 */
public record ServerConfigPayload(String json) implements CustomPacketPayload {
    public static final Type<ServerConfigPayload> TYPE = new Type<>(Stormcaller.id("server_config"));
    public static final StreamCodec<ByteBuf, ServerConfigPayload> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(ServerConfigPayload::new, ServerConfigPayload::json);

    private static Consumer<ServerConfigPayload> clientHandler = payload -> {};

    /** Mod init. */
    public static void register() {
        Services.NETWORK.registerToClient(TYPE, STREAM_CODEC, payload -> clientHandler.accept(payload));
    }

    /** Called once by the client part. */
    public static void setClientHandler(Consumer<ServerConfigPayload> handler) {
        clientHandler = handler;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
