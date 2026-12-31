package net.faetality.entity.custom;

import net.faetality.FaeHelper;
import net.faetality.Faetality;
import net.faetality.entity.NamelessEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.Objects;

public class FaeEntity extends Monster implements RangedAttackMob {
    private static final double DUST_ATTACK_RANGE = 4.0F;
    private static final int DUST_MIN_PROJECTILE_COUNT = 2;
    private static final int DUST_MAX_PROJECTILE_COUNT = 5;
    private static final float DUST_SPREAD_FACTOR = (float) (Math.PI * 0.5);
    private @Nullable BlockPos boundOrigin;
    protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID;
    public final AnimationState idleAnimationState = new AnimationState();
    private int idleAnimationTimeout = 0;
    private boolean hasStolenName = false;
    private LivingEntity stolenNameFrom;

    public FaeEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FaeEntity.FaeMoveControl<>(this);
    }

    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_FLAGS_ID, (byte)0);

    }

    static {
        DATA_FLAGS_ID = SynchedEntityData.defineId(FaeEntity.class, EntityDataSerializers.BYTE);
    }

    private void setupAnimationStates()
    {
        if (this.idleAnimationTimeout <= 0)
        {
            this.idleAnimationTimeout = 60;
            this.idleAnimationState.start(this.tickCount);
        }
        else --this.idleAnimationTimeout;
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);

        if (this.level().isClientSide())
        {
            this.setupAnimationStates();
            if (this.hasStolenName && this.stolenNameFrom != null)
            {
                if (stolenNameFrom.hasEffect(NamelessEffect.NAMELESS))
                {
                    this.setCustomName(this.getName());
                    this.setIsCharging(false);
                    this.stolenNameFrom = null;
                    this.hasStolenName = false;
                }
            }
        }
        if (!this.isAlive() && this.stolenNameFrom != null)
        {
//            this.stolenNameFrom.removeEffect(NamelessEffect.NAMELESS);
            FaeHelper.forceRemoveEffect(this.stolenNameFrom, NamelessEffect.NAMELESS);
            Faetality.LOGGER.info("Clear effect from " + this.stolenNameFrom);
        }
    }

    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
//        this.goalSelector.addGoal(4, new FaeEntity.FaeChargeAttackGoal());
        //Bumped RangedAttack to 5, the Charge Attack acts as a placeholder for name stealing rn which should be it's first goal.
        //With checks, it should pass on Charging after it has a name, or player is not a valid target anymore (Has Effect, Has Iron Helmet, etc)

        // we need the fae to move during ranged attack
