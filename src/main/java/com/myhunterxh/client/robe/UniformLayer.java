package com.myhunterxh.client.robe;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.myhunterxh.entity.ClanMemberEntity;
import com.myhunterxh.robe.RobeCloth;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * La túnica de quien fundó el clan, sobre su gente. Su cuerpo ({@code nen_npc.geo.json}) mide lo mismo que el de un jugador, así que valen
 * las mismas cajas: se apunta dónde queda cada hueso ya movido y, cuando están los seis, se dibujan todas de una vez.
 */
public final class UniformLayer extends GeoRenderLayer<ClanMemberEntity> {

    private record Spot(Matrix4f pose, Matrix3f normal) {}

    private static final RobeModel MODEL = new RobeModel();

    private final Map<RobeModel.Bone, Spot> spots = new EnumMap<>(RobeModel.Bone.class);
    /** El cuerpo entero, sin el giro de ningún hueso. */
    private Spot whole;

    public UniformLayer(GeoRenderer<ClanMemberEntity> renderer) { super(renderer); }

    @Override
    public void renderForBone(PoseStack pose, ClanMemberEntity who, GeoBone geo, RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
                              float partial, int light, int overlay) {
        if (geo.getName().equals("root")) {
            spots.clear();
            whole = spot(pose, 0, 24);
        }
        RobeModel.Bone bone = bone(geo.getName());
        RobeLooks.Uniform robe = bone == null || who.isInvisible() ? null : RobeLooks.uniform(who.robe());
        if (robe == null) return;

        // Dónde nace ese hueso en el cuerpo de un jugador, en píxeles y contando desde los pies.
        double side = Math.signum(geo.getPivotX()), x = switch (bone) {
            case HEAD, BODY -> 0;
            case RIGHT_ARM, LEFT_ARM -> 5 * side;
            case RIGHT_LEG, LEFT_LEG -> 1.9 * side;
        }, y = switch (bone) {
            case HEAD, BODY -> 24;
            case RIGHT_ARM, LEFT_ARM -> 22;
            case RIGHT_LEG, LEFT_LEG -> 12;
        };
        spots.put(bone, spot(pose, x, y));
        if (whole == null || spots.size() < RobeModel.Bone.values().length) return;

        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(robe.id()));
        PoseStack at = new PoseStack();
        spots.forEach((each, spot) -> {
            at.last().pose().set(spot.pose());
            at.last().normal().set(spot.normal());
            MODEL.renderOn(each, robe.cut(), at, out, light, overlay);
        });
        // La falda y el cuello van de un hueso a otro: se calculan viéndolos todos desde el cuerpo entero.
        Matrix4f back = new Matrix4f(whole.pose()).invert();
        at.last().pose().set(whole.pose());
        at.last().normal().set(whole.normal());
        RobeModel.cloth(joint(back, RobeModel.Bone.BODY), joint(back, RobeModel.Bone.HEAD), joint(back, RobeModel.Bone.RIGHT_LEG), joint(back, RobeModel.Bone.LEFT_LEG),
                Sway.walking(who, partial), robe.collar(), at.last(), buffers.getBuffer(RenderType.entityCutout(robe.id())), light, overlay);
        spots.clear();
    }

    private static Spot spot(PoseStack pose, double x, double y) {
        pose.pushPose();
        pose.translate(x / 16, y / 16, 0);
        pose.scale(-1, -1, 1); // las cajas de Minecraft cuelgan hacia abajo
        Spot made = new Spot(new Matrix4f(pose.last().pose()), new Matrix3f(pose.last().normal()));
        pose.popPose();
        return made;
    }

    private RobeCloth.Joint joint(Matrix4f back, RobeModel.Bone bone) {
        Matrix4f m = new Matrix4f(back).mul(spots.get(bone).pose());
        return new RobeCloth.Joint(m.m30() * 16, m.m31() * 16, m.m32() * 16, new float[] {m.m00(), m.m10(), m.m20(), m.m01(), m.m11(), m.m21(), m.m02(), m.m12(), m.m22()});
    }

    private static RobeModel.Bone bone(String name) {
        for (RobeModel.Bone b : RobeModel.Bone.values()) if (b.name().toLowerCase(Locale.ROOT).equals(name)) return b;
        return null;
    }
}
