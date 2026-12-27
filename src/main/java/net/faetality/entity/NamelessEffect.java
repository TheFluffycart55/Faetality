package net.faetality.entity;

import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageDecoratorEvent;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.faetality.Faetality;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

import java.util.Collection;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    private static MutableComponent faeTongue(MutableComponent message, long cipherSeed) {
        char[] raw_msg = message.getString().toLowerCase().toCharArray();

        Random rng = new Random(cipherSeed);
        int[] cipherOffsets = rng.ints(
                (long) ('z' - 'a'),
                (int) 'a',
                (int) 'z')
                .toArray();

        for (int i = 0; i < raw_msg.length; i++) {
            if ('a' <= raw_msg[i] && raw_msg[i] <= 'z' ) {
                raw_msg[i] =
                        (char) (cipherOffsets[raw_msg[i] - 'a']
                        - ((i & 1) == 0 ? 32 : 0)); // when idx is even, make uppercase
            }
        }

        return Component.literal(new String(raw_msg));
    }

    // obfuscate message if the sender has nameless
    private static void applyVictimChatMessageGarbling() {
        ServerMessageDecoratorEvent.EVENT.register(ServerMessageDecoratorEvent.STYLING_PHASE, (sender, message) -> {
            if (sender != null && sender.getLivingEntity().hasEffect(NAMELESS)) {
//                return obfuscate(message.copy())
                return faeTongue(message.copy(), sender.getUUID().getMostSignificantBits())
                        .withStyle(ChatFormatting.LIGHT_PURPLE);
            }
            return message;
        });
    }

//    private static void applyVictimNameGarbling() {
//        ServerMessageDecoratorEvent.EVENT.register(ServerMessageDecoratorEvent.STYLING_PHASE, (sender, message) -> {
//
//        });
//    }



    public static void initialize() {
        applyVictimChatMessageGarbling();
//        applyVictimNameGarbling();
    }
}
