package net.faetality;

import net.faetality.entity.NamelessEffect;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

public abstract class FaeHelper {
    public static boolean forceRemoveEffect(LivingEntity entity, final Holder<MobEffect> effect) {
        entity.setAttached(NamelessEffect.NAMELESS_PREVENT_CLEANSE_OVERRIDE, true);
        boolean ret = entity.removeEffect(effect);
        entity.removeAttached(NamelessEffect.NAMELESS_PREVENT_CLEANSE_OVERRIDE);
        return ret;
    }

    public static boolean forceRemoveAllEffects(LivingEntity entity) {
        entity.setAttached(NamelessEffect.NAMELESS_PREVENT_CLEANSE_OVERRIDE, true);
        boolean ret = entity.removeAllEffects();
        entity.removeAttached(NamelessEffect.NAMELESS_PREVENT_CLEANSE_OVERRIDE);
        return ret;
    }
}
