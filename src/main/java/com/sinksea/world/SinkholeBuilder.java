package com.sinksea.world;

import com.sinksea.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * 塌陷入口（从地表直通海体的竖井）。
 *
 * <p>从 SinkSeaFeature 拆出，便于单独维护。</p>
 */
public final class SinkholeBuilder {
    private SinkholeBuilder() {
    }

    public static void place(WorldGenLevel level, long seed, int minX, int minZ,
                                BiomeSource source, Climate.Sampler sampler, int minBuildHeight) {
        int chunkX = minX >> 4;
        int chunkZ = minZ >> 4;
        if (!isSinkholeChunk(seed, chunkX, chunkZ)) {
            return;
        }
        BlockPos center = sinkholeCenter(seed, chunkX, chunkZ);
        int cx = center.getX();
        int cz = center.getZ();
        double mask = SinkSeaFeature.shoreMaskAt(source, sampler, seed, cx, cz);
        if (mask <= 0.01D) {
            return;
        }
        int terrainTop = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, cx, cz);
        SinkSeaShape.Column column = SinkSeaShape.column(seed, cx, cz, mask, terrainTop, minBuildHeight);
        if (!column.hasSea()) {
            return;
        }
        // WORLD_SURFACE 给的是「地表上方第一格空气」，盐壳要铺在它下面一格的地表上
        int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx, cz) - 1;
        int ceiling = column.ceilingY();
        if (surfaceY - ceiling < 10) {
            return;
        }

        BlockState sand = Blocks.SAND.defaultBlockState();
        BlockState sandstone = Blocks.SANDSTONE.defaultBlockState();

        // 1) 先把洞口周围整平：高出 rimY 的削掉、低于 rimY 的用沙石填平
        //    —— 这样既不会在坡面露出发掘通道，也能让盐盖与地面齐平
        double rimY = surfaceY;
        double levelR = 5.5D;
        int lr = (int) Math.ceil(levelR);
        for (int dx = -lr; dx <= lr; dx++) {
            for (int dz = -lr; dz <= lr; dz++) {
                int px = cx + dx;
                int pz = cz + dz;
                if (px < minX || px > minX + 15 || pz < minZ || pz > minZ + 15) {
                    continue;
                }
                if (Math.sqrt(dx * dx + dz * dz) > levelR) {
                    continue;
                }
                // 削平：洞口上方 4 格内的非空气块清掉
                for (int y = (int) rimY + 1; y <= (int) rimY + 4; y++) {
                    BlockPos pos = new BlockPos(px, y, pz);
                    BlockState current = level.getBlockState(pos);
                    if (!current.isAir() && !current.is(Blocks.WATER)) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
                // 补齐：地表以下 4 格内的空气填成沙/砂岩（坡面漏缝就是这里补上的）
                for (int y = (int) rimY; y >= (int) rimY - 4; y--) {
                    BlockPos pos = new BlockPos(px, y, pz);
                    if (level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, (y >= (int) rimY - 1) ? sand : sandstone, 2);
                    }
                }
            }
        }

        // 2) 漏斗竖井：从 rimY-1 往下挖到空腔顶（打穿顶盖），井底 1.5 → 井口 3.0
        int span = Math.max(1, (int) rimY - ceiling);
        for (int y = ceiling - 3; y <= (int) rimY - 1; y++) {   // 多挖 3 格，保证打通到空腔
            double t = (double) (y - ceiling) / span;
            double r = 3.0D;   // 等半径直筒：盐盖下面整片全空，四角也不会留台阶
            int ri = (int) Math.ceil(r);
            for (int dx = -ri; dx <= ri; dx++) {
                for (int dz = -ri; dz <= ri; dz++) {
                    int px = cx + dx;
                    int pz = cz + dz;
                    if (px < minX || px > minX + 15 || pz < minZ || pz > minZ + 15) {
                        continue;
                    }
                    if (Math.sqrt(dx * dx + dz * dz) > r) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(px, y, pz);
                    BlockState current = level.getBlockState(pos);
                    if (current.is(Blocks.WATER) || current.isAir()) {
                        continue; // 不挖水，也不重复挖空气
                    }
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        // 4) 伪装：洞口只铺「流沙」（沙色，远看就是普通沙地），不放任何盐壳
        BlockState quicksand = ModBlocks.QUICKSAND.get().defaultBlockState();
        double rHole = 3.0D;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > rHole) {
                    continue;
                }
                int px = cx + dx;
                int pz = cz + dz;
                if (px < minX || px > minX + 15 || pz < minZ || pz > minZ + 15) {
                    continue;
                }
                BlockPos topPos = new BlockPos(px, (int) rimY, pz);
                BlockState current = level.getBlockState(topPos);
                if (current.is(Blocks.WATER)) {
                    continue;
                }
                // 洞口：流沙盖住，与地面齐平、不多出半格
                level.setBlock(topPos, quicksand, 2);
            }
        }
    }

    /** 该区块是否生成塌陷盐壳入口（指令也用它定位）。 */
    public static boolean isSinkholeChunk(long seed, int chunkX, int chunkZ) {
        // 约每 100 个区块一处（原 4% 的一半）
        return SinkSeaShape.random01(seed ^ 0x5EED_9C00L, chunkX, chunkZ) <= 0.04D;
    }

    /** 塌陷入口的中心坐标（只看 XZ）。 */
    public static BlockPos sinkholeCenter(long seed, int chunkX, int chunkZ) {
        int bx = chunkX << 4;
        int bz = chunkZ << 4;
        int cx = bx + 5 + (int) Math.round(SinkSeaShape.random01(seed ^ 0x5EED_9C01L, chunkX, chunkZ) * 6.0D);
        int cz = bz + 5 + (int) Math.round(SinkSeaShape.random01(seed ^ 0x5EED_9C02L, chunkX, chunkZ) * 6.0D);
        return new BlockPos(cx, 0, cz);
    }

    /** 画一圈半径 radius 的环（厚度 1）。 */
}
