package net.faetality.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.faetality.Faetality;
import net.faetality.entity.custom.FaeDustProjectileEntity;
import net.faetality.entity.custom.FaeEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypeIds;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;

public class FaeEntities {
    public static final EntityType<FaeEntity> FAE = register(
            FaeEntityTypeIDs.FAE,
            EntityType.Builder.<FaeEntity>of(FaeEntity::new, MobCategory.MONSTER)
                    .sized(0.75f, 0.75f),
            FaeEntity.createFaeAttributes()
    );

    public static final EntityType<FaeDustProjectileEntity> FAE_DUST_PROJECTILE = register(
            FaeEntityTypeIDs.FAE_DUST_PROJECTILE,
            EntityType.Builder.<FaeDustProjectileEntity>of(FaeDustProjectileEntity::new, MobCategory.MISC).noLootTable().sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(10)
            //TODO: watch whether `<FaeDustProjectileEntity>of` does actually work
    );


    private static <T extends Entity> EntityType<T> register(ResourceKey<EntityType<?>> key, EntityType.Builder<T> builder) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    private static <T extends Monster> EntityType<T> register(ResourceKey<EntityType<?>> key, EntityType.Builder<T> builder, AttributeSupplier.Builder attributes) {
        EntityType<T> type = register(key, builder);
        FabricDefaultAttributeRegistry.register(type, attributes);
        return type;
    }

    public static void initialize() {
        Faetality.LOGGER.info("Registering entities for Faetality!");
    }
}