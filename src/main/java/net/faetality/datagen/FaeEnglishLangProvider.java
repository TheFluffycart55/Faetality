package net.faetality.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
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
        translationBuilder.add(FaeItems.FAE_BOTTLE, "Fae Bottle");
        translationBuilder.add("effect.faetality.nameless", "nameless");
    }
}