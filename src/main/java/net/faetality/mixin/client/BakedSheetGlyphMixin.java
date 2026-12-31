package net.faetality.mixin.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.faetality.entity.client.FaeRenderer;
import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BakedSheetGlyph.class)
public abstract class BakedSheetGlyphMixin {
    @Shadow
    @Final
    private float left;

    @Shadow
    @Final
    private float right;

    @Shadow
    @Final
    private float up;

    @Shadow
    @Final
    private float down;

    @Shadow
    protected abstract float shearTop();

    @Shadow
    protected abstract float shearBottom();

    @Shadow
    private static float extraThickness(boolean bold) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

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

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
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
            CallbackInfo ci
    ) {
        if (!FaeRenderer.MIRROR.isBound()) {
            return;
        }
        if (!FaeRenderer.MIRROR.get()) {
            return;
        }
        ci.cancel();
        float x0 = x + this.left;
        float x1 = x + this.right;
        float y0 = y + this.up;
        float y1 = y + this.down;
        float shearY0 = italic ? this.shearTop() : 0.0F;
        float shearY1 = italic ? this.shearBottom() : 0.0F;
        float extraThickness = extraThickness(bold);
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
