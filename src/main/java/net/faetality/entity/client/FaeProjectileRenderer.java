package net.faetality.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.faetality.Faetality;
import net.faetality.entity.FaeModelLayerLocations;
import net.faetality.entity.custom.FaeEntity;
import net.faetality.entity.custom.FaeProjectileEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.projectile.ArrowModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class FaeProjectileRenderer extends EntityRenderer<FaeProjectileEntity, FaeProjectileRenderState> {
    private static final Identifier FAE_PROJECTILE = Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "textures/entity/fae/fae.png");

    public FaeProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public Identifier getTextureLocation(FaeRenderState state) {
        return FAE_PROJECTILE;
    }

    @Override
    public FaeProjectileRenderState createRenderState() {
        return new FaeProjectileRenderState();
    }

    @Override
    public void extractRenderState(FaeProjectileEntity entity, FaeProjectileRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
    }
}