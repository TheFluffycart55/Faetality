package net.faetality.entity.custom;

import net.faetality.entity.FaeEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;


/**
 * Projectile used in the fae's dust attack.
 * Registered in FaeEntities, ResourceKey in FaeEntityTypeIDs
 * Referencing how wither skulls are implemented (WitherSkull)
 * These trigger name steal if it's not already present, else they extend the duration.
 */
public class FaeDustProjectileEntity extends AbstractHurtingProjectile {
    private static final int DUST_MAX_LIFETIME = 10;
    private static final double DUST_START_INERTIA = 1.0F;

    private int lifetime = 0; // lifetime of the projectile in ticks
    private LivingEntity ownerTarget;

    public FaeDustProjectileEntity(final EntityType<? extends FaeDustProjectileEntity> type, final Level level) {
        super(type, level);
    }

    protected FaeDustProjectileEntity(final Level level, final LivingEntity mob, final Vec3 direction) {
        super(FaeEntities.FAE_DUST_PROJECTILE, mob, direction, level);
    }

    public FaeDustProjectileEntity(final LivingEntity target, final Level level, final LivingEntity mob, final Vec3 direction) {
        this.ownerTarget = target;
        this(level, mob, direction);
    }

    @Override
    protected float getInertia() {
        // slow the proj down as it flies
        return (float) (lifetime > 0.0 ? (DUST_START_INERTIA * ((double) lifetime / DUST_MAX_LIFETIME)) : DUST_START_INERTIA) /* * super.getInertia()*/;
    }

    @Override
    public void tick() {
        // kill if too old
        if (lifetime > DUST_MAX_LIFETIME) {
            this.discard();
        }

        super.tick();
        lifetime++; // count ticks of lifetime
    }

    protected boolean canHit(Entity target) {
        // fae are gonna be firing tiny shotgun blasts with a wide spread
        // in situations where they're alongside a bunch of other mobs;
        // it probably makes sense to limit what they can hit, else they'll
        // sabotage the mobs they're supposed to support

//        return target instanceof Player;

        // alternatively: pass the fae's target to the projectile and check
        // if victim is the target. that way, they'll work even when fighting
        // npc entities in unusual scenarios
        return target.equals(this.ownerTarget);
    }

    @Override
    protected void onHitEntity(final EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Level cur_lvl = this.level();
        if (cur_lvl instanceof ServerLevel serverLevel) {
            Entity victim = hitResult.getEntity();

            if (canHit(victim)) {
                DamageSource damageSource = this.damageSources().magic();
                if (victim.hurtServer(serverLevel, damageSource, 5.0F)) {
                    // TODO: if nameless isn't applied and owner isn't named,
                    //  apply it and signal to owner to take their name
                    //  else extend nameless duration
                    EnchantmentHelper.doPostAttackEffects(serverLevel, victim, damageSource);
                }
            }
        }
    }
}
