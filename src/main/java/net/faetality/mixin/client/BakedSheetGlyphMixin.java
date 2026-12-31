package net.faetality.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.faetality.entity.client.FaeRenderer;
import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Debug(export = true)
@Mixin(BakedSheetGlyph.class)
public abstract class BakedSheetGlyphMixin {
    @Shadow
    @Final
    private float u0;

    @Shadow
    @Final
    private float v0;

    @Shadow
    @Final
    private float v1;

    @Shadow
    @Final
    private float u1;

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;addVertex(Lorg/joml/Matrix4fc;FFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;", ordinal = 0), cancellable = true)
    private void reflectAcrossTheYAxis(
            final boolean italic,
            final float x,
            final float y,
            final float z,
            final Matrix4fc pose,
            final VertexConsumer builder,
            final int color,
            final boolean bold,
            final int packedLightCoords,
            CallbackInfo ci,
            @Local(name = "x0") float x0,
            @Local(name = "x1") float x1,
            @Local(name = "y0") float y0,
            @Local(name = "y1") float y1,
            @Local(name = "shearY0") float shearY0,
            @Local(name = "shearY1") float shearY1,
            @Local(name = "extraThickness") float extraThickness
    ) {
        if (!FaeRenderer.MIRROR.isBound()) {
            return;
        }
        if (!FaeRenderer.MIRROR.get()) {
            return;
        }
        ci.cancel();

        builder.addVertex(pose, x1 + shearY0 + extraThickness, y0 - extraThickness, z).setColor(color).setUv(this.u1, this.v0).setLight(packedLightCoords);
        builder.addVertex(pose, x1 + shearY1 + extraThickness, y1 + extraThickness, z).setColor(color).setUv(this.u1, this.v1).setLight(packedLightCoords);
        builder.addVertex(pose, x0 + shearY1 - extraThickness, y1 + extraThickness, z).setColor(color).setUv(this.u0, this.v1).setLight(packedLightCoords);
        builder.addVertex(pose, x0 + shearY0 - extraThickness, y0 - extraThickness, z).setColor(color).setUv(this.u0, this.v0).setLight(packedLightCoords);
    }

    @Inject(method = "buildEffect", at = @At("HEAD"), cancellable = true)
    private void reflectAcrossTheYAxis(
            final BakedSheetGlyph.EffectInstance effect,
            final float offset,
            final float z,
            final int color,
            final VertexConsumer buffer,
            final int packedLightCoords,
            final Matrix4fc pose,
            CallbackInfo ci
    ) {
        if (!FaeRenderer.MIRROR.isBound()) {
            return;
        }
        if (!FaeRenderer.MIRROR.get()) {
            return;
        }
        ci.cancel();

        buffer.addVertex(pose, effect.x0() + offset, effect.y0() + offset, z).setColor(color).setUv(this.u1, this.v0).setLight(packedLightCoords);
        buffer.addVertex(pose, effect.x1() + offset, effect.y0() + offset, z).setColor(color).setUv(this.u1, this.v1).setLight(packedLightCoords);
        buffer.addVertex(pose, effect.x1() + offset, effect.y1() + offset, z).setColor(color).setUv(this.u0, this.v1).setLight(packedLightCoords);
        buffer.addVertex(pose, effect.x0() + offset, effect.y1() + offset, z).setColor(color).setUv(this.u0, this.v0).setLight(packedLightCoords);
    }
}
