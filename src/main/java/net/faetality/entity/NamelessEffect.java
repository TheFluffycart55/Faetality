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
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.w3c.dom.Attr;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class NamelessEffect extends MobEffect {
    public static final Holder<MobEffect> NAMELESS = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Faetality.id("nameless"), new NamelessEffect());
    public double defaultNameTagDist;
    public double defaultMaxHealth;
    public double defaultScale;

    protected NamelessEffect() {
        super(MobEffectCategory.HARMFUL, 0xc81cdf);
    }

    // Called every tick to check if the effect can be applied or not
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // In our case, we just make it return true so that it applies the effect every tick
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity mob, int amplification) {
        mob.getAttribute(Attributes.SCALE).addOrUpdateTransientModifier(new AttributeModifier(Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "nameless_scale"), -0.45, AttributeModifier.Operation.ADD_VALUE));
        mob.getAttribute(Attributes.MAX_HEALTH).addOrUpdateTransientModifier(new AttributeModifier(Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "nameless_max_health"), -10, AttributeModifier.Operation.ADD_VALUE));
        mob.getAttribute(Attributes.NAME_TAG_DISTANCE).addOrUpdateTransientModifier(new AttributeModifier(Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "nameless_tag_distance"), -64, AttributeModifier.Operation.ADD_VALUE));
        mob.getAttribute(Attributes.WAYPOINT_TRANSMIT_RANGE).addOrUpdateTransientModifier(new AttributeModifier(Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "nameless_transmit_range"), -60000000, AttributeModifier.Operation.ADD_VALUE));
        return super.applyEffectTick(serverLevel, mob, amplification);
    }

    @Override
    public void onEffectRemoved(MobEffectInstance effectInstance, LivingEntity entity) {
        entity.getAttribute(Attributes.SCALE).removeModifier(Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "nameless_scale"));
        entity.getAttribute(Attributes.MAX_HEALTH).removeModifier(Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "nameless_max_health"));
        entity.getAttribute(Attributes.NAME_TAG_DISTANCE).removeModifier(Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "nameless_tag_distance"));
        entity.getAttribute(Attributes.WAYPOINT_TRANSMIT_RANGE).removeModifier(Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "nameless_transmit_range"));
        super.onEffectRemoved(effectInstance, entity);
    }

    // not working currently as the event's mixin is bugged and causes a client-server desync
    private static void applyCleansePreventionThroughAPI() {
        ServerMobEffectEvents.ALLOW_EARLY_REMOVE.register((effect, entity, ctx) -> {
            // later: allow overriding this logic (either to allow clearing nameless, or to allow effects to be cleared
            // even with nameless active)

            Faetality.LOGGER.info("event triggered for effect {}", effect);

            Faetality.LOGGER.info("activeEffects: {}", entity.getActiveEffects());

            Faetality.LOGGER.info("comm:{}", ctx.isFromCommand());
            Faetality.LOGGER.info("nameless:{}", entity.hasEffect(NAMELESS));

            boolean ret = ctx.isFromCommand() || !entity.hasEffect(NAMELESS);

            Faetality.LOGGER.info("return: {}", ret);

            return ret;
        });
    }

    private static MutableComponent obfuscate(MutableComponent message) {
        return message.withStyle(ChatFormatting.OBFUSCATED);
    }

    private static MutableComponent faeTongue(MutableComponent message, long cipherSeed) {
        char[] rawMsg = message.getString().toLowerCase().toCharArray();

        Random rng = new Random(cipherSeed);
        int[] cipherOffsets = rng.ints(
                (long) ('z' - 'a'),
                (int) 'a',
                (int) 'z')
                .toArray();

        for (int i = 0; i < rawMsg.length; i++) {
            if ('a' <= rawMsg[i] && rawMsg[i] <= 'z' ) {
                rawMsg[i] =
                        (char) (cipherOffsets[rawMsg[i] - 'a']
                        - ((i & 1) == 0 ? 32 : 0)); // when idx is even, make uppercase
            }
        }

        // since we're passing through a literal conversion, original style should be reapplied to the component
        return Component.literal(new String(rawMsg)).withStyle(message.getStyle());
    }

    // obfuscate message if the sender has nameless
    private static void applyVictimChatMessageGarbling() {
        ServerMessageDecoratorEvent.EVENT.register(ServerMessageDecoratorEvent.STYLING_PHASE, (sender, message) -> {
            if (sender != null && sender.getLivingEntity().hasEffect(NAMELESS)) {
                return obfuscate(message.copy())
                // OR: random substitution cipher seeded with UUID using faeTongue()
//                return faeTongue(message.copy(), sender.getUUID().getMostSignificantBits())
                        .withStyle(ChatFormatting.LIGHT_PURPLE);
            }
            return message;
        });
    }

    private static void applyVictimNameGarbling() {
        ServerMessageDecoratorEvent.EVENT.register(ServerMessageDecoratorEvent.STYLING_PHASE, (sender, message) -> {
            if (sender != null) {
                String rawMsg = message.getString();

                // check if any players with Nameless were mentioned:
                Set<ServerPlayer> mentionedNamelessPlayers = PlayerLookup.all(sender.level().getServer())
                        .stream().filter(
                        p -> p.getLivingEntity().hasEffect(NAMELESS)
                                && rawMsg.contains(p.getName().getString())
                                // todo: there should be a way to exclude certain players such as operators; else the
                                //  effect could be used to obstruct server moderation
                ).collect(Collectors.toSet());

                // return early if no nameless players are found so we don't have to do all that buuUUuullshit
                if (mentionedNamelessPlayers.isEmpty()) {
                    return message;
                }

//                Faetality.LOGGER.info("Garbling stolen names for message \"{}\" by player {} ...", rawMsg, sender.getName());
//                Faetality.LOGGER.info("Players found: {}", mentionedNamelessPlayers);

                // now the fun part: afaik styles can only be applied to the entire component at once
                // to have mixed styles, the only way i've found was to combine them like this:
                //
                //      return message.copy().append(Component.literal("----TESTING").withStyle(ChatFormatting.AQUA));
                //
                // so to obfuscate only the player's name, i seek through the raw msg string with a combined regex
                // matcher to find instances of the target names, and split the string into multiple Components
                // this is probably not the fastest way i could approach this :| but it should work hopefully

                Set<String> names = mentionedNamelessPlayers.stream()
                        .map(p -> p.getName().getString())
                        .distinct()
                        .collect(Collectors.toSet()); //ensure no duplicates in edge cases involving nicknames

//                Faetality.LOGGER.info("Target names: {}", names);

                List<MutableComponent> nameComponents = names.stream()
                        .map(n -> Component.literal(n)
                                        .withStyle(message.getStyle())
                                        .withStyle(ChatFormatting.OBFUSCATED)
                                        .withStyle(ChatFormatting.LIGHT_PURPLE)
                                // todo: generalize stolen name style to a method
                        ).toList();

//                Faetality.LOGGER.info("Name Components: {}", nameComponents);

                // rgx like "(bob)|(alice)|(fuckface)", we use group idx to distinguish
                String rgx = "(" + String.join(")|(", names) + ")";

//                Faetality.LOGGER.info("Regex: {}", rgx);

                ArrayList<MutableComponent> parts = new ArrayList<>();

                Pattern p = Pattern.compile(rgx.toString());
                Matcher m = p.matcher(rawMsg);
                int last = 0;
//                Faetality.LOGGER.info("Matching...");
                while (m.find()) {
//                    Faetality.LOGGER.info("Match: {} ({}:{})", rawMsg.substring(m.start(), m.end()), m.start(), m.end());
                    parts.add(Component.literal(rawMsg.substring(last, m.start())).withStyle(message.getStyle()));

                    // find group(s) that had a match
                    // this will cause weirdness if a match steps over another name
                    //   ex: `(Jon)|(Jonathan)`.match("Jonathan") -> group 1 (`Jon`)
                    // solution: reconsider life choices tbh
                    for (int i = 1; i <= m.groupCount(); i++) {
                        if (m.start(i) > -1) {
//                            Faetality.LOGGER.info("Matched group {}", i);
                            parts.add(nameComponents.get(i - 1).copy());
                        }
                    }
                    last = m.end();
//                    Faetality.LOGGER.info("Parts: {}", parts);
                }
                if (last < rawMsg.length()) {
                    parts.add(Component.literal(rawMsg.substring(last)).withStyle(message.getStyle()));
                }

                // finally, combine the components into the message
                Component ret = parts.stream().reduce(MutableComponent::append).orElse(null);
//                Faetality.LOGGER.info("Final: {}", ret);
                // if this fails somehow, just... frickin give up man
                return ret != null ? ret : message;
            }
            return message;
        });
    }

    public static void initialize() {
        applyVictimChatMessageGarbling();
        applyVictimNameGarbling();
        applyCleansePreventionThroughAPI();


    }
}
