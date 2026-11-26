package com.sinksea.registry;

import com.sinksea.SinkSea;
import com.sinksea.world.ScorchedSite;
import com.sinksea.world.ScorchedSitePiece;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, SinkSea.MOD_ID);

    public static final DeferredRegister<StructurePieceType> PIECE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, SinkSea.MOD_ID);

    /** 退潮荒漠遗址的结构类型。 */
    public static final DeferredHolder<StructureType<?>, StructureType<ScorchedSite>> SCORCHED_SITE_TYPE =
            STRUCTURE_TYPES.register("scorched_site",
                    () -> (StructureType<ScorchedSite>) () -> ScorchedSite.CODEC);

    /** 对应生成片段类型。 */
    public static final DeferredHolder<StructurePieceType, StructurePieceType> SCORCHED_SITE_PIECE =
            PIECE_TYPES.register("scorched_site",
                    () -> (ctx, tag) -> new ScorchedSitePiece(ctx, tag));

    /** 沉沦海海底遗址（灯塔 / 水下森林）。 */
    public static final DeferredHolder<StructureType<?>, StructureType<com.sinksea.world.SinkSeaSite>> SINK_SEA_SITE_TYPE =
            STRUCTURE_TYPES.register("sink_sea_site",
                    () -> (StructureType<com.sinksea.world.SinkSeaSite>) () -> com.sinksea.world.SinkSeaSite.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> SINK_SEA_SITE_PIECE =
            PIECE_TYPES.register("sink_sea_site",
                    () -> (ctx, tag) -> new com.sinksea.world.SinkSeaSitePiece(ctx, tag));

    private ModStructures() {
    }
}
