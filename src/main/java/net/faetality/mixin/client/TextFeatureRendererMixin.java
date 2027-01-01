package net.faetality.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.faetality.entity.client.FaeRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * @author SkyNotTheLimit
 */
@Mixin(TextFeatureRenderer.class)
public class TextFeatureRendererMixin {
    @WrapOperation(method = "renderText", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$GlyphRenderer;displayMode:Lnet/minecraft/client/gui/Font$DisplayMode;", opcode = Opcodes.PUTFIELD))
    private static void maintainSpecialMode(@Coerce Font.GlyphVisitor instance, Font.DisplayMode value, Operation<Void> original) {
        Font.DisplayMode current = ((GlyphRendererAccessor) instance).faetality$getDisplayMode();
        if (current == Font.DisplayMode.FAETALITY_NORMAL_BACK || current == Font.DisplayMode.FAETALITY_SEE_THROUGH_BACK || current == Font.DisplayMode.FAETALITY_POLYGON_OFFSET_BACK) {
            if (value == Font.DisplayMode.NORMAL) {
                value = Font.DisplayMode.FAETALITY_NORMAL_BACK;
            } else if (value == Font.DisplayMode.SEE_THROUGH) {
                value = Font.DisplayMode.FAETALITY_SEE_THROUGH_BACK;
            } else if (value == Font.DisplayMode.POLYGON_OFFSET) {
                value = Font.DisplayMode.FAETALITY_POLYGON_OFFSET_BACK;
            }
        }
        original.call(instance, value);
    }

    @SuppressWarnings("unused")
    @Mixin(targets = "net.minecraft.client.renderer.feature.TextFeatureRenderer$GlyphRenderer")
    public static class GlyphRendererMixin {
        @Shadow
        private Font.DisplayMode displayMode;

        @WrapMethod(method = "acceptRenderable")
        private void attemptMirroring(TextRenderable renderable, Operation<Void> original) {
            if (this.displayMode == Font.DisplayMode.FAETALITY_NORMAL_BACK) {
                try {
                    this.displayMode = Font.DisplayMode.NORMAL;
                    ScopedValue.where(FaeRenderer.MIRROR, true).run(() -> original.call(renderable));
                } finally {
                    this.displayMode = Font.DisplayMode.FAETALITY_NORMAL_BACK;
                }
            } else if (this.displayMode == Font.DisplayMode.FAETALITY_SEE_THROUGH_BACK) {
                try {
                    this.displayMode = Font.DisplayMode.SEE_THROUGH;
                    ScopedValue.where(FaeRenderer.MIRROR, true).run(() -> original.call(renderable));
                } finally {
                    this.displayMode = Font.DisplayMode.FAETALITY_SEE_THROUGH_BACK;
                }
            } else if (this.displayMode == Font.DisplayMode.FAETALITY_POLYGON_OFFSET_BACK) {
                try {
                    this.displayMode = Font.DisplayMode.POLYGON_OFFSET;
                    ScopedValue.where(FaeRenderer.MIRROR, true).run(() -> original.call(renderable));
                } finally {
                    this.displayMode = Font.DisplayMode.FAETALITY_POLYGON_OFFSET_BACK;
                }
            } else {
                original.call(renderable);
            }
        }
    }
}
