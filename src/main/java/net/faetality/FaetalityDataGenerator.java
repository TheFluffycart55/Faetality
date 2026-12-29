package net.faetality;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.faetality.datagen.*;

public class FaetalityDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider(FaeEnglishLangProvider::new);
		pack.addProvider(FaeFrenchFRLangProvider::new);
		pack.addProvider(FaeFrenchCALangProvider::new);
		pack.addProvider(FaeFrenchCHLangProvider::new);

		pack.addProvider(FaeModelProvider::new);
		pack.addProvider(FaeLootTableProvider::new);
	}
}
