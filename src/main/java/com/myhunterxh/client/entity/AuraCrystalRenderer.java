package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.client.render.hatsu.HatsuBodies;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

/** El Cristal lo dibuja su Hatsu. Con lo 3D apagado, el cristal del End de antes. */
public class AuraCrystalRenderer extends EndCrystalRenderer {

    public AuraCrystalRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override
    public void render(EndCrystal crystal, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!HatsuBodies.take(crystal, partial)) super.render(crystal, yaw, partial, pose, buffers, light);
    }
}
