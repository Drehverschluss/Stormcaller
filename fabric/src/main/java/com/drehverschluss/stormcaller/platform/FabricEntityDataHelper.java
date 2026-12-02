package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.services.IEntityDataHelper;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/**
 * A free NBT compound per entity as a Fabric data attachment ({@code stormcaller:persistent_data}), saved with the
 * entity, in place of NeoForge's {@code getPersistentData()}.
 */
public class FabricEntityDataHelper implements IEntityDataHelper {
    private static final AttachmentType<CompoundTag> PERSISTENT_DATA = AttachmentRegistry.create(Stormcaller.id("persistent_data"),
            builder -> builder.persistent(CompoundTag.CODEC).initializer(CompoundTag::new));

    @Override
    public CompoundTag persistentData(Entity entity) {
        return ((AttachmentTarget) entity).getAttachedOrCreate(PERSISTENT_DATA);
    }
}
