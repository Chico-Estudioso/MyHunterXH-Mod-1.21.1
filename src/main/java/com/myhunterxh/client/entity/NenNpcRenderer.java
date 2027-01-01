package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.client.render.GlowMaskLayer;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NpcBody;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Renderer GeckoLib compartido por todos los NPC del mod. Quien tiene su propio cuerpo sale a su tamaño, y con lo que le brille. */
public class NenNpcRenderer<T extends AbstractNenNpc> extends GeoEntityRenderer<T> {

    public NenNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new NenNpcModel<>());
        this.shadowRadius = 0.4F;
        addRenderLayer(new GlowMaskLayer<>(this) {
            @Override
            @Nullable
            protected RenderType getRenderType(T it, @Nullable MultiBufferSource buffers) { return NenNpcModel.body(it) == null ? null : super.getRenderType(it, buffers); }
        });
    }

    @Override
    public void scaleModelForRender(float wide, float high, PoseStack pose, T it, BakedGeoModel model, boolean again, float partial, int light, int overlay) {
        NpcBody own = NenNpcModel.body(it);
        float size = own == null ? 1 : own.size();
        super.scaleModelForRender(wide * size, high * size, pose, it, model, again, partial, light, overlay);
    }
}
