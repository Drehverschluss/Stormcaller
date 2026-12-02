package com.drehverschluss.stormcaller.platform.services;

import java.nio.file.Path;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

/** Facts about the loader and the installed mods. */
public interface IPlatformHelper {
    /** "NeoForge" or "Fabric". */
    String getPlatformName();

    /** Is a mod with this id installed (after mod loading started; mixin plugins check on their own). */
    boolean isModLoaded(String modId);

    /** Running in a development environment (Gradle run). */
    boolean isDevelopmentEnvironment();

    /** Version of Stormcaller as the loader reads it from the mod metadata. */
    String modVersion();

    /** The running server (integrated or dedicated), null while none runs. */
    @Nullable
    MinecraftServer currentServer();

    /** The config folder of the game ({@code config/}). */
    Path configDir();
}
