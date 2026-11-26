package com.sinksea.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.level.Level;

/**
 * 渊翼鳐：中层水域的**大型滑翔者**——扁平的菱形身躯、宽大的双翼，
 * 在雾里慢慢飘过时只看得见一个巨大的剪影和翼缘上的两点冷光。
 */
public class AbyssRay extends AbstractSinkSwimmer {
    public AbyssRay(EntityType<? extends AbyssRay> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBaseAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.75D);
    }

    @Override
    protected void registerGoals() {
        // 慢，但必须看得出在游：间隔 45 tick、速度修正 0.9
        this.goalSelector.addGoal(0, new RandomSwimmingGoal(this, 0.9D, 45));
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 2;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    /** 平时轻微上下起伏，像真的在"滑翔"。 */
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.isInWater() && this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D) {
            double bob = Math.sin((this.tickCount + this.getId() % 40) * 0.06D) * 0.004D;
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, bob, 0.0D));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.DOLPHIN_AMBIENT_WATER;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.DOLPHIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.45F;
    }
}
