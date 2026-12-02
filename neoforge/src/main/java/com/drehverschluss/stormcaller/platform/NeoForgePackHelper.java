package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.services.IPackHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/** Built-in packs through {@link AddPackFindersEvent}; pack id {@code mod/stormcaller:<path>}. */
public class NeoForgePackHelper implements IPackHelper {
    @Override
    public void registerBuiltinPack(String path, PackType type, Component title, boolean alwaysActive, boolean top) {
        NeoForgeMod.modBus().addListener(AddPackFindersEvent.class, event -> {
            if (event.getPackType() != type) {
                return;
            }
            event.addPackFinders(Stormcaller.id(path), type, title, PackSource.BUILT_IN, alwaysActive,
                    top ? Pack.Position.TOP : Pack.Position.BOTTOM);
        });
    }
}
