package com.myhunterxh.client.fusion;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.util.Color;

import java.util.Set;

/** Dibuja un {@link Puppet}: entero, como la bestia que sale a pegar, o repartido por el cuerpo de un jugador, como las piezas de la fusión. */
final class PuppetRenderer extends GeoObjectRenderer<Puppet> {

    static final PuppetRenderer IT = new PuppetRenderer();

    private static final Set<String> PLAYER = Set.of("root", "body", "head", "right_arm", "left_arm", "right_leg", "left_leg");

    /** Sobre quién van las piezas, o null si es un cuerpo entero. */
    @Nullable private PlayerModel<?> wearer;
    /** Solo ese brazo, o null si van todas. */
    @Nullable private HumanoidArm only;
    private int overlay = OverlayTexture.NO_OVERLAY;

    private PuppetRenderer() {
        super(new Files());
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    /** Dónde está cada cosa: todo sale del nombre. */
    private static final class Files extends GeoModel<Puppet> {
        @Override public ResourceLocation getModelResource(Puppet it) { return BeastBodies.model(it.id); }
        @Override public ResourceLocation getTextureResource(Puppet it) { return BeastBodies.texture(it.id); }
        @Override public ResourceLocation getAnimationResource(Puppet it) { return BeastBodies.animation(it.id); }
    }

    void whole(Puppet it, PoseStack pose, MultiBufferSource buffers, int light, float partial) { draw(it, null, null, OverlayTexture.NO_OVERLAY, pose, buffers, light, partial); }

    /** {@code pose}: donde el juego dibuja las piezas del modelo del jugador. */
    void worn(Puppet it, PlayerModel<?> model, @Nullable HumanoidArm arm, int overlay, PoseStack pose, MultiBufferSource buffers, int light, float partial) {
        draw(it, model, arm, overlay, pose, buffers, light, partial);
    }

    private void draw(Puppet it, @Nullable PlayerModel<?> model, @Nullable HumanoidArm arm, int overlay, PoseStack pose, MultiBufferSource buffers, int light, float partial) {
        wearer = model;
        only = arm;
        this.overlay = overlay;
        animatable = it;
        defaultRender(pose, it, buffers, type(it), null, 0, partial, light); // su render() dibuja siempre en el búfer común, y deja a medias a quien dé otro
        wearer = null;
    }

    static RenderType type(Puppet it) {
        ResourceLocation texture = BeastBodies.texture(it.id);
        return it.alpha < 1 ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public Color getRenderColor(Puppet it, float partial, int light) { return new Color((int) (it.alpha * 255) << 24 | BeastBodies.tint(it.id, it.color) & 0xFFFFFF); }

    @Override
    public int getPackedOverlay(Puppet it, float u, float partial) { return overlay; }

    /** Los objetos de GeckoLib se dibujan corridos medio bloque: estos no. */
    @Override
    public void preRender(PoseStack pose, Puppet it, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean again, float partial,
                          int light, int overlay, int color) {}

    @Override
    public void actuallyRender(PoseStack pose, Puppet it, BakedGeoModel model, RenderType type, MultiBufferSource buffers, VertexConsumer buffer, boolean again,
                               float partial, int light, int overlay, int color) {
        if (!again) {
            AnimationState<Puppet> state = new AnimationState<>(it, 0, 0, partial, false);
            state.setData(DataTickets.TICK, it.age);
            getGeoModel().handleAnimations(it, getInstanceId(it), state, partial);
        }
        if (buffer == null) return;
        if (wearer == null) {
            for (GeoBone bone : model.topLevelBones()) renderRecursively(pose, it, bone, type, buffers, buffer, again, partial, light, overlay, color);
            return;
        }
        if (only == null) {
            piece("head", wearer.head, model, pose, it, type, buffers, buffer, again, partial, light, overlay, color);
            piece("body", wearer.body, model, pose, it, type, buffers, buffer, again, partial, light, overlay, color);
            piece("right_leg", wearer.rightLeg, model, pose, it, type, buffers, buffer, again, partial, light, overlay, color);
            piece("left_leg", wearer.leftLeg, model, pose, it, type, buffers, buffer, again, partial, light, overlay, color);
        }
        if (only != HumanoidArm.LEFT) piece("right_arm", wearer.rightArm, model, pose, it, type, buffers, buffer, again, partial, light, overlay, color);
        if (only != HumanoidArm.RIGHT) piece("left_arm", wearer.leftArm, model, pose, it, type, buffers, buffer, again, partial, light, overlay, color);
    }

    /** Lo que cuelga de un hueso del jugador, puesto donde tenga él ahora esa parte del cuerpo. */
    private void piece(String name, ModelPart part, BakedGeoModel model, PoseStack pose, Puppet it, RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
                       boolean again, float partial, int light, int overlay, int color) {
        GeoBone bone = model.getBone(name).orElse(null);
        if (bone == null) return;
        PartPose rest = part.getInitialPose();
        pose.pushPose();
        part.translateAndRotate(pose);
        // En el modelo del juego se cuenta hacia abajo desde el cuello; en Blockbench, hacia arriba desde el suelo.
        pose.scale(-1, -1, 1);
        pose.translate(rest.x / 16, (rest.y - 24) / 16, -rest.z / 16);
        renderCubesOfBone(pose, bone, buffer, light, overlay, color);
        for (GeoBone child : bone.getChildBones()) {
            if (!PLAYER.contains(child.getName())) renderRecursively(pose, it, child, type, buffers, buffer, again, partial, light, overlay, color);
        }
        pose.popPose();
    }
}
