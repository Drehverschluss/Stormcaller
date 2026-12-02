package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.services.IEntityDataHelper;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/**
 * A free NBT compound per entity as a Fabric data attachment ({@code stormcaller:persistent_data}), with the rules of
 * NeoForge's {@code getPersistentData()}:
 * <ul>
 *     <li>Saved and loaded with the entity (NeoForge: {@code NeoForgeData} in the entity NBT, Fabric: in
 *     {@code fabric:attachments}).</li>
 *     <li>An entity that changes the dimension (a new entity from the old one's NBT) keeps it: NeoForge copies it with the
 *     NBT, Fabric API moves all attachments over.</li>
 *     <li>A player who changes the dimension stays the same object and keeps it.</li>
 *     <li>A new player object after death or after leaving the End (respawn) only keeps the sub tag
 *     {@code PlayerPersisted} ({@code ServerPlayer#restoreFrom} on NeoForge, in both cases). Fabric API copies all
 *     attachments when leaving the End and none after a death; {@link #restoreFrom} sets the NeoForge result afterwards.</li>
 * </ul>
 */
public class FabricEntityDataHelper implements IEntityDataHelper {
    /** NeoForge's {@code Player.PERSISTED_NBT_TAG}. */
    private static final String PLAYER_PERSISTED = "PlayerPersisted";

    private static final AttachmentType<CompoundTag> PERSISTENT_DATA = AttachmentRegistry.create(Stormcaller.id("persistent_data"),
            builder -> builder.persistent(CompoundTag.CODEC).initializer(CompoundTag::new));

    static {
        // after Fabric API's own copy of the attachments (default phase)
        ServerPlayerEvents.AFTER_RESPAWN.addPhaseOrdering(Event.DEFAULT_PHASE, FabricEventsHelper.LATE);
        ServerPlayerEvents.AFTER_RESPAWN.register(FabricEventsHelper.LATE, (oldPlayer, newPlayer, alive) -> restoreFrom(oldPlayer, newPlayer));
    }

    @Override
    public CompoundTag persistentData(Entity entity) {
        return ((AttachmentTarget) entity).getAttachedOrCreate(PERSISTENT_DATA);
    }

    private static void restoreFrom(Entity oldPlayer, Entity newPlayer) {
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
