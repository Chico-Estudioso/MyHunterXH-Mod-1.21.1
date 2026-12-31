package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.client.render.hatsu.HatsuBodies;
import com.myhunterxh.entity.SmokeSoldierEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Lo dibuja su Hatsu ({@link HatsuBodies}). Con lo 3D apagado, el modelo de antes, liso y del color de su tipo de Nen. */
public class SmokeSoldierRenderer extends GeoEntityRenderer<SmokeSoldierEntity> {

    public SmokeSoldierRenderer(EntityRendererProvider.Context context) {
        super(context, new SmokeSoldierModel());
        this.shadowRadius = 0.4F;
    }

    @Override
    public void render(SmokeSoldierEntity soldier, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!HatsuBodies.take(soldier, partial)) super.render(soldier, yaw, partial, pose, buffers, light);
    }
}
