package net.faetality.entity;

import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageDecoratorEvent;
import net.faetality.Faetality;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.MutableComponent;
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

    // not working currently as the event's mixin is bugged and causes a client-server desync
    private static void applyCleansePreventionThroughAPI() {
        ServerMobEffectEvents.ALLOW_EARLY_REMOVE.register((effect, entity, ctx) -> {
            // later: allow overriding this logic (either to allow clearing nameless, or to allow effects to be cleared
            // even with nameless active)
            return !ctx.isFromCommand() // ignore /effect clear
                    && entity.hasEffect(NAMELESS); // removing effect fails if entity has nameless
        });
    }

    private static MutableComponent obfuscate(MutableComponent message) {
        return message.withStyle(ChatFormatting.OBFUSCATED);
    }

    // obfuscate message if the sender has nameless
    private static void applyVictimChatMessageGarbling() {
        ServerMessageDecoratorEvent.EVENT.register(ServerMessageDecoratorEvent.STYLING_PHASE, (sender, message) -> {
            if (! (message instanceof MutableComponent)) {
                // i'm not sure if this is always MutableComponent so I'll check
                Faetality.LOGGER.error("Message Component for message sent by {} was not MutableComponent", sender.getName());
            } else if (sender != null && sender.getLivingEntity().hasEffect(NAMELESS)) {
                return obfuscate((MutableComponent) message.copy())
                        .withStyle(ChatFormatting.LIGHT_PURPLE);
            }
            return message;
        });
    }



    public static void initialize() {
        applyVictimChatMessageGarbling();
    }
}
