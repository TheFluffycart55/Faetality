package net.faetality.entity.client;

import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.world.entity.AnimationState;


public class FaeRenderState extends ArmedEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public boolean isAggro;
    public FaeRenderState() {
    }
}
