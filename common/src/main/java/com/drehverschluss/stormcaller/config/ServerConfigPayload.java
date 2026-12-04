package com.drehverschluss.stormcaller.config;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.Services;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Server to client: all values of {@code server.json} that are in effect on the server (without comments), sent on
 * login and after every {@code /reload}. The client uses them for tooltips and item attributes instead of its own
 * file. Single player and the LAN host ignore it: they read the same values directly.
 * <p>
 * Forge 1.20.1: a message of the Stormcaller channel ({@code stormcaller:main}, id 3 after the fx, ball fx and class
 * lock messages) instead of a 1.21.1 payload.
 *
 * @param json the values as compact JSON, same layout as the file
 */
public record ServerConfigPayload(String json) {
    /** Longest JSON text accepted (the 26 values take about 1 KB). */
    private static final int MAX_LENGTH = 262144;

    private static Consumer<ServerConfigPayload> clientHandler = payload -> {};

    /** Mod init, after the other messages of the channel. */
    public static void register() {
        Services.NETWORK.registerToClient(Stormcaller.id("server_config"), ServerConfigPayload.class, ServerConfigPayload::write,
                ServerConfigPayload::read, payload -> clientHandler.accept(payload));
    }

    /** Called once by the client part. */
    public static void setClientHandler(Consumer<ServerConfigPayload> handler) {
        clientHandler = handler;
    }

    private static void write(ServerConfigPayload payload, FriendlyByteBuf buf) {
        buf.writeUtf(payload.json, MAX_LENGTH);
    }

    private static ServerConfigPayload read(FriendlyByteBuf buf) {
        return new ServerConfigPayload(buf.readUtf(MAX_LENGTH));
    }
}
