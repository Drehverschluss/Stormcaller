package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.IEntityDataHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/** NeoForge keeps a free NBT compound on every entity ({@code IEntityExtension#getPersistentData}). */
public class NeoForgeEntityDataHelper implements IEntityDataHelper {
    @Override
    public CompoundTag persistentData(Entity entity) {
        return entity.getPersistentData();
    }
}
