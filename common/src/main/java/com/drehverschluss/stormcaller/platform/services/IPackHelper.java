package com.drehverschluss.stormcaller.platform.services;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;

/** Built-in packs inside the Stormcaller jar. */
public interface IPackHelper {
    /**
     * Adds a pack from the folder {@code path} of the jar (e.g. {@code resourcepacks/skill_tree}). Call during mod init
     * (client resource packs from the client init). The pack id is chosen by the loader module.
     *
     * @param alwaysActive always on and not removable (otherwise off until the player turns it on)
     * @param top          on top of the other packs (wins over the mod assets), otherwise at the bottom
     */
    void registerBuiltinPack(String path, PackType type, Component title, boolean alwaysActive, boolean top);
}
