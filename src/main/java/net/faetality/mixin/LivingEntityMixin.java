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

    @Shadow
    public abstract boolean hasEffect(Holder<MobEffect> effect);

    @Shadow
    public abstract @Nullable MobEffectInstance getEffect(Holder<MobEffect> effect);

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

    // my attempt at a fix... it's probably Not Good (tm)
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
        if (this.isClient()) {
            return;
        }
        Faetality.LOGGER.info("allowRemoveAllEffects mixin triggered");
        for (Iterator<Map.Entry<Holder<MobEffect>, MobEffectInstance>> it = this.activeEffects.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Holder<MobEffect>, MobEffectInstance> entry = it.next();
            MobEffectInstance effectInstance = entry.getValue();

            boolean okToRemove = ServerMobEffectEvents.ALLOW_EARLY_REMOVE.invoker()
                    .allowEarlyRemove(effectInstance, this.self(), MobEffectUtil.getCommandContext());

            if (okToRemove) {
                Faetality.LOGGER.info("ok to remove {}", entry);
                ServerMobEffectEvents.BEFORE_REMOVE.invoker()
                        .beforeRemove(effectInstance, this.self(), MobEffectUtil.getCommandContext());
                it.remove();
            } else {
                Faetality.LOGGER.info("NOT ok to remove {}", entry);
                copy.remove(entry.getKey());
            }
        }
        Faetality.LOGGER.info("allowRemoveAllEffects mixin finished");

    }



//        // Query the event while the effects are still present, so listeners see the real active effects.
//        // Effects that must stay are kept out of both the map and the copy that onEffectsRemoved reports,
//        // otherwise the client is told they were removed and AFTER_REMOVE fires for them.
//        Set<Map.Entry<Holder<MobEffect>, MobEffectInstance>> effectEntries = Set.copyOf(instance.entrySet());

//        List<Map.Entry<Holder<MobEffect>, MobEffectInstance>> retained = new ArrayList<>();
//
//        for (Map.Entry<Holder<MobEffect>, MobEffectInstance> entry : effectEntries) {
//            MobEffectInstance effectInstance = entry.getValue();
//            boolean cannotRemove = !ServerMobEffectEvents.ALLOW_EARLY_REMOVE.invoker()
//                    .allowEarlyRemove(effectInstance, this.self(), MobEffectUtil.getCommandContext());
//
//            if (cannotRemove) {
//
//            } else {
//                ServerMobEffectEvents.BEFORE_REMOVE.invoker()
//                        .beforeRemove(effectInstance, this.self(), MobEffectUtil.getCommandContext());
//            }
//        }
//
//        original.call(instance);
//
//        for (Map.Entry<Holder<MobEffect>, MobEffectInstance> entry : retained) {
//            instance.put(entry.getKey(), entry.getValue());
//            copy.remove(entry.getKey());
//        }
//    }

   /* // this exists because the equivalent mixin in fabric-api causes a client-server desync; doesn't report the right col to onEffectsRemoved
    // so i'm doing that myself
    @ModifyExpressionValue(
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
}
