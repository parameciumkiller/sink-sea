package com.sinksea.world;

import com.sinksea.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * 晶体洞（方解石 → 沉海岩 → 月华晶石 的分层球洞）。
 *
 * <p>从 SinkSeaFeature 拆出，便于单独维护。</p>
 */
public final class GeodeBuilder {
    private GeodeBuilder() {
    }

    public static void place(WorldGenLevel level, long seed, int minX, int minZ, int minBuildHeight,
                             BiomeSource source, Climate.Sampler sampler) {
        int chunkX = minX >> 4;
        int chunkZ = minZ >> 4;
        for (int dcx = -1; dcx <= 1; dcx++) {
            for (int dcz = -1; dcz <= 1; dcz++) {
                int ownerX = chunkX + dcx;
                int ownerZ = chunkZ + dcz;
                if (!isGeodeChunk(seed, ownerX, ownerZ)) {
                    continue;
                }
                placeGeodePart(level, seed, minX, minZ, minBuildHeight, source, sampler, ownerX, ownerZ);
            }
        }
    }

    /** 补全「洞主区块 (ownerX, ownerZ)」里那颗晶体洞落在当前区块内的部分。 */
    private static void placeGeodePart(WorldGenLevel level, long seed, int minX, int minZ, int minBuildHeight,
                                BiomeSource source, Climate.Sampler sampler, int chunkX, int chunkZ) {
        BlockState shell = ModBlocks.SINKSTONE.get().defaultBlockState();
        BlockState abyssStone = ModBlocks.ABYSS_STONE.get().defaultBlockState();
        BlockState prismBed = ModBlocks.PRISM_BED.get().defaultBlockState();
        BlockState prism = ModBlocks.SEA_PRISM.get().defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        int ownerMinX = chunkX << 4;
        int ownerMinZ = chunkZ << 4;
        int centerX = ownerMinX + 4 + (int) Math.round(SinkSeaShape.random01(seed ^ 0x5EED_6E01L, chunkX, chunkZ) * 8.0D);
        int centerZ = ownerMinZ + 4 + (int) Math.round(SinkSeaShape.random01(seed ^ 0x5EED_6E02L, chunkX, chunkZ) * 8.0D);
        int radius = 5 + (int) Math.round(SinkSeaShape.random01(seed ^ 0x5EED_6E03L, chunkX, chunkZ) * 3.0D);

        // 开口方向：随机一个对角方向（8 选 1），所以是"敲掉一个角"
        int axisIndex = (int) Math.floor(SinkSeaShape.random01(seed ^ 0x5EED_6E04L, chunkX, chunkZ) * 8.0D);
        double norm = 1.0D / Math.sqrt(3.0D);
        double ax = ((axisIndex & 1) == 0 ? 1.0D : -1.0D) * norm;
        double ay = ((axisIndex & 2) == 0 ? 1.0D : -1.0D) * norm;
        double az = ((axisIndex & 4) == 0 ? 1.0D : -1.0D) * norm;

        double mask = SinkSeaFeature.shoreMaskAt(source, sampler, seed, centerX, centerZ);
        if (mask <= 0.01D) {
            return;
        }
        int terrainTop = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, centerX, centerZ);
        SinkSeaShape.Column column = SinkSeaShape.column(seed, centerX, centerZ, mask, terrainTop, minBuildHeight);
        if (!column.hasSea()) {
            return;
        }
        int depth = column.waterDepth();
        if (depth < radius * 2 + 6) {
            return; // 水太浅放不下悬浮的晶体洞
        }
        // 悬浮在水柱中间：上下都不贴海床/水面
        int centerY = column.waterBottom() + depth / 2;

