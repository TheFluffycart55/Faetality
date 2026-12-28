package net.faetality.entity.client;

import net.faetality.Faetality;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class FaeAggroHornsLayer<M extends FaeModel> extends EyesLayer<FaeRenderState, M> {
    //entityTranslucentEmissive makes it see-through, for a solid glow use RenderTypes.eyes
    private static final RenderType FAE_AGGRO_HORNS = RenderTypes.entityTranslucentEmissive(Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "textures/entity/fae/fae_glowing_layer_angered.png"));

    public FaeAggroHornsLayer(final RenderLayerParent<FaeRenderState, M> renderer) {
        super(renderer);
    }

    public RenderType renderType() {
        return FAE_AGGRO_HORNS;
    }
}
