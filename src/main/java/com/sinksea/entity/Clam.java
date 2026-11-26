package com.sinksea.entity;

import com.sinksea.registry.ModItems;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 蛤蜊：贴在海底不动的双壳类。
 *
 * <p>平时半张着壳，里面有颗会发光的珍珠；玩家靠近 4 格内会**合上壳**（缩起来）。
 * 打碎它会掉 1–2 颗**沉珠**——沉珠是潮汐护符的材料，所以蛤蜊是这条线的产量来源。</p>
 */
public class Clam extends AbstractSinkSwimmer {
    /** 当前张开度（0=最小、1=最大），渲染用；由正弦曲线连续驱动，两端都不停留。 */
    private float openAmount = 0.0F;
    /** 开合周期（tick）：约 200 tick = 10 秒一个来回。 */
    private static final float CYCLE_TICKS = 200.0F;

    public Clam(EntityType<? extends Clam> entityType, Level level) {
        super(entityType, level);
        this.setNoAi(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBaseAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D);
    }

    /**
     * 蛤蜊的移动完全自定义：**不做水流浮力、不做 AI 游动**，在没落地前匀速下沉，
     * 落地后彻底停住。这样既不会"落地上浮"，也不用依赖 buff。
     */
    @Override
    public void travel(net.minecraft.world.phys.Vec3 travelVector) {
        if (!this.isInWater()) {
            super.travel(travelVector);
            return;
        }
        boolean resting = this.onGround() || this.verticalCollision;
        double sink = resting ? 0.0D : -0.35D;
        this.setDeltaMovement(0.0D, sink, 0.0D);
        this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(0.0D, 0.0D, 0.0D);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.isInWater()) {
            return;
        }
        // 连续的正弦开合：从最小角一路张到最大角，立刻开始闭上；到最小角立刻再张开，
        // 中间没有任何停顿（每只蛤蜊用自身 id 错开相位，看起来不同步）
        float phase = (this.tickCount + (this.getId() % 37) * 5)
                * (2.0F * (float) Math.PI / CYCLE_TICKS);
        this.openAmount = 0.5F + 0.5F * net.minecraft.util.Mth.sin(phase);
    }

    public float getOpenAmount() {
        return this.openAmount;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        int count = 1 + this.random.nextInt(2);
        for (int i = 0; i < count; i++) {
            ItemEntity drop = new ItemEntity(level, this.getX(), this.getY() + 0.3D, this.getZ(),
                    new ItemStack(ModItems.SINK_PEARL.get()));
            level.addFreshEntity(drop);
        }
    }

    @Override
    protected boolean canRide(net.minecraft.world.entity.Entity vehicle) {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return net.minecraft.sounds.SoundEvents.TURTLE_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return net.minecraft.sounds.SoundEvents.TURTLE_DEATH;
    }
}
