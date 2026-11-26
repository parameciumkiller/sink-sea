package com.sinksea.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 沉沦鲨：沉沦海顶级掠食者。
 *
 * <ul>
 *   <li>{@link ChargeGoal}：锁定玩家 → 寻路逼近 → 触碰造成伤害 → 命中后 1 秒巡游。</li>
 *   <li>{@link CruiseGoal}：**锁定航向直线长途巡游 5~10 秒**再换向（不用寻路，避免绕圈）。</li>
 * </ul>
 */
public class Shark extends AbstractSinkSwimmer {
    /** 命中后多久才重新索敌（tick）。 */
    private int aggroCooldown;
    /** 巡游状态：由 CruiseGoal 控制，travel() 里据此直接推进。 */
    boolean cruising;
    float cruiseYaw;

    public Shark(EntityType<? extends Shark> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBaseAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 1.35D)
                .add(Attributes.FOLLOW_RANGE, 80.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new ChargeGoal(this));
        this.goalSelector.addGoal(1, new CruiseGoal(this));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<Player>(this, Player.class, 10, false, false,
                living -> living instanceof Player player
                        && !player.isCreative() && !player.isSpectator()
                        && this.canAggro()));
    }

    @Override
    public void travel(Vec3 input) {
        // 基类用 0.02F，速度被压死；放大到 0.12F
        if (this.isEffectiveAi() && this.isInWater()) {
            if (this.cruising) {
                // 巡游：固定航向 + 前进输入（不受引擎对 zza 的重置影响）
                this.setYRot(this.cruiseYaw);
                this.yBodyRot = this.cruiseYaw;
                this.moveRelative(0.096F, new Vec3(0.0D, 0.0D, 1.0D)); // 巡游速度 = 冲刺的 4/5
            } else {
                this.moveRelative(0.12F, input); // 追击保持原速
            }
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.94D));
        } else {
            super.travel(input);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.aggroCooldown > 0) {
            this.aggroCooldown--;
        }
    }

    boolean canAggro() {
        return this.aggroCooldown <= 0;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    /** 攻击：寻路逼近 + 触碰伤害，命中一次就撤。 */
    static class ChargeGoal extends Goal {
        private final Shark shark;

        ChargeGoal(Shark shark) {
            this.shark = shark;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.shark.getTarget();
            return target != null && target.isAlive() && this.shark.isInWater();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            this.shark.cruising = false;
        }

        @Override
        public void tick() {
            LivingEntity target = this.shark.getTarget();
            if (target == null) {
                return;
            }
            double aimY = target.getY() + target.getBbHeight() * 0.5D;
            double dist = this.shark.position().distanceTo(target.position());

            // 瞄准玩家**身后** 5 格的点：方向在整个冲刺过程中保持稳定，
            // 不会因为越来越近而让朝向剧烈摆动（那是"快到跟前疯狂转头"的原因）
            var toTarget = target.position().subtract(this.shark.position());
            var flat = new Vec3(toTarget.x, 0.0D, toTarget.z);
            double aimX = target.getX();
            double aimZ = target.getZ();
            if (flat.lengthSqr() > 1.0E-4D) {
                var dir = flat.normalize();
                aimX += dir.x * 5.0D;
                aimZ += dir.z * 5.0D;
            }

            if (this.shark.getNavigation().isDone()) {
                this.shark.getNavigation().moveTo(target, 1.0D);
            }
            // 距离 3 格内不再更新方向：避免贴身时朝向抖动
            if (dist > 3.0D) {
                this.shark.getMoveControl().setWantedPosition(aimX, aimY, aimZ, 1.2D);
            }

            // 碰撞箱相交即命中（鲨鱼体型大，不能用固定中心距）
            if (this.shark.getBoundingBox().inflate(0.8D).intersects(target.getBoundingBox())) {
                this.shark.doHurtTarget(target);
                this.shark.aggroCooldown = 20; // 1 秒
                this.shark.setTarget(null);
            }
        }

        @Override
        public void stop() {
            this.shark.getNavigation().stop();
        }
    }

    /** 长途巡游：锁定航向直线游 5~10 秒，卡住或超时才换向。 */
    static class CruiseGoal extends Goal {
        private final Shark shark;
        private float yaw;
        private int holdTicks;
        private int stuckChecks;
        private Vec3 lastPos;

        CruiseGoal(Shark shark) {
            this.shark = shark;
        }

        @Override
        public boolean canUse() {
            return this.shark.getTarget() == null && this.shark.isInWater();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            this.shark.getNavigation().stop();
            pickHeading();
        }

        private void pickHeading() {
            var random = this.shark.getRandom();
            this.yaw = random.nextFloat() * 360.0F - 180.0F;
            this.holdTicks = 100 + random.nextInt(100); // 5~10 秒
            this.stuckChecks = 0;
            this.lastPos = this.shark.position();
        }

        @Override
        public void tick() {
            if (--this.holdTicks <= 0) {
                pickHeading();
            }
            // ① 撞到障碍物：立刻转向（侧向 100~160 度，避免又撞回同一堵墙）
            if (this.shark.horizontalCollision) {
                var random = this.shark.getRandom();
                float turn = (random.nextBoolean() ? 1.0F : -1.0F) * (100.0F + random.nextFloat() * 60.0F);
                this.yaw = this.shark.getYRot() + turn;
                this.holdTicks = Math.max(this.holdTicks, 60);
                this.stuckChecks = 0;
            }

            // ② 兜底：每 10 tick 检查位移，连续两次没动也换向（防止卡在角落里但没触发碰撞标记）
            if (this.shark.tickCount % 10 == 0) {
                if (this.lastPos != null && this.shark.position().distanceToSqr(this.lastPos) < 1.0D) {
                    if (++this.stuckChecks >= 2) {
                        pickHeading();
                    }
                } else {
                    this.stuckChecks = 0;
                }
                this.lastPos = this.shark.position();
            }
            // 交给 travel() 直接推进（不走寻路、不依赖 zza）
            this.shark.cruising = true;
            this.shark.cruiseYaw = this.yaw;
        }

        @Override
        public void stop() {
            this.shark.cruising = false;
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.DOLPHIN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.DOLPHIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }
}
