package com.drehverschluss.stormcaller;

import com.drehverschluss.stormcaller.client.ConfigClient;
import com.drehverschluss.stormcaller.client.OriginalArmorPack;
import com.drehverschluss.stormcaller.client.StormcallerArmorRenderers;
import com.drehverschluss.stormcaller.compat.WizardsTierOne;
import com.drehverschluss.stormcaller.compat.skilltree.SkillTab;
import com.drehverschluss.stormcaller.compat.skilltree.client.ClassLockClient;
import com.drehverschluss.stormcaller.compat.skilltree.client.SkillTreeClient;
import com.drehverschluss.stormcaller.fx.client.FxClient;
import com.drehverschluss.stormcaller.fx.client.ShieldAura;
import com.drehverschluss.stormcaller.fx.client.ShockAura;
import com.drehverschluss.stormcaller.fx.client.ShockTooltips;
import com.drehverschluss.stormcaller.platform.ClientServices;

/**
 * Common client entry of Stormcaller. Never loaded on dedicated servers. The loader module calls {@link #init()} from
 * its client part and {@link #setup()} / {@link #setupMainThread()} at client setup; entity renderers, the Stormbringer
 * Staff model and the HUD icon of Stored Charge are registered there directly.
 */
public final class StormcallerClient {
    private StormcallerClient() {}

    public static void init() {
        // client.json, the server values of a remote server, chat line for broken config files
        ConfigClient.init();
        // Wizards tier 1: write again if the server values changed without a server start, e.g. the values a remote
        // server sent (server tick: Stormcaller)
        ClientServices.CLIENT.onClientTickEnd(WizardsTierOne::onTick);
        // the robe look of 0.1/0.2 as a built-in resource pack, off by default
        OriginalArmorPack.register();
        ShockTooltips.register();
        FxClient.init();
        ShieldAura.register();
        ClassLockClient.init();
        if (SkillTab.enabled()) {
            SkillTreeClient.init();
        }
    }

    /** Client setup (any thread). */
    public static void setup() {
        StormcallerArmorRenderers.register();
    }

    /** Client setup, on the main thread: Spell Engine keeps these in plain maps. */
    public static void setupMainThread() {
        ShockAura.register();
    }
}
