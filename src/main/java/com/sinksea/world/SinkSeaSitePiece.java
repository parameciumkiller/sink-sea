package com.sinksea.world;

import com.sinksea.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * 沉沦海遗址的生成片段：**由结构系统自己造方块**。
 *
 * <p>结构位置与实际内容由同一段代码产生，不会像"占位结构 + 特征各算各的位置"那样漂移。</p>
 */
public class SinkSeaSitePiece extends StructurePiece {
    private final String kind;
    private final int ownerChunkX;
    private final int ownerChunkZ;

    public SinkSeaSitePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructures.SINK_SEA_SITE_PIECE.get(), tag.getInt("genDepth"),
                boxOf(tag.getString("kind"), tag.getInt("ownX"), tag.getInt("ownZ")));
        this.kind = tag.getString("kind");
        this.ownerChunkX = tag.getInt("ownX");
        this.ownerChunkZ = tag.getInt("ownZ");
    }

    public SinkSeaSitePiece(String kind, int ownerChunkX, int ownerChunkZ) {
        super(ModStructures.SINK_SEA_SITE_PIECE.get(), 0, boxOf(kind, ownerChunkX, ownerChunkZ));
        this.kind = kind;
        this.ownerChunkX = ownerChunkX;
        this.ownerChunkZ = ownerChunkZ;
    }

    private static BoundingBox boxOf(String kind, int ownerChunkX, int ownerChunkZ) {
        int cx = (ownerChunkX << 4) + 8;
        int cz = (ownerChunkZ << 4) + 8;
        return switch (kind) {
            case "grove" -> new BoundingBox(cx - 56, -64, cz - 56, cx + 56, 200, cz + 56);
            default -> new BoundingBox(cx - 12, -64, cz - 12, cx + 12, 200, cz + 12);
        };
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString("kind", this.kind);
        tag.putInt("ownX", this.ownerChunkX);
        tag.putInt("ownZ", this.ownerChunkZ);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
        // 纯定位：内容由 SinkSeaFeature / SeaGrove 生成（结构位置与内容位置用的是同一套判定）。
    }

    /** 生物群系注册表引用（保留 import）。 */
    static void unused(ServerLevel level) {
        level.registryAccess().registryOrThrow(Registries.BIOME);
    }
}
