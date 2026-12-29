package net.faetality.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;
import net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil;
import net.faetality.Faetality;
import net.faetality.entity.NamelessEffect;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.*;


@Mixin(LivingEntity.class)
abstract class LivingEntityMixin extends Entity {
    @Shadow
    @Final
    private Map<Holder<MobEffect>, MobEffectInstance> activeEffects;

//    @Shadow
//    public abstract boolean hasEffect(Holder<MobEffect> effect);
//
//    @Shadow
//    public abstract @Nullable MobEffectInstance getEffect(Holder<MobEffect> effect);

    private LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Unique
    private boolean isClient() {
        return this.level().isClientSide();
    }

    @Unique
    private LivingEntity self() {
        return (LivingEntity) (Object) this;
    }

    /*@WrapOperation(
            method = "removeAllEffects",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;clear()V"
            )
    )*/
    @Redirect(
            method = "removeAllEffects",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;clear()V"
            )
    )
    private void allowRemoveAllEffects(Map<Holder<MobEffect>, MobEffectInstance> instance, @Local(name = "copy") Map<Holder<MobEffect>, MobEffectInstance> copy) {
        // this exists because the equivalent fabric-api mixin's handling of effect removal has a few bugs:
        //   https://github.com/FabricMC/fabric-api/issues/5769
        //   1. activeEffects is cleared before the mixin is called, so you can't use it to check for other effects
        //      using hasEffect, breaking our entire feature
        //   2. the mixin re-adds retained effects to activeEffects after it's cleared but it doesn't remove them
        //      from the copy used to signal onEffectsRemoved; this causes a client-server desync & other problems
        //   3ish. even if we fix that by adding another mixin, beforeRemoveAllEffects triggers BEFORE_REMOVE, and
        //         in turn onEffectRemoved for all effects in activeEffects, even those we're not removing
        //
        // i got help from celdaemon on the fabric project discord, bless her, who made a PR to fix this issue.
        //   https://github.com/FabricMC/fabric-api/pull/5771
        // i tried using her fix as the workaround, tried something different because i thought it was causing
        // issues with attributes to clear activeEffects fully before re-adding(it wasn't), and decided to stick
        // with this version; if it fails, we can do it differently.
        //
        // holy grail would be a way to make the other hooks not trigger at all, but i've tried hard to find a way
        // and i don't know how. either way, what we have now seems to work for our purposes.

        if (this.isClient()) {
            return;
        }

        Faetality.LOGGER.info("allowRemoveAllEffects workaround mixin triggered");

        for (Iterator<Map.Entry<Holder<MobEffect>, MobEffectInstance>> it = this.activeEffects.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Holder<MobEffect>, MobEffectInstance> entry = it.next();
            MobEffectInstance effectInstance = entry.getValue();

            boolean okToRemove = ServerMobEffectEvents.ALLOW_EARLY_REMOVE.invoker()
                    .allowEarlyRemove(effectInstance, this.self(), MobEffectUtil.getCommandContext());

            if (okToRemove) {
                Faetality.LOGGER.info("OK to remove {}", entry);
                ServerMobEffectEvents.BEFORE_REMOVE.invoker()
                        .beforeRemove(effectInstance, this.self(), MobEffectUtil.getCommandContext());
                it.remove();
            } else {
                Faetality.LOGGER.info("NOT OK to remove {}", entry);
                copy.remove(entry.getKey());
            }
        }
        Faetality.LOGGER.info("allowRemoveAllEffects mixin finished; ALLOW_REMOVE_EFFECT events beyond this point are superfluous");
    }

    // ---
    // below: different methods i tried for properly working around the fAPI-caused problem


    //region attempts
    // --- celdaemon's fix:
    /*@WrapOperation(
            method = "removeAllEffects",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;clear()V"
            )
    )
    private void allowRemoveAllEffects(Map<Holder<MobEffect>, MobEffectInstance> instance, Operation<Void> original, @Local Map<Holder<MobEffect>, MobEffectInstance> copy) {
        if (this.isClient()) {
            return;
        }

        // Query the event while the effects are still present, so listeners see the real active effects.
        // Effects that must stay are kept out of both the map and the copy that onEffectsRemoved reports,
        // otherwise the client is told they were removed and AFTER_REMOVE fires for them.
        Set<Map.Entry<Holder<MobEffect>, MobEffectInstance>> effectEntries = Set.copyOf(instance.entrySet());
        List<Map.Entry<Holder<MobEffect>, MobEffectInstance>> retained = new ArrayList<>();

        for (Map.Entry<Holder<MobEffect>, MobEffectInstance> entry : effectEntries) {
            MobEffectInstance effectInstance = entry.getValue();
            boolean cannotRemove = !ServerMobEffectEvents.ALLOW_EARLY_REMOVE.invoker()
                    .allowEarlyRemove(effectInstance, this.self(), MobEffectUtil.getCommandContext());

            if (cannotRemove) {
                retained.add(entry);
            } else {
                ServerMobEffectEvents.BEFORE_REMOVE.invoker()
                        .beforeRemove(effectInstance, this.self(), MobEffectUtil.getCommandContext());
            }
        }

        original.call(instance);

        for (Map.Entry<Holder<MobEffect>, MobEffectInstance> entry : retained) {
            instance.put(entry.getKey(), entry.getValue());
            copy.remove(entry.getKey());
        }
    }*/
    // ---

    /*@ModifyExpressionValue(
            method = "removeAllEffects",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;values()Ljava/util/Collection;"
            )
    )
    private Collection<MobEffectInstance> allowRemoveAllEffects(Collection<MobEffectInstance> original) {
        if (this.isClient()) {
            return null;
        }

        Faetality.LOGGER.info("mixin triggered");
        Faetality.LOGGER.info("targeted expression: {}", original);

        Collection<MobEffectInstance> filtered = original;
        filtered.removeIf(e -> this.activeEffects.containsValue(e));

        Faetality.LOGGER.info("filtered: {}", filtered);

        return filtered;
    }

    @WrapOperation(
            method = "removeAllEffects",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;clear()V"
            )
    )
    private void readdNameless(Map<Holder<MobEffect>, MobEffectInstance> instance, Operation<Void> original) {
        if (this.isClient()) {
            return;
        }

        @Nullable MobEffectInstance namelessInstance = this.getEffect(NamelessEffect.NAMELESS);
        original.call(instance);
        if (namelessInstance != null) {
            this.activeEffects.put(NamelessEffect.NAMELESS, namelessInstance);
        }
    }*/
    //endregion
}
