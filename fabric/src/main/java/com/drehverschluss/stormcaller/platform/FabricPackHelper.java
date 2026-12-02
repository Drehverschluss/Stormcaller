package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.services.IPackHelper;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;

/**
 * Built-in packs through {@link ResourceManagerHelper#registerBuiltinResourcePack}. Fabric reads such a pack from
 * {@code resourcepacks/<name>} of the mod jar (the same folders the NeoForge part uses) and offers it as a resource pack
 * and/or data pack, depending on whether it has {@code assets/} or {@code data/}; the pack id is {@code stormcaller:<name>}.
 * Fabric has no position for these packs (NeoForge: top or bottom).
 */
public class FabricPackHelper implements IPackHelper {
    private static final String FOLDER = "resourcepacks/";

    @Override
    public void registerBuiltinPack(String path, PackType type, Component title, boolean alwaysActive, boolean top) {
        if (!path.startsWith(FOLDER)) {
            throw new IllegalArgumentException("Stormcaller: built-in packs must lie in " + FOLDER + ", got " + path);
        }
        ModContainer mod = FabricLoader.getInstance().getModContainer(Stormcaller.MODID).orElseThrow();
        boolean added = ResourceManagerHelper.registerBuiltinResourcePack(Stormcaller.id(path.substring(FOLDER.length())), mod, title,
                alwaysActive ? ResourcePackActivationType.ALWAYS_ENABLED : ResourcePackActivationType.NORMAL);
        if (!added) {
            Stormcaller.LOGGER.warn("Stormcaller: built-in pack {} could not be added", path);
        }
    }
}
