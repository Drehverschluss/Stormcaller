package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.services.IPlatformHelper;
import java.nio.file.Path;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

/**
 * {@link FabricLoader} for mods, paths and the version. The running server is noted at SERVER_STARTING (in a phase
 * before all other listeners, like NeoForge's {@code ServerLifecycleHooks}, which knows the server before any event)
 * and forgotten at SERVER_STOPPED.
 */
public class FabricPlatformHelper implements IPlatformHelper {
    /** Phase of the server lifecycle events that runs before the default phase of all mods. */
    public static final ResourceLocation EARLY = Stormcaller.id("early");

    @Nullable
    private static volatile MinecraftServer server;

    static {
        ServerLifecycleEvents.SERVER_STARTING.addPhaseOrdering(EARLY, Event.DEFAULT_PHASE);
        ServerLifecycleEvents.SERVER_STARTING.register(EARLY, started -> server = started);
        ServerLifecycleEvents.SERVER_STOPPED.register(stopped -> {
            if (server == stopped) {
                server = null;
            }
        });
    }

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public String modVersion() {
        return FabricLoader.getInstance().getModContainer(Stormcaller.MODID)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString())
                .orElse("?");
    }

    @Nullable
    @Override
    public MinecraftServer currentServer() {
        return server;
    }

    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }
}
