package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.myhunterxh.client.fusion.BeastBodies;
import com.myhunterxh.entity.NenBeastEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.util.Color;

/** La bestia de Nen: la de su pareja, teñida con el aura de su dueño, o el cuadrúpedo de siempre, de un color liso por tipo de Nen. */
public class NenBeastRenderer extends GeoEntityRenderer<NenBeastEntity> {

    public NenBeastRenderer(EntityRendererProvider.Context context) {
        super(context, new NenBeastModel());
        this.shadowRadius = 0.5F;
        addRenderLayer(new AutoGlowingGeoLayer<>(this) {
            @Override
            public void render(PoseStack pose, NenBeastEntity beast, BakedGeoModel model, RenderType type, MultiBufferSource buffers, VertexConsumer buffer, float partial,
                               int light, int overlay) {
                if (BeastBodies.has(beast.getForm())) super.render(pose, beast, model, type, buffers, buffer, partial, light, overlay);
            }
        });
    }

    @Override
    public Color getRenderColor(NenBeastEntity beast, float partial, int light) {
        return BeastBodies.has(beast.getForm()) ? new Color(BeastBodies.tint(beast.getForm().id, beast.getAuraColor())) : Color.WHITE;
    }
}
