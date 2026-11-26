package com.sinksea.client.mixin;

import com.sinksea.client.DynamicLights;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让**方块本身**亮起来：注入区块网格构建时取光的方法。
 *
 * <p>{@code LevelRenderer.getLightColor} 是构建区块网格时给每个顶点算光的地方；
 * 在这里把"动态光"取较大值塞进 block-light 分量，方块就会被真实照亮
 * （而不是像改相机亮度那样给整屏加滤镜）。</p>
 */
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    /** 两参数重载：手持物品/部分实体渲染走这里，同样要吃到动态光。 */
    @Inject(method = "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I",
            at = @At("RETURN"), cancellable = true)
    private static void sinkSea$blockLightSimple(BlockAndTintGetter level, BlockPos pos,
                                                 CallbackInfoReturnable<Integer> cir) {
        applyDynamic(pos, cir);
    }

    @Inject(method = "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I", at = @At("RETURN"), cancellable = true)
    private static void sinkSea$blockLight(BlockAndTintGetter level, BlockState state, BlockPos pos,
                                           CallbackInfoReturnable<Integer> cir) {
        applyDynamic(pos, cir);
    }

    private static void applyDynamic(BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        int dynamic = DynamicLights.lightAt(pos);
        if (dynamic <= 0) {
            return;
        }
        int packed = cir.getReturnValue();
        // 原版格式：sky 在 bit20-23，block 在 bit4-7，其余位保留
        int sky = (packed >> 20) & 0xF;
        int block = (packed >> 4) & 0xF;
        if (dynamic > block) {
            cir.setReturnValue((sky << 20) | (dynamic << 4) | (packed & 0xF));
        }
    }
}
