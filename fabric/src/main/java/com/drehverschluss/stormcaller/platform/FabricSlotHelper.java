package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.compat.trinkets.TrinketsItemFactory;
import com.drehverschluss.stormcaller.platform.services.ISlotHelper;
import com.drehverschluss.stormcaller.trinket.StormcallerTrinkets;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.item.Item;

/**
 * Trinkets, the slot mod on Fabric (optional, like Curios API on NeoForge). This class has no Trinkets reference;
 * {@link TrinketsItemFactory} is only touched after {@link #isLoaded()}, so Stormcaller loads without Trinkets (the rings,
 * amulets and relics then do not exist).
 */
public class FabricSlotHelper implements ISlotHelper {
    private static final String TRINKETS = "trinkets";

    @Override
    public boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded(TRINKETS);
    }

    @Override
    public String modName() {
        return "Trinkets";
    }

    @Override
    public Item createItem(Item.Properties properties, StormcallerTrinkets.Def def) {
        return TrinketsItemFactory.create(properties, def);
    }
}
