package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.item.GlowfinBladeItem;
import com.sinksea.registry.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 流光刃的「标记 → 消耗」循环。
 *
 * <p><b>为什么不用发光效果判断</b>：标记与增伤必须在**同一次伤害结算里**成对处理。
 * 之前把"上标记"写在 {@code hurtEnemy}（伤害之后执行），于是每次都是"先吃掉上一刀的标记、
 * 再重新挂上"，表现为永久发光 + 永久增伤。</p>
 *
 * <p>这里用一张 <b>目标 UUID → 标记时刻</b> 的表来判断，与发光效果解耦
 * （其它来源的发光不会被误当成标记）：</p>
 * <ul>
 *   <li>没标记 → 打标记（顺带挂发光 2 秒，只为视觉提示）；</li>
 *   <li>已有有效标记 → 伤害 ×1.5，清除标记与发光。</li>
 * </ul>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class GlowfinBladeBonus {
    private static final float MARKED_MULTIPLIER = 1.5F;
    /** 目标 UUID -> 标记时刻（gameTime）。 */
    private static final Map<UUID, Long> MARKS = new ConcurrentHashMap<>();

    private GlowfinBladeBonus() {
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }
        if (!player.getMainHandItem().is(ModItems.GLOWFIN_BLADE.get())) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (target == player) {
            return;
        }
        long now = target.level().getGameTime();
        Long markedAt = MARKS.get(target.getUUID());

        if (markedAt != null && now - markedAt <= GlowfinBladeItem.MARK_TICKS) {
            // 命中被标记的目标：增伤 + 消耗标记
            event.setNewDamage(event.getNewDamage() * MARKED_MULTIPLIER);
            MARKS.remove(target.getUUID());
            target.removeEffect(MobEffects.GLOWING);
        } else {
            // 未标记：打上标记（发光只做视觉提示，时长与标记一致）
            MARKS.put(target.getUUID(), now);
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, GlowfinBladeItem.MARK_TICKS,
                    0, false, false, false));
        }

        // 顺手清理过期标记，避免表无限增长
        if (MARKS.size() > 256) {
            MARKS.entrySet().removeIf(e -> now - e.getValue() > GlowfinBladeItem.MARK_TICKS);
        }
    }
}
