package com.myhunterxh.client.race;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.myhunterxh.race.Race;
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

/**
 * Lo que una raza añade al cuerpo de un jugador: seis cajas que lo envuelven, con el mismo reparto que una skin de Minecraft, y lo que
 * sobresale (orejas, aletas, una hombrera). Cada una copia el hueso que tapa después de que se haya movido, como la túnica.
 */
final class RaceModel {

    private enum Bone { HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG }

    /** Justo por encima de la segunda capa de la skin: la del pelo y la de la ropa. */
    private static final float OVER_HAT = 0.53F, OVER_CLOTHES = 0.28F;

    private final ModelPart[] skin = new ModelPart[Bone.values().length];
    /** Lo que sobresale de cada hueso, o null. */
    private final ModelPart[] extra = new ModelPart[Bone.values().length];

    /** Las piezas van por encima de la raza, para que no se peleen por el mismo sitio. */
    private static final float OVER_RACE = 0.04F;

    RaceModel(Race race) { this(race, 0); }

    /** Solo las seis cajas, sin nada que sobresalga: donde se pintan las piezas. */
    static RaceModel forPieces() { return new RaceModel(Race.HUMANA, OVER_RACE); }

    private RaceModel(Race race, float lift) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        box(root, Bone.HEAD, 0, 0, -4, -8, -4, 8, 8, 8, OVER_HAT + lift);
        box(root, Bone.BODY, 16, 16, -4, 0, -2, 8, 12, 4, OVER_CLOTHES + lift);
        box(root, Bone.RIGHT_ARM, 40, 16, -3, -2, -2, 4, 12, 4, OVER_CLOTHES + lift);
        box(root, Bone.LEFT_ARM, 32, 48, -1, -2, -2, 4, 12, 4, OVER_CLOTHES + lift);
        box(root, Bone.RIGHT_LEG, 0, 16, -2, 0, -2, 4, 12, 4, OVER_CLOTHES + lift);
        box(root, Bone.LEFT_LEG, 16, 48, -2, 0, -2, 4, 12, 4, OVER_CLOTHES + lift);
        extras(root, race);
        ModelPart baked = LayerDefinition.create(mesh, 64, 64).bakeRoot();
        for (Bone b : Bone.values()) {
            skin[b.ordinal()] = baked.getChild(b.name());
            if (baked.hasChild(b.name() + "+")) extra[b.ordinal()] = baked.getChild(b.name() + "+");
        }
    }

    private static void box(PartDefinition root, Bone bone, int u, int v, float x, float y, float z, int w, int h, int d, float grow) {
        root.addOrReplaceChild(bone.name(), CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d, new CubeDeformation(grow)), PartPose.ZERO);
    }

    private static void add(PartDefinition root, Bone bone, CubeListBuilder cubes) { root.addOrReplaceChild(bone.name() + "+", cubes, PartPose.ZERO); }

    /** Todo sale de los huecos del dibujo que en una skin son la segunda capa. */
    private static void extras(PartDefinition root, Race race) {
        CubeListBuilder c = CubeListBuilder.create();
        switch (race) {
            case VAMPIRO -> // orejas en punta
                    add(root, Bone.HEAD, c.texOffs(32, 0).addBox(-5.4F, -6, -1, 1, 3, 2).mirror().addBox(4.4F, -6, -1, 1, 3, 2));
            case AUTOMATA -> {
                add(root, Bone.HEAD, c.texOffs(32, 0).addBox(-5.6F, -6, -1.5F, 1, 3, 3)); // el perno de la sien
                add(root, Bone.BODY, CubeListBuilder.create().texOffs(40, 0).addBox(-1.5F, 2.5F, -3.1F, 3, 3, 1)); // el núcleo
                add(root, Bone.RIGHT_ARM, CubeListBuilder.create().texOffs(0, 32).addBox(-3.8F, -2.9F, -2.5F, 5, 4, 5)); // la hombrera
            }
            case AGUA -> {
                add(root, Bone.HEAD, c.texOffs(32, 0).addBox(-0.5F, -10.4F, -3, 1, 2, 6) // la cresta
                        .texOffs(48, 0).addBox(-5.6F, -6, -0.5F, 1, 4, 3).mirror().addBox(4.6F, -6, -0.5F, 1, 4, 3));
                add(root, Bone.RIGHT_ARM, CubeListBuilder.create().texOffs(0, 32).addBox(-4.3F, 4, 0, 1, 5, 3));
                add(root, Bone.LEFT_ARM, CubeListBuilder.create().texOffs(0, 32).mirror().addBox(3.3F, 4, 0, 1, 5, 3));
            }
            case LOBO -> {
                add(root, Bone.HEAD, c.texOffs(32, 0).addBox(-4, -11.4F, -1, 3, 3, 1).mirror().addBox(1, -11.4F, -1, 3, 3, 1) // orejas
                        .mirror(false).texOffs(40, 0).addBox(-2, -3.6F, -6.4F, 4, 3, 2)); // hocico
                add(root, Bone.BODY, CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, 10, 2, 3, 3, 7)); // la cola
            }
            case CANIBAL -> // lo que asoma de la espalda
                    add(root, Bone.BODY, c.texOffs(0, 32).addBox(-3.5F, 6, 2, 2, 5, 2).mirror().addBox(1.5F, 6, 2, 2, 5, 2)
                            .mirror(false).texOffs(8, 32).addBox(-3, 3, 2, 1, 3, 1).addBox(2, 3, 2, 1, 3, 1));
            case HUMANA -> { }
        }
    }

    /** {@code slim}: los brazos finos de algunas skins. {@code dressed}: con túnica solo asoma la cabeza. */
    void render(PlayerModel<?> body, boolean slim, boolean dressed, PoseStack pose, VertexConsumer out, int light, int overlay) {
        follow(Bone.HEAD, body.head, slim, false, pose, out, light, overlay);
        if (dressed) return;
        follow(Bone.BODY, body.body, slim, false, pose, out, light, overlay);
        follow(Bone.RIGHT_ARM, body.rightArm, slim, false, pose, out, light, overlay);
        follow(Bone.LEFT_ARM, body.leftArm, slim, false, pose, out, light, overlay);
        follow(Bone.RIGHT_LEG, body.rightLeg, slim, false, pose, out, light, overlay);
        follow(Bone.LEFT_LEG, body.leftLeg, slim, false, pose, out, light, overlay);
    }

    /** Solo la parte del cuerpo de ese sitio. */
    void render(Slot slot, PlayerModel<?> body, boolean slim, boolean dressed, PoseStack pose, VertexConsumer out, int light, int overlay) {
        if (dressed && slot != Slot.CABEZA) return;
        switch (slot) {
            case CABEZA -> follow(Bone.HEAD, body.head, slim, false, pose, out, light, overlay);
            case PECHO, CORAZON -> follow(Bone.BODY, body.body, slim, false, pose, out, light, overlay);
            case BRAZOS -> {
                follow(Bone.RIGHT_ARM, body.rightArm, slim, false, pose, out, light, overlay);
                follow(Bone.LEFT_ARM, body.leftArm, slim, false, pose, out, light, overlay);
            }
            case PIERNAS -> {
                follow(Bone.RIGHT_LEG, body.rightLeg, slim, false, pose, out, light, overlay);
                follow(Bone.LEFT_LEG, body.leftLeg, slim, false, pose, out, light, overlay);
            }
        }
    }

    /** Un brazo en primera persona, sin lo que sobresale: taparía media pantalla. */
    void renderArm(HumanoidArm side, ModelPart arm, boolean slim, PoseStack pose, VertexConsumer out, int light, int overlay) {
        follow(side == HumanoidArm.RIGHT ? Bone.RIGHT_ARM : Bone.LEFT_ARM, arm, slim, true, pose, out, light, overlay);
    }

    private void follow(Bone bone, ModelPart real, boolean slim, boolean bare, PoseStack pose, VertexConsumer out, int light, int overlay) {
        if (!real.visible) return;
        boolean arm = bone == Bone.RIGHT_ARM || bone == Bone.LEFT_ARM;
        ModelPart over = skin[bone.ordinal()], more = extra[bone.ordinal()];
        over.copyFrom(real);
        if (slim && arm) { // tres píxeles de ancho en vez de cuatro, por la parte de fuera
            over.xScale *= 0.75F;
            over.x += bone == Bone.RIGHT_ARM ? 0.25F : -0.25F;
        }
        over.render(pose, out, light, overlay);
        if (more == null || bare) return;
        more.copyFrom(real);
        more.render(pose, out, light, overlay);
    }
}
