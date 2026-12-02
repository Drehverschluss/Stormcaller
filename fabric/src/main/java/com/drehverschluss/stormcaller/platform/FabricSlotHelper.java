package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.ISlotHelper;
import com.drehverschluss.stormcaller.trinket.StormcallerTrinkets;
import net.minecraft.world.item.Item;

/**
 * Trinkets, the slot mod on Fabric. Not connected yet (ML5): until then this reports "not installed", so the rings,
 * amulets and relics do not exist on Fabric (like on NeoForge without Curios API).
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
        throw new UnsupportedOperationException("Stormcaller: Trinkets support follows later");
    }
}
