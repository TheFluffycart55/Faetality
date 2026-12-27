package net.faetality.entity;

import net.faetality.Faetality;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

public class FaeModelLayerLocations {
    public static final ModelLayerLocation FAE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "fae"), "main");
    public static final ModelLayerLocation FAE_DUST_PROJECTILE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "fae_dust_projectile"), "main");
}
