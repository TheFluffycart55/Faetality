package net.faetality.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.faetality.entity.client.FaeRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TextFeatureRenderer.class)
public class TextFeatureRendererMixin {
    @WrapOperation(method = "buildGroup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/TextFeatureRenderer;renderText(Lnet/minecraft/client/gui/Font;Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$GlyphRenderer;Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$Content$Text;)V"))
    private void yeah(Font font, TextFeatureRenderer.GlyphRenderer glyphRenderer, TextFeatureRenderer.Content.Text content, Operation<Void> original) {
        Font.DisplayMode displayMode = ((GlyphRendererAccessor) glyphRenderer).faetality$getDisplayMode();
        if (displayMode == Font.DisplayMode.FAETALITY_NORMAL_BACK) {
            ((GlyphRendererAccessor) glyphRenderer).faetality$setDisplayMode(Font.DisplayMode.NORMAL);
            ScopedValue.where(FaeRenderer.MIRROR, true).run(() -> original.call(font, glyphRenderer, content));
            return;
        }
        if (displayMode == Font.DisplayMode.FAETALITY_SEE_THROUGH_BACK) {
            ((GlyphRendererAccessor) glyphRenderer).faetality$setDisplayMode(Font.DisplayMode.SEE_THROUGH);
            ScopedValue.where(FaeRenderer.MIRROR, true).run(() -> original.call(font, glyphRenderer, content));
            return;
        }
        original.call(font, glyphRenderer, content);
    }

    @Mixin()
}
