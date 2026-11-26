package com.sinksea.item;

import com.sinksea.SinkSea;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 潮汐护符：**水下呼吸**（早期通用探索）。
 *
 * <p>功能分工：速度类交给鱼鳍助推器，生存护盾交给鲨鳞盔甲，照明交给流明膜盔甲。</p>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class TidalCharmHandler {
    private TidalCharmHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % 20 != 0) {
            return;
        }
        if (!player.isInWater()) {
            return;
        }
        if (!TidalCharmItem.isCarried(player)) {
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 80, 0, true, false, true));
    }
}
