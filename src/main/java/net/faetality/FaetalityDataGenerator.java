package net.faetality;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.faetality.datagen.FaeEnglishLangProvider;
import net.faetality.datagen.FaeFrenchLangProvider;
import net.faetality.datagen.FaeLootTableProvider;
import net.faetality.datagen.FaeModelProvider;

public class FaetalityDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider(FaeEnglishLangProvider::new);
		pack.addProvider(FaeFrenchLangProvider::new);
		pack.addProvider(FaeModelProvider::new);
		pack.addProvider(FaeLootTableProvider::new);
	}
}
