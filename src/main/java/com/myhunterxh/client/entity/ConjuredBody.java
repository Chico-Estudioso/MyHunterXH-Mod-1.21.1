package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.fusion.BeastBodies;
import com.myhunterxh.client.render.GlowMaskLayer;
import com.myhunterxh.entity.ConjuredEntity;
import com.myhunterxh.entity.ConjuredEntity.Kind;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.Color;

/** Los cuerpos de Blockbench de lo que sale de un dibujo, de un papel o de una flauta. Van de su color; lo que brilla, del aura de quien las ha hecho. */
final class ConjuredBody extends GeoEntityRenderer<ConjuredEntity> {

    /** Lo que se nota lo que brilla, de 0 a 255. */
    private static final int SHINE = 204;

    private boolean glowing;

    ConjuredBody(EntityRendererProvider.Context context) {
        super(context, new Files());
        addRenderLayer(new GlowMaskLayer<>(this) {
            @Override
            public void render(PoseStack pose, ConjuredEntity it, BakedGeoModel model, RenderType type, MultiBufferSource buffers, VertexConsumer buffer, float partial, int light, int overlay) {
                glowing = true;
                super.render(pose, it, model, type, buffers, buffer, partial, light, overlay);
                glowing = false;
            }
        });
    }

    /** ¿Tiene modelo, y están encendidos? */
    static boolean has(ConjuredEntity it) { return it.kind().body != null && BeastBodies.has(it.kind().body.model()); }

    @Override
    public Color getRenderColor(ConjuredEntity it, float partial, int light) {
        return glowing ? new Color(SHINE << 24 | AuraPainter.mix(AuraPainter.tone(it.color(), true), 0xFFFFFF, 0.25F) & 0xFFFFFF) : Color.WHITE;
    }

    @Override
    public void render(ConjuredEntity it, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        // La grulla y el avión apuntan adonde vuelan, también hacia arriba y hacia abajo.
        Vec3 way = it.getDeltaMovement();
        if ((it.kind() == Kind.CRANE || it.kind() == Kind.PLANE) && way.lengthSqr() > 0.01) {
            float middle = it.getBbHeight() / 2, turn = Mth.rotLerp(partial, it.yBodyRotO, it.yBodyRot);
            pose.translate(0, middle, 0);
            pose.mulPose(Axis.YP.rotationDegrees(-turn));
            pose.mulPose(Axis.XP.rotation((float) -Math.atan2(way.y, way.horizontalDistance())));
            pose.mulPose(Axis.YP.rotationDegrees(turn));
            pose.translate(0, -middle, 0);
        }
        float scale = it.kind().body.scale();
        pose.scale(scale, scale, scale);
        super.render(it, yaw, partial, pose, buffers, light);
        pose.popPose();
    }

    /** Ya se deshace ella sola. */
    @Override
    protected float getDeathMaxRotation(ConjuredEntity it) { return 0; }

    private static final class Files extends GeoModel<ConjuredEntity> {
        @Override public ResourceLocation getModelResource(ConjuredEntity it) { return BeastBodies.model(it.kind().body.model()); }
        @Override public ResourceLocation getTextureResource(ConjuredEntity it) { return BeastBodies.texture(it.kind().body.model()); }
        @Override public ResourceLocation getAnimationResource(ConjuredEntity it) { return BeastBodies.animation(it.kind().body.model()); }
    }
}
