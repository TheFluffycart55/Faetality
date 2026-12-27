package net.faetality.entity.client;

import net.faetality.Faetality;
import net.faetality.entity.FaeModelLayerLocations;
import net.faetality.entity.custom.FaeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class FaeRenderer extends MobRenderer<FaeEntity, FaeRenderState, FaeModel> {

    private static final Identifier FAE_PASSIVE = Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "textures/entity/fae/fae.png");
    private static final Identifier FAE_ACTIVE = Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "textures/entity/fae/fae_angered.png");

    public FaeRenderer(EntityRendererProvider.Context context) {
        super(context, new FaeModel(context.bakeLayer(FaeModelLayerLocations.FAE)), 0.25f);
    }

    @Override
    public Identifier getTextureLocation(FaeRenderState state) {
        return state.isAggro ? FAE_PASSIVE : FAE_ACTIVE;
    }

    @Override
    public FaeRenderState createRenderState() {
        return new FaeRenderState();
    }

    @Override
    public void extractRenderState(FaeEntity entity, FaeRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isAggro = !entity.isCharging();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
    }
}
