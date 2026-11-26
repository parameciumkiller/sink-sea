package com.sinksea.world;

import com.sinksea.SinkSea;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, SinkSea.MOD_ID);

    /** 沉沦海：一片连续的海，埋在沙漠之下。 */
    public static final DeferredHolder<Feature<?>, SinkSeaFeature> SINK_SEA =
            FEATURES.register("sink_sea", SinkSeaFeature::new);

    private ModFeatures() {
    }
}
