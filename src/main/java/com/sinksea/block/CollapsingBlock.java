package com.sinksea.block;

import com.mojang.serialization.MapCodec;
import com.sinksea.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 流沙：踩上去 1 tick（0.05 秒）内整片塌掉，人直接掉进沉沦海。
 *
 * <p>塌陷时会给站在上面的玩家一个短暂的 **「急坠」** buff，让他掉得更快、更干脆。</p>
 */
public class CollapsingBlock extends Block {
    public static final MapCodec<CollapsingBlock> CODEC = simpleCodec(CollapsingBlock::new);
    /** 塌陷半径（格）。 */
    private static final int COLLAPSE_RADIUS = 3;

    public CollapsingBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // 先记下站在盐盖上的玩家，塌完立刻给他们「急坠」
        AABB area = new AABB(pos).inflate(COLLAPSE_RADIUS + 1, 2.0D, COLLAPSE_RADIUS + 1);
        java.util.List<Player> players = level.getEntitiesOfClass(Player.class, area);

        boolean collapsed = false;
        for (int dx = -COLLAPSE_RADIUS; dx <= COLLAPSE_RADIUS; dx++) {
            for (int dz = -COLLAPSE_RADIUS; dz <= COLLAPSE_RADIUS; dz++) {
                if (dx * dx + dz * dz > COLLAPSE_RADIUS * COLLAPSE_RADIUS) {
                    continue;
                }
                BlockPos target = pos.offset(dx, 0, dz);
                if (level.getBlockState(target).is(this)) {
                    level.removeBlock(target, false);
                    collapsed = true;
                }
            }
        }
        if (collapsed) {
            level.playSound(null, pos, SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 1.4F, 0.7F);
            level.playSound(null, pos, SoundEvents.SAND_FALL, SoundSource.BLOCKS, 1.0F, 0.9F);
            level.levelEvent(2001, pos, Block.getId(state));
            for (Player player : players) {
                player.addEffect(new MobEffectInstance(ModEffects.PLUMMET, 40, 0, false, false, true));
                player.setDeltaMovement(player.getDeltaMovement().x, -0.15D, player.getDeltaMovement().z);
                player.hurtMarked = true;
            }
        }
    }
}
