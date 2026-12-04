package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.ISlotHelper;
import com.drehverschluss.stormcaller.trinket.StormcallerTrinkets;
import net.minecraft.world.item.Item;

/**
 * Trinkets, the slot mod on Fabric (optional, like Curios API on Forge). Until the Trinkets adapter exists (MB5) this
 * reports "not loaded": the rings, amulets and relics do not exist on Fabric yet, the same as on Forge without Curios.
 */
public class FabricSlotHelper implements ISlotHelper {
    @Override
    public boolean isLoaded() {
        return false;
    }

    @Override
    public String modName() {
        return "Trinkets";
    }

    @Override
    public Item createItem(Item.Properties properties, StormcallerTrinkets.Def def) {
        throw new UnsupportedOperationException("Stormcaller: rings, amulets and relics need the Trinkets adapter (MB5)");
    }
}
