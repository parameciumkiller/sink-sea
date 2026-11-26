package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * 沉沦海考古点（可疑沙 + 板条箱）。
 *
 * <p>从 SinkSeaFeature 拆出，便于单独维护。</p>
 */
public final class DigSiteBuilder {
private static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> DIG_LOOT =
            net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
                    SinkSea.id("archaeology/underwater_dig"));

    private DigSiteBuilder() {
    }

    public static void place(WorldGenLevel level, long seed, int minX, int minZ,
                              BiomeSource source, Climate.Sampler sampler, int minBuildHeight) {
        int chunkX = minX >> 4;
        int chunkZ = minZ >> 4;
        if (!isDigSiteChunk(seed, chunkX, chunkZ)) {
            return;
        }
        BlockPos centerPos = digSiteCenter(seed, chunkX, chunkZ);
        int cx = centerPos.getX();
        int cz = centerPos.getZ();
        double mask = SinkSeaFeature.shoreMaskAt(source, sampler, seed, cx, cz);
        if (mask <= 0.01D) {
            return;
        }
        int terrainTop = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, cx, cz);
        SinkSeaShape.Column column = SinkSeaShape.column(seed, cx, cz, mask, terrainTop, minBuildHeight);
        if (!column.hasSea() || column.waterDepth() < 6) {
            return;
        }
        int bedY = column.waterBottom() - 1;   // 海床表面

        BlockState sinkstone = ModBlocks.SINKSTONE.get().defaultBlockState();
        BlockState sinkSand = ModBlocks.SINK_SAND.get().defaultBlockState();
        BlockState shellSand = ModBlocks.SHELL_SAND.get().defaultBlockState();
        BlockState pillar = ModBlocks.BROKEN_PILLAR.get().defaultBlockState();
        BlockState suspicious = Blocks.SUSPICIOUS_SAND.defaultBlockState();

        // 1) 路标：8 处石头堆，1–2 格高（少数 3 格），像被冲散的界石
        BlockState[] markerBlocks = {sinkstone, Blocks.STONE.defaultBlockState(),
                ModBlocks.BROKEN_PILLAR.get().defaultBlockState(), Blocks.GRAVEL.defaultBlockState(),
                sinkSand, shellSand};
        for (int i = 0; i < 8; i++) {
            double a = SinkSeaShape.random01(seed ^ 0x5EED_8A10L, cx + i, cz) * Math.PI * 2.0D;
            double r = 2.5D + SinkSeaShape.random01(seed ^ 0x5EED_8A11L, cx, cz + i) * 3.5D;
            int px = cx + (int) Math.round(Math.cos(a) * r);
            int pz = cz + (int) Math.round(Math.sin(a) * r);
            if (px < minX || px > minX + 15 || pz < minZ || pz > minZ + 15) {
                continue;
            }
            int height = 1 + (SinkSeaShape.random01(seed ^ 0x5EED_8A13L, px, pz) > 0.45D ? 1 : 0);
            if (SinkSeaShape.random01(seed ^ 0x5EED_8A14L, px, pz) > 0.92D) {
                height = 3;
            }
            BlockState pick = markerBlocks[(int) Math.floor(
                    SinkSeaShape.random01(seed ^ 0x5EED_8A12L, px, pz) * markerBlocks.length)];
            for (int h = 1; h <= height; h++) {
                BlockPos pos = new BlockPos(px, bedY + h, pz);
                if (!level.getBlockState(pos).is(Blocks.WATER)) {
                    break;
                }
                level.setBlock(pos, h == height && height >= 2 ? pillar : pick, 2);
            }
        }

        // 2) 埋在地下的可疑沙子：替换海床表面以下的方块（3×3 十字，两层深）
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                    continue;
                }
                for (int dy = 1; dy <= 2; dy++) {
                    int px = cx + dx;
                    int pz = cz + dz;
                    if (px < minX || px > minX + 15 || pz < minZ || pz > minZ + 15) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(px, bedY - dy + 1, pz);
                    level.setBlock(pos, suspicious, 2);
                    if (level.getBlockEntity(pos)
                            instanceof net.minecraft.world.level.block.entity.BrushableBlockEntity brushable) {
                        brushable.setLootTable(DIG_LOOT, level.getRandom().nextLong());
                    }
                }
            }
        }

        // 3) 1–2 个板条箱，放在海床上
        int crates = 1 + (SinkSeaShape.random01(seed ^ 0x5EED_8A20L, chunkX, chunkZ) > 0.5D ? 1 : 0);
        for (int i = 0; i < crates; i++) {
            double a = SinkSeaShape.random01(seed ^ 0x5EED_8A21L, cx + i, cz) * Math.PI * 2.0D;
            int px = cx + (int) Math.round(Math.cos(a) * 2.0D);
            int pz = cz + (int) Math.round(Math.sin(a) * 2.0D);
            if (px < minX || px > minX + 15 || pz < minZ || pz > minZ + 15) {
                continue;
            }
            BlockPos pos = new BlockPos(px, bedY + 1, pz);
            if (!level.getBlockState(pos).is(Blocks.WATER)) {
                continue;
            }
            level.setBlock(pos, ModBlocks.CRATE.get().defaultBlockState(), 2);
            if (level.getBlockEntity(pos) instanceof com.sinksea.block.CrateBlockEntity crate) {
                net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(
                        seed ^ (long) px * 341873128712L ^ (long) pz * 132897987541L);
                for (ItemStack stack : CrateLoot.roll(level.getLevel().getServer(), random, CrateLoot.Kind.GROUND)) {
                    crate.insert(stack);
                }
            }
        }
    }

    /** 该区块是否生成考古遗迹（指令也用它来定位）。 */
    public static boolean isDigSiteChunk(long seed, int chunkX, int chunkZ) {
        // 约每 60 个区块一处（原 1/20 的 1/3）
        return SinkSeaShape.random01(seed ^ 0x5EED_8A00L, chunkX, chunkZ) <= 0.0167D;
    }

    /** 考古遗迹的中心坐标（只看 XZ）。 */
    public static BlockPos digSiteCenter(long seed, int chunkX, int chunkZ) {
        int bx = chunkX << 4;
        int bz = chunkZ << 4;
        int cx = bx + 4 + (int) Math.round(SinkSeaShape.random01(seed ^ 0x5EED_8A01L, chunkX, chunkZ) * 8.0D);
        int cz = bz + 4 + (int) Math.round(SinkSeaShape.random01(seed ^ 0x5EED_8A02L, chunkX, chunkZ) * 8.0D);
        return new BlockPos(cx, 0, cz);
    }

    /** 塌陷盐壳入口：每区块 4% 概率，在「下方有沉沦海」的沙漠地表开口。 */
}
