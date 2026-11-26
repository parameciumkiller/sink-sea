package com.sinksea.world;

import com.sinksea.registry.ModBlocks;
import com.sinksea.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import java.util.Random;

/**
 * 退潮荒漠遗址的生成片段：按 {@code kind} 造出 **尸骨 / 遗迹残件 / 风蚀高地**。
 */
public class ScorchedSitePiece extends StructurePiece {
    private final String kind;
    private final int rotation;

    /** 反序列化用（结构本身不靠它重建内容，但接口要求）。 */
    public ScorchedSitePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructures.SCORCHED_SITE_PIECE.get(), tag.getInt("genDepth"),
                boxOf(tag.getString("kind"), tag.getInt("ox"), tag.getInt("oz")));
        this.kind = tag.getString("kind");
        this.rotation = tag.getInt("rot");
        // 必须设置朝向：placeBlock 内部用 rotation/mirror 做坐标换算，null 会直接 NPE
        this.setOrientation(Direction.NORTH);
    }

    public ScorchedSitePiece(String kind, ChunkPos chunkPos, int rotation) {
        super(ModStructures.SCORCHED_SITE_PIECE.get(), 0,
                boxOf(kind, chunkPos.getMinBlockX() + 8, chunkPos.getMinBlockZ() + 8));
        this.kind = kind;
        this.rotation = rotation;
        this.setOrientation(Direction.NORTH);
    }

    /** 每种遗址的包围盒（以中心点为准）。 */
    private static BoundingBox boxOf(String kind, int cx, int cz) {
        // 竖直范围收在"沙漠地表附近"，避免 beard_thin 把整根柱子都当成结构范围
        return switch (kind) {
            case "bones" -> new BoundingBox(cx - 4, 40, cz - 4, cx + 5, 160, cz + 5);
            case "ruins" -> new BoundingBox(cx - 8, 40, cz - 8, cx + 8, 160, cz + 8);
            default -> new BoundingBox(cx - 14, 40, cz - 14, cx + 14, 200, cz + 14);
        };
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString("kind", this.kind);
        tag.putInt("rot", this.rotation);
        tag.putInt("ox", this.boundingBox.getCenter().getX());
        tag.putInt("oz", this.boundingBox.getCenter().getZ());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
        int cx = this.boundingBox.getCenter().getX();
        int cz = this.boundingBox.getCenter().getZ();
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx, cz);
        switch (this.kind) {
            case "bones" -> buildBones(level, box, random, cx, cz, top, this.rotation);
            case "ruins" -> buildRuins(level, box, random, cx, cz, top);
            default -> buildMound(level, box, random, cx, cz, top);
        }
    }

    // ── 尸骨：5×4×6 的模板（用户提供的结构） ─────────────────

    private static final String[][] BONE_LAYERS = {
            {"B.B.B", "...h.", ".....", ".b...", ".....", "B.B.B"},
            {"B.B.B", ".....", ".....", ".....", ".....", "B.B.B"},
            {"....f", "B.B.B", ".....", ".....", "B.B.B", "....."},
            {".....", ".....", ".....", ".....", "..b..", "....."},
    };

    private void buildBones(WorldGenLevel level, BoundingBox box, RandomSource random,
                            int cx, int cz, int top, int rotation) {
        BlockState bone = Blocks.BONE_BLOCK.defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);

        for (int y = 0; y < BONE_LAYERS.length; y++) {
            String[] layer = BONE_LAYERS[y];
            for (int z = 0; z < layer.length; z++) {
                String row = layer[z];
                for (int x = 0; x < row.length(); x++) {
                    char c = row.charAt(x);
                    if (c == '.') {
                        continue;
                    }
                    int ox = x - 2;
                    int oz = z - 3;
                    int rx;
                    int rz;
                    switch (rotation) {
                        case 1 -> {
                            rx = -oz;
                            rz = ox;
                        }
                        case 2 -> {
                            rx = -ox;
                            rz = -oz;
                        }
                        case 3 -> {
                            rx = oz;
                            rz = -ox;
                        }
                        default -> {
                            rx = ox;
                            rz = oz;
                        }
                    }
                    BlockState state = switch (c) {
                        case 'B' -> bone;
                        case 'b' -> Blocks.DEAD_BUBBLE_CORAL.defaultBlockState()
                                .setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE);
                        case 'h' -> Blocks.DEAD_HORN_CORAL.defaultBlockState()
                                .setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE);
                        case 'f' -> Blocks.DEAD_TUBE_CORAL_FAN.defaultBlockState()
                                .setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE);
                        default -> null;
                    };
                    if (state != null) {
                        put(level, box, state, cx + rx, top + y, cz + rz);
                    }
                }
            }
        }
    }

    // ── 遗迹残件（带板条箱） ──────────────────────────────────

    private void buildRuins(WorldGenLevel level, BoundingBox box, RandomSource random,
                            int cx, int cz, int top) {
        BlockState bricks = ModBlocks.WEATHERED_BRICKS.get().defaultBlockState();
        BlockState lamp = ModBlocks.RUSTED_LAMP.get().defaultBlockState();

        boolean alongX = random.nextBoolean();
        int len = 4 + random.nextInt(3);
        for (int i = 0; i < len; i++) {
            int h = 1 + random.nextInt(3);
            for (int y = 0; y < h; y++) {
                int x = alongX ? cx + i : cx;
                int z = alongX ? cz : cz + i;
                put(level, box, bricks, x, top + y, z);
            }
        }
        for (int i = 0; i < 8; i++) {
            int x = cx + random.nextInt(9) - 4;
            int z = cz + random.nextInt(9) - 4;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            put(level, box, bricks, x, y, z);
        }
        if (random.nextFloat() > 0.45F) {
            put(level, box, lamp, cx, top + 1, cz);
        }
        // 板条箱（带战利品）
        int crateX = alongX ? cx + len / 2 : cx + 2;
        int crateZ = alongX ? cz + 2 : cz + len / 2;
        int cy = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, crateX, crateZ);
        BlockPos cratePos = new BlockPos(crateX, cy, crateZ);
        if (box.isInside(cratePos)) {
            level.setBlock(cratePos, ModBlocks.CRATE.get().defaultBlockState(), 2);
            if (level.getBlockEntity(cratePos) instanceof com.sinksea.block.CrateBlockEntity crate) {
                for (var stack : CrateLoot.roll(level.getLevel().getServer(), random, CrateLoot.Kind.GROUND)) {
                    crate.insert(stack);
                }
            }
        }
    }

    // ── 风蚀高地（数十格高的小山） ────────────────────────────

    private void buildMound(WorldGenLevel level, BoundingBox box, RandomSource random,
                            int cx, int cz, int top) {
        BlockState rock = ModBlocks.ERODED_ROCK.get().defaultBlockState();
        int radius = 7 + random.nextInt(4);
        int height = 18 + random.nextInt(16);
        for (int y = 0; y <= height; y++) {
            double f = (double) y / Math.max(1, height);
            int layerRadius = (int) Math.round(radius * (1.0D - Math.pow(f, 0.55D) * 0.72D));
            if (y >= height - 1) {
                layerRadius = Math.max(2, layerRadius);
            }
            for (int dx = -layerRadius; dx <= layerRadius; dx++) {
                for (int dz = -layerRadius; dz <= layerRadius; dz++) {
                    if (dx * dx + dz * dz > layerRadius * layerRadius) {
                        continue;
                    }
                    int x = cx + dx;
                    int z = cz + dz;
                    int yy = top + y - 1;
                    if (!box.isInside(new BlockPos(x, yy, z))) {
                        continue;
                    }
                    BlockState cur = level.getBlockState(new BlockPos(x, yy, z));
                    if (y == 0 || !cur.blocksMotion()) {
                        put(level, box, rock, x, yy, z);
                    }
                }
            }
        }
    }

    /**
     * 在"区块包围盒内"写方块。
     *
     * <p>不用 {@code StructurePiece#placeBlock}：那个方法会把传入坐标当成"相对坐标"再做一次
     * 朝向/镜像换算，我们是按绝对世界坐标计算的，用它就会写到包围盒外面去（方块全部丢失）。</p>
     */
    private static void put(WorldGenLevel level, BoundingBox box, BlockState state, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (box.isInside(pos)) {
            level.setBlock(pos, state, 2);
        }
    }

    /** 保留 import（java.util.Random 未使用）。 */
    @SuppressWarnings("unused")
    private static void unused(java.util.Random r) {
    }

    /** 保留 RandomSource 引用。 */
    @SuppressWarnings("unused")
    private static void unused2(RandomSource r) {
    }

    static {
        // 保留 java.util.Random import 的占位
        Random unusedRandom = null;
    }
}
