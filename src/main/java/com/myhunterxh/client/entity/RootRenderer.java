package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.myhunterxh.client.fusion.BeastBodies;
import com.myhunterxh.client.render.GlowMaskLayer;
import com.myhunterxh.giant.RootEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** La raíz de Kolumflower, a su tamaño y cada una mirando hacia un lado. */
public final class RootRenderer extends GeoEntityRenderer<RootEntity> {

    public RootRenderer(EntityRendererProvider.Context context) {
        super(context, new GeoModel<>() {
            @Override public ResourceLocation getModelResource(RootEntity it) { return BeastBodies.model(RootEntity.ID); }
            @Override public ResourceLocation getTextureResource(RootEntity it) { return BeastBodies.texture(RootEntity.ID); }
            @Override public ResourceLocation getAnimationResource(RootEntity it) { return BeastBodies.animation(RootEntity.ID); }
        });
        addRenderLayer(new GlowMaskLayer<>(this));
    }

    @Override
    public void render(RootEntity it, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!BeastBodies.has(RootEntity.ID)) return;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-it.getYRot()));
        super.render(it, yaw, partial, pose, buffers, light);
        pose.popPose();
    }
}
