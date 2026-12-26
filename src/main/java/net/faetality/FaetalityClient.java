package net.faetality;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.faetality.entity.FaeEntities;
import net.faetality.entity.FaeModelLayerLocations;
import net.faetality.entity.client.FaeModel;
import net.faetality.entity.client.FaeRenderer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class FaetalityClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(FaeModelLayerLocations.FAE, FaeModel::createBodyLayer);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, FaeEntities.FAE, FaeRenderer::new);
    }
}
