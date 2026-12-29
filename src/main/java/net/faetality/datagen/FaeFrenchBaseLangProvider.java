package net.faetality.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.faetality.block.FaeBlocks;
import net.faetality.entity.FaeEntities;
import net.faetality.entity.NamelessEffect;
import net.faetality.item.FaeItems;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public abstract class FaeFrenchBaseLangProvider extends FabricLanguageProvider {
    public FaeFrenchBaseLangProvider(FabricPackOutput dataOutput, String languageCode, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, languageCode, registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider holderLookup, TranslationBuilder translationBuilder) {
        translationBuilder.add(FaeItems.PIXIE_DUST, "Poussière de fée");
        translationBuilder.add(FaeItems.FAE_BOTTLE, "Fée en bouteille");
        translationBuilder.add(FaeItems.FAE_SPAWN_EGG, "Oeuf d'apparition de fée");

        translationBuilder.add(FaeEntities.FAE, "Fée");
        translationBuilder.add(FaeEntities.FAE_PROJECTILE, "Poussière de fée");

        translationBuilder.add(FaeBlocks.PIXIE_CAP_MUSHROOM_BLOCK, "Bloc de champignon fée");
        translationBuilder.add(FaeBlocks.CURSED_BUSH, "Buisson maudit");

        translationBuilder.add(NamelessEffect.NAMELESS.value(), "Sans nom");
    }
}
