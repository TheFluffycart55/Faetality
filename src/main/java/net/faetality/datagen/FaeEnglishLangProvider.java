package net.faetality.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.faetality.block.FaeBlocks;
import net.faetality.entity.FaeEntities;
import net.faetality.entity.NamelessEffect;
import net.faetality.item.FaeItems;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class FaeEnglishLangProvider extends FabricLanguageProvider {
    public FaeEnglishLangProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, "en_us", registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider holderLookup, TranslationBuilder translationBuilder) {
        translationBuilder.add(FaeItems.PIXIE_DUST, "Pixie Dust");
        translationBuilder.add(FaeItems.FAE_BOTTLE, "Fae Bottle");
        translationBuilder.add(FaeItems.FAE_SPAWN_EGG, "Fae Spawn Egg");

        translationBuilder.add(FaeEntities.FAE, "Fae");
        translationBuilder.add(FaeEntities.FAE_PROJECTILE, "Fae Dust");

        translationBuilder.add(FaeBlocks.PIXIE_CAP_MUSHROOM_BLOCK, "Pixie Mushroom Block");
        translationBuilder.add(FaeBlocks.CURSED_BUSH, "Cursed Bush");

        translationBuilder.add(NamelessEffect.NAMELESS.value(), "Nameless");
    }
}