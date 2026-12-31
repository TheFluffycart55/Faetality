package net.faetality.mixin.client;

import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.renderer.feature.TextFeatureRenderer$GlyphRenderer")
public interface GlyphRendererAccessor {
    @Accessor("displayMode")
    Font.DisplayMode faetality$getDisplayMode();
    @Accessor("displayMode")
    void faetality$setDisplayMode(Font.DisplayMode displayMode);
}
