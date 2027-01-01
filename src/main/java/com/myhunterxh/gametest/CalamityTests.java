package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.dimension.continent.ContinentSite;
import com.myhunterxh.dimension.continent.Realm;
import com.myhunterxh.entity.CalamityEntity;
import com.myhunterxh.entity.CalamityForm;
import com.myhunterxh.entity.CalamityForm.Gesture;
import com.myhunterxh.entity.CalamityForm.Move;
import com.myhunterxh.entity.Gestures;
import com.myhunterxh.expedition.Districts;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** El cuerpo de las Calamidades: sus animaciones, a quién le toca cuando dos avisos se pisan y que no quede ninguna por ahí. Los combates enteros los juega {@link ExpeditionCheck}. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CalamityTests {

    private static final String FLOOR = "test_floor";

    private CalamityTests() {}

    /** Cada gesto tiene su animación, dura lo que dice y cabe en ella el golpe. Y no falta ninguna: en cada guarida duerme una. */
    @GameTest(template = FLOOR)
    public static void everyGestureHasItsClip(GameTestHelper helper) {
        for (Realm realm : Realm.values()) helper.assertTrue(ContinentSite.of(realm, ContinentSite.Kind.LAIR) == null || CalamityForm.of(realm) != null, "En la guarida de " + realm + " no duerme nadie");
        for (CalamityForm form : CalamityForm.values()) {
            JsonObject clips = read("animations/entity/" + form.id + ".animation.json").getAsJsonObject("animations");
            read("geo/entity/" + form.id + ".geo.json");
            helper.assertTrue(clips.has("idle") && clips.has("death"), form.id + " no tiene reposo, o no se duerme");
            helper.assertTrue(Math.round(clips.getAsJsonObject("death").get("animation_length").getAsDouble() * 20) == form.sleep, form.id + " no tarda en dormirse lo que dice");
            for (Move move : Move.values()) {
                Gesture g = form.gesture(move);
                if (g == null) continue;
                helper.assertTrue(clips.has(g.clip()), form.id + " no tiene la animación " + g.clip());
                long length = Math.round(clips.getAsJsonObject(g.clip()).get("animation_length").getAsDouble() * 20);
                helper.assertTrue(g.isLoop() || length == g.length(), form.id + " " + g.clip() + " dura " + length + " ticks, no " + g.length());
                helper.assertTrue(g.isLoop() || g.first() > 0 && g.first() <= g.last() && g.last() <= length, form.id + " " + g.clip() + " pega fuera de su animación");
            }
        }
        helper.succeed();
    }

    /** Empiece cuando empiece, el golpe cae en su tick; y nunca va hacia atrás. */
    @GameTest(template = FLOOR)
    public static void theBlowLandsOnTime(GameTestHelper helper) {
        for (CalamityForm form : CalamityForm.values()) {
            for (Move move : Move.values()) {
                Gesture g = form.gesture(move);
                if (g == null || g.isLoop()) continue;
                for (int lead = g.first() / 2 + Gestures.BLEND; lead <= g.first() * 2 + 10; lead++) {
                    helper.assertTrue(Math.abs(Gestures.at(g, lead, lead) - g.first()) < 1.0E-6, form.id + " " + g.clip() + " no pega a los " + lead + " ticks");
                    helper.assertTrue(Math.abs(Gestures.at(g, lead, lead + g.last() - g.first()) - g.last()) < 1.0E-6, form.id + " " + g.clip() + " no da a tiempo el último golpe");
                    for (double t = 0; t < g.length() + 20; t += 0.5) helper.assertTrue(Gestures.at(g, lead, t + 0.5) >= Gestures.at(g, lead, t), form.id + " " + g.clip() + " va hacia atrás");
                }
            }
        }
        helper.succeed();
    }

    /** Dos avisos que se pisan: el golpe que ya cae se acaba de dar, lo que pide se ve siempre y lo que ya no cabe no se hace deprisa y corriendo. */
    @GameTest(template = FLOOR)
    public static void oneBodyManyWarnings(GameTestHelper helper) {
        // Brion pide justo a la vez que ataca: gana lo que pide.
        Gestures g = new Gestures(CalamityForm.BRION);
        g.act(Move.BLOW, 26, 230);
        g.act(Move.ASK, 46, 230);
        helper.assertTrue(g.now() == Move.ASK && g.lead() == 46, "Brion no pide si está atacando");
        // La raíz de después cae cuando aún está pidiendo, y no le da tiempo a coger impulso.
        g.act(Move.BLOW, 26, 254);
        for (int t = 254; t < 300; t++) g.tick(t);
        helper.assertTrue(g.now() == Move.ASK && g.missed(Move.BLOW) == 1 && g.done(Move.ASK) == 1, "Brion corta lo que pide para atacar");
        // Tizne da los tres martillazos antes de tiznar, y cierra la mano a su hora.
        g = new Gestures(CalamityForm.TIZNE);
        g.act(Move.BLOW, 28, 118);
        g.act(Move.ASK, 52, 150);
        for (int t = 150; t < 174; t++) {
            g.tick(t);
            helper.assertTrue(g.now() == Move.BLOW, "Tizne se deja un martillazo a los " + t);
        }
        g.tick(174);
        helper.assertTrue(g.now() == Move.ASK && g.since() == 174 && g.since() + g.lead() == 202, "Tizne no tizna a su hora");
        // El grito espera a que no haya nada, y no se pierde.
        g = new Gestures(CalamityForm.HELLBELL);
        g.act(Move.ASK, 54, 150);
        g.roar();
        g.tick(180);
        helper.assertTrue(g.now() == Move.ASK, "Hellbell grita mientras escucha");
        g.tick(204);
        helper.assertTrue(g.now() == Move.ROAR, "Hellbell no grita");
        // Zobae hace la postura que pide; Caribdis, uno para cada cosa; Pap, siempre el mismo, y Ai no pide.
        helper.assertTrue(CalamityForm.ZOBAE.ask(Districts.Answer.KEN) == Move.ASK_KEN && CalamityForm.ZOBAE.ask(Districts.Answer.TEN) == Move.ASK_TEN, "Zobae no hace lo que pide");
        helper.assertTrue(CalamityForm.NUMA.ask(Districts.Answer.EN) == Move.ASK_EN && CalamityForm.NUMA.ask(Districts.Answer.ZETSU) == Move.ASK_ZETSU, "Caribdis pide las dos cosas igual");
        helper.assertTrue(CalamityForm.PAP.ask(Districts.Answer.KEN) == Move.ASK && CalamityForm.TIZNE.ask(Districts.Answer.CHANGE) == Move.ASK && !CalamityForm.AI.asks(), "Pide con un gesto que no es");
        // Pap tira y a la vez pega: manda lo que tira. Pero al abrazo no le gana nadie.
        g = new Gestures(CalamityForm.PAP);
        g.act(Move.SWEEP, 26, 30);
        g.act(Move.BLOW, 26, 44);
        helper.assertTrue(g.now() == Move.SWEEP, "Pap suelta para pegar");
        g.act(Move.ASK, 48, 60);
        helper.assertTrue(g.now() == Move.ASK && g.asked() == 1 && g.unasked() == 0, "Pap no abraza");
        // Nana canta hasta que se le dice que pare, y lo que no tiene no lo hace.
        g = new Gestures(CalamityForm.NANA);
        g.act(Move.LISTEN, 0, 10);
        g.act(Move.SWEEP, 34, 11);
        helper.assertTrue(g.now() == Move.LISTEN, "Nana hace un gesto que no tiene");
        g.rest();
        helper.assertTrue(g.now() == null, "Nana se queda escuchando");
        helper.succeed();
    }

    /** Nadie le puede dar. En cuanto el combate la suelta se duerme donde estaba, y sin nadie cerca se recoge sola. */
    @GameTest(template = FLOOR, timeoutTicks = 260)
    public static void nobodyIsLeftBehind(GameTestHelper helper) {
        Vec3 at = helper.absoluteVec(new Vec3(3.5, 2, 3.5));
        Entity who = helper.spawnWithNoFreeWill(EntityType.PIG, 1, 2, 1);
        CalamityEntity body = CalamityEntity.rise(helper.getLevel(), CalamityForm.TIZNE, at, false, who);
        helper.assertTrue(body != null && !body.isPickable() && !body.isPushable() && !body.isAttackable(), "La Calamidad estorba");
        helper.assertTrue(!body.hurt(helper.getLevel().damageSources().generic(), 1000) && body.isAlive(), "A la Calamidad se le puede hacer daño");
        helper.assertTrue(!body.getType().canSerialize(), "La Calamidad se guarda con el mundo");
        helper.assertTrue(CalamityEntity.rise(helper.getLevel(), null, at, false, who) == null, "Sale una Calamidad sin modelo");
        helper.runAfterDelay(10, () -> helper.assertTrue(body.isAlive() && !body.isAsleep(), "La Calamidad se duerme antes de tiempo"));
        helper.runAfterDelay(40, () -> helper.assertTrue(body.isAsleep() && !body.isDozing(), "La Calamidad sigue despierta sin combate"));
        helper.runAfterDelay(125, () -> helper.assertTrue(body.isDozing(), "La Calamidad no se queda dormida"));
        helper.runAfterDelay(220, () -> {
            helper.assertTrue(body.isRemoved(), "Nadie recoge a la Calamidad");
            helper.assertTrue(helper.getLevel().getEntities(ModEntities.CALAMITY.get(), e -> e.distanceToSqr(at) < 64).isEmpty(), "Queda una Calamidad");
            helper.succeed();
        });
    }

    /** La que pelea es la misma que dormía: no sale otra, y al acabar vuelve a ser la de antes. */
    @GameTest(template = FLOOR, timeoutTicks = 200)
    public static void theSleeperIsTheOneWhoFights(GameTestHelper helper) {
        Vec3 at = helper.absoluteVec(new Vec3(3.5, 2, 3.5));
        Entity who = helper.spawnWithNoFreeWill(EntityType.PIG, 1, 2, 1);
        CalamityEntity asleep = CalamityEntity.doze(helper.getLevel(), CalamityForm.BRION, at, at.add(0, 0, 9));
        helper.assertTrue(asleep != null && asleep.isDozing(), "Brion no duerme");
        helper.onEachTick(asleep::keep);
        helper.runAfterDelay(70, () -> {
            helper.assertTrue(asleep.isDozing(), "Brion se despierta sola, o se va con alguien cerca");
            CalamityEntity body = CalamityEntity.rise(helper.getLevel(), CalamityForm.BRION, at, true, who);
            helper.assertTrue(body == asleep && !body.isAsleep() && body.isAwake() && CalamityEntity.at(helper.getLevel(), at).size() == 1, "Sale otra Brion al lado de la que dormía");
        });
        helper.runAfterDelay(110, () -> {
            helper.assertTrue(asleep.gestures().now() == Move.ROAR || asleep.gestures().done(Move.ROAR) > 0, "Despierta del todo y no grita");
            asleep.sleep();
        });
        helper.runAfterDelay(185, () -> {
            helper.assertTrue(asleep.isDozing() && asleep.move() == null, "Brion no se vuelve a dormir");
            asleep.discard();
            helper.succeed();
        });
    }

    private static JsonObject read(String path) {
        try (InputStream in = CalamityTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/" + path)) {
            if (in == null) throw new IOException("no está");
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new net.minecraft.gametest.framework.GameTestAssertException("No se puede leer " + path + ": " + e.getMessage());
        }
    }
}
