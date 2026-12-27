package net.faetality.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.faetality.entity.NamelessEffect;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
abstract class PlayerMixin extends LivingEntity {
    protected PlayerMixin(EntityType<? extends LivingEntity> entityType, Level world) {
        super(entityType, world);
    }

    @ModifyReturnValue(
            method = "decorateDisplayNameComponent",
            at = @At("RETURN")
    )
    private MutableComponent obfuscate(MutableComponent original) {
        if (this.hasEffect(NamelessEffect.NAMELESS)) {
         return original.withStyle(ChatFormatting.OBFUSCATED).withStyle(ChatFormatting.LIGHT_PURPLE);
        }
        return original;
    }
}
