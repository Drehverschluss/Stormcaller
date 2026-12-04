package com.drehverschluss.stormcaller.client;

import com.drehverschluss.stormcaller.platform.Services;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;

/**
 * Built-in resource pack "Stormcaller_Original_Armor" ({@code resourcepacks/stormcaller_original_armor} in the jar): the
 * robe look of 0.1 and 0.2 (models, textures, glow masks and icons of all four robes). Since 0.3.0 the mod itself ships
 * the classic look; players who prefer the old robes switch this pack on in the resource pack menu.
 * <p>
 * Off by default (like Programmer Art), placed on top when switched on, so it wins over the mod assets. Pack id:
 * {@code mod/stormcaller:resourcepacks/stormcaller_original_armor}. Client only; a resource pack changes what the viewer
 * sees, so every player picks the look for themselves. The glow layer stays the one of the renderers ({@code .glow()}),
 * the pack only brings its own glow masks.
 * <p>
 * Forge 1.20.1: no {@code addPackFinders} helper, the forge module builds the pack from the path inside the mod file.
 */
public final class OriginalArmorPack {
    private static final String PATH = "resourcepacks/stormcaller_original_armor";

    private OriginalArmorPack() {}

    /** Client init: off by default, on top when switched on. */
    public static void register() {
        Services.PACKS.registerBuiltinPack(PATH, PackType.CLIENT_RESOURCES, Component.literal("Stormcaller_Original_Armor"), false, true);
    }
}
