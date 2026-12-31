package net.faetality.mixin.client;

import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * @author SkyNotTheLimit
 */
@Mixin(Font.DisplayMode.class)
public enum FontDisplayModeMixin {
    FAETALITY_NORMAL_BACK,
    FAETALITY_SEE_THROUGH_BACK,
    FAETALITY_POLYGON_OFFSET_BACK;

    @Shadow
    FontDisplayModeMixin() {
    }
}
