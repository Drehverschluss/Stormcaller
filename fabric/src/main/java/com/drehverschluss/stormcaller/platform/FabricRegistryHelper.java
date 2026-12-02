package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.attribute.StormcallerAttributes;
import com.drehverschluss.stormcaller.platform.services.IRegistryHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;

/**
 * Fabric registers right away: the registries are open during mod init (Fabric API freezes them afterwards).
 * {@link #onRegister} therefore runs its action at once; the order of the calls in {@code Stormcaller.init()} is the
 * order of registration.
 * <p>
 * Player attributes: vanilla builds the default attributes of all entity types ({@code DefaultAttributes}) during the
 * bootstrap, before any mod init runs. {@code mixin.fabric.PlayerAttributesMixin} therefore adds them at the end of
 * {@code Player#createAttributes()} and starts {@link StormcallerAttributes} there itself (the same way Spell Power
 * registers its attributes during the bootstrap on Fabric).
 */
public class FabricRegistryHelper implements IRegistryHelper {
    private static final List<Holder<Attribute>> PLAYER_ATTRIBUTES = new ArrayList<>();

    @Override
    @SuppressWarnings("unchecked")
    public <T> Holder<T> register(ResourceKey<? extends Registry<T>> registry, ResourceLocation id, Supplier<? extends T> factory) {
        Registry<T> target = (Registry<T>) BuiltInRegistries.REGISTRY.get(registry.location());
        if (target == null) {
            throw new IllegalArgumentException("Stormcaller: unknown registry " + registry.location());
        }
        return Registry.registerForHolder(target, id, factory.get());
    }

    @Override
    public void onRegister(ResourceKey<? extends Registry<?>> registry, Runnable action) {
        action.run();
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return FabricItemGroup.builder();
    }

    @Override
    public void addPlayerAttribute(Holder<Attribute> attribute) {
        synchronized (PLAYER_ATTRIBUTES) {
            if (!PLAYER_ATTRIBUTES.contains(attribute)) {
                PLAYER_ATTRIBUTES.add(attribute);
            }
        }
    }

    /**
     * Called by {@code PlayerAttributesMixin} at the end of {@code Player#createAttributes()}: makes sure the attributes
     * of Stormcaller exist and gives every player them (default value of the attribute).
     */
    public static void addPlayerAttributes(AttributeSupplier.Builder builder) {
        StormcallerAttributes.register();
        synchronized (PLAYER_ATTRIBUTES) {
            for (Holder<Attribute> attribute : PLAYER_ATTRIBUTES) {
                builder.add(attribute);
            }
        }
    }
}
