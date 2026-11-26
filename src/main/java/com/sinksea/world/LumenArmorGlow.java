package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 流明膜盔甲：穿任意部位即获得「发光」效果（实体描边，多人可见）。
 *
 * <p>客户端那边的动态光只影响自己看到的光照，这个效果负责让别人也能看见你。</p>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class LumenArmorGlow {
    private LumenArmorGlow() {
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!wearsLumen(player)) {
            return;
        }
        // 持续刷新，离开后 1 秒内自然消失
        player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false, false));
    }

    private static boolean wearsLumen(ServerPlayer player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.LUMEN_HELMET.get())
                || player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.LUMEN_CHESTPLATE.get())
                || player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.LUMEN_LEGGINGS.get())
                || player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.LUMEN_BOOTS.get());
    }
}
