package net.faetality.entity;

import net.faetality.Faetality;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;

public class FaeEntityTypeIDs {
    public static ResourceKey<EntityType<?>> FAE = create("fae");
    public static ResourceKey<EntityType<?>> FAE_PROJECTILE = create("fae_projectile");

    private static ResourceKey<EntityType<?>> create(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Faetality.id(name));
    }
}