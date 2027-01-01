package com.myhunterxh.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.Citizen;
import com.myhunterxh.entity.MentorEntity;
import com.myhunterxh.entity.NpcBody;
import com.myhunterxh.entity.NpcFeat;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.nen.system.HeavensArena;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.awt.image.BufferedImage;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;

/** Los personajes con cuerpo propio: que estén sus archivos, que sepan hacer todo lo que se les puede pedir, que el paso apuntado sea el de sus piernas y que caigan a su manera. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BodyTests {

    private static final String FLOOR = "test_floor";

    private BodyTests() {}

    static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    static JsonObject read(String file) throws Exception {
        try (var in = BodyTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/" + file)) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    static JsonObject clips(String id) throws Exception { return read("animations/entity/" + id + ".animation.json").getAsJsonObject("animations"); }

    /** Cada hueso de un modelo, con el punto en el que gira. */
    static Map<String, double[]> bones(String id) throws Exception {
        Map<String, double[]> all = new HashMap<>();
        for (JsonElement e : read("geo/entity/" + id + ".geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")) {
            JsonObject bone = e.getAsJsonObject();
            all.put(bone.get("name").getAsString(), bone.has("pivot") ? vector(bone.get("pivot")) : new double[3]);
        }
        return all;
    }

    /** Un fotograma: la lista a secas, dentro de {@code vector} o, si entra y sale distinto, dentro de {@code post}. Las tres las escribe Blockbench. */
    private static double[] vector(JsonElement e) {
        if (e.isJsonObject() && !e.getAsJsonObject().has("vector")) return vector(e.getAsJsonObject().get("post"));
        JsonArray v = e.isJsonArray() ? e.getAsJsonArray() : e.getAsJsonObject().getAsJsonArray("vector");
        return new double[] {v.get(0).getAsDouble(), v.get(1).getAsDouble(), v.get(2).getAsDouble()};
    }

    /** Dónde tiene puesto un hueso a los {@code at} segundos de una animación, en línea recta de un fotograma al siguiente. */
    private static double[] pose(JsonObject clip, String bone, String what, double at) {
        JsonObject all = clip.getAsJsonObject("bones").getAsJsonObject(bone);
        JsonElement track = all == null ? null : all.get(what);
        if (track == null) return new double[3];
        if (track.isJsonArray() || track.getAsJsonObject().has("vector")) return vector(track);
        double from = Double.NEGATIVE_INFINITY, to = Double.POSITIVE_INFINITY;
        double[] a = null, b = null;
        for (var key : track.getAsJsonObject().entrySet()) {
            double t = Double.parseDouble(key.getKey());
            if (t <= at && t > from) {
                from = t;
                a = vector(key.getValue());
            }
            if (t >= at && t < to) {
                to = t;
                b = vector(key.getValue());
            }
        }
        if (a == null || b == null || to == from) return a == null ? b : a;
        double k = (at - from) / (to - from);
        for (int i = 0; i < 3; i++) a[i] += (b[i] - a[i]) * k;
        return a;
    }

    /**
     * Lo que avanza en una vuelta de piernas, en píxeles: con la pierna de una pieza, cuatro veces la pierna por lo que la abre. Con rodillas, lo deprisa que se le va el pie hacia
     * atrás cuando pasa por debajo de la cadera, que es cuando está plantado.
     */
    private static double step(JsonObject clip, Map<String, double[]> bones) {
        double length = clip.get("animation_length").getAsDouble();
        if (!bones.containsKey("right_shin")) {
            double open = 0;
            for (int i = 0; i <= 40; i++) open = Math.max(open, Math.abs(pose(clip, "right_leg", "rotation", length * i / 40)[0]));
            return 4 * bones.get("right_leg")[1] * Math.sin(Math.toRadians(open));
        }
        int n = 40;
        double[] foot = new double[n];
        for (int i = 0; i < n; i++) {
            double at = length * i / n;
            double y = bones.get("right_foot")[1], z = bones.get("right_foot")[2];
            for (String bone : new String[] {"right_shin", "right_leg"}) {
                double[] pivot = bones.get(bone), moved = pose(clip, bone, "position", at);
                double turn = Math.toRadians(-pose(clip, bone, "rotation", at)[0]), up = y - pivot[1], back = z - pivot[2];
                y = up * Math.cos(turn) - back * Math.sin(turn) + pivot[1] + moved[1];
                z = up * Math.sin(turn) + back * Math.cos(turn) + pivot[2] + moved[2];
            }
            foot[i] = z + pose(clip, "root", "position", at)[2];
        }
        for (int i = 0; i < n; i++) if (foot[i] <= 0 && foot[(i + 1) % n] > 0) return (foot[(i + 2) % n] - foot[(i + n - 2) % n]) / 4 * n;
        return 0;
    }

    private static void checkStep(GameTestHelper helper, String id, String walk, double wrote) throws Exception {
        Map<String, double[]> bones = bones(id);
        double step = step(clips(id).getAsJsonObject(walk), bones);
        check(helper, Math.abs(step - wrote) < (bones.containsKey("right_shin") ? 2 : 0.5), id + " avanza " + step + " píxeles con " + walk + " y tiene apuntado " + wrote);
    }

    /** Una vuelta entera más o menos es lo mismo; y todo giro se puede escribir de dos maneras. */
    private static boolean same(double[] a, double[] b) {
        for (int i = 0; i < 3; i++) if (Math.abs(Math.IEEEremainder(a[i] - b[i], 360)) > 1) return false;
        return true;
    }

    private static long ticks(JsonObject clip) { return Math.round(clip.get("animation_length").getAsDouble() * 20); }

    /** Lo que solo sabe hacer un cuerpo está en su modelo y dura lo que pone en {@link NpcFeat}: si no, en el juego se quedaría tieso. */
    @GameTest(template = FLOOR)
    public static void featsAreInTheModel(GameTestHelper helper) throws Exception {
        Set<String> bodies = new HashSet<>();
        for (NpcBody body : NpcBody.all()) bodies.add(body.id());
        for (NpcFeat feat : NpcFeat.values()) {
            check(helper, bodies.contains(feat.body), feat + " es de " + feat.body + ", que no está en NpcBody");
            JsonObject clips = clips(feat.body), clip = clips.getAsJsonObject(feat.clip);
            check(helper, clip != null, feat.body + " no sabe hacer " + feat.clip);
            check(helper, ticks(clip) == feat.ticks, feat + " dura " + ticks(clip) + " y tiene apuntado " + feat.ticks);
            if (!feat.clip.equals("death")) continue;
            // Del suelo pasa a esperar de rodillas: que no dé un salto.
            JsonObject kneel = clips.getAsJsonObject("kneel");
            for (String bone : bones(feat.body).keySet()) for (String what : new String[] {"rotation", "position"}) {
                double[] a = pose(clip, bone, what, clip.get("animation_length").getAsDouble()), b = pose(kneel, bone, what, 0);
                check(helper, same(a, b) || what.equals("rotation") && same(new double[] {a[0] + 180, 180 - a[1], a[2] + 180}, b), feat.body + " da un salto al arrodillarse: " + bone);
            }
        }
        for (NpcFeat.Gait gait : NpcFeat.Gait.values()) {
            check(helper, clips(gait.body).has(gait.clip) && clips(gait.body).has(gait.clip.replace("walk", "idle")), gait.body + " no tiene " + gait.clip + " o su manera de estar quieto");
            checkStep(helper, gait.body, gait.clip, gait.step);
        }
        helper.succeed();
    }

    /** Quien cae a su manera se arrodilla, no estorba y se va solo. Con los modelos apagados, o si no tiene la suya, cae como siempre. */
    @GameTest(template = FLOOR, batch = "caer", timeoutTicks = 400)
    public static void theyKneelAndLeave(GameTestHelper helper) {
        WorldNpcEntity vena = helper.spawn(ModWorldNpcs.CARMESI_VENA.get(), new BlockPos(2, 2, 2)), member = helper.spawn(ModWorldNpcs.CARMESI_PURPURA.get(), new BlockPos(4, 2, 4));
        int lies = NpcFeat.fall(vena.body().id()) + NpcFeat.kneels(vena.body().id());
        vena.kill();
        member.kill();
        check(helper, !vena.isAlive() && vena.getPosture() == AbstractNenNpc.Posture.FALLEN, "La Vena no cae a su manera");
        check(helper, member.getPosture() == AbstractNenNpc.Posture.NONE, "Un raso cae como si fuera alguien con nombre");
        check(helper, !vena.isPickable() && !vena.shouldBeSaved(), "Caída, todavía se lleva golpes o se guarda con el mundo");
        helper.runAfterDelay(30, () -> check(helper, member.isRemoved() && !vena.isRemoved(), "El raso sigue ahí, o La Vena ya no"));
        helper.runAfterDelay(lies - 5, () -> check(helper, !vena.isRemoved(), "La Vena se va antes de acabar de hablar"));
        helper.runAfterDelay(lies + 10, () -> {
            check(helper, vena.isRemoved(), "La Vena se queda ahí para siempre");
            helper.succeed();
        });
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
            Map<String, double[]> bones = bones(body.id());
            Set<String> missing = new HashSet<>(moves);
            missing.removeAll(clips.keySet());
            check(helper, missing.isEmpty(), body.id() + " no sabe hacer " + missing);
            missing = new HashSet<>(joints);
            missing.removeAll(bones.keySet());
            check(helper, missing.isEmpty(), body.id() + " no tiene " + missing);
            if (!body.floats()) checkStep(helper, body.id(), "walk", body.step());
            else check(helper, step(clips.getAsJsonObject("walk"), bones) < 12, body.id() + " dice que flota, y da zancadas");
        }
        helper.succeed();
    }

    /** Quien lleva cada lado con su dibujo los tiene pintados los dos: si no, saldría sin brazo o sin pierna izquierda. */
    @GameTest(template = FLOOR)
    public static void bothSidesArePainted(GameTestHelper helper) throws Exception {
        List<String> all = new ArrayList<>(NpcBody.SIDED);
        for (Citizen who : Citizen.values()) all.add(who.texture().getPath());
        for (HeavensArena.Rival who : HeavensArena.fighters()) all.add("textures/entity/" + who.face().split("#")[1] + ".png");
        for (String skin : all) {
            check(helper, NpcBody.isSided(MyHunterXH.id(skin)), skin + " no lleva cada lado con su dibujo");
            check(helper, NpcBody.of(MyHunterXH.id(skin)) == null, skin + " tiene cuerpo propio: sobra en SIDED");
            try (var in = BodyTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/" + skin)) {
                check(helper, in != null, "Falta " + skin);
                BufferedImage image = ImageIO.read(in);
                check(helper, image.getWidth() == 64 && image.getHeight() == 64, skin + " no mide 64×64");
                int holes = 0;
                for (int x = 16; x < 48; x++) for (int y = 52; y < 64; y++) if (image.getRGB(x, y) >>> 24 != 255) holes++;
                check(helper, holes == 0, skin + " tiene " + holes + " píxeles sin pintar en el lado izquierdo");
            }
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
            who.disguise("buscado/gabardina_0_0", Component.literal("Otro"));
            check(helper, who.body() == null, name + " con otra cara sigue con su cuerpo");
        }
        AbstractNenNpc netero = ModEntities.NETERO.get().create(helper.getLevel());
        check(helper, netero.body() != null, "Netero no lleva su cuerpo");
        helper.succeed();
    }
}
