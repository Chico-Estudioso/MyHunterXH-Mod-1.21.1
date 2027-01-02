package com.myhunterxh.client.entity;

import com.myhunterxh.caldera.FurnadoomEntity;
import com.myhunterxh.client.fusion.BeastBodies;
import com.myhunterxh.client.render.GlowMaskLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Furnadoom, tal como salió de Blockbench, a la mitad de tamaño. Lo que arde lo pinta su máscara. */
public final class FurnadoomRenderer extends GeoEntityRenderer<FurnadoomEntity> {

    public FurnadoomRenderer(EntityRendererProvider.Context context) {
        super(context, new GeoModel<>() {
            @Override public ResourceLocation getModelResource(FurnadoomEntity it) { return BeastBodies.model(FurnadoomEntity.BODY); }
            @Override public ResourceLocation getTextureResource(FurnadoomEntity it) { return BeastBodies.texture(FurnadoomEntity.BODY); }
            @Override public ResourceLocation getAnimationResource(FurnadoomEntity it) { return BeastBodies.animation(FurnadoomEntity.BODY); }
        });
        withScale(FurnadoomEntity.SIZE);
        shadowRadius = 0.8F;
        addRenderLayer(new GlowMaskLayer<>(this));
    }
}
