package com.myhunterxh.client.race;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.myhunterxh.race.piece.Slot;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.HumanoidArm;

/** Las capas planas de la raza y de las piezas siguen la postura de la skin. El relieve se dibuja aparte. */
final class RaceModel {

    enum Bone { HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG }

    /** Justo por encima de la segunda capa de la skin: la del pelo y la de la ropa. */
    private static final float OVER_HAT = 0.53F, OVER_CLOTHES = 0.28F;

    private final ModelPart[] skin = new ModelPart[Bone.values().length];
    // El corazón y el forro comparten torso. Cada uno tiene su propio plano.
    static final RaceModel SKIN = new RaceModel(0);
    static final RaceModel PIECES = new RaceModel(.04F);
    static final RaceModel HEART = new RaceModel(.08F);
    private final ModelPart high, low;

    private RaceModel(float lift) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        box(root, Bone.HEAD, 0, 0, -4, -8, -4, 8, 8, 8, OVER_HAT + lift);
        box(root, Bone.BODY, 16, 16, -4, 0, -2, 8, 12, 4, OVER_CLOTHES + lift);
        box(root, Bone.RIGHT_ARM, 40, 16, -3, -2, -2, 4, 12, 4, OVER_CLOTHES + lift);
        box(root, Bone.LEFT_ARM, 32, 48, -1, -2, -2, 4, 12, 4, OVER_CLOTHES + lift);
        box(root, Bone.RIGHT_LEG, 0, 16, -2, 0, -2, 4, 12, 4, OVER_CLOTHES + lift);
        box(root, Bone.LEFT_LEG, 16, 48, -2, 0, -2, 4, 12, 4, OVER_CLOTHES + lift);
        // Las otras dos alturas están en los huecos de la segunda capa del PNG.
        root.addOrReplaceChild("high", head(32, 0, lift), PartPose.ZERO);
        root.addOrReplaceChild("low", head(0, 32, lift), PartPose.ZERO);
        ModelPart baked = LayerDefinition.create(mesh, 64, 64).bakeRoot();
        high = baked.getChild("high");
        low = baked.getChild("low");
        for (Bone b : Bone.values()) skin[b.ordinal()] = baked.getChild(b.name());
    }

    private static CubeListBuilder head(int u, int v, float lift) {
        return CubeListBuilder.create().texOffs(u, v).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(OVER_HAT + lift));
    }

    private static void box(PartDefinition root, Bone bone, int u, int v, float x, float y, float z, int w, int h, int d, float grow) {
        root.addOrReplaceChild(bone.name(), CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d, new CubeDeformation(grow)), PartPose.ZERO);
    }

    /** {@code slim}: los brazos finos de algunas skins. {@code dressed}: con túnica solo asoma la cabeza. */
    void render(PlayerModel<?> body, int eyes, boolean slim, boolean dressed, PoseStack pose, VertexConsumer out, int light, int overlay) {
        follow(Bone.HEAD, body.head, slim, eyes, pose, out, light, overlay);
        if (dressed) return;
        follow(Bone.BODY, body.body, slim, 0, pose, out, light, overlay);
        follow(Bone.RIGHT_ARM, body.rightArm, slim, 0, pose, out, light, overlay);
        follow(Bone.LEFT_ARM, body.leftArm, slim, 0, pose, out, light, overlay);
        follow(Bone.RIGHT_LEG, body.rightLeg, slim, 0, pose, out, light, overlay);
        follow(Bone.LEFT_LEG, body.leftLeg, slim, 0, pose, out, light, overlay);
    }

    /** Solo la parte del cuerpo de ese sitio. */
    void render(Slot slot, PlayerModel<?> body, int eyes, boolean slim, boolean dressed, PoseStack pose, VertexConsumer out, int light, int overlay) {
        if (dressed && slot != Slot.CABEZA) return;
        switch (slot) {
            case CABEZA -> follow(Bone.HEAD, body.head, slim, eyes, pose, out, light, overlay);
            case PECHO, CORAZON -> follow(Bone.BODY, body.body, slim, 0, pose, out, light, overlay);
            case BRAZOS -> {
                follow(Bone.RIGHT_ARM, body.rightArm, slim, 0, pose, out, light, overlay);
                follow(Bone.LEFT_ARM, body.leftArm, slim, 0, pose, out, light, overlay);
            }
            case PIERNAS -> {
                follow(Bone.RIGHT_LEG, body.rightLeg, slim, 0, pose, out, light, overlay);
                follow(Bone.LEFT_LEG, body.leftLeg, slim, 0, pose, out, light, overlay);
            }
        }
    }

    /** Un brazo en primera persona, sin lo que sobresale: taparía media pantalla. */
    void renderArm(HumanoidArm side, ModelPart arm, boolean slim, PoseStack pose, VertexConsumer out, int light, int overlay) {
        follow(side == HumanoidArm.RIGHT ? Bone.RIGHT_ARM : Bone.LEFT_ARM, arm, slim, 0, pose, out, light, overlay);
    }

    private void follow(Bone bone, ModelPart real, boolean slim, int eyes, PoseStack pose, VertexConsumer out, int light, int overlay) {
        boolean arm = bone == Bone.RIGHT_ARM || bone == Bone.LEFT_ARM;
        ModelPart over = eyes < 0 ? high : eyes > 0 ? low : skin[bone.ordinal()];
        draw(real, over, slim && arm, bone == Bone.RIGHT_ARM, 0, pose, out, light, overlay);
    }

    static void draw(ModelPart real, ModelPart part, boolean slimArm, boolean right, float dy, PoseStack pose,
                     VertexConsumer out, int light, int overlay) {
        if (!real.visible) return;
        pose.pushPose();
        real.translateAndRotate(pose);
        if (dy != 0) pose.translate(0, dy / 16F, 0);
        if (slimArm) {
            // En el eje del brazo ya girado, también al apuntar y nadar.
            // Mantener también el grosor de la manga. Con 3/4 quedaba por debajo de la ropa.
            pose.translate((right ? .28F : -.28F) / 16F, 0, 0);
            pose.scale(.78F, 1, 1);
        }
        part.render(pose, out, light, overlay);
        pose.popPose();
    }
}
