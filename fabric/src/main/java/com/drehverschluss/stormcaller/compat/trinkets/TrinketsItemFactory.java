package com.drehverschluss.stormcaller.compat.trinkets;

import com.drehverschluss.stormcaller.trinket.StormcallerTrinkets;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.world.item.Item;

/**
 * Makes the Trinkets item of a ring, amulet or relic and registers it as its own trinket. Returns a plain {@link Item}, so
 * callers never load the Trinkets classes themselves. Only called with Trinkets installed.
 */
public final class TrinketsItemFactory {
    private TrinketsItemFactory() {}

    public static Item create(Item.Properties properties, StormcallerTrinkets.Def def) {
        StormcallerTrinketsItem item = new StormcallerTrinketsItem(properties, def);
        TrinketsApi.registerTrinket(item, item);
        return item;
    }
}
