package com.myhunterxh.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.MentorEntity;
import com.myhunterxh.entity.NpcBody;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Los personajes con cuerpo propio: que estén sus archivos, que sepan hacer todo lo que se les puede pedir y que el paso apuntado sea el de sus piernas. */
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

    private static JsonObject clips(String id) throws Exception { return read("animations/entity/" + id + ".animation.json").getAsJsonObject("animations"); }

    /** Cada hueso de un modelo, con la altura a la que gira. */
    private static Map<String, Double> bones(String id) throws Exception {
        Map<String, Double> all = new HashMap<>();
        for (JsonElement e : read("geo/entity/" + id + ".geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")) {
            JsonObject bone = e.getAsJsonObject();
            JsonArray pivot = bone.getAsJsonArray("pivot");
            all.put(bone.get("name").getAsString(), pivot == null ? 0 : pivot.get(1).getAsDouble());
        }
        return all;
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
            Map<String, Double> bones = bones(body.id());
            Set<String> missing = new HashSet<>(moves);
            missing.removeAll(clips.keySet());
            check(helper, missing.isEmpty(), body.id() + " no sabe hacer " + missing);
            missing = new HashSet<>(joints);
            missing.removeAll(bones.keySet());
            check(helper, missing.isEmpty(), body.id() + " no tiene " + missing);
            if (bones.containsKey("right_shin")) continue; // con rodillas se mide de otra manera: BossBodyTests
            double open = 0;
            for (var key : clips.getAsJsonObject("walk").getAsJsonObject("bones").getAsJsonObject("right_leg").getAsJsonObject("rotation").entrySet()) {
                JsonElement at = key.getValue();
                JsonArray turn = at.isJsonArray() ? at.getAsJsonArray() : at.getAsJsonObject().getAsJsonArray("vector");
                open = Math.max(open, Math.abs(turn.get(0).getAsDouble()));
            }
            double step = 4 * bones.get("right_leg") * Math.sin(Math.toRadians(open));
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
