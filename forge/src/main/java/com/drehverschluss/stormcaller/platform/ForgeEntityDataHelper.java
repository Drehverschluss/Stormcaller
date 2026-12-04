package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.IEntityDataHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/** Forge keeps free NBT data on every entity ({@code getPersistentData}). */
public class ForgeEntityDataHelper implements IEntityDataHelper {
    @Override
    public CompoundTag persistentData(Entity entity) {
        return entity.getPersistentData();
    }
}
