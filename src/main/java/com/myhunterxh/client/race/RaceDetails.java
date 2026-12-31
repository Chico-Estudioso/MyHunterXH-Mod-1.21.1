package com.myhunterxh.client.race;

import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.race.RaceModel.Bone;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Relieves de Blockbench. Se hornean una vez y comparten textura entre todas las razas y los injertos. */
final class RaceDetails {
    static final RenderType TYPE = RenderType.entityCutout(MyHunterXH.id("textures/entity/race/relieves.png"));
    private static final Map<String, List<Detail>> MODELS = load();

    private record Detail(Bone bone, ModelPart model, boolean jaw, boolean lit) {}
    private record Box(int[] uv, int[] size, float[] center, float[] angles, float grow) {}
    private record Group(String id, Bone bone, boolean jaw, boolean lit, Box[] cubes) {
        ModelPart bake() {
            MeshDefinition mesh = new MeshDefinition();
            int i = 0;
            for (Box b : cubes) {
                int w = b.size[0], h = b.size[1], d = b.size[2];
                var cube = CubeListBuilder.create().texOffs(b.uv[0], b.uv[1])
                        .addBox(-w / 2F, -h / 2F, -d / 2F, w, h, d, new CubeDeformation(b.grow));
                mesh.getRoot().addOrReplaceChild("box" + i++, cube, PartPose.offsetAndRotation(
                        b.center[0], b.center[1], b.center[2], b.angles[0] * Mth.DEG_TO_RAD,
                        b.angles[1] * Mth.DEG_TO_RAD, b.angles[2] * Mth.DEG_TO_RAD));
            }
            return LayerDefinition.create(mesh, 128, 128).bakeRoot();
        }
    }

    private static Map<String, List<Detail>> load() {
        var stream = RaceDetails.class.getResourceAsStream("/assets/myhunterxh/race_details.json");
        try (var reader = new InputStreamReader(Objects.requireNonNull(stream), StandardCharsets.UTF_8)) {
            Map<String, List<Detail>> models = new HashMap<>();
            for (Group group : new Gson().fromJson(reader, Group[].class)) {
                models.computeIfAbsent(group.id, id -> new ArrayList<>())
                        .add(new Detail(group.bone, group.bake(), group.jaw, group.lit));
            }
            return models;
        } catch (IOException e) {
            throw new IllegalStateException("race_details.json", e);
        }
    }

    static void render(String id, PlayerModel<?> body, int eyes, boolean slim, boolean dressed, PoseStack pose,
                       VertexConsumer out, int light, int overlay) {
        for (Detail detail : MODELS.get(id)) {
            Bone bone = detail.bone;
            if (dressed && bone != Bone.HEAD) continue;
            ModelPart real = switch (bone) {
                case HEAD -> body.head;
                case BODY -> body.body;
                case RIGHT_ARM -> body.rightArm;
                case LEFT_ARM -> body.leftArm;
                case RIGHT_LEG -> body.rightLeg;
                case LEFT_LEG -> body.leftLeg;
            };
            boolean arm = bone == Bone.RIGHT_ARM || bone == Bone.LEFT_ARM;
            float dy = switch (id) {
                case "ojo_rapaz", "visor", "agua_abisal", "ojo_rojo" -> eyes * 1.14F;
                default -> 0;
            };
            if (detail.jaw && eyes > 0) dy = 1.1F;
            RaceModel.draw(real, detail.model, slim && arm, bone == Bone.RIGHT_ARM, dy, pose, out,
                    detail.lit ? LightTexture.FULL_BRIGHT : light, overlay);
        }
    }

    /** Solo la pieza equipada en el brazo. Una hombrera o una aleta de la raza taparían la vista. */
    static void arm(String id, HumanoidArm side, ModelPart arm, boolean slim, PoseStack pose, VertexConsumer out, int light, int overlay) {
        boolean right = side == HumanoidArm.RIGHT;
        for (Detail detail : MODELS.get(id)) {
            if (detail.bone == (right ? Bone.RIGHT_ARM : Bone.LEFT_ARM))
                RaceModel.draw(arm, detail.model, slim, right, 0, pose, out, detail.lit ? LightTexture.FULL_BRIGHT : light, overlay);
        }
    }
}
