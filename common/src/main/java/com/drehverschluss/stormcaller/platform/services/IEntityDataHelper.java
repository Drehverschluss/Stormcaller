package com.drehverschluss.stormcaller.platform.services;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/** Extra data on entities. */
public interface IEntityDataHelper {
    /**
     * Free NBT data of an entity, saved with it and not copied on respawn. NeoForge: {@code getPersistentData()};
     * Fabric: a data attachment.
     */
    CompoundTag persistentData(Entity entity);
}
