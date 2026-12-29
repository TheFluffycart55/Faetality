package net.faetality.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class FaeFrenchFRLangProvider extends FaeFrenchBaseLangProvider {
    public FaeFrenchFRLangProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, "fr_fr", registryLookup);
    }
}
