package net.faetality.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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

@Environment(EnvType.CLIENT)
public class FaeProjectileRenderer extends EntityRenderer<FaeProjectileEntity, FaeProjectileRenderState> {
    private static final Identifier FAE_PROJECTILE = Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "textures/entity/fae/fae_projectile.png");

    private final FaeProjectilePlaceholderModel model;

    public FaeProjectileRenderer(EntityRendererProvider.Context context)
    {
        super(context);
        this.model = new FaeProjectilePlaceholderModel(context.bakeLayer(FaeModelLayerLocations.FAE_PROJECTILE));
    }

    public Identifier getTextureLocation(FaeProjectileRenderState state) {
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

    public void submit(final FaeProjectileRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0F);
        poseStack.rotateDegrees(Axis.ZP, state.xRot);
        submitNodeCollector.submitModel(
                this.model, state, poseStack, this.getTextureLocation(state), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor
        );
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
}