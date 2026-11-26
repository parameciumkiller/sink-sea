package com.sinksea.world;

import com.sinksea.registry.ModBlocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * 沉没灯塔：位置判定 + 塔身/内部装饰 + 板条箱。
 *
 * <p>原本挤在 {@link SinkSeaFeature} 的 1200 行里，现在独立出来；
 * 结构侧（{@code SinkSeaSite}）只做定位，内容全部由本类的 {@link #place} 建造。</p>
 */
public final class LighthouseBuilder {
    private LighthouseBuilder() {
    }

    public static boolean isLighthouseChunk(long seed, int chunkX, int chunkZ) {
        double roll = SinkSeaShape.random01(seed ^ 0x5EED_7A10L, chunkX, chunkZ);
        int lhSpacing = com.sinksea.SinkSeaConfig.lighthouseSpacing();
        for (int dx = -lhSpacing; dx <= lhSpacing; dx++) {
            for (int dz = -lhSpacing; dz <= lhSpacing; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                double other = SinkSeaShape.random01(seed ^ 0x5EED_7A10L, chunkX + dx, chunkZ + dz);
                if (other < roll) {
                    return false;
                }
                if (other == roll && (chunkX + dx < chunkX || (chunkX + dx == chunkX && chunkZ + dz < chunkZ))) {
                    return false;
                }
            }
        }
        return true;
    }

    public static void place(WorldGenLevel level, long seed, int minX, int minZ, int minBuildHeight,
                                  BiomeSource source, Climate.Sampler sampler,
                                  net.minecraft.world.level.chunk.ChunkGenerator generator,
                                  RandomState randomState) {
        int chunkX = minX >> 4;
        int chunkZ = minZ >> 4;
        if (!isLighthouseChunk(seed, chunkX, chunkZ)) {
            return;
        }
        int cx = minX + 8;
        int cz = minZ + 8;
        double mask = SinkSeaFeature.shoreMaskAt(source, sampler, seed, cx, cz);
        if (mask <= 0.01D) {
            return;
        }
        // 与结构侧 SinkSeaSite 用同一个高度来源（噪声高度），
        // 否则边界处会出现"locate structure 指过去、但那里没有灯塔"。
        int terrainTop = generator.getBaseHeight(cx, cz, Heightmap.Types.OCEAN_FLOOR_WG, level, randomState);
        SinkSeaShape.Column column = SinkSeaShape.column(seed, cx, cz, mask, terrainTop, minBuildHeight);
        if (!column.hasSea() || column.waterDepth() < 30) {
            return;
        }

        BlockState bricks = ModBlocks.SUNKEN_BRICKS.get().defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState lantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState lamp = ModBlocks.RUSTED_LAMP.get().defaultBlockState();
        BlockState crystal = ModBlocks.GLOW_CRYSTAL_BLOCK.get().defaultBlockState();
        BlockState pillar = ModBlocks.BROKEN_PILLAR.get().defaultBlockState();
        BlockState prismBed = ModBlocks.PRISM_BED.get().defaultBlockState();
        BlockState prism = ModBlocks.SEA_PRISM.get().defaultBlockState();
        BlockState shellSand = ModBlocks.SHELL_SAND.get().defaultBlockState();
        BlockState coral = ModBlocks.SINK_CORAL_BLOCK.get().defaultBlockState();

        int bottom = column.waterBottom();
        // 完全在水面以下：塔顶至少比海平面低 3 格
        int topLimit = column.waterTop() - 3;
        if (topLimit - bottom < 20) {
            return;
        }
        double baseR = 6.0D;
        double topR = 2.0D;

        // ── 1) 基座：两道圆形台阶，一半埋进海床 ─────────────────────────────
        for (int y = bottom - 2; y <= bottom + 1; y++) {
            double r = (y <= bottom - 1) ? baseR : baseR - 1.0D;
            SinkSeaFeature.ring(level, cx, cz, y, r, bricks);
        }
        // 基座顶面铺一圈沉沙，作为“被掩埋”的沉积层
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > 4.0D && d < 6.0D) {
                    BlockPos pos = new BlockPos(cx + dx, bottom + 1, cz + dz);
                    if (level.getBlockState(pos).is(Blocks.WATER)) {
                        level.setBlock(pos, shellSand, 2);
                    }
                }
            }
        }

        // ── 2) 塔身：从 baseR 逐层收窄到 topR ──────────────────────────────
        int shaftBottom = bottom + 2;
        int shaftTop = topLimit - 12;
        int shaftSpan = Math.max(1, shaftTop - shaftBottom);
        for (int y = shaftBottom; y <= shaftTop; y++) {
            double t = (double) (y - shaftBottom) / shaftSpan;
            // 上段保持直筒（半径 >= 3），内部空间才够放螺旋楼梯
            double r = Math.max(3.0D, baseR - 1.2D - (baseR - 1.2D - topR) * t);
            boolean band = ((y - shaftBottom) % 8 == 0);
            SinkSeaFeature.ring(level, cx, cz, y, band ? r + 0.45D : r, band ? calcite : bricks);
            // 破洞：随机缺块（相邻区块不影响，因为整塔在本区块内）
            if (!band) {
                for (int dx = -(int) Math.ceil(r); dx <= (int) Math.ceil(r); dx++) {
                    for (int dz = -(int) Math.ceil(r); dz <= (int) Math.ceil(r); dz++) {
                        double d = Math.sqrt(dx * dx + dz * dz);
                        if (Math.abs(d - r) > 0.5D) {
                            continue;
                        }
                        BlockPos pos = new BlockPos(cx + dx, y, cz + dz);
                        if (!level.getBlockState(pos).is(bricks.getBlock())) {
                            continue;
                        }
                        double n = SinkSeaShape.random01(seed ^ 0x5EED_7B00L, cx + dx, y * 31 + cz + dz);
                        if (n > 0.93D) {
                            // 破洞处要么留水（缺口），要么长珊瑚/棱晶
                            if (n > 0.975D) {
                                level.setBlock(pos, coral, 2);
                            } else if (n > 0.955D) {
                                level.setBlock(pos, prismBed, 2);
                                SinkSeaFeature.placePrismNeighbour(level, pos, prism);
                            } else {
                                level.setBlock(pos, Blocks.WATER.defaultBlockState(), 2);
                            }
                        }
                    }
                }
            }
        }

        // ── 3) 观景台：外挑一圈，四角铜灯（只放 1 格高，避免与灯室同高挡光） ──
        int galleryY = shaftTop + 1;
        SinkSeaFeature.ring(level, cx, cz, galleryY, topR + 1.6D, bricks);
        for (int[] dir : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int px = cx + (int) Math.round(dir[0] * (topR + 1.4D));
            int pz = cz + (int) Math.round(dir[1] * (topR + 1.4D));
            level.setBlock(new BlockPos(px, galleryY + 1, pz), lamp, 2);
        }

        // ── 4) 灯室：砖墙留四面窗口，海晶灯放在**灯室内部** ─────────────────
        for (int y = galleryY + 1; y <= galleryY + 3; y++) {
            int r = (int) Math.round(topR);
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (Math.abs(d - topR) > 0.5D) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(cx + dx, y, cz + dz);
                    boolean window = y == galleryY + 2 && (dx == 0 || dz == 0);
                    if (window) {
                        level.setBlock(pos, Blocks.WATER.defaultBlockState(), 2);
                    } else {
                        level.setBlock(pos, bricks, 2);
                    }
                }
            }
        }
        // 灯室内部：中央一盏灯，四面再各放一盏（透过窗口就能看到）
        level.setBlock(new BlockPos(cx, galleryY + 1, cz), lantern, 2);
        level.setBlock(new BlockPos(cx, galleryY + 2, cz), lantern, 2);
        for (int[] dir : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            BlockPos pos = new BlockPos(cx + dir[0], galleryY + 2, cz + dir[1]);
            if (level.getBlockState(pos).is(Blocks.WATER)) {
                level.setBlock(pos, lantern, 2);
            }
        }

        // ── 5) 穹顶：半径逐层收拢，灾难中缺了一角 ──────────────────────────
        int domeBase = galleryY + 4;
        for (int i = 0; i < 3; i++) {
            double r = Math.max(0.0D, topR - i * 0.8D);
            int y = domeBase + i;
            if (r <= 0.2D) {
                level.setBlock(new BlockPos(cx, y, cz), calcite, 2);
            } else {
                SinkSeaFeature.ring(level, cx, cz, y, r, calcite);
            }
        }
        // 削掉穹顶东北角（灾难痕迹）
        for (int i = 0; i < 2; i++) {
            int y = domeBase + i;
            level.setBlock(new BlockPos(cx + 1, y, cz + 1), Blocks.WATER.defaultBlockState(), 2);
            if (i == 0) {
                level.setBlock(new BlockPos(cx + 1, y, cz), Blocks.WATER.defaultBlockState(), 2);
            }
        }
        // 塔尖
        level.setBlock(new BlockPos(cx, domeBase + 3, cz), pillar, 2);

        // ── 6) 内饰：分层地板、铜灯、中央脊椎、底部晶体 ──────────────────────
        decorateInterior(level, seed, cx, cz, bottom, shaftBottom, shaftTop, baseR, topR,
                bricks, calcite, lamp, lantern, prismBed, prism);

        // ── 7) 废墟散布：碎石、倒柱、棱晶、珊瑚 ─────────────────────────────
        for (int i = 0; i < 18; i++) {
            double a = SinkSeaShape.random01(seed ^ 0x5EED_7C00L, cx + i, cz) * Math.PI * 2.0D;
            double rr = 7.0D + SinkSeaShape.random01(seed ^ 0x5EED_7C01L, cx, cz + i) * 5.0D;
            int px = cx + (int) Math.round(Math.cos(a) * rr);
            int pz = cz + (int) Math.round(Math.sin(a) * rr);
            if (Math.abs(px - cx) > 7 || Math.abs(pz - cz) > 7) {
                continue; // 保证不出区块（区块中心 ±7 以内安全）
            }
            double kind = SinkSeaShape.random01(seed ^ 0x5EED_7C02L, px, pz);
            int py = bottom + 1;
            BlockPos pos = new BlockPos(px, py, pz);
            if (!level.getBlockState(pos).is(Blocks.WATER)) {
                continue;
            }
            if (kind > 0.72D) {
                level.setBlock(pos, bricks, 2);
            } else if (kind > 0.55D) {
                level.setBlock(pos, pillar, 2);
            } else if (kind > 0.34D) {
                level.setBlock(pos, shellSand, 2);
            } else if (kind > 0.18D) {
                level.setBlock(pos, prismBed, 2);
                SinkSeaFeature.placePrismNeighbour(level, pos, prism);
            } else {
                level.setBlock(pos, coral, 2);
            }
        }
    }

    private static void decorateInterior(WorldGenLevel level, long seed, int cx, int cz,
                                            int bottom, int shaftBottom, int shaftTop,
                                            double baseR, double topR,
                                            BlockState bricks, BlockState calcite, BlockState lamp,
                                            BlockState lantern, BlockState prismBed, BlockState prism) {
        int span = Math.max(1, shaftTop - shaftBottom);

        // 底部大厅：整块砖地板（气泡柱的底座）
        double rHall = Math.max(2.0D, baseR - 2.2D);
        int ri = (int) Math.floor(rHall);
        for (int dx = -ri; dx <= ri; dx++) {
            for (int dz = -ri; dz <= ri; dz++) {
                if (Math.sqrt(dx * dx + dz * dz) > rHall) {
                    continue;
                }
                BlockPos pos = new BlockPos(cx + dx, bottom + 1, cz + dz);
                if (level.getBlockState(pos).is(Blocks.WATER)) {
                    level.setBlock(pos, bricks, 2);
                }
            }
        }
        // 电梯底座：改为不放灵魂沙（让玩家自己游上去）；这里保留一块砖地板

        // 贴墙环形平台：每 7 格一层，内缘留大片缺口给气泡柱通行
        for (int y = bottom + 8; y <= shaftTop - 2; y += 7) {
            double t = (double) (y - shaftBottom) / span;
            double rWall = Math.max(3.0D, baseR - 1.2D - (baseR - 1.2D - topR) * t);
            double rOut = rWall - 0.5D;
            double rIn = Math.max(1.6D, rOut - 2.2D);   // 中心敞开 ≈ 直径 3 格
            int ro = (int) Math.ceil(rOut);
            for (int dx = -ro; dx <= ro; dx++) {
                for (int dz = -ro; dz <= ro; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > rOut || d < rIn) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(cx + dx, y, cz + dz);
                    if (level.getBlockState(pos).is(Blocks.WATER)) {
                        level.setBlock(pos, bricks, 2);
                    }
                }
            }
            // 每层墙内壁挂一盏海晶灯（朝内，光线不被挡住）
            int lx = cx + (int) Math.round(rIn + 0.4D);
            int lz = cz;
            BlockPos lampPos = new BlockPos(lx, y + 1, lz);
            if (level.getBlockState(lampPos).is(Blocks.WATER)) {
                level.setBlock(lampPos, lantern, 2);
            }
            // 对角再补一盏，保证一层有两处光
            BlockPos lampPos2 = new BlockPos(cx - (int) Math.round(rIn + 0.4D), y + 1, cz);
            if (level.getBlockState(lampPos2).is(Blocks.WATER)) {
                level.setBlock(lampPos2, lantern, 2);
            }

            // 板条箱：这一层可能有 0 / 1 / 2 个
            int crateCount = SinkSeaFeature.rollCrateCount(seed, cx, cz, y);
            for (int i = 0; i < crateCount; i++) {
                double a = SinkSeaShape.random01(seed ^ 0x5EED_7E00L, cx + i, y) * Math.PI * 2.0D;
                double rr = rIn + (rOut - rIn) * 0.55D;
                int px = cx + (int) Math.round(Math.cos(a) * rr);
                int pz = cz + (int) Math.round(Math.sin(a) * rr);
                BlockPos cratePos = new BlockPos(px, y + 1, pz);
                if (!level.getBlockState(cratePos).is(Blocks.WATER)) {
                    continue;
                }
                level.setBlock(cratePos, ModBlocks.CRATE.get().defaultBlockState(), 2);
                if (level.getBlockEntity(cratePos) instanceof com.sinksea.block.CrateBlockEntity crate) {
                    net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(
                            seed ^ (long) px * 341873128712L ^ (long) pz * 132897987541L ^ y);
                    for (ItemStack stack : CrateLoot.roll(level.getLevel().getServer(), random, CrateLoot.Kind.LIGHTHOUSE)) {
                        crate.insert(stack);
                    }
                }
            }
        }

        // 底层：晶体生长（棱晶基座 + 海棱晶），沿大厅边缘布置
        for (int i = 0; i < 6; i++) {
            double a = SinkSeaShape.random01(seed ^ 0x5EED_7D00L, cx + i, cz) * Math.PI * 2.0D;
            double rr = 1.8D + SinkSeaShape.random01(seed ^ 0x5EED_7D01L, cx, cz + i) * 2.0D;
            int px = cx + (int) Math.round(Math.cos(a) * rr);
            int pz = cz + (int) Math.round(Math.sin(a) * rr);
            BlockPos pos = new BlockPos(px, bottom + 2, pz);
            if (level.getBlockState(pos).is(Blocks.WATER)) {
                level.setBlock(pos, prismBed, 2);
                SinkSeaFeature.placePrismNeighbour(level, pos, prism);
            }
        }
    }
}
