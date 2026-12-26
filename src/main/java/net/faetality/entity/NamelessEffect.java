package net.faetality.entity;

import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;
import net.faetality.Faetality;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class NamelessEffect extends MobEffect {
    public static final Holder<MobEffect> NAMELESS = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Faetality.id("nameless"), new NamelessEffect());

    protected NamelessEffect() {
        super(MobEffectCategory.HARMFUL, 0xc81cdf);
    }

    // Called every tick to check if the effect can be applied or not
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // In our case, we just make it return true so that it applies the effect every tick
        return true;
    }

    public static void initialize() {
        ServerMobEffectEvents.ALLOW_EARLY_REMOVE.register((effect, entity, ctx) -> {
            // later: allow overriding this logic (either to allow clearing nameless, or to allow effects to be cleared
            // even with nameless active)
            Faetality.LOGGER.info("EARLY REMOVE {}", effect.toString());
            Faetality.LOGGER.info(entity.getActiveEffectsMap().toString());
            Faetality.LOGGER.info("ctx.isFromCommand() = {}", ctx.isFromCommand()); // ignore /effect clear
            Faetality.LOGGER.info("entity.hasEffect(NAMELESS) = {}", entity.hasEffect(NAMELESS)); // removing effect fails if entity has nameless
            return !ctx.isFromCommand() // ignore /effect clear
                    && entity.hasEffect(NAMELESS); // removing effect fails if entity has nameless
        });

        ServerMobEffectEvents.AFTER_ADD.register((effect, entity, ctx) -> {
            Faetality.LOGGER.info("AFTER_ADD {}", effect.toString());
            Faetality.LOGGER.info(entity.getActiveEffectsMap().toString());
        });
    }
}
