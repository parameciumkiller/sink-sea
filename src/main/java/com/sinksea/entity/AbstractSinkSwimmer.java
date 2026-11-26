package com.sinksea.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 沉沦海生物基类：水下寻路 + 鱼类式游动。
 */
public abstract class AbstractSinkSwimmer extends WaterAnimal {
    protected AbstractSinkSwimmer(EntityType<? extends AbstractSinkSwimmer> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new SinkMoveControl(this);
    }

    public static AttributeSupplier.Builder createBaseAttributes() {
        return WaterAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.9D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 6;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.hasCustomName();
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(0.02F, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
            if (this.getTarget() == null) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.005D, 0.0D));
            }
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    protected SoundEvent getSwimSound() {
        return SoundEvents.FISH_SWIM;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // 水里没有脚步声
    }

    @Override
    protected float getSoundVolume() {
        return 0.6F;
    }

    /** 水下移动控制器：接近目标时上浮/下沉。 */
    protected static class SinkMoveControl extends MoveControl {
        private final AbstractSinkSwimmer swimmer;

        public SinkMoveControl(AbstractSinkSwimmer swimmer) {
            super(swimmer);
            this.swimmer = swimmer;
        }

        @Override
        public void tick() {
            if (this.swimmer.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)) {
                this.swimmer.setDeltaMovement(this.swimmer.getDeltaMovement().add(0.0D, 0.005D, 0.0D));
            }
            if (this.operation == MoveControl.Operation.MOVE_TO && !this.swimmer.getNavigation().isDone()) {
                float speed = (float) (this.speedModifier * this.swimmer.getAttributeValue(Attributes.MOVEMENT_SPEED));
                this.swimmer.setSpeed(Mth.lerp(0.125F, this.swimmer.getSpeed(), speed));

                double dx = this.wantedX - this.swimmer.getX();
                double dy = this.wantedY - this.swimmer.getY();
                double dz = this.wantedZ - this.swimmer.getZ();
                if (dy != 0.0D) {
                    double horizontal = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    this.swimmer.setDeltaMovement(this.swimmer.getDeltaMovement()
                            .add(0.0D, this.swimmer.getSpeed() * (dy / horizontal) * 0.1D, 0.0D));
                }
                if (dx != 0.0D || dz != 0.0D) {
                    float yaw = (float) (Mth.atan2(dz, dx) * 180.0F / (float) Math.PI) - 90.0F;
                    this.swimmer.setYRot(this.rotlerp(this.swimmer.getYRot(), yaw, 90.0F));
                    this.swimmer.yBodyRot = this.swimmer.getYRot();
                }
            } else {
                this.swimmer.setSpeed(0.0F);
            }
        }
    }
}
