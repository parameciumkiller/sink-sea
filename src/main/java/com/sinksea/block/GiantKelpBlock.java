package com.sinksea.block;

import com.sinksea.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 沉沦巨藻：从**洞顶往下垂**的水生植物丛，可以一节一节往下长。
 * 生存条件：上方是实心方块（洞顶），或者上方还是巨藻。
 */
public class GiantKelpBlock extends WaterloggedBlock {
    public GiantKelpBlock(Properties properties) {
        super(properties);
    }

    public static boolean hasSupport(BlockGetter level, BlockPos pos) {
        BlockState above = level.getBlockState(pos.above());
        return above.blocksMotion() || above.is(ModBlocks.GIANT_KELP.get());
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return hasSupport(level, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.UP && !hasSupport(level, pos)) {
            return state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }
}
