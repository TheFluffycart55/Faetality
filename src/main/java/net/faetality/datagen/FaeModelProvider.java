package net.faetality.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.faetality.block.FaeBlocks;
import net.faetality.item.FaeItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;

public class FaeModelProvider extends FabricModelProvider {
    public FaeModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {
        blockStateModelGenerator.createTrivialBlock(FaeBlocks.PIXIE_CAP_MUSHROOM_BLOCK, TexturedModel.CUBE);
        blockStateModelGenerator.createTrivialBlock(FaeBlocks.CURSED_BUSH, TexturedModel.ORIENTABLE);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
        itemModelGenerator.generateFlatItem(FaeItems.PIXIE_DUST, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(FaeItems.FAE_BOTTLE, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(FaeItems.FAE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
    }

    @Override
    public String getName() {
        return "ExampleModModelProvider";
    }
}
