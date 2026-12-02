package com.drehverschluss.stormcaller.platform.services;

import com.drehverschluss.stormcaller.trinket.StormcallerTrinkets;
import net.minecraft.world.item.Item;

/**
 * The accessory slot mod of the loader (NeoForge: Curios API, Fabric: Trinkets). Rings, amulets and relics only exist
 * with it.
 */
public interface ISlotHelper {
    /** The slot mod is installed. */
    boolean isLoaded();

    /** Name of the slot mod for the log, e.g. "Curios API". */
    String modName();

    /**
     * Creates the item of a ring, amulet or relic, attached to the slot mod. Only called when {@link #isLoaded()}.
     * The item is a {@link com.drehverschluss.stormcaller.compat.slots.StormcallerTrinketItem}.
     */
    Item createItem(Item.Properties properties, StormcallerTrinkets.Def def);
}
