package net.faetality.block;

import net.faetality.Faetality;
import net.faetality.block.custom.MushroomClusterBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;

public class FaeBlocks {
    //This is a test block, not sure if we'll keep it. For now it works though, just duplicate that line for any future blocks
    public static final Block PIXIE_CAP_MUSHROOM_BLOCK = registerBlock("pixie_cap_mushroom_block", properties -> new Block(properties.mapColor(MapColor.COLOR_BLACK)));
    public static final Block MUSHROOM_CLUSTER = registerBlock("mushroom_cluster", properties -> new MushroomClusterBlock(properties.replaceable().noCollision().sound(BlockSoundSets.SHELF_MUSHROOM).pushReaction(PushReaction.POPPED).noOcclusion()));

    public static final Block CURSED_BUSH = registerBlock("cursed_bush", properties -> new Block(properties.mapColor(MapColor.COLOR_BLACK)));

    private static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> function) {
        Block toRegister = function.apply(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Faetality.MOD_ID, name))));
        registerBlockItem(name, toRegister);
        return Registry.register(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath(Faetality.MOD_ID, name), toRegister);
    }

    private static void registerBlockItem(String name, Block block) {
        Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(Faetality.MOD_ID, name),
                new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix()
                        .setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Faetality.MOD_ID, name)))));
    }

    public static void initialize() {
        Faetality.LOGGER.info("Registering blocks for Faetality!");
    }
}
