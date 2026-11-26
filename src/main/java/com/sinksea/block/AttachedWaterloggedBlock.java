package com.sinksea.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 必须“依附”在实心方块上的含水装饰方块（晶簇、海羽藻）。
 *
 * <p>和原版蘑菇/珊瑚一样：缺少支撑就活不下去——一旦支撑消失（相邻区块覆盖、玩家挖掉），
 * 它会自己变回水或空气，绝不会留在水里悬空。</p>
 */
public class AttachedWaterloggedBlock extends WaterloggedBlock {
    public AttachedWaterloggedBlock(Properties properties) {
        super(properties);
    }

    /** 六面里只要有一面是实心方块（能挡住运动），就算有支撑。 */
    public static boolean hasSupport(BlockGetter level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockState side = level.getBlockState(pos.relative(dir));
            if (side.blocksMotion()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return hasSupport(level, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!hasSupport(level, pos)) {
            // 支撑没了：有水就还给水，没水就变空气（自毁，不留悬空方块）
            return state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }
}
