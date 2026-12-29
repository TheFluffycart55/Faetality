package net.faetality.entity.client;
// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports

// i don't know what the hell i'm doing ;-;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class FaeProjectilePlaceholderModel extends EntityModel<FaeProjectileRenderState> {

	private final ModelPart fae_projectile;

	protected  FaeProjectilePlaceholderModel(ModelPart root) {
        super(root);
        this.fae_projectile = root.getChild("fae_projectile");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition fae_projectile = partdefinition.addOrReplaceChild("fae_projectile", CubeListBuilder.create().texOffs(0, -2).addBox(0.0F, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition cube_r1 = fae_projectile.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, -2).addBox(0.0F, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));

		return LayerDefinition.create(meshdefinition, 4, 2);
	}
}