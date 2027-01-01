package com.myhunterxh.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.BossDef;
import com.myhunterxh.boss.Bosses;
import com.myhunterxh.boss.fight.BossKit;
import com.myhunterxh.boss.fight.Gesture;
import com.myhunterxh.boss.fight.Move;
import com.myhunterxh.entity.Act;
import com.myhunterxh.entity.NpcBody;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.myhunterxh.gametest.BodyTests.check;

/** Los siete jefes con su cuerpo: que cada ataque tenga sus gestos, que no se quede ninguno hecho sin usar y que caigan a tiempo. Lo que vale para cualquiera, en {@link BodyTests}. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BossBodyTests {

    private static final String FLOOR = "test_floor";

    private BossBodyTests() {}

    private static JsonObject clips(String id) throws Exception { return BodyTests.read("animations/entity/" + id + ".animation.json").getAsJsonObject("animations"); }

    /** Cada hueso de un modelo, con el punto del que gira. */
    private static Map<String, Vec3> bones(String id) throws Exception {
        Map<String, Vec3> all = new HashMap<>();
        for (JsonElement e : BodyTests.read("geo/entity/" + id + ".geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")) {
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
        double thigh = Math.toRadians(at(clip, "right_leg", "rotation", 0, t)), calf = thigh + Math.toRadians(at(clip, "right_shin", "rotation", 0, t));
        return hip.add(0, at(clip, "root", "position", 1, t), at(clip, "root", "position", 2, t)).add(turned(knee.subtract(hip), thigh)).add(turned(foot.subtract(knee), calf));
    }

    /** Como {@code Vec3.xRot}, que saca el seno de una tabla y aquí no es bastante fino. */
    private static Vec3 turned(Vec3 v, double a) { return new Vec3(v.x, v.y * Math.cos(a) + v.z * Math.sin(a), v.z * Math.cos(a) - v.y * Math.sin(a)); }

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
     * Cada ataque de un jefe se hace con un gesto de su cuerpo: que su modelo tenga todos los que su kit puede pedir, y que no tenga ninguno hecho que nadie pida. Que el aviso dure lo que el del
     * ataque: lo que se acorta después, se acorta en los dos. Y que el paso apuntado sea el de sus piernas.
     */
    @GameTest(template = FLOOR)
    public static void bossesUseTheirGestures(GameTestHelper helper) throws Exception {
        JsonObject common = clips("nen_npc");
        for (BossDef def : Bosses.ordered()) {
            NpcBody body = def.type().get().create(helper.getLevel()).body();
            check(helper, body != null, def.id() + " no lleva su cuerpo");
            BossKit kit = BossKit.of(def.id());
            JsonObject clips = clips(body.id());
            Map<String, Vec3> bones = bones(body.id());
            for (String walk : new String[] {"walk", "walk_hidden"}) {
                if (!clips.has(walk)) continue;
                double step = pace(clips.getAsJsonObject(walk), bones);
                check(helper, Math.abs(step - body.step(walk)) < 0.5, def.id() + " avanza " + step + " píxeles en " + walk + " y en NpcBody pone " + body.step(walk));
            }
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
}
