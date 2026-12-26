package net.faetality;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.faetality.block.FaeBlocks;
import net.faetality.entity.FaeEntities;
import net.faetality.entity.NamelessEffect;
import net.faetality.entity.custom.FaeEntity;
import net.faetality.item.FaeItems;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Faetality implements ModInitializer {
	public static final String MOD_ID = "faetality";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		FaeItems.initialize();
		FaeBlocks.initialize();
		FaeEntities.initialize();
		NamelessEffect.initialize();

		FabricDefaultAttributeRegistry.register(FaeEntities.FAE, FaeEntity.createFaeAttributes());
		LOGGER.info("Hello Fabric world!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
