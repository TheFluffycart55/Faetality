package net.faetality.item;

import net.faetality.Faetality;
import net.faetality.entity.FaeEntities;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.CustomData;

import java.util.function.Function;

public class FaeItems {
    public static final Item PIXIE_DUST = register("pixie_dust", Item::new, (new Item.Properties()));
    public static final Item FAE_SPAWN_EGG = register("fae_spawn_egg", SpawnEggItem::new, (new Item.Properties().spawns(FaeEntities.FAE)));
    public static final Item FAE_BOTTLE = register("fae_bottle", Item::new, (new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)));

    public static <T extends Item> T register(String name, Function<Item.Properties, T> itemFactory, Item.Properties settings) {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Faetality.MOD_ID, name));
        T item = itemFactory.apply(settings.setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return item;
    }

    public static void initialize() {
        Faetality.LOGGER.info("Registering items for Faetality!");
    }
}
