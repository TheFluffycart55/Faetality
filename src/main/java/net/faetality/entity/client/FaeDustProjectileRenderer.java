package net.faetality.entity.client;

import net.faetality.entity.custom.FaeDustProjectileEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class FaeDustProjectileRenderer extends EntityRenderer<FaeDustProjectileEntity, FaeDustProjectileRenderState> {
    protected FaeDustProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public FaeDustProjectileRenderState createRenderState() {
        return null;
    }
}
