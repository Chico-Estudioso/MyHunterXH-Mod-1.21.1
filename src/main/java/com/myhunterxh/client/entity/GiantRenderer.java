package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.client.fusion.BeastBodies;
import com.myhunterxh.client.render.GlowMaskLayer;
import com.myhunterxh.giant.GiantEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Un enemigo enorme, tal como salió de Blockbench: sube del suelo al empezar y se hunde al acabar. */
public final class GiantRenderer extends GeoEntityRenderer<GiantEntity> {

    public GiantRenderer(EntityRendererProvider.Context context) {
        super(context, new GeoModel<>() {
            @Override public ResourceLocation getModelResource(GiantEntity it) { return BeastBodies.model(it.kind.id); }
            @Override public ResourceLocation getTextureResource(GiantEntity it) { return BeastBodies.texture(it.kind.id); }
            @Override public ResourceLocation getAnimationResource(GiantEntity it) { return BeastBodies.animation(it.kind.id); }
        });
        withScale(GiantEntity.SIZE);
        addRenderLayer(new GlowMaskLayer<>(this));
    }

    @Override
    public void render(GiantEntity it, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, -it.kind.deep * it.hidden(partial), 0);
        super.render(it, yaw, partial, pose, buffers, light);
        pose.popPose();
    }
}
