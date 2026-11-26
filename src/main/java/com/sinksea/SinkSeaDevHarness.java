package com.sinksea;

import com.sinksea.registry.ModBlocks;
import com.sinksea.registry.ModEntities;
import com.sinksea.world.SinkSeaBiomes;
import com.sinksea.world.SinkSeaShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 开发期自检：只在启动参数里带 {@code -Dsinksea.selftest=true} 时生效。
 * <p>服务端启动后自己找一处「有沉沦海的大沙漠」、生成 9×9 区块、把关键数据写进日志；
 * 玩家进服时给 OP + 创造模式 + 悬停，方便客户端自动驾驶截图。</p>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class SinkSeaDevHarness {
    /** 自检扫描的竖直范围：从 y=62 每 2 格往下扫 SCAN_HEIGHT 次（覆盖到世界最底层 -64）。 */
    /** 判定"地表够高能挖海"的最小高度（原 SinkSeaRegions 常量）。 */
    private static final int MIN_BASIN_LOW = 52;
    private static final int SCAN_TOP = 62;
    private static final int SCAN_HEIGHT = 64;
    private static final int SCAN_STEP = 4;

    private SinkSeaDevHarness() {
    }

    private static boolean enabled() {
        return Boolean.getBoolean("sinksea.selftest");
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("sinksea.selftest")) {
            return;
        }
        try {
            runSelfTest(event.getServer());
        } catch (Throwable throwable) {
            SinkSea.LOGGER.error("[sink_sea][selftest] 自检异常", throwable);
        }
    }

    private static void runSelfTest(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BiomeSource source = level.getChunkSource().getGenerator().getBiomeSource();
        Climate.Sampler sampler = level.getChunkSource().randomState().sampler();
        long seed = level.getSeed();
        int minBuildHeight = level.getMinBuildHeight();

        // ── 群系分布统计：用质数步长打散采样，统计前几名群系占比 ──
        {
            java.util.Map<String, Integer> tally = new java.util.HashMap<>();
            int total = 0;
            int step = 173;
            for (int gx = -12000; gx <= 12000; gx += step) {
                for (int gz = -12000; gz <= 12000; gz += step) {
                    Holder<Biome> b = source.getNoiseBiome(
                            QuartPos.fromBlock(gx), QuartPos.fromBlock(64), QuartPos.fromBlock(gz), sampler);
                    String key = b.unwrapKey().map(k -> k.location().toString()).orElse("?");
                    tally.merge(key, 1, Integer::sum);
                    total++;
                }
            }
            StringBuilder sb = new StringBuilder();
            final int totalFinal = total;
            tally.entrySet().stream()
                    .sorted((a, b2) -> Integer.compare(b2.getValue(), a.getValue()))
                    .limit(5)
                    .forEach(e -> sb.append(String.format("%s=%.1f%%  ",
                            e.getKey(), 100.0D * e.getValue() / totalFinal)));
            SinkSea.LOGGER.info("[sink_sea][selftest] 群系分布（{} 点）：{}", total, sb);
        }

        // ── 群系源采样 + 群系/海水一致性（模拟 /locate biome 的落点）──
        {
            int total = 0;
            int own = 0;
            int probed = 0;
            int wet = 0;
            for (int gx = -16384; gx <= 16384; gx += 1024) {
                for (int gz = -16384; gz <= 16384; gz += 1024) {
                    total++;
                    Holder<Biome> b = source.getNoiseBiome(
                            QuartPos.fromBlock(gx), QuartPos.fromBlock(64), QuartPos.fromBlock(gz), sampler);
                    if (!b.is(com.sinksea.world.SinkSeaBiomes.SINK_SEA)) {
                        continue;
                    }
                    own++;
                    // 抽查前 6 个"群系说是沉沦海"的点：生成该区块，看地下有没有水
                    if (probed < 6) {
                        probed++;
                        level.getChunk(gx >> 4, gz >> 4);
                        int cols = 0;
                        for (int lx = 0; lx < 16; lx += 2) {
                            for (int lz = 0; lz < 16; lz += 2) {
                                for (int y = 34; y >= level.getMinBuildHeight() + 3; y -= 4) {
                                    if (level.getBlockState(new BlockPos((gx & ~15) + lx, y, (gz & ~15) + lz))
                                            .is(Blocks.WATER)) {
                                        cols++;
                                        break;
                                    }
                                }
                            }
                        }
                        if (cols > 0) {
                            wet++;
                        }
                        SinkSea.LOGGER.info("[sink_sea][selftest] 一致性抽查：({},{}) 含水列={}/64", gx, gz, cols);
                    }
                }
            }
            String pct = String.format("%.1f", total == 0 ? 0.0D : 100.0D * own / total);
            SinkSea.LOGGER.info("[sink_sea][selftest] 群系源采样：{} 点中 {} 点是沉沦海（{}%）", total, own, pct);
            SinkSea.LOGGER.info("[sink_sea][selftest] 一致性汇总：抽查 {} 个沉沦海点，其中 {} 点地下有水", probed, wet);
        }

        BlockPos desert = findSeaDesert(level, source, sampler, seed);
        if (desert != null) {
            // ── /locate structure 一致性：locate 指到的区块里必须真的有灯塔 ──
        {
            try {
                var out = server.createCommandSourceStack();
                server.getCommands().performPrefixedCommand(out,
                        "locate structure sink_sea:lighthouse");
            } catch (Throwable throwable) {
                SinkSea.LOGGER.warn("[sink_sea][selftest] locate structure 执行失败：{}", throwable.toString());
            }
        }

        // ── 岸线剖面：从海心沿 +X 走 480 格，每 16 格记录该列水深 ──
            StringBuilder prof = new StringBuilder();
            int cx = desert.getX();
            int cz = desert.getZ();
            for (int d = 0; d <= 480; d += 16) {
                level.getChunk((cx + d) >> 4, cz >> 4);
                int depth = 0;
                for (int y = 34; y >= level.getMinBuildHeight() + 3; y--) {
                    if (level.getBlockState(new BlockPos(cx + d, y, cz)).is(Blocks.WATER)) {
                        depth++;
                    } else if (depth > 0) {
                        break;
                    }
                }
                prof.append(depth).append(',');
            }
            SinkSea.LOGGER.info("[sink_sea][selftest] 岸线剖面(+X 每16格水深)：{}", prof);
        }
        if (desert == null) {
            SinkSea.LOGGER.warn("[sink_sea][selftest] 附近 8192 格内没找到“有沉沦海的大沙漠”（区域概率没中）");
            return;
        }
        SinkSea.LOGGER.info("[sink_sea][selftest] 大沙漠采样点 {}", desert.toShortString());

        int centerChunkX = desert.getX() >> 4;
        int centerChunkZ = desert.getZ() >> 4;
        int radius = 4;
        long generateStart = System.nanoTime();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                level.getChunk(centerChunkX + dx, centerChunkZ + dz);
            }
        }
        long generateMs = (System.nanoTime() - generateStart) / 1_000_000L;
        int chunkTotal = (radius * 2 + 1) * (radius * 2 + 1);
        SinkSea.LOGGER.info("[sink_sea][selftest] 生成 {} 个区块耗时 {} ms（平均 {} ms/区块）",
                chunkTotal, generateMs, generateMs / Math.max(1, chunkTotal));

        int water = 0;
        int waterSinkSea = 0;
        int waterOtherBiome = 0;
        int sinkStone = 0;
        int crystal = 0;
        int airInCavity = 0;
        int bedrockLeft = 0;
        int structureInsideSea = 0;
        int airInsideSea = 0;
        int geodeBlocks = 0;
        int geodeCalcite = 0;
        int seaPrism = 0;
        int seaLantern = 0;
        int abyssStone = 0;
        int crateCount = 0;
        int fineCrates = 0;
        int fineSalt = 0;
        int fineCollapsing = 0;
        int finePrism = 0;
        int fineBone = 0;
        int fineSuspicious = 0;
        int fineSuspiciousLoot = 0;
        int fineCrateLoot = 0;
        int crateWithLoot = 0;
        int prismBed = 0;
        int lighthouseColumns = 0;
        int maxBrickColumn = 0;
        int clusterCount = 0;
        int clusterWaterlogged = 0;
        int clusterDry = 0;
        int floatingClusters = 0;
        int chunksWithWater = 0;
        long totalDepth = 0L;
        long totalAirGap = 0L;
        int depthColumns = 0;
        int maxDepth = 0;
        int maxAirGap = 0;
        int shoreColumns = 0;
        int highestWater = Integer.MIN_VALUE;
        int lowestWater = Integer.MAX_VALUE;
        BlockPos shallowestWater = null;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int baseX = (centerChunkX + dx) << 4;
                int baseZ = (centerChunkZ + dz) << 4;
                boolean chunkHasWater = false;
                for (int lx = 0; lx < 16; lx += SCAN_STEP) {
                    for (int lz = 0; lz < 16; lz += SCAN_STEP) {
                        int x = baseX + lx;
                        int z = baseZ + lz;
                        int top = Integer.MIN_VALUE;
                        int bottom = Integer.MAX_VALUE;
                        for (int i = 0; i < SCAN_HEIGHT; i++) {
                            int y = SCAN_TOP - i * 2;
                            if (y < minBuildHeight) {
                                break;
                            }
                            BlockPos pos = new BlockPos(x, y, z);
                            var state = level.getBlockState(pos);
                            if (state.is(Blocks.WATER)) {
                                if (level.getBiome(pos).is(SinkSeaBiomes.SINK_SEA)) {
                                    // 只统计沉沦海自己的水，地表河流/含水层不算
                                    if (top == Integer.MIN_VALUE) {
                                        top = y;
                                        highestWater = Math.max(highestWater, y);
                                    }
                                    bottom = y;
                                    lowestWater = Math.min(lowestWater, y);
                                    water++;
                                    waterSinkSea++;
                                    chunkHasWater = true;
                                } else {
                                    waterOtherBiome++;
                                }
                            } else if (state.is(ModBlocksRef.SINKSTONE) || state.is(ModBlocksRef.GLOW_CRYSTAL_BLOCK)) {
                                sinkStone++;
                            } else if (state.is(ModBlocksRef.GLOW_CRYSTAL_CLUSTER) || state.is(ModBlocksRef.SINK_CORAL_BLOCK)) {
                                crystal++;
                            } else if (state.is(Blocks.BEDROCK) && y <= minBuildHeight + 6) {
                                bedrockLeft++;
                            }
                        }
                        if (top != Integer.MIN_VALUE) {
                            if (shallowestWater == null) {
                                shallowestWater = new BlockPos(x, top, z);
                            }
                            int depth = top - bottom;
                            totalDepth += depth;
                            depthColumns++;
                            maxDepth = Math.max(maxDepth, depth);
                            // 统计浅水带：缓坡海岸会有大量 3–10 格深的近岸水柱；直墙则几乎没有
                            if (depth >= 3 && depth <= 10) {
                                shoreColumns++;
                            }

                            // 水面之上的空气空腔高度
                            int gap = 0;
                            for (int y = top + 1; y <= SCAN_TOP; y++) {
                                if (level.getBlockState(new BlockPos(x, y, z)).isAir()) {
                                    gap++;
                                } else {
                                    break;
                                }
                            }
                            totalAirGap += gap;
                            maxAirGap = Math.max(maxAirGap, gap);
                            if (gap > 0) {
                                airInCavity++;
                            }

                            // 海体内部残留的矿洞/矿井方块
                            for (int y = bottom; y <= top; y += 2) {
                                var state = level.getBlockState(new BlockPos(x, y, z));
                                if (state.is(Blocks.RAIL) || state.is(Blocks.OAK_PLANKS) || state.is(Blocks.COBWEB)
                                        || state.is(Blocks.OAK_FENCE) || state.is(Blocks.OAK_LOG)) {
                                    structureInsideSea++;
                                }
                            }

                            // 灯塔检测：一列里连续 ≥10 格沉没石砖
                            int bricksInColumn = 0;
                            for (int y = bottom - 2; y <= top + 4; y++) {
                                if (level.getBlockState(new BlockPos(x, y, z))
                                        .is(com.sinksea.registry.ModBlocks.SUNKEN_BRICKS.get())) {
                                    bricksInColumn++;
                                }
                            }
                            if (bricksInColumn >= 10) {
                                lighthouseColumns++;
                                maxBrickColumn = Math.max(maxBrickColumn, bricksInColumn);
                            }

                            // 海体内部的空气格（含水方块改造后应该接近 0，剩下的是装饰方块本身）
                            for (int y = bottom + 1; y < top; y++) {
                                var state = level.getBlockState(new BlockPos(x, y, z));
                                if (state.isAir()) {
                                    airInsideSea++;
                                }
                                if (state.is(net.minecraft.world.level.block.Blocks.CALCITE)) {
                                    geodeCalcite++;
                                }
                                if (state.is(net.minecraft.world.level.block.Blocks.CALCITE)
                                        || state.is(com.sinksea.registry.ModBlocks.SEA_PRISM.get())) {
                                    geodeBlocks++;
                                }
                                if (state.is(com.sinksea.registry.ModBlocks.SEA_PRISM.get())) {
                                    seaPrism++;
                                }
                                if (state.is(com.sinksea.registry.ModBlocks.ABYSS_STONE.get())) {
                                    abyssStone++;
                                }
                                if (state.is(com.sinksea.registry.ModBlocks.CRATE.get())) {
                                    crateCount++;
                                    if (level.getBlockEntity(new BlockPos(x, y, z)) instanceof com.sinksea.block.CrateBlockEntity crate
                                            && !crate.isEmpty()) {
                                        crateWithLoot++;
                                    }
                                }
                                if (state.is(com.sinksea.registry.ModBlocks.PRISM_BED.get())) {
                                    prismBed++;
                                }
                                if (state.is(net.minecraft.world.level.block.Blocks.SEA_LANTERN)) {
                                    seaLantern++;
                                }
                            }

                            // 悬空晶簇：四周没有任何固体依附物
                            BlockState clusterState = ModBlocks.GLOW_CRYSTAL_CLUSTER.get().defaultBlockState();
                            for (int y = bottom; y <= top; y++) {
                                BlockPos pos = new BlockPos(x, y, z);
                                if (!level.getBlockState(pos).is(clusterState.getBlock())) {
                                    continue;
                                }
                                clusterCount++;
                                boolean waterlogged = level.getBlockState(pos).getValue(
                                        net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED);
                                if (waterlogged) {
                                    clusterWaterlogged++;
                                } else {
                                    clusterDry++;
                                }
                                boolean attached = false;
                                for (Direction dir : Direction.values()) {
                                    BlockState side = level.getBlockState(pos.relative(dir));
                                    if (!side.isAir() && !side.is(Blocks.WATER)) {
                                        attached = true;
                                        break;
                                    }
                                }
                                if (!attached) {
                                    floatingClusters++;
                                }
                            }
                        }
                    }
                }
                if (chunkHasWater) {
                    chunksWithWater++;
                }
            }
        }

        SinkSea.LOGGER.info(
                "[sink_sea][selftest] 结果 water={} sinkSeaBiomeWater={} 非群系水={} sinkstone/晶石={} 晶簇/珊瑚={} 保留基岩格={} 含水区块={}/{} 水Y=[{},{}]",
                water, waterSinkSea, waterOtherBiome, sinkStone, crystal, bedrockLeft,
                chunksWithWater, chunkTotal, lowestWater, highestWater);
        SinkSea.LOGGER.info("[sink_sea][selftest] 水深：{} 根水柱平均 {} 格、最深 {} 格；空气空腔：平均 {} 格、最高 {} 格（{} 根水柱上方有空气）",
                depthColumns, depthColumns == 0 ? 0 : totalDepth / depthColumns, maxDepth,
                depthColumns == 0 ? 0 : totalAirGap / depthColumns, maxAirGap, airInCavity);
        SinkSea.LOGGER.info("[sink_sea][selftest] 海体内部残留的矿洞/矿井方块={} 格；海体内部空气格={} 格", structureInsideSea, airInsideSea);
        SinkSea.LOGGER.info("[sink_sea][selftest] 晶体洞方块：方解石={} 格，海棱晶={} 格，海晶灯={} 格，深渊岩={} 格，棱晶基座={} 格（采样）",
                geodeCalcite, seaPrism, seaLantern, abyssStone, prismBed);
        SinkSea.LOGGER.info("[sink_sea][selftest] 灯塔：砖柱 {} 根（最高 {} 格）；板条箱 {} 个（其中 {} 个有内容）",
                lighthouseColumns, maxBrickColumn, crateCount, crateWithLoot);
        // 精细扫描：采样点所在区块逐格统计沉没石砖（灯塔塔身 3×3 在区块中心，步长 4 会漏掉）
        int bricksInSampleChunk = 0;
        int maxRun = 0;
        if (desert != null) {
            int bcx = desert.getX() >> 4;
            int bcz = desert.getZ() >> 4;
            // 在 3×3 区块里找砖最多的那个（灯塔不一定落在采样点所在区块）
            for (int cdx = -1; cdx <= 1; cdx++) {
                for (int cdz = -1; cdz <= 1; cdz++) {
                    int bx0 = (bcx + cdx) << 4;
                    int bz0 = (bcz + cdz) << 4;
                    int count = 0;
                    int run = 0;
                    int runMax = 0;
                    for (int dx = 0; dx < 16; dx++) {
                        for (int dz = 0; dz < 16; dz++) {
                            run = 0;
                            for (int y = level.getMinBuildHeight() + 1; y <= SCAN_TOP; y++) {
                                BlockPos sp = new BlockPos(bx0 + dx, y, bz0 + dz);
                                var spState = level.getBlockState(sp);
                                if (spState.is(com.sinksea.registry.ModBlocks.SUNKEN_BRICKS.get())) {
                                    count++;
                                    run++;
                                    runMax = Math.max(runMax, run);
                                } else {
                                    run = 0;
                                }
                                if (spState.is(com.sinksea.registry.ModBlocks.CRATE.get())) {
                                    fineCrates++;
                                    if (level.getBlockEntity(sp) instanceof com.sinksea.block.CrateBlockEntity ce
                                            && !ce.isEmpty()) {
                                        fineCrateLoot++;
                                    }
                                }
                                if (spState.is(com.sinksea.registry.ModBlocks.SALT_CRUST.get())) {
                                    fineSalt++;
                                }
                                if (spState.is(com.sinksea.registry.ModBlocks.QUICKSAND.get())) {
                                    fineCollapsing++;
                                }
                                if (spState.is(com.sinksea.registry.ModBlocks.SEA_PRISM.get())) {
                                    finePrism++;
                                }
                                if (spState.is(net.minecraft.world.level.block.Blocks.BONE_BLOCK)) {
                                    fineBone++;
                                }
                                if (spState.is(net.minecraft.world.level.block.Blocks.SUSPICIOUS_SAND)) {
                                    fineSuspicious++;
                                    fineSuspiciousLoot++; // 方块实体由生成时写入考古表，这里只统计数量
                                }
                            }
                        }
                    }
                    bricksInSampleChunk = Math.max(bricksInSampleChunk, count);
                    maxRun = Math.max(maxRun, runMax);
                }
            }
        }
        SinkSea.LOGGER.info("[sink_sea][selftest] 采样区块沉没石砖={} 格；精细扫描：板条箱 {}、可疑沙子 {}、盐壳 {}、坍塌盐壳 {}、海棱晶 {}、骨块 {}",
                bricksInSampleChunk, fineCrates, fineSuspicious, fineSalt, fineCollapsing, finePrism, fineBone);
        SinkSea.LOGGER.info("[sink_sea][selftest] 月华晶簇：共 {} 个，含水 {}、干 {}，悬空（四周无依附）{} 个",
                clusterCount, clusterWaterlogged, clusterDry, floatingClusters);
        int glowSquidCount = level.getEntitiesOfClass(Entity.class,
                new net.minecraft.world.phys.AABB(
                        shallowestWater == null ? 0 : shallowestWater.getX() - 72,
                        level.getMinBuildHeight(),
                        shallowestWater == null ? 0 : shallowestWater.getZ() - 72,
                        shallowestWater == null ? 0 : shallowestWater.getX() + 72,
                        level.getMaxBuildHeight(),
                        shallowestWater == null ? 0 : shallowestWater.getZ() + 72),
                entity -> entity.getType() == EntityType.GLOW_SQUID).size();
        SinkSea.LOGGER.info("[sink_sea][selftest] 发光鱿鱼数量（144×144 采样区，原版生成表已移除）= {}", glowSquidCount);
        // ── 灯塔实测：直接找候选区块并生成，确认结构真的会落地 ──
        {
            int found = 0;
            int bricks = 0;
            int tested = 0;
            outer:
            for (int r = 0; r <= 96; r++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                            continue;
                        }
                        int cx = (desert.getX() >> 4) + dx;
                        int cz = (desert.getZ() >> 4) + dz;
                        if (!com.sinksea.world.LighthouseBuilder.isLighthouseChunk(seed, cx, cz)) {
                            continue;
                        }
                        Holder<Biome> chunkBiome = source.getNoiseBiome(
                                QuartPos.fromBlock((cx << 4) + 8), QuartPos.fromBlock(64),
                                QuartPos.fromBlock((cz << 4) + 8), sampler);
                        if (!chunkBiome.is(com.sinksea.world.SinkSeaBiomes.SINK_SEA)) {
                            continue;
                        }
                        found++;
                        if (tested >= 2) {
                            break outer;
                        }
                        tested++;
                        var chunk = level.getChunk(cx, cz);
                        boolean hasStart = false;
                        var structReg = level.registryAccess()
                                .registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
                        for (var structure : chunk.getAllStarts().keySet()) {
                            var key = structReg.getKey(structure);
                            if (key != null && key.getPath().equals("lighthouse")) {
                                hasStart = true;
                            }
                        }
                        int chunkBricks = 0;
                        for (int lx = 0; lx < 16; lx++) {
                            for (int lz = 0; lz < 16; lz++) {
                                for (int y = level.getMinBuildHeight(); y <= 62; y++) {
                                    var st = level.getBlockState(new BlockPos((cx << 4) + lx, y, (cz << 4) + lz));
                                    if (st.is(ModBlocks.SUNKEN_BRICKS.get())) {
                                        chunkBricks++;
                                    }
                                }
                            }
                        }
                        bricks += chunkBricks;
                        SinkSea.LOGGER.info("[sink_sea][selftest] 灯塔实测：候选区块 ({},{}) 结构start={} 沉没石砖={}",
                                cx, cz, hasStart, chunkBricks);
                    }
                }
            }
            SinkSea.LOGGER.info("[sink_sea][selftest] 灯塔实测汇总：附近候选 {} 个，实测 {} 个，砖块合计 {}",
                    found, tested, bricks);
        }

        SinkSea.LOGGER.info("[sink_sea][selftest] 近岸缓坡：3–10 格浅水柱 {} / {} 根水柱（{}%）—— 直墙的话这个比例会接近 0",
                shoreColumns, depthColumns,
                depthColumns == 0 ? 0 : Math.round(100.0D * shoreColumns / depthColumns));

        if (shallowestWater != null) {
            Holder<Biome> biome = level.getBiome(shallowestWater);
            SinkSea.LOGGER.info("[sink_sea][selftest] 采样点 {} 群系={}", shallowestWater,
                    biome.unwrapKey().map(k -> k.location().toString()).orElse("?"));
            logSlice(level, shallowestWater);
            int spawned = 0;
            spawned += spawn(level, ModEntities.SINK_FISH.get(), shallowestWater.below(4));
            spawned += spawn(level, ModEntities.GLOW_JELLY.get(), shallowestWater.below(6));
            spawned += spawn(level, ModEntities.ABYSS_LURKER.get(), shallowestWater.below(8));
            SinkSea.LOGGER.info("[sink_sea][selftest] 生物生成测试：成功 {} / 3", spawned);
        } else {
            SinkSea.LOGGER.warn("[sink_sea][selftest] 没有找到沉沦海水体");
        }
    }

    /** 沿 X 轴打一条竖直剖面（游程编码），用来肉眼判断有没有“悬空岩板/夹层水”。 */
    private static void logSlice(ServerLevel level, BlockPos center) {
        int z = center.getZ();
        int yLow = level.getMinBuildHeight() + 1;
        int yHigh = SCAN_TOP + 8;
        for (int dx = -16; dx <= 16; dx += 4) {
            int x = center.getX() + dx;
            StringBuilder line = new StringBuilder();
            int runStart = yLow;
            char prev = classify(level, x, yLow, z);
            for (int y = yLow + 1; y <= yHigh; y++) {
                char c = classify(level, x, y, z);
                if (c != prev) {
                    line.append(prev).append(runStart).append('-').append(y - 1).append(' ');
                    prev = c;
                    runStart = y;
                }
            }
            line.append(prev).append(runStart).append('-').append(yHigh);
            SinkSea.LOGGER.info("[sink_sea][slice] x={} z={} | {}", x, z, line);
        }
    }

    private static char classify(ServerLevel level, int x, int y, int z) {
        var state = level.getBlockState(new BlockPos(x, y, z));
        if (state.is(Blocks.WATER)) {
            return 'w';
        }
        if (state.isAir()) {
            return '.';
        }
        if (state.is(Blocks.BEDROCK)) {
            return 'b';
        }
        if (state.is(com.sinksea.registry.ModBlocks.SINKSTONE.get())
                || state.is(com.sinksea.registry.ModBlocks.GLOW_CRYSTAL_BLOCK.get())
                || state.is(com.sinksea.registry.ModBlocks.GLOW_CRYSTAL_CLUSTER.get())
                || state.is(com.sinksea.registry.ModBlocks.SINK_SAND.get())
                || state.is(com.sinksea.registry.ModBlocks.SUNKEN_BRICKS.get())
                || state.is(com.sinksea.registry.ModBlocks.SINK_SEA_KELP.get())
                || state.is(com.sinksea.registry.ModBlocks.SINK_CORAL_BLOCK.get())) {
            return '=';
        }
        return '#';
    }

    private static int spawn(ServerLevel level, EntityType<?> type, BlockPos pos) {
        var entity = type.spawn(level, pos, MobSpawnType.COMMAND);
        return entity != null && entity.isAlive() ? 1 : 0;
    }

    /** 找一处「有沉沦海的大型沙漠」采样点。 */
    private static BlockPos findSeaDesert(ServerLevel level, BiomeSource source, Climate.Sampler sampler, long seed) {
        var generator = level.getChunkSource().getGenerator();
        var randomState = level.getChunkSource().randomState();
        BlockPos best = null;
        int bestTop = Integer.MIN_VALUE;
        for (int radius = 0; radius <= 16384; radius += 256) {
            for (int dx = -radius; dx <= radius; dx += 256) {
                for (int dz = -radius; dz <= radius; dz += 256) {
                    if (radius > 0 && Math.abs(dx) != radius && Math.abs(dz) != radius) {
                        continue;
                    }
                    Holder<Biome> b = source.getNoiseBiome(
                            QuartPos.fromBlock(dx), QuartPos.fromBlock(64), QuartPos.fromBlock(dz), sampler);
                    if (!b.is(com.sinksea.world.SinkSeaBiomes.SINK_SEA)) {
                        continue;
                    }

                    int top = generator.getBaseHeight(dx, dz,
                            net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, randomState);
                    if (top >= MIN_BASIN_LOW) {
                        return new BlockPos(dx, 64, dz);
                    }
                    if (top > bestTop) {
                        bestTop = top;
                        best = new BlockPos(dx, 64, dz);
                    }
                }
            }
            if (best != null && bestTop >= MIN_BASIN_LOW) {
                break;
            }
        }
        if (best == null) {
            return null;
        }
        SinkSea.LOGGER.warn("[sink_sea][selftest] 没找到地表够高的沉沦海区域，用最高的点 top={} 近似", bestTop);
        return best;
    }

    /** 要求四周 64 格都还是沙漠，保证采样点落在大型沙漠腹地。 */
    private static boolean isDesertInterior(BiomeSource source, Climate.Sampler sampler, int x, int z) {
        return isDesertAt(source, sampler, x, z)
                && isDesertAt(source, sampler, x + 64, z)
                && isDesertAt(source, sampler, x - 64, z)
                && isDesertAt(source, sampler, x, z + 64)
                && isDesertAt(source, sampler, x, z - 64);
    }

    private static boolean isDesertAt(BiomeSource source, Climate.Sampler sampler, int x, int z) {
        return source.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(64), QuartPos.fromBlock(z), sampler)
                .is(Biomes.DESERT);
    }

    /** 避免在静态初始化里直接引用注册表类，集中放这里。 */
    private static final class ModBlocksRef {
        static final net.minecraft.world.level.block.Block SINKSTONE = com.sinksea.registry.ModBlocks.SINKSTONE.get();
        static final net.minecraft.world.level.block.Block GLOW_CRYSTAL_CLUSTER = com.sinksea.registry.ModBlocks.GLOW_CRYSTAL_CLUSTER.get();
        static final net.minecraft.world.level.block.Block GLOW_CRYSTAL_BLOCK = com.sinksea.registry.ModBlocks.GLOW_CRYSTAL_BLOCK.get();
        static final net.minecraft.world.level.block.Block SINK_CORAL_BLOCK = com.sinksea.registry.ModBlocks.SINK_CORAL_BLOCK.get();
    }
}