        int x0 = Math.max(minX, centerX - radius - 3);
        int x1 = Math.min(minX + 15, centerX + radius + 3);
        int z0 = Math.max(minZ, centerZ - radius - 3);
        int z1 = Math.min(minZ + 15, centerZ + radius + 3);
        int y0 = Math.max(minBuildHeight + 1, centerY - radius - 3);
        int y1 = Math.min(level.getMaxBuildHeight() - 2, centerY + radius + 3);
        if (x0 > x1 || z0 > z1) {
            return;
        }

        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = y0; y <= y1; y++) {
                    double dx = x - centerX;
                    double dy = y - centerY;
                    double dz = z - centerZ;
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    double wobble = (SinkSeaShape.noise(seed ^ 0x5EED_6E20L,
                            x + y * 0.8D, z - y * 0.6D, 1.0D / 14.0D) - 0.5D) * 1.6D;
                    double rr = radius + wobble;
                    double t = dist / rr;
                    if (t > 1.0D) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState current = level.getBlockState(pos);
                    if (!isGeodeReplaceable(current)) {
                        continue;
                    }
                    // 1/8 开口：沿对角轴 45° 的圆锥，把那一角整个切掉（留水）
                    double dot = dist > 0.001D ? (dx * ax + dy * ay + dz * az) / dist : 0.0D;
                    if (dot > 0.72D && t > 0.40D) {
                        continue;
                    }
                    if (t > 0.84D) {
                        // 最外层：方解石壳，外表按噪声嵌入海晶灯（发光点）
                        double lanternNoise = SinkSeaShape.random01(seed ^ 0x5EED_6E50L, x * 7 + z * 13, y * 11 + x);
                        if (t > 0.90D && lanternNoise > 0.70D) {
                            level.setBlock(pos, seaLantern, 2);
                        } else {
                            level.setBlock(pos, calcite, 2);
                        }
                    } else if (t > 0.62D) {
                        // 内壁：深渊岩（深蓝），与外部暖砂石灰形成冷暖对比
                        level.setBlock(pos, abyssStone, 2);
                    } else if (!current.is(Blocks.WATER)) {
                        // 空心：原来是水就保持水，是岩石就挖空
                        level.setBlock(pos, air, 2);
                    }
                }
            }
        }

        // 内壁长海棱晶晶簇：贴着岩壳、朝洞心伸出的位置
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = y0; y <= y1; y++) {
                    double dx = x - centerX;
                    double dy = y - centerY;
                    double dz = z - centerZ;
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    double t = dist / radius;
                    if (t > 0.75D || t < 0.15D) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.getBlockState(pos).is(Blocks.WATER)) {
                        continue;
                    }
                    // 必须有实心墙面贴着才长（伴生）
                    Direction support = null;
                    for (Direction dir : Direction.values()) {
                        BlockState side = level.getBlockState(pos.relative(dir));
                        if (side.is(abyssStone.getBlock()) || side.is(shell.getBlock())) {
                            support = dir;
                            break;
                        }
                    }
                    if (support == null) {
                        continue;
                    }
                    double clusterNoise = SinkSeaShape.random01(seed ^ 0x5EED_6E40L, x * 31 + z * 7, y * 13 + x);
                    if (clusterNoise > 0.55D) {
                        // 生长基底先换成「棱晶基座」，再在基座上长海棱晶
                        BlockPos supportPos = pos.relative(support);
                        if (level.getBlockState(supportPos).is(abyssStone.getBlock())) {
                            level.setBlock(supportPos, prismBed, 2);
                        }
                        // 朝向 = 远离支撑面的方向（贴着墙就朝洞心）
                        placePrism(level, pos, prism, support.getOpposite());
                    }
                }
            }
        }
    }

    /** 放置含水海棱晶：设置朝向（facing），位置是水就保持满水。 */
    private static void placePrism(WorldGenLevel level, BlockPos pos, BlockState prism, Direction facing) {
        BlockState target = prism
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, facing)
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,
                        level.getBlockState(pos).is(Blocks.WATER));
        level.setBlock(pos, target, 2);
    }

    /**
     * 是否是晶体洞所在区块：用「局部最小值」保证洞与洞至少隔 {@link #GEODE_SPACING} 个区块，
     * 同时**灯塔周围 5×5 区块内不生成晶体洞**（避免和地标重叠）。
     */
    /** 供结构定位门使用（和内部判定完全一致）。 */
    public static boolean isGeodeChunkPublic(long seed, int chunkX, int chunkZ) {
        return isGeodeChunk(seed, chunkX, chunkZ);
    }

    private static boolean isGeodeChunk(long seed, int chunkX, int chunkZ) {
        double roll = SinkSeaShape.random01(seed ^ 0x5EED_6E00L, chunkX, chunkZ);
        int geodeSpacing = com.sinksea.SinkSeaConfig.geodeSpacing();
        for (int dx = -geodeSpacing; dx <= geodeSpacing; dx++) {
            for (int dz = -geodeSpacing; dz <= geodeSpacing; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                double other = SinkSeaShape.random01(seed ^ 0x5EED_6E00L, chunkX + dx, chunkZ + dz);
                if (other < roll) {
                    return false;
                }
                if (other == roll) {
                    // 平手时按坐标定序，保证结果唯一
                    if (chunkX + dx < chunkX || (chunkX + dx == chunkX && chunkZ + dz < chunkZ)) {
                        return false;
                    }
                }
            }
        }
        // 灯塔周围 5×5 区块内不生成晶体洞（避免和地标重叠）
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (LighthouseBuilder.isLighthouseChunk(seed, chunkX + dx, chunkZ + dz)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isGeodeReplaceable(BlockState state) {
        return state.is(Blocks.STONE) || state.is(Blocks.SANDSTONE) || state.is(Blocks.SAND)
                || state.is(Blocks.DEEPSLATE) || state.is(Blocks.TUFF) || state.is(Blocks.GRAVEL)
                || state.is(Blocks.WATER) || state.is(Blocks.AIR)
                || state.is(ModBlocks.SINKSTONE.get()) || state.is(ModBlocks.SINK_SAND.get());
    }

    /**
     * 内壁衬层：把海/空腔四周紧贴的那一圈自然岩层换成沉沙岩，
     * 这样挖开的洞壁不会露出沙漠原来的石头与砂岩层理。覆盖整段水深，跨区块边界也处理。
     */
}
