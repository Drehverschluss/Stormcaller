package com.drehverschluss.stormcaller.compat.slots;

import com.drehverschluss.stormcaller.platform.Services;

/**
 * Gate to the slot mod (NeoForge: Curios API) through {@link Services#SLOTS}. The rings, amulets and relics are only
 * registered when it is loaded, so Stormcaller loads without it (the trinket items then do not exist).
 */
public final class SlotCompat {
    private SlotCompat() {}

    public static boolean isLoaded() {
        return Services.SLOTS.isLoaded();
    }

    /** Name of the slot mod for the log. */
    public static String modName() {
        return Services.SLOTS.modName();
    }

    /** Registers the rings, amulets and relics. Only call when {@link #isLoaded()}. */
    public static void registerItems() {
        SlotItems.register();
    }
}
