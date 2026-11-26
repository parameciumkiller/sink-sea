package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 水森林洞室：沉沦海**海盆边缘**往岩层里凿出来的窄长水洞。
 *
 * <h2>形状</h2>
 * 沿墙很窄（5–9 格）、往岩里很深（约 24 格）、**高 13 格**——一条向岩层延伸的水下洞穴。
 *
 * <h2>三条硬规则</h2>
 * <ol>
 *   <li>岸线只用噪声算（{@link SinkSeaFeature#shoreMaskAt}），不读任何别的区块方块。</li>
 *   <li>只凿实心岩石，记录"真的被挖空"的格子；凿得太少就放弃。</li>
 *   <li>植物只认挖空的格子，不会长到洞外。</li>
 * </ol>
 */
public final class SeaGrove {
    /**
     * 洞室模板：每层 = {到洞底的高度, 沿墙方向半径, 往岩里方向半径}。
     * 13 层高、沿墙 1–4、进深最大 12（约 24 格深）。
     */
    private static final int[][] LAYERS = {
            {0, 1, 6},
            {1, 2, 12},
            {2, 3, 17},
            {3, 4, 20},
            {4, 4, 23},
            {5, 4, 24},
            {6, 4, 23},
            {7, 3, 20},
            {8, 3, 17},
            {9, 2, 12},
            {10, 1, 6},
    };
    private static final int HEIGHT = LAYERS.length;
    /** 至少凿掉这么多块岩石才算真的在岩壁里。 */
    private static final int MIN_CARVED = 60;
    /** 稀疏度：每 GROVE_SPACING 区块范围内最多一个洞室。 */
    private static final int GROVE_SPACING = 2;
    /** 归属区块检查范围（±2 区块，覆盖 5×5）。 */
    private static final int OWNER_RADIUS = 4;
    /** 岸线采样：5×5 个点，间距 6 格（覆盖约 ±12 格）。 */
    private static final int SAMPLES = 5;
    private static final int SAMPLE_STEP = 6;
    /** 洞口往内这么多格之内**不长藤蔓**。 */
    private static final int VINE_MOUTH_GAP = 6;
    /** 洞壁换成苔藓块的比例。 */
    private static final double MOSS_CHANCE = 1.0D;

    private SeaGrove() {
    }

    /** 该区块是否是一个洞室的归属区块。 */
    public static boolean isOwnerChunk(long seed, int chunkX, int chunkZ) {
        if (GROVE_SPACING <= 0) {
            return true;
        }
        double roll = SinkSeaShape.random01(seed ^ 0x5EED_7A00L, chunkX, chunkZ);
        for (int dx = -GROVE_SPACING; dx <= GROVE_SPACING; dx++) {
            for (int dz = -GROVE_SPACING; dz <= GROVE_SPACING; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                double other = SinkSeaShape.random01(seed ^ 0x5EED_7A00L, chunkX + dx, chunkZ + dz);
                if (other < roll) {
                    return false;
                }
                if (other == roll && (chunkX + dx < chunkX
                        || (chunkX + dx == chunkX && chunkZ + dz < chunkZ))) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 只计算、不放方块：返回该归属区块对应的洞室位置
     * {@code {wallX, wallZ, dirX, dirZ, baseY}}，找不到合适岩壁时返回 null。
     *
     * <p>这段必须和 {@link #build} 开头的逻辑保持一致，结构定位才不会指偏。</p>
     */
    public static int[] siteOf(long seed, int ownerX, int ownerZ,
                               BiomeSource source, Climate.Sampler sampler) {
        int centerX = (ownerX << 4) + 8;
        int centerZ = (ownerZ << 4) + 8;
        int originX = centerX - (SAMPLES / 2) * SAMPLE_STEP;
        int originZ = centerZ - (SAMPLES / 2) * SAMPLE_STEP;
        double[][] mask = new double[SAMPLES][SAMPLES];
        for (int i = 0; i < SAMPLES; i++) {
            for (int j = 0; j < SAMPLES; j++) {
                mask[i][j] = SinkSeaFeature.shoreMaskAt(source, sampler, seed,
                        originX + i * SAMPLE_STEP, originZ + j * SAMPLE_STEP);
            }
        }
        double bestDrop = 0.0D;
        int wallI = -1;
        int wallJ = -1;
        int dirX = 0;
        int dirZ = 0;
        for (int i = 0; i < SAMPLES; i++) {
            for (int j = 0; j < SAMPLES; j++) {
                if (mask[i][j] < 0.05D) {
                    continue;
                }
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    int ni = i + d.getStepX();
                    int nj = j + d.getStepZ();
                    if (ni < 0 || ni >= SAMPLES || nj < 0 || nj >= SAMPLES) {
                        continue;
                    }
                    double drop = mask[i][j] - mask[ni][nj];
                    if (drop > bestDrop) {
                        bestDrop = drop;
                        wallI = i;
                        wallJ = j;
                        dirX = d.getStepX();
                        dirZ = d.getStepZ();
                    }
                }
            }
        }
        if (wallI < 0 || bestDrop < 0.15D) {
            return null;
        }
        int wallX = originX + wallI * SAMPLE_STEP;
        int wallZ = originZ + wallJ * SAMPLE_STEP;
        SinkSeaShape.Column col = SinkSeaShape.column(seed, wallX, wallZ, mask[wallI][wallJ], 320, -64);
        int minBase = col.waterBottom() + 2;
        int maxBase = (SinkSeaShape.SEA_LEVEL - 4) - HEIGHT;
        if (maxBase - minBase < 2) {
            return null;
        }
        int baseY = minBase + (int) Math.floor(
                SinkSeaShape.random01(seed ^ 0x5EED_7A40L, ownerX, ownerZ) * (maxBase - minBase));
        return new int[]{wallX, wallZ, dirX, dirZ, baseY};
    }

    /** 生成入口：检查周围 5×5 归属区块，写出落在本区块范围内的那部分。 */
    public static void generate(WorldGenLevel level, long seed, int minX, int minZ, int minBuildHeight,
                                BiomeSource source, Climate.Sampler sampler) {
        int chunkX = minX >> 4;
        int chunkZ = minZ >> 4;
        for (int dcx = -OWNER_RADIUS; dcx <= OWNER_RADIUS; dcx++) {
            for (int dcz = -OWNER_RADIUS; dcz <= OWNER_RADIUS; dcz++) {
                int ownerX = chunkX + dcx;
                int ownerZ = chunkZ + dcz;
                if (!isOwnerChunk(seed, ownerX, ownerZ)) {
                    continue;
                }
                build(level, seed, minX, minZ, minBuildHeight, source, sampler, ownerX, ownerZ);
            }
        }
    }

    public static void build(WorldGenLevel level, long seed, int minX, int minZ, int minBuildHeight,
                              BiomeSource source, Climate.Sampler sampler, int ownerX, int ownerZ) {
        // ── 1) 岸线：5×5 采样，取沙漠程度落差最大的一对相邻格
        int centerX = (ownerX << 4) + 8;
        int centerZ = (ownerZ << 4) + 8;
        int originX = centerX - (SAMPLES / 2) * SAMPLE_STEP;
        int originZ = centerZ - (SAMPLES / 2) * SAMPLE_STEP;
        double[][] mask = new double[SAMPLES][SAMPLES];
        for (int i = 0; i < SAMPLES; i++) {
            for (int j = 0; j < SAMPLES; j++) {
                mask[i][j] = SinkSeaFeature.shoreMaskAt(source, sampler, seed,
                        originX + i * SAMPLE_STEP, originZ + j * SAMPLE_STEP);
            }
        }
        double bestDrop = 0.0D;
        int wallI = -1;
        int wallJ = -1;
        int dirX = 0;
        int dirZ = 0;
        for (int i = 0; i < SAMPLES; i++) {
            for (int j = 0; j < SAMPLES; j++) {
                if (mask[i][j] < 0.05D) {
                    continue;
                }
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    int ni = i + d.getStepX();
                    int nj = j + d.getStepZ();
                    if (ni < 0 || ni >= SAMPLES || nj < 0 || nj >= SAMPLES) {
                        continue;
                    }
                    double drop = mask[i][j] - mask[ni][nj];
                    if (drop > bestDrop) {
                        bestDrop = drop;
                        wallI = i;
                        wallJ = j;
                        dirX = d.getStepX();
                        dirZ = d.getStepZ();
                    }
                }
            }
        }
        if (wallI < 0 || bestDrop < 0.15D) {
            return;
        }

        int wallX = originX + wallI * SAMPLE_STEP;
        int wallZ = originZ + wallJ * SAMPLE_STEP;

        // ── 2) 海床深度（纯噪声）→ 洞室在整段水深里随机取高度
        SinkSeaShape.Column col = SinkSeaShape.column(seed, wallX, wallZ, mask[wallI][wallJ], 320, minBuildHeight);
        int minBase = col.waterBottom() + 2;
        int maxBase = (SinkSeaShape.SEA_LEVEL - 4) - HEIGHT;
        if (maxBase - minBase < 2) {
            return;
        }
        int baseY = minBase + (int) Math.floor(
                SinkSeaShape.random01(seed ^ 0x5EED_7A40L, ownerX, ownerZ) * (maxBase - minBase));

        // ── 3) 按模板凿洞，记录挖空的格子与其"进深"
        BlockState water = Blocks.WATER.defaultBlockState();
        boolean[][][] carved = new boolean[16][16][HEIGHT];
        int[][][] depthAt = new int[16][16][HEIGHT];
        int carvedCount = 0;
        int deepestN = -1;
        BlockPos deepestPos = null;
        for (int[] layer : LAYERS) {
            int y = baseY + layer[0];
            int halfAlong = layer[1];
            int halfInto = layer[2];
            for (int a = -halfAlong; a <= halfAlong; a++) {
                for (int n = 0; n <= halfInto * 2; n++) {
                    double fa = (double) a / Math.max(1, halfAlong);
                    double fn = (double) (n - halfInto) / Math.max(1, halfInto);
                    if (fa * fa + fn * fn > 1.0D) {
                        continue;
                    }
                    int x = wallX + (-dirZ) * a + dirX * n;
                    int z = wallZ + dirX * a + dirZ * n;
                    if (x < minX || x > minX + 15 || z < minZ || z > minZ + 15) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState cur = level.getBlockState(pos);
                    if (cur.is(Blocks.WATER) || cur.isAir()) {
                        continue;
                    }
                    level.setBlock(pos, water, 2);
                    // 记录中轴上最深的挖空格子（箱子就放这里）
                    if (a == 0 && n > deepestN) {
                        deepestN = n;
                        deepestPos = pos;
                    }
                    carved[x - minX][z - minZ][layer[0]] = true;
                    depthAt[x - minX][z - minZ][layer[0]] = n;
                    carvedCount++;
                }
            }
        }
        if (carvedCount < MIN_CARVED) {
            return;
        }

        // ── 3.5) 封堵：洞穴不能从顶部/尾巴漏到洞外
        //     判定：某个挖空格子的邻格是**水但不是挖空的**（= 洞外的海），
        //     且这个格子离洞口已有段距离 → 填回苔藓块，把洞壁补完整。
        BlockState sealBlock = Blocks.MOSS_BLOCK.defaultBlockState();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int layer = 0; layer < HEIGHT; layer++) {
                    if (!carved[lx][lz][layer] || depthAt[lx][lz][layer] < VINE_MOUTH_GAP) {
                        continue;
                    }
                    int x = minX + lx;
                    int z = minZ + lz;
                    int y = baseY + layer;
                    BlockPos pos = new BlockPos(x, y, z);
                    boolean leaks = false;
                    for (Direction d : Direction.values()) {
                        BlockPos n = pos.relative(d);
                        if (n.getX() < minX || n.getX() > minX + 15
                                || n.getZ() < minZ || n.getZ() > minZ + 15) {
                            continue;
                        }
                        int nlx = n.getX() - minX;
                        int nlz = n.getZ() - minZ;
                        int nlayer = n.getY() - baseY;
                        boolean neighborCarved = nlayer >= 0 && nlayer < HEIGHT
                                && carved[nlx][nlz][nlayer];
                        BlockState ns = level.getBlockState(n);
                        if (!neighborCarved && (ns.is(Blocks.WATER) || ns.isAir())) {
                            leaks = true;
                            break;
                        }
                    }
                    if (leaks) {
                        level.setBlock(pos, sealBlock, 2);
                        carved[lx][lz][layer] = false; // 封掉后不再算洞内空间
                    }
                }
            }
        }

        BlockState shellSand = ModBlocks.SHELL_SAND.get().defaultBlockState();
        BlockState sinkSand = ModBlocks.SINK_SAND.get().defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState kelp = ModBlocks.GIANT_KELP.get().defaultBlockState()
                .setValue(com.sinksea.block.WaterloggedBlock.WATERLOGGED, Boolean.TRUE);
        BlockState glowVine = ModBlocks.GLOW_VINE.get().defaultBlockState()
                .setValue(com.sinksea.block.WaterloggedBlock.WATERLOGGED, Boolean.TRUE);
        BlockState bloom = ModBlocks.GLOW_BLOOM.get().defaultBlockState()
                .setValue(com.sinksea.block.WaterloggedBlock.WATERLOGGED, Boolean.TRUE);
        BlockState pickle = Blocks.SEA_PICKLE.defaultBlockState()
                .setValue(net.minecraft.world.level.block.SeaPickleBlock.PICKLES, 2)
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,
                        Boolean.TRUE);

        // ── 4) 洞壁换成苔藓块：所有「紧贴挖空格子的实心方块」
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int layer = 0; layer < HEIGHT; layer++) {
                    if (!carved[lx][lz][layer]) {
                        continue;
                    }
                    int x = minX + lx;
                    int z = minZ + lz;
                    int y = baseY + layer;
                    for (Direction d : Direction.values()) {
                        BlockPos side = new BlockPos(x, y, z).relative(d);
                        if (side.getX() < minX || side.getX() > minX + 15
                                || side.getZ() < minZ || side.getZ() > minZ + 15) {
                            continue;
                        }
                        BlockState ss = level.getBlockState(side);
                        if (!ss.blocksMotion() || ss.is(Blocks.WATER)) {
                            continue;
                        }
                        if (SinkSeaShape.random01(seed ^ 0x5EED_7A70L, side.getX(),
                                side.getY() * 31 + side.getZ()) < MOSS_CHANCE) {
                            level.setBlock(side, moss, 2);
                        }
                    }
                }
            }
        }

        // ── 5) 种植：只认挖空的格子
        int kelpPlaced = 0;
        int vinePlaced = 0;
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int top = Integer.MIN_VALUE;
                int bottom = Integer.MAX_VALUE;
                for (int layer = 0; layer < HEIGHT; layer++) {
                    if (!carved[lx][lz][layer]) {
                        continue;
                    }
                    int y = baseY + layer;
                    if (y > top) {
                        top = y;
                    }
                    if (y < bottom) {
                        bottom = y;
                    }
                }
                if (bottom == Integer.MAX_VALUE) {
                    continue;
                }
                int x = minX + lx;
                int z = minZ + lz;
                double roll = SinkSeaShape.random01(seed ^ 0x5EED_7A60L, x, z);

                // 洞底换成贝壳沙/沉沙：只有那一格**本来就是实心**（真的是洞底）才铺，
                // 否则会往水里丢出悬空的沙块
                BlockPos floorPos = new BlockPos(x, bottom - 1, z);
                BlockState floorState = level.getBlockState(floorPos);
                boolean realFloor = floorState.blocksMotion() && !floorState.is(Blocks.WATER);
                if (realFloor) {
                    level.setBlock(floorPos, roll > 0.5D ? shellSand : sinkSand, 2);
                }

                // 巨藻：从**洞顶往下垂**，最长 6 格，洞口往里 6 格内不长
                boolean ceilingSolid = level.getBlockState(new BlockPos(x, top + 1, z)).blocksMotion();
                if (roll < 0.32D && ceilingSolid) {
                    int maxLen = Math.min(6, (top - bottom) - 1);
                    int len = 1 + (int) Math.round(
                            SinkSeaShape.random01(seed ^ 0x5EED_7A61L, x, z) * Math.max(1, maxLen));
                    len = Math.min(len, Math.max(1, maxLen));
                    int lowest = bottom + 1;
                    for (int k = 0; k < len; k++) {
                        int y = top - k;
                        if (y < lowest) {
                            break;
                        }
                        int layer = y - baseY;
                        if (layer < 0 || layer >= HEIGHT || !carved[lx][lz][layer]) {
                            break;
                        }
                        if (depthAt[lx][lz][layer] < VINE_MOUTH_GAP) {
                            break; // 洞口附近不长
                        }
                        BlockPos pos = new BlockPos(x, y, z);
                        if (!level.getBlockState(pos).is(Blocks.WATER)) {
                            break;
                        }
                        level.setBlock(pos, kelp, 2);
                        kelpPlaced++;
                    }
                } else if (roll >= 0.66D && roll < 0.74D && realFloor) {
                    level.setBlock(new BlockPos(x, bottom, z), pickle, 2);
                }

                if (roll >= 0.32D && roll < 0.66D && ceilingSolid) {
                    // 藤蔓：**离地至少 2 格、最长 4 格**，且洞口往里 VINE_MOUTH_GAP 格内不生成
                    int maxLen = Math.min(4, (top - bottom) - 2);
                    if (maxLen < 1) {
                        continue; // 这一列太矮，不挂藤蔓
                    }
                    int len = 1 + (int) Math.round(SinkSeaShape.random01(seed ^ 0x5EED_7A62L, x, z) * maxLen);
                    len = Math.min(len, maxLen);
                    int lowest = bottom + 2; // 藤蔓最低只能到离地 2 格
                    // 从 top 开始：它正上方就是实心洞顶，所以第一株有支撑
                    for (int k = 0; k < len; k++) {
                        int y = top - k;
                        if (y < lowest) {
                            break; // 离地不足 2 格，停止
                        }
                        int layer = y - baseY;
                        if (layer < 0 || layer >= HEIGHT || !carved[lx][lz][layer]) {
                            break;
                        }
                        if (depthAt[lx][lz][layer] < VINE_MOUTH_GAP) {
                            break; // 洞口附近不长藤蔓
                        }
                        BlockPos pos = new BlockPos(x, y, z);
                        if (!level.getBlockState(pos).is(Blocks.WATER)) {
                            break;
                        }
                        level.setBlock(pos, glowVine, 2);
                        vinePlaced++;
                    }
                }

                // 幽光花：种在洞底沙地上（避开洞口一段）
                if (roll >= 0.76D && realFloor && depthAt[lx][lz][0] >= VINE_MOUTH_GAP) {
                    level.setBlock(new BlockPos(x, bottom, z), bloom, 2);
                }
            }
        }
        // 洞室尽头的板条箱：放在"真的被挖空的最深一格"，作为探索奖励
        if (deepestPos != null && deepestN >= 18
                && level.getBlockState(deepestPos).is(Blocks.WATER)) {
            level.setBlock(deepestPos, ModBlocks.CRATE.get().defaultBlockState(), 2);
            if (level.getBlockEntity(deepestPos) instanceof com.sinksea.block.CrateBlockEntity crate) {
                net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(
                        seed ^ (long) deepestPos.getX() * 341873128712L
                                ^ (long) deepestPos.getZ() * 132897987541L);
                for (ItemStack stack : CrateLoot.roll(level.getLevel().getServer(), random, CrateLoot.Kind.GROVE)) {
                    crate.insert(stack);
                }
            }
        }

        // 登记洞室中心，等玩家靠近时再刷"原住民鱼"
        // 洞口（触发点）+ 洞穴深处（生成点：约 60% 进深处）
        int deepOffset = 22;
        SeaGroveNatives.register(
                new BlockPos(wallX + dirX, baseY + 3, wallZ + dirZ),
                new BlockPos(wallX + dirX * deepOffset, baseY + 3, wallZ + dirZ * deepOffset));
        SinkSea.LOGGER.debug("[sink_sea][grove] owner=({},{}) baseY={} carved={} kelp={} vine={}",
                ownerX, ownerZ, baseY, carvedCount, kelpPlaced, vinePlaced);
    }
}
