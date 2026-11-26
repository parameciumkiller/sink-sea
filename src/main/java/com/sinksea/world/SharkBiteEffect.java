package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.registry.ModComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 鲨齿附魔：手持带 {@link ModComponents#SHARK_BITE} 的武器，
 * 在水中或下雨时对目标造成**双倍伤害**。
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class SharkBiteEffect {
    private SharkBiteEffect() {
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (target == player) {
            return;
        }
        var weapon = player.getMainHandItem();
        if (!weapon.has(ModComponents.SHARK_BITE.get())) {
            return;
        }
        boolean wet = player.isInWater() || player.level().isRaining();
        if (wet) {
            event.setNewDamage(event.getNewDamage() * 2.0F);
        }
    }
}
