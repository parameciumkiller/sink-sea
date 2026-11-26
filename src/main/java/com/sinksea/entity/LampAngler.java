package com.sinksea.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 灯眼鮟鱇：贴在海床上不动的**精英伏击者**。
 *
 * <p>平时几乎静止（只随水流轻晃），玩家靠近到 12 格内才突然扑击；扑空后有较长冷却，
 * 这段时间是玩家的输出窗口。头顶的诱饵是它唯一的光源，也是玩家提前发现它的线索。</p>
 */
public class LampAngler extends AbstractSinkSwimmer {
    /** 进入这个距离就发动突袭。 */
    private static final double TRIGGER_RANGE = 6.0D;
    /** 突袭冷却。 */
    private int lungeCooldown;

    public LampAngler(EntityType<? extends LampAngler> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBaseAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.95D)
                .add(Attributes.FOLLOW_RANGE, 13.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D);
    }

    @Override
    protected void registerGoals() {
        // 0：贴身暴起突袭（4 格内）；1：持续追击（16 格内）；2：无事巡游
        this.goalSelector.addGoal(0, new LungeGoal(this));
        this.goalSelector.addGoal(1, new ChaseGoal(this));
        this.goalSelector.addGoal(2, new RandomSwimmingGoal(this, 0.3D, 120));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 11, true, false,
                (living) -> living instanceof Player player && !player.isCreative() && !player.isSpectator()));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.lungeCooldown > 0) {
            this.lungeCooldown--;
        }
        // 刚被打时不要压速度，否则击退会被自己的沉降逻辑吃掉
        if (this.hurtTime > 0) {
            return;
        }
        // 没有目标时往海床方向沉，保持"贴底埋伏"的姿态
        if (this.getTarget() == null && this.isInWater()) {
            Vec3 motion = this.getDeltaMovement();
            if (this.onGround() || this.isInWater() && this.getY() - this.level().getHeight(
                    net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, this.getBlockX(), this.getBlockZ()) < 3.0D) {
                this.setDeltaMovement(motion.x * 0.6D, Math.max(motion.y, -0.004D), motion.z * 0.6D);
            }
        }
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    /** 追击：用水下寻路持续逼近目标（这是"会追人"的关键）。 */
    static class ChaseGoal extends Goal {
        private final LampAngler angler;

        ChaseGoal(LampAngler angler) {
            this.angler = angler;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.angler.getTarget();
            return target != null && target.isAlive() && this.angler.isInWater()
                    && this.angler.distanceToSqr(target) > 3.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void tick() {
            LivingEntity target = this.angler.getTarget();
            if (target == null) {
                return;
            }
            this.angler.getLookControl().setLookAt(target, 30.0F, 30.0F);
            // 每 10 tick 重新规划一次路径，避免每 tick 重算
            if (this.angler.tickCount % 10 == 0) {
                this.angler.getNavigation().moveTo(target, 2.1D);
            }
            // 距离近但还在冷却时，也保持贴近
            if (this.angler.distanceToSqr(target) < 4.0D) {
                this.angler.getNavigation().stop();
            }
        }

        @Override
        public void stop() {
            this.angler.getNavigation().stop();
        }
    }

    /** 突袭：短促地高速扑向玩家，命中后进入冷却。 */
    static class LungeGoal extends Goal {
        private final LampAngler angler;
        private int lungeTicks;

        LungeGoal(LampAngler angler) {
            this.angler = angler;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.angler.getTarget();
            return target != null && target.isAlive()
                    && this.angler.lungeCooldown <= 0
                    && this.angler.distanceToSqr(target) <= TRIGGER_RANGE * TRIGGER_RANGE
                    && this.angler.isInWater();
        }

        @Override
        public void start() {
            this.lungeTicks = 20;
        }

        @Override
        public void tick() {
            LivingEntity target = this.angler.getTarget();
            if (target == null || this.lungeTicks-- <= 0) {
                this.angler.lungeCooldown = 10;
                return;
            }
            Vec3 toward = target.position().subtract(this.angler.position());
            Vec3 dir = toward.normalize();
            this.angler.setDeltaMovement(this.angler.getDeltaMovement().scale(0.35D).add(dir.scale(0.14D)));
            this.angler.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (this.angler.distanceToSqr(target) < 2.6D) {
                this.angler.doHurtTarget(target);
                // 命中后把人推开一点，形成"撞飞"的观感
                Vec3 push = dir.scale(0.9D).add(0.0D, 0.25D, 0.0D);
                target.push(push.x, push.y, push.z);
                this.angler.lungeCooldown = 24;
                this.lungeTicks = 0;
            }
        }

        @Override
        public void stop() {
            if (this.angler.lungeCooldown <= 0) {
                this.angler.lungeCooldown = 8;
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.lungeTicks > 0 && this.angler.getTarget() != null;
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.GUARDIAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GUARDIAN_DEATH;
    }
}
