package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.entity.Shark;
import com.sinksea.registry.ModEntities;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * 沉沦鲨：被**击杀**后 30 秒内不再刷新。
 *
 * <p>{@link LivingDeathEvent} 只在死亡时触发，自然消失（despawn）走的是
 * {@code Entity#discard()}，不会经过这里——所以"自然消失不受限制"。</p>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class SharkDeathHandler {
    private SharkDeathHandler() {
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Shark)) {
            return;
        }
        if (!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level)) {
            return;
        }
        if (event.getEntity().getType() != ModEntities.SHARK.get()) {
            return;
        }
        SinkSeaSpawns.onSharkKilled(level);
    }
}
