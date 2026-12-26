package net.faetality.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.Objects;

public class FaeEntity extends Monster {
    private @Nullable BlockPos boundOrigin;
    public final AnimationState idleAnimationState = new AnimationState();
    private int idleAnimationTimeout = 0;

    public FaeEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    private void setupAnimationStates()
    {
        if (this.idleAnimationTimeout <= 0)
        {
            this.idleAnimationTimeout = 1200;
            this.idleAnimationState.start(this.tickCount);
        }
        else --this.idleAnimationTimeout;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide())
        {
            this.setupAnimationStates();
        }
    }

    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(8, new FaeEntity.VexRandomMoveGoal());
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createFaeAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 16.0F)
                .add(Attributes.ATTACK_DAMAGE, 1.0F);
    }

    public @Nullable BlockPos getBoundOrigin() {
        return this.boundOrigin;
    }

    private class VexRandomMoveGoal extends Goal {
        public VexRandomMoveGoal() {
            Objects.requireNonNull(FaeEntity.this);
            super();
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        public boolean canUse() {
            return !FaeEntity.this.getMoveControl().hasWanted() && FaeEntity.this.random.nextInt(reducedTickDelay(7)) == 0;
        }

        public boolean canContinueToUse() {
            return false;
        }

        public void tick() {
            BlockPos boundOrigin = FaeEntity.this.getBoundOrigin();
            if (boundOrigin == null) {
                boundOrigin = FaeEntity.this.blockPosition();
            }

            for(int attempts = 0; attempts < 3; ++attempts) {
                BlockPos testPos = boundOrigin.offset(FaeEntity.this.random.nextInt(15) - 7, FaeEntity.this.random.nextInt(11) - 5, FaeEntity.this.random.nextInt(15) - 7);
                if (FaeEntity.this.level().isEmptyBlock(testPos)) {
                    FaeEntity.this.moveControl.setWantedPosition((double)testPos.getX() + (double)0.5F, (double)testPos.getY() + (double)0.5F, (double)testPos.getZ() + (double)0.5F, (double)0.25F);
                    if (FaeEntity.this.getTarget() == null) {
                        FaeEntity.this.getLookControl().setLookAt((double)testPos.getX() + (double)0.5F, (double)testPos.getY() + (double)0.5F, (double)testPos.getZ() + (double)0.5F, 180.0F, 20.0F);
                    }
                    break;
                }
            }

        }
    }
}
