package com.drehverschluss.stormcaller.compat.curios;

import com.drehverschluss.stormcaller.trinket.StormcallerTrinkets;
import net.minecraft.world.item.Item;

/**
 * Makes the Curios item of a trinket. Returns a plain {@link Item}, so callers never load {@link StormcallerCurioItem}
 * (and with it the Curios API) themselves. Only called with Curios installed.
 */
public final class CuriosItemFactory {
    private CuriosItemFactory() {}

    public static Item create(Item.Properties properties, StormcallerTrinkets.Def def) {
        return new StormcallerCurioItem(properties, def);
    }
}
