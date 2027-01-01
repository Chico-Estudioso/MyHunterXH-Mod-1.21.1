package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.myhunterxh.client.fusion.BeastBodies;
import com.myhunterxh.client.render.GlowMaskLayer;
import com.myhunterxh.entity.CalamityEntity;
import com.myhunterxh.entity.CalamityForm;
import com.myhunterxh.expedition.Offering;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.Color;

/**
 * Las Calamidades. Salen del foso, de su campana o del agua de la que cuelgan, y por ahí se van. La que se ha despertado va teñida del color que te llevas si la aguantas, y, si sale del suelo, un poco más grande.
 */
public class CalamityRenderer extends GeoEntityRenderer<CalamityEntity> {

    /** Lo que hay que bajarla para que no asome nada, en bloques, y lo que hay que subirla para meterla en la campana. */
    private static final double DEEP = 18, HIGH = 17;
    /** A qué altura tiene Caribdis el agua de la que cuelga, en el taller. */
    private static final double POOL = 14.5 / 2;
    /** Lo que se tiñe y lo que crece la que está despierta. */
    private static final float TINTED = 0.45F, BIGGER = 1.1F;
    /** Con menos luz que esta no se le ven los gestos. */
    private static final int DIM = 9;

    public CalamityRenderer(EntityRendererProvider.Context context) {
        super(context, new Files());
        addRenderLayer(new GlowMaskLayer<>(this));
    }

    /** Dónde está cada cosa, y el hueso con el que mira. */
    private static final class Files extends GeoModel<CalamityEntity> {
        @Override public ResourceLocation getModelResource(CalamityEntity it) { return BeastBodies.model(it.form().id); }
        @Override public ResourceLocation getTextureResource(CalamityEntity it) { return BeastBodies.texture(it.form().id); }
        @Override public ResourceLocation getAnimationResource(CalamityEntity it) { return BeastBodies.animation(it.form().id); }

        @Override
        public void setCustomAnimations(CalamityEntity it, long id, AnimationState<CalamityEntity> state) {
            String neck = it.form().neck;
            if (!neck.isEmpty()) getBone(neck).ifPresent(b -> b.setRotY(b.getRotY() - it.neck(state.getPartialTick()) * Mth.DEG_TO_RAD));
        }
    }

    @Override
    public void render(CalamityEntity it, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        CalamityForm form = it.form();
        double hidden = it.hidden(partial);
        if (hidden >= 1 || !BeastBodies.has(form.id)) return;
        float size = form.size * (it.isAwake() && form.from == CalamityForm.From.PIT ? BIGGER : 1);
        pose.pushPose();
        pose.translate(0, form.lift, 0);
        switch (form.from) {
            case PIT -> pose.translate(0, -DEEP * hidden, 0);
            case BELL -> pose.translate(0, HIGH * hidden, 0);
            case WATER -> { // el charco se abre y ella se descuelga de él
                pose.translate(0, POOL * form.size * hidden, 0);
                size *= (float) (1 - hidden);
            }
        }
        pose.scale(size, size, size);
        pose.mulPose(Axis.YP.rotationDegrees(-it.body(partial)));
        super.render(it, yaw, partial, pose, buffers, light);
        pose.popPose();
    }

    @Override
    protected int getBlockLightLevel(CalamityEntity it, BlockPos pos) { return Math.max(DIM, super.getBlockLightLevel(it, pos)); }

    @Override
    public Color getRenderColor(CalamityEntity it, float partial, int light) {
        return it.isAwake() ? new Color(FastColor.ARGB32.lerp(TINTED, 0xFFFFFFFF, 0xFF000000 | Offering.tint(it.form().realm).color)) : Color.WHITE;
    }
}
