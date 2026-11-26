package com.sinksea.registry;

import com.sinksea.SinkSea;
import com.sinksea.effect.PlummetEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, SinkSea.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> PLUMMET =
            MOB_EFFECTS.register("plummet", PlummetEffect::new);

    private ModEffects() {
    }
}
