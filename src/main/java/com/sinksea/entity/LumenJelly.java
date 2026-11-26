package com.sinksea.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;

/**
 * 辉光水母：沉沦海里成体最大的发光生物，伞盖会脉动。
 *
 * <p>**同一只会变色**：每隔约 10 秒随机换一种色相（共 {@link #COLORS} 种），
 * 所以一群水母游过去时颜色会不断变化。</p>
 */
public class LumenJelly extends AbstractSinkSwimmer {
    /** 可选颜色的数量（对应贴图 lumen_jelly_0..N）。 */
    public static final int COLORS = 6;
    private static final EntityDataAccessor<Integer> DATA_COLOR =
            SynchedEntityData.defineId(LumenJelly.class, EntityDataSerializers.INT);
    /** 距离下次换色的 tick。 */
    private int nextColorChange = 200;

    public LumenJelly(EntityType<? extends LumenJelly> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBaseAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COLOR, 0);
    }

    public int getColorIndex() {
        return this.entityData.get(DATA_COLOR);
    }

    public void setColorIndex(int index) {
        this.entityData.set(DATA_COLOR, Mth.clamp(index, 0, COLORS - 1));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new RandomSwimmingGoal(this, 0.4D, 100));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            if (this.tickCount == 1) {
                this.setColorIndex(this.random.nextInt(COLORS));
            }
            if (--this.nextColorChange <= 0) {
                this.nextColorChange = 160 + this.random.nextInt(120);
                int next = this.random.nextInt(COLORS);
                if (next == this.getColorIndex()) {
                    next = (next + 1) % COLORS;
                }
                this.setColorIndex(next);
            }
        }
        // 轻微上下浮动，像水母在水中呼吸
        if (this.isInWater()) {
            double bob = Math.sin((this.tickCount + this.getId() % 40) * 0.08D) * 0.012D;
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, bob, 0.0D));
        }
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return SoundEvents.SQUID_AMBIENT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.SQUID_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return SoundEvents.SQUID_DEATH;
    }
}
