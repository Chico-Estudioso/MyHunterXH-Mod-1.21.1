package com.myhunterxh.client.robe;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.myhunterxh.client.pose.PoseRig;
import com.myhunterxh.robe.RobeCloth;
import com.myhunterxh.robe.RobeCut;
import com.myhunterxh.robe.RobePattern;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Vector3f;

import java.util.function.IntUnaryOperator;

/**
 * La túnica sobre el cuerpo del jugador. Cada caja copia el hueso que tapa después de que se haya movido, así que sigue cualquier
 * animación: andar, nadar, cargar una técnica o las posturas de reposo. La falda y el cuello no son cajas, son tela: {@link RobeCloth}.
 */
final class RobeModel {

    enum Bone { HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG }

    /** El dibujo va al doble de resolución que el mapa de las cajas. */
    private static final int HALF = RobePattern.SIZE / 2;
    /** El derecho de la tela, y su revés en sombra. */
    private static final int OUTSIDE = 0xFFFFFFFF, INSIDE = 0xFF757575;

    private final ModelPart hood, torso, sleeveRight, sleeveLeft;

    RobeModel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        add(root, "hood", RobePattern.HOOD_X, RobePattern.HOOD_Y, -4, -8, -4, 8, 8, 8, new CubeDeformation(0.85F));
        add(root, "torso", RobePattern.TORSO_X, RobePattern.TORSO_Y, -4, 0, -2, 8, 12, 4, new CubeDeformation(0.55F));
        add(root, "sleeve_right", RobePattern.SLEEVE_R_X, RobePattern.SLEEVE_R_Y, -3, -2, -2, 4, 11, 4, new CubeDeformation(0.5F));
        add(root, "sleeve_left", RobePattern.SLEEVE_L_X, RobePattern.SLEEVE_L_Y, -1, -2, -2, 4, 11, 4, new CubeDeformation(0.5F));
        ModelPart baked = LayerDefinition.create(mesh, HALF, HALF).bakeRoot();
        hood = baked.getChild("hood");
        torso = baked.getChild("torso");
        sleeveRight = baked.getChild("sleeve_right");
        sleeveLeft = baked.getChild("sleeve_left");
    }

    private static void add(PartDefinition root, String name, int u, int v, float x, float y, float z, int w, int h, int d, CubeDeformation grow) {
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u / 2, v / 2).addBox(x, y, z, w, h, d, grow), PartPose.ZERO);
    }

    /** Lo que son cajas. La falda y el cuello van en {@link #cloth}, con su propio tipo de dibujo. */
    void render(PlayerModel<?> body, RobeCut cut, PoseStack pose, VertexConsumer out, int light, int overlay) {
        if (cut != RobeCut.HAIR) follow(hood, body.head, pose, out, light, overlay);
        follow(torso, body.body, pose, out, light, overlay);
        follow(sleeveRight, body.rightArm, pose, out, light, overlay);
        follow(sleeveLeft, body.leftArm, pose, out, light, overlay);
    }

    /** Lo que tapa un hueso de un cuerpo que no es el de Minecraft. {@code pose} ya está en ese hueso, con su giro. */
    void renderOn(Bone bone, RobeCut cut, PoseStack pose, VertexConsumer out, int light, int overlay) {
        switch (bone) {
            case HEAD -> { if (cut != RobeCut.HAIR) alone(hood, pose, out, light, overlay); }
            case BODY -> alone(torso, pose, out, light, overlay);
            case RIGHT_ARM -> alone(sleeveRight, pose, out, light, overlay);
            case LEFT_ARM -> alone(sleeveLeft, pose, out, light, overlay);
            case RIGHT_LEG, LEFT_LEG -> { } // las dos juntas, en cloth()
        }
    }

    static RobeCloth.Joint joint(ModelPart bone) {
        return new RobeCloth.Joint(bone.x, bone.y, bone.z, PoseRig.matrix(bone.xRot, bone.yRot, bone.zRot));
    }

    /** La falda y, si lo lleva, el cuello alto. {@code out}, como dice {@link #sheet}. */
    static void cloth(RobeCloth.Joint body, RobeCloth.Joint head, RobeCloth.Joint right, RobeCloth.Joint left, RobeCloth.Wind wind, boolean withCollar,
                      PoseStack.Pose pose, VertexConsumer out, int light, int overlay) {
        sheet(RobeCloth.hang(body, right, left, wind), RobePattern::skirtU, 4, RobePattern.SKIRT_V, pose, out, light, overlay);
        if (withCollar) sheet(RobeCloth.collar(body, head), RobePattern::collarU, 10, RobePattern.COLLAR_V, pose, out, light, overlay);
    }

    /**
     * Una tela que da la vuelta entera, por fuera y por dentro. {@code out} tiene que ser de los que no pintan lo que está de espaldas: el
     * revés va en la misma tela, más oscuro, y si no parpadearían los dos.
     *
     * @param u     dónde empieza cada columna en la imagen, con {@code width} píxeles de ancho
     * @param v     de dónde a dónde va cada fila
     */
    private static void sheet(float[][][] cloth, IntUnaryOperator u, int width, float[][] v, PoseStack.Pose pose, VertexConsumer out, int light, int overlay) {
        int columns = cloth[0].length;
        for (int c = 0; c < columns; c++) {
            int next = (c + 1) % columns;
            float u0 = u.applyAsInt(c) / (float) RobePattern.SIZE, u1 = u0 + width / (float) RobePattern.SIZE;
            for (int r = 0; r < v.length; r++) {
                float v0 = v[r][0] / RobePattern.SIZE, v1 = v[r][1] / RobePattern.SIZE;
                float[] a = cloth[r][c], b = cloth[r][next], d = cloth[r + 1][next], e = cloth[r + 1][c];
                // Hacia fuera, de sus dos diagonales: así también vale cuando las cuatro esquinas no están en un plano.
                Vector3f n = new Vector3f(e[0] - b[0], e[1] - b[1], e[2] - b[2]).cross(d[0] - a[0], d[1] - a[1], d[2] - a[2]);
                if (n.lengthSquared() < 1.0E-6F) continue;
                n.normalize();
                corner(pose, out, b, u1, v0, OUTSIDE, light, overlay, n, 1);
                corner(pose, out, a, u0, v0, OUTSIDE, light, overlay, n, 1);
                corner(pose, out, e, u0, v1, OUTSIDE, light, overlay, n, 1);
                corner(pose, out, d, u1, v1, OUTSIDE, light, overlay, n, 1);
                corner(pose, out, a, u0, v0, INSIDE, light, overlay, n, -1);
                corner(pose, out, b, u1, v0, INSIDE, light, overlay, n, -1);
                corner(pose, out, d, u1, v1, INSIDE, light, overlay, n, -1);
                corner(pose, out, e, u0, v1, INSIDE, light, overlay, n, -1);
            }
        }
    }

    private static void corner(PoseStack.Pose pose, VertexConsumer out, float[] at, float u, float v, int color, int light, int overlay, Vector3f n, int side) {
        out.addVertex(pose, at[0] / 16, at[1] / 16, at[2] / 16).setColor(color).setUv(u, v).setOverlay(overlay).setLight(light)
                .setNormal(pose, n.x * side, n.y * side, n.z * side);
    }

    private static void alone(ModelPart cloth, PoseStack pose, VertexConsumer out, int light, int overlay) {
        cloth.resetPose();
        cloth.render(pose, out, light, overlay);
    }

    /** La manga en primera persona, sobre el brazo que se acaba de dibujar. */
    void renderSleeve(HumanoidArm side, ModelPart arm, PoseStack pose, VertexConsumer out, int light, int overlay) {
        follow(side == HumanoidArm.RIGHT ? sleeveRight : sleeveLeft, arm, pose, out, light, overlay);
    }

    private static void follow(ModelPart cloth, ModelPart bone, PoseStack pose, VertexConsumer out, int light, int overlay) {
        if (!bone.visible) return;
        cloth.copyFrom(bone);
        cloth.render(pose, out, light, overlay);
    }
}
