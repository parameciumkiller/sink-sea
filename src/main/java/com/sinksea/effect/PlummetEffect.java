package com.sinksea.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * 急坠（Plummet）：短时间内在空气中持续被向下加速，掉得比平时快。
 * 用在踩塌流沙的瞬间，让"掉进沉沦海"这件事变得干脆。
 */
public class PlummetEffect extends MobEffect {
    public PlummetEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x9FC7DA);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.onGround()) {
            return true;
        }
        // 高等级急坠在水里也生效（用于让刚生成的蛤蜊快速沉到海床）
        boolean underwaterGrace = entity.isInWater() || entity.isInLava();
        if (underwaterGrace && amplifier < 3) {
            return true;
        }
        double accel = underwaterGrace ? -0.09D * (amplifier + 1) : -0.022D * (amplifier + 1);
        entity.setDeltaMovement(entity.getDeltaMovement().add(0.0D, accel, 0.0D));
        entity.hurtMarked = true;
        return true;
    }
}
