package net.faetality.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.faetality.Faetality;
import net.faetality.entity.FaeModelLayerLocations;
import net.faetality.entity.custom.FaeEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class FaeRenderer extends MobRenderer<FaeEntity, FaeRenderState, FaeModel> {
    public static final ScopedValue<Boolean> MIRROR = ScopedValue.newInstance();

    private static final Identifier FAE_PASSIVE = Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "textures/entity/fae/fae.png");
    private static final Identifier FAE_ACTIVE = Identifier.fromNamespaceAndPath(Faetality.MOD_ID, "textures/entity/fae/fae_angered.png");
    private boolean isFaeAngry = false;

    public FaeRenderer(EntityRendererProvider.Context context) {
        super(context, new FaeModel(context.bakeLayer(FaeModelLayerLocations.FAE)), 0.25f);
            if (isFaeAngry)
            {
                this.addLayer(new FaeAggroHornsLayer<>(this));
            }
        else this.addLayer(new FaeHornsLayer<>(this));
        this.addLayer(new FaeAggroHornsLayer<>(this));
    }

    @Override
    public Identifier getTextureLocation(FaeRenderState state) {
        return state.isAggro ? FAE_PASSIVE : FAE_ACTIVE;
    }

    @Override
    public FaeRenderState createRenderState() {
        return new FaeRenderState();
    }

    @Override
    public void extractRenderState(FaeEntity entity, FaeRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        //Need to replace this check. It should be whenever the Fae locks onto you as a target, but wanted to get the texture swap working
        state.isAggro = !entity.isCharging();
        isFaeAngry = state.isAggro;
        this.shouldRenderLayers(state);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
    }

    @Override
    protected boolean shouldShowName(FaeEntity entity, double distanceToCameraSq) {
        return entity.hasCustomName() || super.shouldShowName(entity, distanceToCameraSq);
    }

    /**
     * @author SkyNotTheLimit
     */
    @Override
    protected void submitNameDisplay(FaeRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        Quaternionf originalRot = camera.orientation;
        Vec3 originalAnchor = state.nameTagAttachment;

        Vec3 facing = Vec3.directionFromRotation(0, state.bodyRot);
        state.nameTagAttachment = facing.scale(0.1).subtract(0, state.boundingBoxHeight * 0.45, 0);
        Vec3 namePosition = state.nameTagAttachment.add(state.x, state.y, state.z);
        Vec3 view = camera.pos.subtract(namePosition);
        boolean forward = view.dot(facing) > 0;

        camera.orientation = Axis.YP.rotationDegrees(-state.bodyRot);

        ScopedValue.where(MIRROR, !forward).run( // mirror is true when back
                () -> super.submitNameDisplay(state, poseStack, submitNodeCollector, camera)
        );

        state.nameTagAttachment = originalAnchor;
        camera.orientation = originalRot;
    }
}
