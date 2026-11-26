package com.sinksea.world;

import com.sinksea.SinkSea;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

public final class SinkSeaBiomes {
    /** 沉沦海生物群系，定义在 data/sink_sea/worldgen/biome/sink_sea.json。 */
    public static final ResourceKey<Biome> SINK_SEA =
            ResourceKey.create(Registries.BIOME, SinkSea.id("sink_sea"));

    /**
     * 退潮荒漠：沉沦海正上方的地表群系，定义在 data/sink_sea/worldgen/biome/scorched_flats.json。
     * 目前没有植被与刷怪，将来要往沙漠加内容都挂在这个群系上。
     */
    public static final ResourceKey<Biome> SCORCHED_FLATS =
            ResourceKey.create(Registries.BIOME, SinkSea.id("scorched_flats"));

    private SinkSeaBiomes() {
    }
}
