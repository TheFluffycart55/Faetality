package net.faetality.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.faetality.entity.client.FaeRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * @author SkyNotTheLimit
 */
@Mixin(SubmitNodeCollection.class)
public class SubmitNodeCollectionMixin {
    @WrapOperation(method = "submitNameTag", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollection;nameTag(Lorg/joml/Matrix4f;FFLnet/minecraft/util/FormattedCharSequence;IIILnet/minecraft/client/gui/Font$DisplayMode;)Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$Submit;"))
    private TextFeatureRenderer.Submit preserveInformation(Matrix4f pose, float x, float y, FormattedCharSequence name, int lightCoords, int color, int backgroundColor, Font.DisplayMode displayMode, Operation<TextFeatureRenderer.Submit> original) {
        if (FaeRenderer.MIRROR.isBound() && FaeRenderer.MIRROR.get()) {
            if (displayMode == Font.DisplayMode.NORMAL) {
                displayMode = Font.DisplayMode.FAETALITY_NORMAL_BACK;
            } else if (displayMode == Font.DisplayMode.SEE_THROUGH) {
                displayMode = Font.DisplayMode.FAETALITY_SEE_THROUGH_BACK;
            } else if (displayMode == Font.DisplayMode.POLYGON_OFFSET) {
                displayMode = Font.DisplayMode.FAETALITY_POLYGON_OFFSET_BACK;
            }
        }
        return original.call(pose, x, y, name, lightCoords, color, backgroundColor, displayMode);
    }
}
