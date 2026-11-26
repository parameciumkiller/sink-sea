package com.sinksea.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * 退潮荒漠的地表植被：**失活珊瑚**（当枯木用）。
 *
 * <p>注意：这是 Feature 不是 Structure——它不参与 `/locate`，也不需要"靠近触发"，
 * 只是普通的按列装饰。</p>
 */
public final class ScorchedSurface {
    private static final BlockState[] DEAD_CORALS = {
            Blocks.DEAD_TUBE_CORAL.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE),
            Blocks.DEAD_BRAIN_CORAL.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE),
            Blocks.DEAD_BUBBLE_CORAL.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE),
            Blocks.DEAD_FIRE_CORAL.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE),
            Blocks.DEAD_HORN_CORAL.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE),
    };

    private static final BlockState[] DEAD_CORAL_FANS = {
            Blocks.DEAD_TUBE_CORAL_FAN.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE),
            Blocks.DEAD_BRAIN_CORAL_FAN.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE),
            Blocks.DEAD_BUBBLE_CORAL_FAN.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE),
            Blocks.DEAD_FIRE_CORAL_FAN.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE),
            Blocks.DEAD_HORN_CORAL_FAN.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE),
    };

    private ScorchedSurface() {
    }

    /** 按列撒失活珊瑚：1/28 尺度噪声划分"珊瑚丛"，丛内约 1.6% 的列会长一株。 */
    public static void generate(WorldGenLevel level, long seed, int minX, int minZ, int minBuildHeight) {
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = minX + lx;
                int z = minZ + lz;
                double patch = SinkSeaShape.noise(seed ^ 0x5EED_A601L, x, z, 1.0D / 28.0D);
                if (patch < 0.55D) {
                    continue;
                }
                double density = Math.min(0.016D, (patch - 0.55D) * 0.05D);
                if (SinkSeaShape.random01(seed ^ 0x5EED_A602L, x, z) > density) {
                    continue;
                }
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                BlockPos ground = new BlockPos(x, top - 1, z);
                BlockPos pos = new BlockPos(x, top, z);
                if (!level.getBlockState(ground).blocksMotion() || !level.getBlockState(pos).isAir()) {
                    continue;
                }
                boolean fan = SinkSeaShape.random01(seed ^ 0x5EED_A603L, x, z) < 0.35D;
                BlockState[] pool = fan ? DEAD_CORAL_FANS : DEAD_CORALS;
                int idx = (int) Math.floor(SinkSeaShape.random01(seed ^ 0x5EED_A604L, x, z) * pool.length);
                level.setBlock(pos, pool[Math.min(idx, pool.length - 1)], 2);
            }
        }
    }
}
