package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.services.IEntityDataHelper;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * A free NBT compound per entity as a Fabric data attachment ({@code stormcaller:persistent_data}), with the rules of
 * Forge 1.20.1's {@code getPersistentData()} (read from the patched Forge 47.4.28 classes):
 * <ul>
 *     <li>Saved and loaded with the entity (Forge: {@code ForgeData} in the entity NBT, Fabric: in
 *     {@code fabric:attachments}).</li>
 *     <li>An entity that changes the dimension (a new entity, {@code Entity#restoreFrom}) keeps it: Forge copies it with the
 *     NBT, Fabric API moves all attachments over ({@code ServerEntityWorldChangeEvents.AFTER_ENTITY_CHANGE_WORLD}).</li>
 *     <li>A player who changes the dimension stays the same object and keeps it.</li>
 *     <li>A new player object after death or after leaving the End ({@code ServerPlayer#restoreFrom}) only keeps the sub
 *     tag {@code PlayerPersisted}, in both cases. Fabric API copies all attachments when leaving the End and, without
 *     {@code copyOnDeath}, none after a death; {@link #restoreFrom} sets the Forge result afterwards.</li>
 *     <li>A mob converted into another (zombie villager, ...) starts empty on both loaders (Forge copies nothing, Fabric
 *     API only {@code copyOnDeath} attachments).</li>
 * </ul>
 */
public class FabricEntityDataHelper implements IEntityDataHelper {
    /** Forge's {@code Player.PERSISTED_NBT_TAG}. */
    private static final String PLAYER_PERSISTED = "PlayerPersisted";

    private static final AttachmentType<CompoundTag> PERSISTENT_DATA = AttachmentRegistry.<CompoundTag>builder()
            .persistent(CompoundTag.CODEC)
            .initializer(CompoundTag::new)
            .buildAndRegister(Stormcaller.id("persistent_data"));

    static {
        // after Fabric API's own copy of the attachments (default phase), inside ServerPlayer#restoreFrom like on Forge
        ServerPlayerEvents.COPY_FROM.addPhaseOrdering(Event.DEFAULT_PHASE, FabricEventsHelper.LATE);
        ServerPlayerEvents.COPY_FROM.register(FabricEventsHelper.LATE, (oldPlayer, newPlayer, alive) -> restoreFrom(oldPlayer, newPlayer));
    }

    @Override
    public CompoundTag persistentData(Entity entity) {
        return ((AttachmentTarget) entity).getAttachedOrCreate(PERSISTENT_DATA);
    }

    private static void restoreFrom(ServerPlayer oldPlayer, ServerPlayer newPlayer) {
        CompoundTag old = ((AttachmentTarget) oldPlayer).getAttached(PERSISTENT_DATA);
        if (old != null && old.contains(PLAYER_PERSISTED)) {
            CompoundTag kept = new CompoundTag();
            kept.put(PLAYER_PERSISTED, old.get(PLAYER_PERSISTED));
            ((AttachmentTarget) newPlayer).setAttached(PERSISTENT_DATA, kept);
        } else {
            ((AttachmentTarget) newPlayer).removeAttached(PERSISTENT_DATA);
        }
    }
}
