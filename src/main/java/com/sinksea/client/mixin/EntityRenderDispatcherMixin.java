package com.sinksea.client.mixin;

import com.sinksea.client.DynamicLights;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让**手持物品与实体模型**吃到动态光。
 *
 * <p>手持物品的光来自 {@code EntityRenderDispatcher#getPackedLightCoords}（GameRenderer 调它），
 * 不走 {@code LevelRenderer#getLightColor}，所以单独注入这里。</p>
 */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "getPackedLightCoords", at = @At("RETURN"), cancellable = true)
    private void sinkSea$entityLight(Entity entity, float partialTick, CallbackInfoReturnable<Integer> cir) {
        int dynamic = DynamicLights.lightAt(entity.blockPosition());
        if (dynamic <= 0) {
            return;
        }
        int packed = cir.getReturnValue();
        int sky = (packed >> 20) & 0xF;
        int block = (packed >> 4) & 0xF;
        if (dynamic > block) {
            cir.setReturnValue((sky << 20) | (dynamic << 4) | (packed & 0xF));
        }
    }
}
