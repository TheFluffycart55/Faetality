package net.faetality.entity.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.faetality.Faetality;
import net.faetality.entity.custom.FaeEntity;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class FaeModel extends EntityModel<FaeRenderState> {
    private final ModelPart fae;
    private final ModelPart head;
    private final ModelPart horns;
    private final ModelPart hornR;
    private final ModelPart hornL;
    private final ModelPart body;
    private final ModelPart innards;
    private final ModelPart left_arm;
    private final ModelPart right_arm;
    private final ModelPart left_wing;
    private final ModelPart right_wing;

    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation attackAnimation;
    private final KeyframeAnimation swipeAnimation;

    public FaeModel(ModelPart root) {
        super(root);
        this.fae = root.getChild("fae");
        this.head = fae.getChild("head");
        this.horns = head.getChild("horns");
        this.hornR = horns.getChild("hornR");
        this.hornL = horns.getChild("hornL");
        this.body = fae.getChild("body");
        this.innards = body.getChild("innards");
        this.left_arm = body.getChild("left_arm");
        this.right_arm = body.getChild("right_arm");
        this.left_wing = body.getChild("left_wing");
        this.right_wing = body.getChild("right_wing");

        this.idleAnimation = FaeAnimations.FAE_IDLE.bake(root);
        this.attackAnimation = FaeAnimations.FAE_ATTACK.bake(root);
        this.swipeAnimation = FaeAnimations.FAE_SWIPE.bake(root);
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition fae = partdefinition.addOrReplaceChild("fae", CubeListBuilder.create(), PartPose.offset(0.0F, 20.0F, 0.0F));

        PartDefinition head = fae.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition horns = head.addOrReplaceChild("horns", CubeListBuilder.create(), PartPose.offset(0.5F, -7.0F, -1.5F));

        PartDefinition hornR = horns.addOrReplaceChild("hornR", CubeListBuilder.create().texOffs(1, 15).addBox(-7.0F, -7.0F, 0.0F, 7.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition hornL = horns.addOrReplaceChild("hornL", CubeListBuilder.create().texOffs(1, 15).mirror().addBox(0.0F, -7.0F, 0.0F, 7.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-1.0F, 0.0F, 0.0F));

        PartDefinition body = fae.addOrReplaceChild("body", CubeListBuilder.create().texOffs(12, 26).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 25).addBox(-1.5F, 1.0F, -1.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition innards = body.addOrReplaceChild("innards", CubeListBuilder.create().texOffs(2, 28).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(24, 25).mirror().addBox(0.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(1.5F, 0.5F, 0.0F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(24, 25).addBox(-2.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.5F, 0.5F, 0.0F));

        PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(18, 9).addBox(0.0F, -3.0F, 0.0F, 0.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.5F, 3.0F, 1.0F));

        PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(18, 9).mirror().addBox(0.0F, -3.0F, 0.0F, 0.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-0.5F, 3.0F, 1.0F));

        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override
    public void setupAnim(FaeRenderState entity) {
        float animationSpeed = entity.walkAnimationSpeed;
        float animationPos = entity.walkAnimationPos;
        this.root.getAllParts().forEach(ModelPart::resetPose);
        float flyingFactor = Math.min(animationSpeed / 0.3F, 1.0F);
        float flapSpeed = entity.ageInTicks * 20.0F * ((float)Math.PI / 180F) + animationPos;
        float flapAmount = Mth.cos((double)flapSpeed) * (float)Math.PI * 0.15F + animationSpeed;
        this.right_wing.xRot = 0.43633232F * (1.0F - flyingFactor);
        this.right_wing.yRot = (-(float)Math.PI / 4F) + flapAmount;
        this.left_wing.xRot = 0.43633232F * (1.0F - flyingFactor);
        this.left_wing.yRot = ((float)Math.PI / 4F) - flapAmount;
//        this.applyHeadRotation(entity.yRot, entity.xRot);

        this.idleAnimation.apply(entity.idleAnimationState, entity.ageInTicks, 1f);
    }

//    private void applyHeadRotation(float headYaw, float headPitch)
//    {
//        headYaw = Mth.clampedLerp(headYaw, -30f, 30f);
//        headPitch = Mth.clampedLerp(headPitch, -25f, 45);
//
//        this.head.yRot = headYaw * ((float)Math.PI / -180f);
//        this.head.xRot = headPitch * ((float)Math.PI / -180f);
//    }
}