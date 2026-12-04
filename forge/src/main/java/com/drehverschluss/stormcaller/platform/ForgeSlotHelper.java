package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.compat.curios.CuriosItemFactory;
import com.drehverschluss.stormcaller.platform.services.ISlotHelper;
import com.drehverschluss.stormcaller.trinket.StormcallerTrinkets;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;

/**
 * Curios API. This class has no Curios reference; {@link CuriosItemFactory} is only touched after {@link #isLoaded()},
 * so Stormcaller loads without Curios (the trinket items then do not exist).
 */
public class ForgeSlotHelper implements ISlotHelper {
    private static final String CURIOS = "curios";

    @Override
    public boolean isLoaded() {
        return ModList.get().isLoaded(CURIOS);
    }

    @Override
    public String modName() {
        return "Curios API";
    }

    @Override
    public Item createItem(Item.Properties properties, StormcallerTrinkets.Def def) {
        return CuriosItemFactory.create(properties, def);
    }
}