//        RangedAttackGoal rangedAttackGoal = new RangedAttackGoal(this, 1.0F, 80, 20.0F);
//        rangedAttackGoal.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK));
//        this.goalSelector.addGoal(4, rangedAttackGoal);
        this.goalSelector.addGoal(4, new FaeEntity.FaeShootDustGoal(this, 1.0F, 7 * 20, 20.0F, 5.0F));
        this.goalSelector.addGoal(8, new FaeEntity.FaeRandomMoveGoal());
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createFaeAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 16.0F)
                .add(Attributes.FLYING_SPEED, 12.0F)
                .add(Attributes.MOVEMENT_SPEED, 3.0F)
                .add(Attributes.SAFE_FALL_DISTANCE, 300.0F)
                .add(Attributes.ATTACK_DAMAGE, 1.0F);
    }

    public @Nullable BlockPos getBoundOrigin() {
        return this.boundOrigin;
    }

    protected PathNavigation createNavigation(final Level level) {
        FlyingPathNavigation flyingPathNavigation = new FlyingPathNavigation(this, level);
        flyingPathNavigation.setCanOpenDoors(false);
        flyingPathNavigation.setCanFloat(true);
        flyingPathNavigation.setRequiredPathLength(48.0F);
        return flyingPathNavigation;
    }

    //Checks for a valid target. Items.CHAINMAIL_HELMET will be replaced by FaeItemTags.REPELS_FAE when that is made.
    //The tag will hold Iron/Chainmail helmets, along with Iron Swords. Eventually should push them back and drop aggro
    public boolean isPlayerValidTarget()
    {
        LivingEntity target = FaeEntity.this.getTarget();
        if (target != null && target.getItemBySlot(EquipmentSlot.HEAD).is(Items.CHAINMAIL_HELMET)/* || target != null && target.hasEffect(NamelessEffect.NAMELESS)*/)
        {
            return false;
        }
        else if (target != null)
        {
            return true;
        }
        return false;
    }

    private boolean getFaeFlag(final int flag) {
        int flags = this.entityData.get(DATA_FLAGS_ID);
        return (flags & flag) != 0;
    }

    private void setFaeFlag(final int flag, final boolean value) {
        int flags = this.entityData.get(DATA_FLAGS_ID);
        if (value) {
            flags |= flag;
        } else {
            flags &= ~flag;
        }

        this.entityData.set(DATA_FLAGS_ID, (byte)(flags & 255));
    }

    public boolean isCharging() {
        return this.getFaeFlag(1);
    }

    public void setIsCharging(final boolean value) {
        this.setFaeFlag(1, value);
    }

    //For some reason, the Fae really want to ascend to the Heavens. No idea why, they will keep rising.
    //Need to rewrite movement later on
    private class FaeMoveControl<T extends Mob> extends MoveControl<T> {
        public FaeMoveControl(final T fae) {
//            Objects.requireNonNull(FaeEntity.this);
            super(fae);
        }

        public void tick() {
            switch (this.operation) {
                case Operation.MOVE_TO:
                    // this is copy pasted from vex.

                    Vec3 delta = new Vec3(this.wantedX - this.mob.getX(), this.wantedY - this.mob.getY(), this.wantedZ - this.mob.getZ());
                    double deltaLength = delta.length();

                    if (deltaLength < this.mob.getBoundingBox().getSize()) { // if at move target...
                        this.operation = MoveControl.Operation.WAIT; // wait
                        this.mob.setDeltaMovement(this.mob.getDeltaMovement().scale(0.5));
                    } else { // still moving
                        this.mob.addDeltaMovement(delta.scale(this.speedModifier * 0.05 / deltaLength));
                        if (this.mob.getTarget() == null) {
                            Vec3 movement = this.mob.getDeltaMovement();
                            this.mob.setYRot(-((float)Mth.atan2(movement.x, movement.z)) * (180.0F / (float)Math.PI));
                            this.mob.yBodyRot = this.mob.getYRot();
                        } else {
                            double tx = this.mob.getTarget().getX() - this.mob.getX();
                            double tz = this.mob.getTarget().getZ() - this.mob.getZ();
                            this.mob.setYRot(-((float)Mth.atan2(tx, tz)) * (180.0F / (float)Math.PI));
                            this.mob.yBodyRot = this.mob.getYRot();
                        }
                    }

                    break;
                case Operation.STRAFE:
                    // when strafing, the fae will orbit by strafeRight degrees around its
                    // wanted position
                    // (expectation: wanted pos should be the target's. i'm choosing to avoid
                    // referring to the target here because that seems counter to the archi's
                    // intent)

                    // get dir to wanted
                    Vec3 dir = (new Vec3(this.wantedX - this.mob.getX(), this.wantedY - this.mob.getY(), this.wantedZ - this.mob.getZ())).normalize();

                    // this is how much the fae will move towards the target
                    Vec3 forwardVec = dir.scale(strafeForwards);

                    // from strafeRight, the angle to move by in rads
                    // alternatively, scale with movespeed...?
                    double angle = Math.toRadians(strafeRight);

                    // rotate our position by strafeRight
                    // C\ =\ \left(\cos\left(t\cdot\pi\right)\cdot\left(B.x-A.x\right)-\sin\left(t\cdot\pi\right)\cdot\left(B.y-A.y\right)+A.x,\ \sin\left(t\cdot\pi\right)\cdot\left(B.x-A.x\right)+\cos\left(t\cdot\pi\right)\cdot\left(B.y-A.y\right)\ +A.y\right)
                    Vec3 orbitVec = new Vec3(
                            Math.cos(angle) * (this.mob.getX() - this.wantedX)
                            - Math.sin(angle) * (this.mob.getZ() - this.wantedZ)
                            + wantedX,
                            wantedY,
                            Math.sin(angle) * (this.mob.getX() - this.wantedX)
                                    + Math.cos(angle) * (this.mob.getZ() - this.wantedZ)
                                    + wantedX
                    );

                    Vec3 movement = orbitVec.add(forwardVec);

                    setDeltaMovement(movement);
                    break;
                case Operation.WAIT:
                    // shouldn't be reached
                    break;
                case Operation.JUMPING:
                    // shouldn't be reached
                    break;
            }


            /*if (this.operation == Operation.MOVE_TO) {
                Vec3 delta = new Vec3(this.wantedX - FaeEntity.this.getX(), this.wantedY - FaeEntity.this.getY(), this.wantedZ - FaeEntity.this.getZ());
                double deltaLength = delta.length();
                if (deltaLength < FaeEntity.this.getBoundingBox().getSize()) {
                    this.operation = Operation.WAIT;
                    FaeEntity.this.setDeltaMovement(FaeEntity.this.getDeltaMovement().scale((double)0.5F));
                } else {
                    FaeEntity.this.addDeltaMovement(delta.scale(this.speedModifier * 0.05 / deltaLength));
                    if (FaeEntity.this.getTarget() == null) {
                        Vec3 movement = FaeEntity.this.getDeltaMovement();
                        FaeEntity.this.setYRot(-((float) Mth.atan2(movement.x, movement.z)) * (180F / (float)Math.PI));
                        FaeEntity.this.yBodyRot = FaeEntity.this.getYRot();
                    } else {
                        double tx = FaeEntity.this.getTarget().getX() - FaeEntity.this.getX();
                        double tz = FaeEntity.this.getTarget().getZ() - FaeEntity.this.getZ();
                        FaeEntity.this.setYRot(-((float)Mth.atan2(tx, tz)) * (180F / (float)Math.PI));
                        FaeEntity.this.yBodyRot = FaeEntity.this.getYRot();
                    }
                }
            }*/
        }
    }

    private class FaeShootDustGoal extends Goal {
        private final FaeEntity fae;
        public final double speedModifier;
        public final float aggroRange;
        public int attackInterval;
        public float shootRange;

        public FaeShootDustGoal(final FaeEntity fae, final double speedModifier, final int attackInterval, final float aggroRange, final float shootRange) {
            this.fae = fae;
            this.speedModifier = speedModifier;
            this.attackInterval = attackInterval;
            this.aggroRange = aggroRange;
            this.shootRange = shootRange;
        }

        @Override
        public boolean canUse() {
            return this.fae.getTarget() != null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.attackInterval = 0;
        }

//        @Override
//        public void stop() {
//
//        }

        @Override
        public void tick() {
            LivingEntity target = this.fae.getTarget();
            if (target != null) {
                double distance = distanceToSqr(target);
                Vec3 tpos = target.getEyePosition();

                if (distance < shootRange) {
                    //strafe & shoot
                    moveControl.setWantedPosition(
                            tpos.x,
                            tpos.y,
                            tpos.z,
                            getAttributeValue(Attributes.FLYING_SPEED)
                    );
                    moveControl.strafe(aggroRange, (float) (getAttributeValue(Attributes.FLYING_SPEED) * speedModifier));
                } else if (distance < aggroRange){
                    //moveto
                    moveControl.setWantedPosition(
                            tpos.x,
                            tpos.y,
                            tpos.z,
                            getAttributeValue(Attributes.FLYING_SPEED)
                    );
                }
            }
        }

    }

    //Removed for now as AI would stop after trying to swipe name once. This is just due to the entity not existing yet
    public void performRangedAttack(LivingEntity target, float power) {
        Faetality.LOGGER.info("ranged attack");
        Vec3 direction = this.position().vectorTo(target.position()).add(0, (double)target.getEyeHeight() * (double)0.5F, 0);

        int projCount = this.random.nextInt(DUST_MIN_PROJECTILE_COUNT, DUST_MAX_PROJECTILE_COUNT);
        Faetality.LOGGER.info("projcount: {}", projCount);

        for (int i = 0 ; i <= projCount ; i++) {
            Vec3 spread_dir = direction
                    .xRot(DUST_SPREAD_FACTOR)
                    .yRot(DUST_SPREAD_FACTOR)
                    .zRot(DUST_SPREAD_FACTOR);


//            FaeProjectileEntity entity = new FaeProjectileEntity(this.level(), this, direction.normalize());
            WitherSkull entity = new WitherSkull(this.level(), this, direction.normalize());

            entity.setOwner(this);
            entity.setPos(this.position());
            this.level().addFreshEntity(entity);
        }
    }





    //Spacing out because I need to find it quickly, I hate this goal
    //This needs a rewrite but for now it gets the basic premise
    private class FaeChargeAttackGoal extends Goal {
        public FaeChargeAttackGoal() {
            Objects.requireNonNull(FaeEntity.this);
            super();
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        public boolean canUse() {
            LivingEntity target = FaeEntity.this.getTarget();
            if (target != null && target.isAlive() && !FaeEntity.this.getMoveControl().hasWanted() && FaeEntity.this.random.nextInt(reducedTickDelay(7)) == 0 && isPlayerValidTarget()) {
                return FaeEntity.this.distanceToSqr(target) > (double)4.0F;
            } else {
                return false;
            }
        }

        public boolean canContinueToUse() {
            return FaeEntity.this.getMoveControl().hasWanted() && FaeEntity.this.isCharging()
                    && FaeEntity.this.getTarget() != null && FaeEntity.this.getTarget().isAlive() && !FaeEntity.this.hasStolenName && FaeEntity.this.isPlayerValidTarget();
        }

        public void start() {
            LivingEntity attackTarget = FaeEntity.this.getTarget();
            if (attackTarget != null && FaeEntity.this.isPlayerValidTarget()) {
                Vec3 eyePosition = attackTarget.getEyePosition();
                FaeEntity.this.moveControl.setWantedPosition(eyePosition.x, eyePosition.y, eyePosition.z, 1.0F);
                FaeEntity.this.setIsCharging(true);
                FaeEntity.this.playSound(SoundEvents.VEX_CHARGE);
            }
        }

        public void stop() {
            FaeEntity.this.setIsCharging(false);
        }

        public boolean requiresUpdateEveryTick() {
            return true;
        }

        public void tick() {
            LivingEntity attackTarget = FaeEntity.this.getTarget();
            if (attackTarget != null && canContinueToUse()) {
                if (FaeEntity.this.getBoundingBox().intersects(attackTarget.getBoundingBox())) {
                    FaeEntity.this.doHurtTarget(getServerLevel(FaeEntity.this.level()), attackTarget);
                    FaeEntity.this.setCustomName(attackTarget.getName());
                    FaeEntity.this.setIsCharging(false);
                    FaeEntity.this.hasStolenName = true;
                    attackTarget.addEffect(new MobEffectInstance(NamelessEffect.NAMELESS, 3600, 0, false, false), FaeEntity.this);
                    FaeEntity.this.stolenNameFrom = attackTarget;
                    Faetality.LOGGER.info("Stolen name from " + FaeEntity.this.stolenNameFrom);
                } else {
                    double distance = FaeEntity.this.distanceToSqr(attackTarget);
                    if (distance < (double)9.0F) {
                        Vec3 eyePosition = attackTarget.getEyePosition();
                        FaeEntity.this.moveControl.setWantedPosition(eyePosition.x, eyePosition.y, eyePosition.z, (double)1.0F);
                    }
                }
            }
        }
    }











    private class FaeRandomMoveGoal extends Goal {
        public FaeRandomMoveGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        public boolean canUse() {
            return !FaeEntity.this.getMoveControl().hasWanted() && FaeEntity.this.random.nextInt(reducedTickDelay(14)) == 0;
        }

        public boolean canContinueToUse() {
            return false;
        }

        public void tick() {
            BlockPos boundOrigin = FaeEntity.this.getBoundOrigin();
            if (boundOrigin == null) {
                boundOrigin = FaeEntity.this.blockPosition();
            }

            for(int attempts = 0; attempts < 6; ++attempts) {
                BlockPos testPos = boundOrigin.offset(FaeEntity.this.random.nextInt(15) - 7, FaeEntity.this.random.nextInt(11) - 5, FaeEntity.this.random.nextInt(15) - 7);
                if (FaeEntity.this.level().isEmptyBlock(testPos)) {
                    FaeEntity.this.moveControl.setWantedPosition((double)testPos.getX() + (double)0.5F, (double)testPos.getY() + (double)0.5F, (double)testPos.getZ() + (double)0.5F, (double)0.25F);
                    if (FaeEntity.this.getTarget() == null) {
                        FaeEntity.this.getLookControl().setLookAt((double)testPos.getX() + (double)0.5F, (double)testPos.getY() + (double)0.5F, (double)testPos.getZ() + (double)0.5F, 180.0F, 20.0F);
                    }
                }
            }

        }
    }


}

