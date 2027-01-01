package com.myhunterxh.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.BossDef;
import com.myhunterxh.boss.Bosses;
import com.myhunterxh.boss.fight.BossKit;
import com.myhunterxh.boss.fight.Gesture;
import com.myhunterxh.boss.fight.Move;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.Act;
import com.myhunterxh.entity.MentorEntity;
import com.myhunterxh.entity.NpcBody;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Los personajes con cuerpo propio: que estén sus archivos, que sepan hacer todo lo que se les puede pedir, que no se quede nada hecho sin usar y que el paso apuntado sea el de sus piernas. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BodyTests {

    private static final String FLOOR = "test_floor";

    private BodyTests() {}

    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    private static JsonObject read(String file) throws Exception {
        try (var in = BodyTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/" + file)) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private static JsonObject clips(String id) throws Exception { return read("animations/entity/" + id + ".animation.json").getAsJsonObject("animations"); }

    /** Cada hueso de un modelo, con el punto del que gira. */
    private static Map<String, Vec3> bones(String id) throws Exception {
        Map<String, Vec3> all = new HashMap<>();
        for (JsonElement e : read("geo/entity/" + id + ".geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")) {
            JsonObject bone = e.getAsJsonObject();
            JsonArray pivot = bone.getAsJsonArray("pivot");
            all.put(bone.get("name").getAsString(), pivot == null ? Vec3.ZERO : new Vec3(pivot.get(0).getAsDouble(), pivot.get(1).getAsDouble(), pivot.get(2).getAsDouble()));
        }
        return all;
    }

    /** Lo deprisa que se le va hacia atrás el pie derecho mientras pisa, en píxeles por vuelta: eso es lo que avanza quien tiene rodillas. */
    private static double pace(JsonObject clip, Map<String, Vec3> joints) {
        int n = 400;
        List<Double> speeds = new ArrayList<>();
        Vec3 before = null;
        for (int i = 0; i <= n; i++) {
            Vec3 foot = ankle(clip, joints, clip.get("animation_length").getAsDouble() * i / n);
            double high = joints.get("right_foot").y + 0.6;
            if (before != null && foot.y < high && before.y < high) speeds.add(Math.abs(foot.z - before.z) * n);
            before = foot;
        }
        speeds.sort(null);
        return speeds.isEmpty() ? 0 : speeds.get(speeds.size() / 2);
    }

    /** Dónde tiene el tobillo derecho en ese segundo, visto de lado. */
    private static Vec3 ankle(JsonObject clip, Map<String, Vec3> joints, double t) {
        Vec3 hip = joints.get("right_leg"), knee = joints.get("right_shin"), foot = joints.get("right_foot");
        float thigh = (float) Math.toRadians(-at(clip, "right_leg", "rotation", 0, t)), calf = thigh + (float) Math.toRadians(-at(clip, "right_shin", "rotation", 0, t));
        return hip.add(0, at(clip, "root", "position", 1, t), at(clip, "root", "position", 2, t)).add(knee.subtract(hip).xRot(thigh)).add(foot.subtract(knee).xRot(calf));
    }

    /** Ese número de ese hueso en ese segundo. */
    private static double at(JsonObject clip, String bone, String channel, int axis, double t) {
        JsonObject moves = clip.getAsJsonObject("bones").getAsJsonObject(bone);
        if (moves == null || !moves.has(channel)) return 0;
        double before = 0, was = 0;
        boolean first = true;
        for (var key : moves.getAsJsonObject(channel).entrySet()) {
            JsonElement at = key.getValue();
            double when = Double.parseDouble(key.getKey()), is = (at.isJsonArray() ? at.getAsJsonArray() : at.getAsJsonObject().getAsJsonArray("vector")).get(axis).getAsDouble();
            if (t <= when) return first ? is : was + (is - was) * (t - before) / (when - before);
            first = false;
            before = when;
            was = is;
        }
        return was;
    }

    /**
     * Cada ataque de un jefe se hace con un gesto de su cuerpo: que su modelo tenga todos los que su kit puede pedir, y que no tenga ninguno hecho que nadie pida. Y que el aviso dure lo que
     * el del ataque: lo que se acorta después, se acorta en los dos.
     */
    @GameTest(template = FLOOR)
    public static void bossesUseTheirGestures(GameTestHelper helper) throws Exception {
        JsonObject common = clips("nen_npc");
        for (BossDef def : Bosses.ordered()) {
            NpcBody body = def.type().get().create(helper.getLevel()).body();
            check(helper, body != null, def.id() + " no lleva su cuerpo");
            BossKit kit = BossKit.of(def.id());
            JsonObject clips = clips(body.id());
            Set<String> asked = new HashSet<>();
            for (Gesture g : kit.gestures()) {
                asked.add(g.own());
                check(helper, clips.has(g.own()), def.id() + " pide «" + g.own() + "» y su modelo no lo tiene");
                check(helper, g.common().isEmpty() || common.has(g.common()), def.id() + " pide «" + g.common() + "» y el cuerpo de todos no lo tiene");
            }
            for (String clip : clips.keySet()) check(helper, common.has(clip) || asked.contains(clip), "El modelo de " + def.id() + " tiene hecho «" + clip + "» y nadie lo pide");
            for (Move m : kit.moves()) {
                double ticks = clips.getAsJsonObject("wind_" + m.id).get("animation_length").getAsDouble() * 20;
                check(helper, Math.abs(ticks - m.windup()) < 0.5, def.id() + " avisa " + m.id + " en " + m.windup() + " ticks y su gesto dura " + ticks);
            }
        }
        helper.succeed();
    }

    /** El aviso, estirado o encogido, acaba justo cuando cae el golpe, tarde lo que tarde en colocarse; y un nombre suelto vale para los dos cuerpos. */
    @GameTest(template = FLOOR)
    public static void gesturesLandOnTime(GameTestHelper helper) {
        for (int when : new int[] {7, 13, 40}) {
            Act asked = new Act("wind_gungi", "wind_slam", 32, when), got = Act.read(asked.wire());
            check(helper, got.equals(asked), "Se pide " + asked + " y llega " + got);
            check(helper, got.at(0, 3) == 0 && Math.abs(got.at(when, 3) - 32) < 1.0E-6, "El aviso va por " + got.at(when, 3) + " a los " + when + " ticks, y tenía que ir por 32");
        }
        check(helper, Act.read("greet").equals(new Act("greet", "greet")) && Act.read("greet").at(9, 2) == 7, "Un gesto suelto no va a su paso");
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void bodiesAreWhole(GameTestHelper helper) throws Exception {
        Set<String> moves = clips("nen_npc").keySet(), joints = bones("nen_npc").keySet();
        for (NpcBody body : NpcBody.all()) {
            for (String file : new String[] {"geo/entity/" + body.id() + ".geo.json", "animations/entity/" + body.id() + ".animation.json",
                    "textures/entity/" + body.id() + ".png", "textures/entity/" + body.id() + "_glowmask.png"}) {
                check(helper, BodyTests.class.getResource("/assets/" + MyHunterXH.MOD_ID + "/" + file) != null, "Falta " + file);
            }
            JsonObject clips = clips(body.id());
            Map<String, Vec3> bones = bones(body.id());
            Set<String> missing = new HashSet<>(moves);
            missing.removeAll(clips.keySet());
            check(helper, missing.isEmpty(), body.id() + " no sabe hacer " + missing);
            missing = new HashSet<>(joints);
            missing.removeAll(bones.keySet());
            check(helper, missing.isEmpty(), body.id() + " no tiene " + missing);
            if (bones.containsKey("right_shin")) {
                for (String walk : new String[] {"walk", "walk_hidden"}) {
                    if (!clips.has(walk)) continue;
                    double step = pace(clips.getAsJsonObject(walk), bones);
                    check(helper, Math.abs(step - body.step(walk)) < 0.5, body.id() + " avanza " + step + " píxeles en " + walk + " y en NpcBody pone " + body.step(walk));
                }
                continue;
            }
            double open = 0;
            for (var key : clips.getAsJsonObject("walk").getAsJsonObject("bones").getAsJsonObject("right_leg").getAsJsonObject("rotation").entrySet()) {
                JsonElement at = key.getValue();
                JsonArray turn = at.isJsonArray() ? at.getAsJsonArray() : at.getAsJsonObject().getAsJsonArray("vector");
                open = Math.max(open, Math.abs(turn.get(0).getAsDouble()));
            }
            double step = 4 * bones.get("right_leg").y * Math.sin(Math.toRadians(open));
            check(helper, Math.abs(step - body.step()) < 0.5, body.id() + " avanza " + step + " píxeles y en NpcBody pone " + body.step());
        }
        helper.succeed();
    }

    /** Cada cual, con el suyo; y quien lleva la cara de otro, no. */
    @GameTest(template = FLOOR)
    public static void bodyGoesWithTheFace(GameTestHelper helper) {
        for (var type : ModEntities.mentorTypes()) {
            MentorEntity who = type.get().create(helper.getLevel());
            NpcBody body = who.body();
            String name = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(who.getType()).getPath();
            check(helper, body == null || body.id().equals(name + "_body"), name + " lleva el cuerpo de " + body);
            who.disguise("buscado/gabardina_0", Component.literal("Otro"));
            check(helper, who.body() == null, name + " con otra cara sigue con su cuerpo");
        }
        AbstractNenNpc netero = ModEntities.NETERO.get().create(helper.getLevel());
        check(helper, netero.body() != null, "Netero no lleva su cuerpo");
        helper.succeed();
    }
}
