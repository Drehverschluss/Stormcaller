package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.services.IConfigHelper;
import com.drehverschluss.stormcaller.platform.services.IEntityDataHelper;
import com.drehverschluss.stormcaller.platform.services.IEventsHelper;
import com.drehverschluss.stormcaller.platform.services.INetworkHelper;
import com.drehverschluss.stormcaller.platform.services.IPackHelper;
import com.drehverschluss.stormcaller.platform.services.IPlatformHelper;
import com.drehverschluss.stormcaller.platform.services.IRegistryHelper;
import com.drehverschluss.stormcaller.platform.services.ISlotHelper;

import java.util.ServiceLoader;

/**
 * The loader specific parts of Stormcaller, behind small interfaces (MultiLoader template pattern). Every loader module
 * ships one implementation per interface and lists it in {@code META-INF/services/<interface>}; Java's
 * {@link ServiceLoader} finds it. Common code only talks to these fields, never to NeoForge or Fabric classes.
 * <p>
 * The client service lives in {@link ClientServices}, so a dedicated server never loads it.
 */
public final class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);
    public static final IConfigHelper CONFIG = load(IConfigHelper.class);
    public static final IRegistryHelper REGISTRY = load(IRegistryHelper.class);
    public static final INetworkHelper NETWORK = load(INetworkHelper.class);
    public static final IEventsHelper EVENTS = load(IEventsHelper.class);
    public static final IEntityDataHelper ENTITY_DATA = load(IEntityDataHelper.class);
    public static final IPackHelper PACKS = load(IPackHelper.class);
    public static final ISlotHelper SLOTS = load(ISlotHelper.class);

    private Services() {}

    /** Loads the one implementation of a service the current loader module provides. */
    public static <T> T load(Class<T> clazz) {
        T service = ServiceLoader.load(clazz)
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        Stormcaller.LOGGER.debug("Loaded {} for service {}", service, clazz);
        return service;
    }
}
