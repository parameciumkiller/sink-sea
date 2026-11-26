package com.sinksea.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * 荧光珊瑚虫群：贴在实心方块上（海床/洞壁）的活体发光装饰。
 *
 * <p>会**开合**：闭着时只透出微弱的光（4），张开时整丛亮起来（11）。
 * 用随机刻切换，所以在水里能看到一片珊瑚虫此起彼伏地呼吸。</p>
 */
public class CoralPolypsBlock extends AttachedWaterloggedBlock {
    public static final MapCodec<CoralPolypsBlock> CODEC = simpleCodec(CoralPolypsBlock::new);
    /** 是否张开（张开更亮）。 */
    public static final BooleanProperty OPEN = BooleanProperty.create("open");

    public CoralPolypsBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(OPEN, Boolean.FALSE)
                .setValue(WATERLOGGED, Boolean.TRUE));
    }

    @Override
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // 大约每 40 次随机刻开合一次
        if (random.nextInt(40) == 0) {
            level.setBlock(pos, state.setValue(OPEN, !state.getValue(OPEN)), 2);
        }
    }
}
