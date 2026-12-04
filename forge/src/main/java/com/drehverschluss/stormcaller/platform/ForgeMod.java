package com.drehverschluss.stormcaller.platform;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;

/** Mod event bus and container of Stormcaller, set first thing in the mod constructor, for the Forge services. */
public final class ForgeMod {
    private static IEventBus modBus;
    private static ModContainer container;

    private ForgeMod() {}

    public static void init(IEventBus bus, ModContainer modContainer) {
        modBus = bus;
        container = modContainer;
    }

    static IEventBus modBus() {
        if (modBus == null) {
            throw new IllegalStateException("Stormcaller: mod event bus used before the mod constructor");
        }
        return modBus;
    }

    static ModContainer container() {
        if (container == null) {
            throw new IllegalStateException("Stormcaller: mod container used before the mod constructor");
        }
        return container;
    }
}
