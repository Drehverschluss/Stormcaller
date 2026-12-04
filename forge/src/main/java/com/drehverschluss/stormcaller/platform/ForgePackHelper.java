package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.services.IPackHelper;
import java.nio.file.Path;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;

/**
 * Built-in packs through {@link AddPackFindersEvent} and {@link Pack#readMetaAndCreate}. The pack ids are the ones of
 * 0.4.1+1.20.1, so worlds keep their pack selection.
 */
public class ForgePackHelper implements IPackHelper {
    /** Pack ids that are not {@code mod/stormcaller:<path>}. */
    private static final Map<String, String> IDS = Map.of(
            "resourcepacks/skill_tree", "builtin/" + Stormcaller.MODID + "_skill_tab");

    @Override
    public void registerBuiltinPack(String path, PackType type, Component title, boolean alwaysActive, boolean top) {
        String id = IDS.getOrDefault(path, "mod/" + Stormcaller.MODID + ":" + path);
        ForgeMod.modBus().addListener(EventPriority.NORMAL, false, AddPackFindersEvent.class, event -> {
            if (event.getPackType() != type) {
                return;
            }
            Path root = ModList.get().getModFileById(Stormcaller.MODID).getFile().findResource(path);
            event.addRepositorySource(consumer -> {
                Pack pack = Pack.readMetaAndCreate(id, title, alwaysActive,
                        name -> new PathPackResources(name, root, true), type, top ? Pack.Position.TOP : Pack.Position.BOTTOM,
                        PackSource.BUILT_IN);
                if (pack != null) {
                    consumer.accept(pack);
                }
            });
        });
    }
}
