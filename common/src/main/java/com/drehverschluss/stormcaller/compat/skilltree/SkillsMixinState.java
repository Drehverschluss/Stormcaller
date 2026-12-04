package com.drehverschluss.stormcaller.compat.skilltree;

import java.util.Set;

/**
 * Which mixins of {@code stormcaller.skills.mixins.json} were really applied. The mixin plugin of the loader module
 * ({@code mixin.skills.SkillsMixinPlugin}, one per loader because it asks the loader whether Pufferfish's Skills is
 * installed) sets a system property for every applied mixin; the Class Skills branch is only added if all loading hooks
 * are there ({@link #hooksReady()}).
 */
public final class SkillsMixinState {
    /**
     * System property prefix, followed by the simple class name of the mixin. System properties because the plugin may
     * live in another class loader than the game code that asks. A compile-time constant: the plugin does not load
     * this class.
     */
    public static final String APPLIED = "stormcaller.skills.mixin.applied.";
    private static final Set<String> HOOKS = Set.of("ConfigReaderMixin", "PackConfigReaderAccessor", "SkillsModMixin");

    private SkillsMixinState() {}

    /** All mixins of the loading hook (Class Skills branch) are applied. */
    public static boolean hooksReady() {
        return HOOKS.stream().allMatch(name -> Boolean.getBoolean(APPLIED + name));
    }
}
