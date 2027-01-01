package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.SceneEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** Quien sale en un cartel o en una trama, con lo que lleve en la mano: en un cartel es una de las tres cosas que lo distinguen. */
public class SceneRenderer<T extends SceneEntity> extends NenNpcRenderer<T> {

    public SceneRenderer(EntityRendererProvider.Context context) {
        super(context);
        addRenderLayer(new Held<>(this));
    }

    /** Lo que se lleva en la mano derecha. Vale para cualquiera con el cuerpo de siempre. */
    static final class Held<T extends AbstractNenNpc> extends GeoRenderLayer<T> {

        Held(GeoRenderer<T> renderer) { super(renderer); }

        @Override
        public void renderForBone(PoseStack pose, T who, GeoBone bone, RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
                                  float partial, int light, int overlay) {
            ItemStack held = who.getMainHandItem();
            if (held.isEmpty() || who.isInvisible() || !bone.getName().equals("right_arm")) return;
            pose.pushPose();
            // La mano: el final del brazo, ya movido.
            pose.translate(Math.signum(bone.getPivotX()) * 6 / 16.0, 12 / 16.0, 0);
            pose.mulPose(Axis.XP.rotationDegrees(-90));
            pose.translate(0, 0.125, 0);
            Minecraft.getInstance().getItemRenderer().renderStatic(who, held, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, pose, buffers, who.level(), light, overlay, who.getId());
            pose.popPose();
        }
    }
}
