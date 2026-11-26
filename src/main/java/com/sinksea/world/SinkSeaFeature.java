package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.registry.ModBlocks;
import com.sinksea.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 沉沦海：埋在大型沙漠下面的一整片海 + 海面上的巨大空气空腔。
 *
 * <p>剖面自下而上：**基岩底板（只保留世界最底一格）→ 海水一直吃到原基岩层 → 空气空腔 →
 * 砂岩顶盖 → 沙漠地表**。特征跑在 {@code UNDERGROUND_DECORATION} 步骤（矿洞与矿井都已生成完毕），
 * 所以矿洞、废弃矿井等结构会被整段覆盖掉。</p>
 *
 * <p>只在大沙漠里、按大尺度噪声「有一定概率」生成：{@link SinkSeaShape#presence} 波长约 620 格，
 * 沙漠腹地程度由半径 40 格的 5 点采样决定。</p>
 */
public class SinkSeaFeature extends Feature<NoneFeatureConfiguration> {
    /** 沙漠判定采样在区块内的网格步长。 */
    /** 海岸环采样的 8 个方向。 */
    private static final int[][] RING8 = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    public SinkSeaFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        long seed = level.getLevel().getSeed();
        BiomeSource biomeSource = context.chunkGenerator().getBiomeSource();
        RandomState randomState = level.getLevel().getChunkSource().randomState();
        Climate.Sampler sampler = randomState.sampler();
        int minBuildHeight = level.getMinBuildHeight();

        int minX = origin.getX() & ~15;
        int minZ = origin.getZ() & ~15;

        if (!com.sinksea.SinkSeaConfig.enableBiome()) {
            return false;
        }

        // 门槛就是群系本身：只有沉沦海群系（TerraBlender 注入）或沙漠类群系下才挖海。
        // 这样 /locate biome 指到哪儿，哪儿就一定有海（不再按 512 区域另做一套判定）。
        // ② 用 3×3、间距 16 格（覆盖本区块 + 四周各一圈）的采样算出连续遮罩：
        //    - 只有沙漠类群系/自家群系附近才 > 0，草原森林底下不会挖海
        //    - 覆盖范围比单个区块大，深度/空腔才能在**多个区块**内渐变，
        //      否则过渡会压缩在一个区块里，看起来就是"上半段一道直墙"
        double[][] desertMask = new double[3][3];
        boolean anyDesert = false;
        int maskCenterX = minX + 8;
        int maskCenterZ = minZ + 8;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                double d = shoreMaskAt(biomeSource, sampler, seed,
                        maskCenterX + (i - 1) * 16, maskCenterZ + (j - 1) * 16);
                desertMask[i][j] = d;
                anyDesert |= d > 0.0D;
            }
        }
        if (!anyDesert) {
            return false;
        }

        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState sandstone = Blocks.SANDSTONE.defaultBlockState();
        BlockState sinkstone = ModBlocks.SINKSTONE.get().defaultBlockState();
        BlockState sinkSand = ModBlocks.SINK_SAND.get().defaultBlockState();

        boolean placedAnything = false;
        int[][] columnTop = new int[16][16];
        int[][] columnCeiling = new int[16][16];
        int[][] columnMask = new int[16][16];
        int[][] columnBottom = new int[16][16];
        int[][] columnDeepCeiling = new int[16][16];
        for (int i = 0; i < 16; i++) {
            java.util.Arrays.fill(columnTop[i], Integer.MIN_VALUE);
            java.util.Arrays.fill(columnCeiling[i], Integer.MIN_VALUE);
            java.util.Arrays.fill(columnBottom[i], Integer.MIN_VALUE);
            java.util.Arrays.fill(columnDeepCeiling[i], Integer.MIN_VALUE);
        }

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = minX + lx;
                int z = minZ + lz;
                // 3×3、间距 16 的遮罩做双线性插值（跨区块渐变）+ 逐格噪声抖动
                double desertness = interpolateMask3(desertMask, lx, lz);
                double ragged = SinkSeaShape.noise(seed ^ 0x5EED_CAFEL, x, z, 1.0D / 11.0D);
                if (desertness < 0.999D) {
                    desertness = Math.max(0.0D, Math.min(1.0D, desertness * (0.72D + 0.62D * ragged)));
                }
                int terrainTop = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);

                SinkSeaShape.Column column = SinkSeaShape.column(seed, x, z, desertness, terrainTop, minBuildHeight);
                if (!column.hasSea()) {
                    continue;
                }
                int waterTop = column.waterTop();
                // 顶盖不能高过地表：地形低的地方把顶盖压下来，海照样存在（只是薄一点），
                // 避免出现群系是沉沦海、地下却没水的情况。
                int ceiling = Math.min(column.ceilingY(), terrainTop - 3);
                if (ceiling < SinkSeaShape.SEA_LEVEL) {
                    continue; // 连水面都放不下（海洋/水底）才真的跳过
                }
                columnTop[lx][lz] = waterTop;
                columnCeiling[lx][lz] = ceiling;
                columnMask[lx][lz] = (int) Math.round(column.mask() * 100.0D);

                int waterBottom = column.waterBottom();

                // 海床：基岩底板之上铺 2 格沉沙岩/沉沙，基岩不再裸露
                double bedNoise = SinkSeaShape.noise(seed ^ 0x5EED_4444L, x, z, 1.0D / 19.0D);
                BlockState bed = bedNoise > 0.55D ? sinkstone : sinkSand;
                level.setBlock(new BlockPos(x, waterBottom - 1, z), bed, 2);
                level.setBlock(new BlockPos(x, waterBottom - 2, z), sinkstone, 2);

                // 海水：从海床之上一路灌到恒定海平面 SEA_LEVEL
                for (int y = waterBottom; y <= waterTop; y++) {
                    level.setBlock(new BlockPos(x, y, z), water, 2);
                }

                // 水面之上：恒定 4 格空气空腔（顶也是一条平线）
                for (int y = waterTop + 1; y <= ceiling; y++) {
                    BlockPos airPos = new BlockPos(x, y, z);
                    if (!level.getBlockState(airPos).isAir()) {
                        level.setBlock(airPos, air, 2);
                    }
                }

                // 顶盖：把空腔顶到「地表下 10 格」之间的空气全部补成砂岩，形成平整的砂岩顶
                int roofTarget = Math.max(ceiling + SinkSeaShape.ROOF_SEAL,
                        terrainTop - SinkSeaShape.ROOF_COVER);
                // 化石层：旧海床的沉积带，藏在砂岩里（不连续，约 35% 的柱子有）
                boolean hasFossilBand = SinkSeaShape.noise(seed ^ 0x5EED_9B01L, x, z, 11.0D) > 0.65D
                        && roofTarget > ceiling + 5;
                for (int y = ceiling + 1; y <= roofTarget; y++) {
                    BlockPos sealPos = new BlockPos(x, y, z);
                    if (level.getBlockState(sealPos).isAir()) {
                        level.setBlock(sealPos, sandstone, 2);
                    }
                }
                if (hasFossilBand) {
                    int fossilY = ceiling + 3 + (int) Math.round(
                            SinkSeaShape.random01(seed ^ 0x5EED_9B02L, x, z) * 2.0D);
                    if (fossilY <= roofTarget - 1) {
                        double kind = SinkSeaShape.random01(seed ^ 0x5EED_9B03L, x, z);
                        // 化石层只放沉积物与骨骼，绝不放海棱晶（棱晶簇只长在水里）
                        BlockState fossil = kind > 0.93D ? Blocks.BONE_BLOCK.defaultBlockState()
                                : kind > 0.86D ? Blocks.CALCITE.defaultBlockState()
                                : kind > 0.55D ? ModBlocks.SHELL_SAND.get().defaultBlockState()
                                : ModBlocks.SINK_SAND.get().defaultBlockState();
                        BlockPos fossilPos = new BlockPos(x, fossilY, z);
                        level.setBlock(fossilPos, fossil, 2);
                    }
                }
                // 顶盖底面换成沉海岩衬层，和四壁材质统一（不再露出成片的砂岩平板）
                BlockPos roofPos = new BlockPos(x, ceiling + 1, z);
                if (level.getBlockState(roofPos).is(Blocks.SANDSTONE)) {
                    level.setBlock(roofPos, sinkstone, 2);
                }

                columnBottom[lx][lz] = waterBottom;
                columnDeepCeiling[lx][lz] = ceiling;
                placedAnything = true;
            }
        }

        if (!placedAnything) {
            return false;
        }
        // 先铺内壁衬层（沉海岩），再放装饰——这样装饰才能真的“伴生”在衬层/海床上
        lineWalls(level, minX, minZ, columnTop, columnCeiling);
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int top = columnTop[lx][lz];
                if (top == Integer.MIN_VALUE) {
                    continue;
                }
                decorateColumn(level, seed, minX + lx, minZ + lz,
                        columnBottom[lx][lz], top, columnDeepCeiling[lx][lz]);
            }
        }
        paintBiome(level, minX, minZ, columnTop, columnCeiling, minBuildHeight, sampler);
        // 退潮荒漠地表植被：失活珊瑚（当枯木用）
        ScorchedSurface.generate(level, seed, minX, minZ, minBuildHeight);
        SeaGrove.generate(level, seed, minX, minZ, minBuildHeight, biomeSource, sampler);
        LighthouseBuilder.place(level, seed, minX, minZ, minBuildHeight, biomeSource, sampler,
                context.chunkGenerator(), randomState);
        GeodeBuilder.place(level, seed, minX, minZ, minBuildHeight, biomeSource, sampler);
        DigSiteBuilder.place(level, seed, minX, minZ, biomeSource, sampler, minBuildHeight);
        SinkholeBuilder.place(level, seed, minX, minZ, biomeSource, sampler, minBuildHeight);
        return true;
    }
    /** 晶体洞之间至少间隔多少个区块（切比雪夫距离）。2 → 约每 25 个区块一个洞。 */
    private static final int GEODE_SPACING_DEFAULT = 2;

    /** 沉没灯塔：每 {@link #LIGHTHOUSE_SPACING} 区块范围内最多一座（局部最小值）。 */
    private static final int LIGHTHOUSE_SPACING_DEFAULT = 8;

    /**
     * 失落灯塔——失落文明遗物，**完全沉没在沉沦海水面以下**。
     *
     * <p>轮廓按真实灯塔来做：圆形基座平台 → 逐层收窄的塔身（每 8 格一道方解石箍）→
     * 悬挑观景台（四角锈蚀铜灯）→ 海晶灯嵌窗的灯室 → 方解石穹顶 + 塔尖。
     * 灾难感来自三处：塔身随机破洞、灯室穹顶被削掉一角、基座周围散落碎石与沉沙。</p>
     *
     * <p>整座塔半径 ≤ 6（13×13），完全落在本区块内，不需要跨区块处理。</p>
     */
    /** 结构片段专用入口：在指定区块造一座灯塔（不做归属区块判定，由结构定位门负责）。 */

    /**
     * 失落灯塔内饰：贴墙环形平台（中心敞开，玩家自己游上去）+ 内部海晶灯 + 随机板条箱。
     */

    /** 每层板条箱数量：0（45%）/ 1（40%）/ 2（15%）。 */
    static int rollCrateCount(long seed, int cx, int cz, int y) {
        double r = SinkSeaShape.random01(seed ^ 0x5EED_7E10L, cx * 31 + y, cz);
        if (r < 0.45D) {
            return 0;
        }
        return r < 0.85D ? 1 : 2;
    }

    /** 水下考古遗迹的考古战利品表。 */

    /**
     * 水下考古遗迹：海床上一圈**石头堆成的路标**（1–2 格高），地下埋着**可疑的沙子**，
     * 旁边 1–2 个板条箱。
     */
    static void ring(WorldGenLevel level, int cx, int cz, int y, double radius, BlockState state) {
        int r = (int) Math.ceil(radius);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (Math.abs(d - radius) <= 0.5D) {
                    BlockPos pos = new BlockPos(cx + dx, y, cz + dz);
                    BlockState current = level.getBlockState(pos);
                    if (current.is(Blocks.WATER) || current.is(Blocks.AIR)) {
                        level.setBlock(pos, state, 2);
                    }
                }
            }
        }
    }

    /** 在指定位置上方长一株海棱晶（用于灯塔躯体的生物附着）。 */
    static void placePrismNeighbour(WorldGenLevel level, BlockPos base, BlockState prism) {
        BlockPos pos = base.above();
        if (level.getBlockState(pos).is(Blocks.WATER) && prism.hasProperty(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING)) {
            level.setBlock(pos, prism
                    .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING,
                            Direction.UP)
                    .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,
                            true), 2);
        }
    }

    /** 灯塔区块：在 (2*spacing+1)² 窗口里取哈希最小者，保证彼此至少隔 {@code spacing} 个区块。 */


    /**
     * 晶体洞：像原版紫水晶洞窟（amethyst geode）一样的球状构造。
     * <ul>
     *   <li>整颗洞**悬浮在水中**（球心取水柱中间），不贴海床；</li>
     *   <li>**朝一个对角方向**切掉约 45° 的角（球面 1/8），像石头被敲掉一个角，露出内部；</li>
     *   <li>内壁长满**海棱晶晶簇**，外壳嵌海晶灯；</li>
     *   <li>洞与洞之间至少隔 2 个区块（局部最小值法）。</li>
     * </ul>
     * <p><b>跨区块</b>：晶体洞会跨越区块边界，所以每个区块都要检查周围 3×3 个“洞主区块”，
     * 把落在自己范围内的那部分补全——否则洞会被区块边界切掉一块。</p>
     */
    private void lineWalls(WorldGenLevel level, int minX, int minZ, int[][] columnTop, int[][] columnCeiling) {
        BlockState sinkstone = ModBlocks.SINKSTONE.get().defaultBlockState();
        int seabedTop = level.getMinBuildHeight() + 1;
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (columnTop[lx][lz] == Integer.MIN_VALUE) {
                    continue;
                }
                int ceiling = columnCeiling[lx][lz];
                for (int[] dir : directions) {
                    int nlx = lx + dir[0];
                    int nlz = lz + dir[1];
                    boolean inside = nlx >= 0 && nlx < 16 && nlz >= 0 && nlz < 16;
                    if (inside && columnTop[nlx][nlz] != Integer.MIN_VALUE) {
                        continue; // 相邻列也是海，不算“壁”
                    }
                    for (int y = seabedTop; y <= ceiling; y++) {
                        BlockPos pos = new BlockPos(minX + nlx, y, minZ + nlz);
                        BlockState state = level.getBlockState(pos);
                        if (!isNaturalWall(state)) {
                            continue;
                        }
                        level.setBlock(pos, sinkstone, 2);
                    }
                }
            }
        }
    }

    /** 只替换自然岩层，避免把别的区块已经灌好的海水/装饰覆盖掉。 */
    private static boolean isNaturalWall(BlockState state) {
        return state.is(Blocks.STONE) || state.is(Blocks.DEEPSLATE) || state.is(Blocks.TUFF)
                || state.is(Blocks.SANDSTONE) || state.is(Blocks.SAND) || state.is(Blocks.DIRT)
                || state.is(Blocks.GRAVEL) || state.is(Blocks.ANDESITE) || state.is(Blocks.DIORITE)
                || state.is(Blocks.GRANITE) || state.is(Blocks.CALCITE) || state.is(Blocks.BASALT)
                || state.is(Blocks.SMOOTH_BASALT) || state.is(Blocks.CLAY) || state.is(Blocks.DRIPSTONE_BLOCK);
    }

    /**
     * 装饰：只放**实心方块**，且必须依附在沉海岩/海砂上。
     * 不再生成 cross 模型的晶簇（它在暗水里像黑色悬浮粒子）。
     */
    private void decorateColumn(WorldGenLevel level, long seed, int x, int z,
                                int waterBottom, int waterTop, int ceiling) {
        BlockState coral = ModBlocks.SINK_CORAL_BLOCK.get().defaultBlockState();
        BlockState crystal = ModBlocks.GLOW_CRYSTAL_BLOCK.get().defaultBlockState();
        BlockState sinkstone = ModBlocks.SINKSTONE.get().defaultBlockState();
        BlockState sinkSand = ModBlocks.SINK_SAND.get().defaultBlockState();

        double bedNoise = SinkSeaShape.noise(seed ^ 0x5EED_6666L, x, z, 1.0D / 26.0D);
        double wallNoise = SinkSeaShape.noise(seed ^ 0x5EED_BBBBL, x, z, 1.0D / 17.0D);

        // 1) 海床伴生：正下方必须是海床方块，才铺珊瑚或发光晶石（都是实心方块）
        BlockPos bedPos = new BlockPos(x, waterBottom - 1, z);
        BlockState bed = level.getBlockState(bedPos);
        if ((bed.is(sinkstone.getBlock()) || bed.is(sinkSand.getBlock())) && bedNoise > 0.60D) {
            BlockPos pos = new BlockPos(x, waterBottom, z);
            if (level.getBlockState(pos).is(Blocks.WATER)) {
                double kind = SinkSeaShape.random01(seed ^ 0x5EED_6667L, x, z);
                if (kind > 0.55D) {
                    // 荧光珊瑚虫群：活体发光装饰，长在海床上（贴着实心方块，不会悬浮）
                    level.setBlock(pos, ModBlocks.CORAL_POLYPS.get().defaultBlockState()
                            .setValue(com.sinksea.block.CoralPolypsBlock.WATERLOGGED, Boolean.TRUE)
                            .setValue(com.sinksea.block.CoralPolypsBlock.OPEN, kind > 0.78D), 2);
                } else {
                    level.setBlock(pos, bedNoise > 0.82D ? coral : crystal, 2);
                }
            }
            return;
        }

        // 2) 贴壁伴生：把沉海岩衬层本身替换成发光晶石（嵌入墙里，不可能悬浮）
        if (wallNoise > 0.82D) {
            int top = Math.min(waterTop - 2, waterBottom + 60);
            for (int y = top; y >= waterBottom + 2; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    BlockPos wall = pos.relative(dir);
                    if (level.getBlockState(wall).is(sinkstone.getBlock())) {
                        level.setBlock(wall, crystal, 2);
                        return;
                    }
                }
            }
        }
    }

    /** 把海体与空气空腔（4×4×4 群系单元落在剖面内）都染成沉沦海群系。 */
    private void paintBiome(WorldGenLevel level, int minX, int minZ, int[][] columnTop, int[][] columnCeiling,
                            int minBuildHeight, Climate.Sampler sampler) {
        try {
            Registry<Biome> biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
            Holder<Biome> seaHolder = biomes.getHolderOrThrow(SinkSeaBiomes.SINK_SEA);
            // 沉沦海正上方的地表：换成"退潮荒漠"，方便以后往沙漠加内容
            Holder<Biome> flatsHolder = biomes.getHolderOrThrow(SinkSeaBiomes.SCORCHED_FLATS);
            ChunkAccess chunk = level.getChunk(minX >> 4, minZ >> 4);
            chunk.fillBiomesFromNoise((quartX, quartY, quartZ, s) -> {
                int bx = QuartPos.toBlock(quartX);
                int by = QuartPos.toBlock(quartY);
                int bz = QuartPos.toBlock(quartZ);
                int lx = bx - minX;
                int lz = bz - minZ;
                if (lx >= 0 && lx < 16 && lz >= 0 && lz < 16) {
                    int ceiling = columnCeiling[lx][lz];
                    int top = columnTop[lx][lz];
                    if (ceiling != Integer.MIN_VALUE) {
                        // 海体 + 空腔
                        if (by + 3 >= minBuildHeight && by <= ceiling) {
                            return seaHolder;
                        }
                        // 顶盖以上的地表（一直涂到地表再往上一点），只在真的有沉沦海的列
                        if (top != Integer.MIN_VALUE && by > ceiling) {
                            return flatsHolder;
                        }
                    }
                }
                return chunk.getNoiseBiome(quartX, quartY, quartZ);
            }, sampler);
        } catch (Throwable throwable) {
            SinkSea.LOGGER.warn("[sink_sea] 沉沦海群系染色失败：{}", throwable.toString());
        }
    }

    /** 3×3、间距 32 格的遮罩双线性插值：让海岸在 4~6 个区块内渐变。 */
    /** 四个水平方向，用于遮罩采样。 */
    private static final int[][] RING4 = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    /** 遮罩的多半径采样距离。 */
    private static final int[] MASK_RADII = {16, 32, 48};

    private static double interpolateMask3(double[][] mask, int lx, int lz) {
        double gx = (lx + 8) / 16.0D;
        double gz = (lz + 8) / 16.0D;
        int i0 = Math.min(1, Math.max(0, (int) Math.floor(gx)));
        int j0 = Math.min(1, Math.max(0, (int) Math.floor(gz)));
        double tx = gx - i0;
        double tz = gz - j0;
        double a = mask[i0][j0] + (mask[i0 + 1][j0] - mask[i0][j0]) * tx;
        double b = mask[i0][j0 + 1] + (mask[i0 + 1][j0 + 1] - mask[i0][j0 + 1]) * tx;
        return a + (b - a) * tz;
    }

    /**
     * 计算某列的「有海程度」0..1 = 大尺度沙漠腹地程度 × 海岸过渡系数 × 盆状边界系数。
     *
     * <p>盆状边界让整片海像个不规则的水盆：离区域中心越远越浅，再用两级噪声扰动半径，
     * 于是海腔侧壁是凹凸不平的天然轮廓，而不是贴着区域边界的直墙。</p>
     */
    public static double shoreMaskAt(BiomeSource source, Climate.Sampler sampler, long seed, int x, int z) {
        // 多半径平均：中心 1 点 + 4 个方向 × (16 / 32 / 48) 格，共 13 个采样。
        // 群系内部 → 1.0；正好在边界 → ~0.08（浅水）；边界外 48 格以上 → 0。
        // 这样离群系边界多远就变成了连续的水深过渡，海岸是长坡而不是断崖。
        int hits = isDesert(source, sampler, x, z) ? 1 : 0;
        for (int[] dir : RING4) {
            for (int r : MASK_RADII) {
                if (isDesert(source, sampler, x + dir[0] * r, z + dir[1] * r)) {
                    hits++;
                }
            }
        }
        return hits / 13.0D;
    }

    public static boolean isDesert(BiomeSource source, Climate.Sampler sampler, int x, int z) {
        Holder<Biome> biome = source.getNoiseBiome(
                QuartPos.fromBlock(x), QuartPos.fromBlock(64), QuartPos.fromBlock(z), sampler);
        // 沙漠标签（原版 / 各整合包沙漠）或我们自己的沉沦海群系（TerraBlender 把沙漠换成了它）
        return biome.is(SEA_ELIGIBLE) || biome.is(SinkSeaBiomes.SINK_SEA) || biome.is(SinkSeaBiomes.SCORCHED_FLATS);
    }
    /** 可生成沉沦海的群系候选名单（含 vanilla、通用标签与整合包实测的沙漠群系 id）。 */
    private static final net.minecraft.tags.TagKey<Biome> SEA_ELIGIBLE =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME,
                    com.sinksea.SinkSea.id("sea_eligible"));
}
