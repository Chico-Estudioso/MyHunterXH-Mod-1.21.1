package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.client.fusion.BeastBodies;
import com.myhunterxh.client.render.GlowMaskLayer;
import com.myhunterxh.hunt.alpha.AlphaEntity;
import com.myhunterxh.hunt.alpha.AlphaForm;
import com.myhunterxh.hunt.alpha.AlphaKind;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.keyframe.BoneAnimation;
import software.bernie.geckolib.animation.keyframe.Keyframe;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.loading.math.MathValue;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import java.util.List;

/** El modelo de una alfa, tal como salió de Blockbench: viva, con sus gestos; de cuerpo presente, como quedó al caer. */
final class AlphaBody extends GeoEntityRenderer<AlphaEntity> {

    AlphaBody(EntityRendererProvider.Context context, AlphaKind kind) {
        super(context, new Files());
        withScale(AlphaForm.of(kind).size());
        addRenderLayer(new GlowMaskLayer<>(this));
    }

    /** ¿Tiene modelo, y están encendidos? */
    static boolean has(AlphaEntity alpha) { return BeastBodies.has(alpha.kind().id); }

    @Override
    public void render(AlphaEntity alpha, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Vec3 ahead = alpha.ahead(partial);
        pose.pushPose();
        if (ahead != null) pose.translate(ahead.x, ahead.y, ahead.z);
        super.render(alpha, yaw, partial, pose, buffers, light);
        pose.popPose();
    }

    /** Ya cae ella sola. */
    @Override
    protected float getDeathMaxRotation(AlphaEntity alpha) { return 0; }

    /** Dónde está cada cosa, y los huesos con los que mira. */
    private static final class Files extends GeoModel<AlphaEntity> {
        @Override public ResourceLocation getModelResource(AlphaEntity it) { return BeastBodies.model(it.kind().id); }
        @Override public ResourceLocation getTextureResource(AlphaEntity it) { return BeastBodies.texture(it.kind().id); }
        @Override public ResourceLocation getAnimationResource(AlphaEntity it) { return BeastBodies.animation(it.kind().id); }

        @Override
        public void setCustomAnimations(AlphaEntity it, long id, AnimationState<AlphaEntity> state) {
            if (it.laid) {
                lay(getAnimation(it, "death"));
                return;
            }
            EntityModelData head = state.getData(DataTickets.ENTITY_MODEL_DATA);
            if (head == null || it.gaze() < 0.01F) return;
            List<String> neck = it.form.neck();
            float bend = it.form.bend(), part = it.gaze() * Mth.DEG_TO_RAD / neck.size();
            float turn = Mth.clamp(head.netHeadYaw(), -bend, bend) * part, nod = Mth.clamp(head.headPitch(), -bend / 2, bend / 2) * part;
            for (String name : neck) {
                getBone(name).ifPresent(b -> {
                    b.setRotX(b.getRotX() + nod);
                    b.setRotY(b.getRotY() + turn);
                    b.resetStateChanges(); // todas las de su clase comparten huesos
                });
            }
        }

        /** El último instante de esa animación, sin esperar a que pase. */
        private void lay(Animation end) {
            for (BoneAnimation to : end.boneAnimations()) getBone(to.boneName()).ifPresent(b -> lay(b, to));
        }

        private static void lay(GeoBone b, BoneAnimation to) {
            if (!to.rotationKeyFrames().xKeyframes().isEmpty()) {
                b.setRotX(b.getInitialSnapshot().getRotX() + last(to.rotationKeyFrames().xKeyframes()));
                b.setRotY(b.getInitialSnapshot().getRotY() + last(to.rotationKeyFrames().yKeyframes()));
                b.setRotZ(b.getInitialSnapshot().getRotZ() + last(to.rotationKeyFrames().zKeyframes()));
            }
            if (!to.positionKeyFrames().xKeyframes().isEmpty()) {
                b.setPosX(last(to.positionKeyFrames().xKeyframes()));
                b.setPosY(last(to.positionKeyFrames().yKeyframes()));
                b.setPosZ(last(to.positionKeyFrames().zKeyframes()));
            }
            if (!to.scaleKeyFrames().xKeyframes().isEmpty()) {
                b.setScaleX(last(to.scaleKeyFrames().xKeyframes()));
                b.setScaleY(last(to.scaleKeyFrames().yKeyframes()));
                b.setScaleZ(last(to.scaleKeyFrames().zKeyframes()));
            }
            b.resetStateChanges();
        }

        private static float last(List<Keyframe<MathValue>> frames) { return (float) frames.getLast().endValue().get(); }
    }
}
