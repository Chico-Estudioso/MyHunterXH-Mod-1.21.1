package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.expedition.Vow;
import com.myhunterxh.fusion.Fusions;
import com.myhunterxh.fusion.Pair;
import com.myhunterxh.gametest.FusionTests.Stage;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.nen.system.Sparring;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.FormClip;
import com.myhunterxh.race.form.FormKits;
import com.myhunterxh.race.form.FormSkill;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.race.form.Shift;
import com.myhunterxh.race.form.kit.Armazon;
import com.myhunterxh.race.form.kit.Carrier;
import com.myhunterxh.race.form.kit.Cuervo;
import com.myhunterxh.race.form.kit.Murcielago;
import com.myhunterxh.race.form.kit.Rampage;
import com.myhunterxh.village.Round;
import com.myhunterxh.village.Villages;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiConsumer;
import java.util.function.Function;

import static com.myhunterxh.gametest.FusionTests.check;
import static com.myhunterxh.gametest.FusionTests.one;

/**
 * La forma de cada raza. De las de viaje: lo que corren, quién las tiene, lo que las corta y que se vuelve igual que se era. De las de pelea: que cada
 * ataque haga lo que dice y que, en lo que duran, no quiten más que la misma persona con su espada y sus dos mejores técnicas. Deja una línea
 * {@code FORMA} por cada cosa.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FormTests {

    private static final String FLOOR = "test_floor";

    private FormTests() {}

    // ── Lo que corren ─────────────────────────────────────────────────────────

    /** Bloques por segundo que hace avanzando, sin salirse de la sala: en cada tick vuelve al mismo sitio con la velocidad que llevaba. */
    private static Vec3 cruise(Stage s, Vec3 from, int ticks, boolean jumps) {
        Vec3 sum = Vec3.ZERO;
        int warm = 60;
        for (int t = 0; t < warm + ticks; t++) {
            s.p.setPos(from);
            s.p.setYRot(0);
            s.p.setXRot(0);
            s.p.zza = 1;
            s.p.setJumping(jumps);
            s.p.doTick();
            if (t >= warm) sum = sum.add(s.p.position().subtract(from));
        }
        s.p.zza = 0;
        s.p.setJumping(false);
        return sum.scale(20.0 / ticks);
    }

    private static void speed(List<String> wrong, String what, double got, double want, double slack) {
        MyHunterXH.LOGGER.info("FORMA {}: {} bloques por segundo, y tendrían que ser {}", what, one(got), one(want));
        check(wrong, Math.abs(got - want) <= want * slack, what + " va a " + one(got) + " bloques por segundo y no a " + one(want));
    }

    /** Cada una corre, vuela o nada a lo que dice el documento, y el lobo salta lo que tiene que saltar. */
    @GameTest(template = FLOOR, batch = "formas_viaje", skyAccess = true, timeoutTicks = 200)
    public static void everyFormTravelsAtItsSpeed(GameTestHelper helper) {
        NenConfig cfg = NenConfig.COMMON;
        Stage s = new Stage(helper);
        List<String> wrong = new ArrayList<>();
        int failures = Forms.failures();

        wear(s, Form.CUERVO);
        speed(wrong, "cuervo", level(cruise(s, s.at(0, 1.5, 0), 100, false)).length(), cfg.formCrowSpeed.get(), 0.05);
        if (!s.level.isRaining()) speed(wrong, "cuervo, subiendo", cruise(s, s.at(0, 1.5, 0), 100, true).y, cfg.formCrowRise.get(), 0.05);
        speed(wrong, "cuervo, planeando", -cruise(s, s.at(0, 1.5, 0), 100, false).y, cfg.formCrowSink.get(), 0.1);

        wear(s, Form.MURCIELAGO);
        speed(wrong, "murciélago", level(cruise(s, s.at(0, 1.5, 0), 400, false)).length(), cfg.formBatSpeed.get(), 0.08);

        wear(s, Form.LOBO);
        speed(wrong, "lobo", level(cruise(s, s.spot, 100, false)).length(), cfg.formWolfSpeed.get(), 0.05);
        s.p.setPos(s.at(0, 0, 2));
        s.p.setDeltaMovement(Vec3.ZERO);
        for (int i = 0; i < 20; i++) s.p.doTick();
        double ground = s.p.getY(), top = ground;
        s.p.setJumping(true);
        for (int i = 0; i < 40; i++) {
            s.p.doTick();
            s.p.setJumping(false);
            top = Math.max(top, s.p.getY());
        }
        MyHunterXH.LOGGER.info("FORMA lobo: salta {} bloques", one(top - ground));
        check(wrong, Math.abs(top - ground - cfg.formWolfJump.get()) < 0.3, "el lobo salta " + one(top - ground));

        // La orca, en una pecera del tamaño de la sala.
        BlockPos corner = BlockPos.containing(s.at(-3, 0, -1));
        tank(s, corner, Blocks.GLASS, Blocks.WATER);
        bare(s, Form.ORCA);
        s.p.setPos(s.at(0, 0.7, 2));
        s.p.doTick();
        Forms.become(s.p, Form.ORCA);
        s.a.discard(); // los tiene tan cerca que la empujan
        s.b.discard();
        speed(wrong, "orca", level(cruise(s, s.at(0, 0.7, 2), 100, false)).length(), cfg.formOrcaSpeed.get(), 0.05);
        check(wrong, Forms.isWorn(s.p), "la orca no aguanta en el agua");
        tank(s, corner, Blocks.AIR, Blocks.AIR);
        for (int i = 0; i < 20 * cfg.formDry.get() + 5; i++) s.p.doTick();
        check(wrong, !Forms.isWorn(s.p), "la orca sigue siéndolo fuera del agua");
        check(wrong, Forms.failures() == failures, "alguna forma falla, mira el registro");
        finish(helper, s, wrong);
    }

    private static Vec3 level(Vec3 v) { return v.multiply(1, 0, 1); }

    private static void tank(Stage s, BlockPos corner, Block wall, Block inside) {
        for (int y = 0; y < 3; y++) for (int x = 0; x < 7; x++) for (int z = 0; z < 7; z++) {
            s.level.setBlock(corner.offset(x, y, z), (x % 6 == 0 || z % 6 == 0 ? wall : inside).defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    // ── Cuándo, dónde y quién ─────────────────────────────────────────────────

    /** Solo la tiene quien la ha ganado, y solo la de su raza. */
    @GameTest(template = FLOOR, batch = "formas_reglas", skyAccess = true, timeoutTicks = 100)
    public static void onlyWhoEarnedItHasIt(GameTestHelper helper) {
        Stage s = new Stage(helper);
        List<String> wrong = new ArrayList<>();
        bare(s, Form.CUERVO);
        check(wrong, !Forms.owns(s.cap, Form.CUERVO) && "none".equals(Forms.refusal(s.p, Form.CUERVO)), "la tiene sin ganarla");
        if (Villages.of(Form.CUERVO.race) instanceof Hollow home) {
            s.cap.village().set(home, Round.values().length);
            check(wrong, !Forms.owns(s.cap, Form.CUERVO), "la tiene con ganar el torneo, sin que le den el medallón");
            s.cap.village().set(home, 0);
        }
        Forms.grant(s.p, Form.CUERVO);
        check(wrong, Forms.owns(s.cap, Form.CUERVO) && Forms.offered(s.cap) == Form.CUERVO && Forms.refusal(s.p, Form.CUERVO) == null, "se la dan y no puede: " + Forms.refusal(s.p, Form.CUERVO));
        Races.become(s.p, Race.VAMPIRO, HunterClan.NONE);
        check(wrong, !Forms.owns(s.cap, Form.CUERVO) && !Forms.owns(s.cap, Form.MURCIELAGO) && Forms.offered(s.cap) == null, "con otra raza tiene alguna");
        Races.become(s.p, Race.HUMANA, HunterClan.NONE);
        check(wrong, Forms.owns(s.cap, Form.CUERVO), "al volver a su raza la ha perdido");
        for (Form form : new Form[] {Form.ARMAZON, Form.RAMPAGE}) {
            Races.become(s.p, form.race, HunterClan.NONE);
            Forms.grant(s.p, form);
            check(wrong, Forms.offered(s.cap) == form, form.id + " no se le ofrece a quien la tiene");
        }

        // Al renacer se queda, con su espera. La que lleva puesta, no.
        bare(s, Form.CUERVO);
        Forms.become(s.p, Form.CUERVO);
        Forms.leave(s.p, null);
        var registries = s.level.registryAccess();
        NenCapability after = new NenCapability();
        after.deserializeNBT(registries, Rebirth.reborn(((NenCapability) s.cap).serializeNBT(registries), "", 0.5, registries));
        check(wrong, after.form().has(Form.CUERVO) && after.form().waitTicks() == s.cap.form().waitTicks() && after.form().waitTicks() > 0 && after.form().worn() == null, "no se guarda al renacer");
        Forms.revoke(s.p, Form.CUERVO);
        check(wrong, !Forms.owns(s.cap, Form.CUERVO), "no se le puede quitar");
        finish(helper, s, wrong);
    }

    /** Transformarse se corta con un golpe, al moverse o al soltar, y no gasta nada. Con una de viaje no se pelea, y un golpe te devuelve. */
    @GameTest(template = FLOOR, batch = "formas_cortes", skyAccess = true, timeoutTicks = 100)
    public static void aHitBringsYouBack(GameTestHelper helper) {
        Stage s = new Stage(helper);
        List<String> wrong = new ArrayList<>();
        bare(s, Form.CUERVO);
        Forms.grant(s.p, Form.CUERVO);
        turning(s, wrong, "un golpe", () -> s.bite(4));
        s.p.setHealth(s.p.getMaxHealth());
        turning(s, wrong, "moverse", () -> s.p.teleportTo(s.spot.x + 1.5, s.spot.y, s.spot.z));
        turning(s, wrong, "soltar", () -> Forms.handle(s.p, Forms.CUT, true));
        s.p.teleportTo(s.spot.x, s.spot.y, s.spot.z);
        Forms.toggle(s.p);
        for (int i = 0; i < 20 * NenConfig.COMMON.formTurn.get() + 2; i++) s.p.doTick();
        check(wrong, Forms.worn(s.p) == Form.CUERVO, "quieto no acaba de transformarse");

        s.mark();
        s.p.attack(s.a);
        s.observe();
        check(wrong, s.lostA == 0, "pega con otra forma");
        check(wrong, Vow.sleeps(s.cap, Objects.requireNonNull(HatsuRegistry.get("double_orb"))), "los Hatsus no descansan");
        s.cap.fusion().setPair(Pair.FENIX);
        s.cap.fusion().setHarmony(Pair.FENIX, 100);
        s.cap.fusion().setWait(0);
        Fusions.toggle(s.p);
        check(wrong, Fusions.of(s.p) == null, "se funde con otra forma");
        s.bite(4);
        check(wrong, !Forms.isWorn(s.p) && s.cap.form().waitTicks() == Form.CUERVO.rest(), "un golpe no lo devuelve a su cuerpo, o no espera");
        check(wrong, "wait".equals(Forms.refusal(s.p, Form.CUERVO)), "no hay que esperar");
        Forms.rested(s.p);

        // Ni fundido, ni en mitad de un combate de los que tienen reglas.
        Fusions.toggle(s.p);
        check(wrong, Fusions.of(s.p) != null && "now".equals(Forms.refusal(s.p, Form.CUERVO)), "se transforma fundido");
        Fusions.separate(s.p);
        Sparring.add(s.p.getUUID());
        check(wrong, "place".equals(Forms.refusal(s.p, Form.CUERVO)), "vale en un combate de entrenamiento");
        Forms.become(s.p, Form.CUERVO);
        for (int i = 0; i < 12; i++) s.p.doTick();
        check(wrong, !Forms.isWorn(s.p), "sigue de cuervo en un combate de entrenamiento");
        Sparring.remove(s.p.getUUID());

        Shift f = Forms.become(s.p, Form.CUERVO);
        f.spend(Form.CUERVO.length() - 5);
        for (int i = 0; i < 8; i++) s.p.doTick();
        check(wrong, !Forms.isWorn(s.p), "no se acaba");
        finish(helper, s, wrong);
    }

    private static void turning(Stage s, List<String> wrong, String what, Runnable cut) {
        s.p.teleportTo(s.spot.x, s.spot.y, s.spot.z);
        s.p.setDeltaMovement(Vec3.ZERO);
        Forms.toggle(s.p);
        check(wrong, s.cap.form().isTurning(), "no empieza a transformarse");
        for (int i = 0; i < 10; i++) s.p.doTick();
        cut.run();
        s.p.doTick();
        check(wrong, !s.cap.form().isTurning() && !Forms.isWorn(s.p) && s.cap.form().waitTicks() == 0, what + " no lo corta, o gasta la espera");
    }

    /** Se vuelve igual que se era: lo que llevaba, lo que medía y, si estaba en el aire, entero. */
    @GameTest(template = FLOOR, batch = "formas_cuerpo", skyAccess = true, timeoutTicks = 100)
    public static void youComeBackAsYouWere(GameTestHelper helper) {
        Stage s = new Stage(helper);
        List<String> wrong = new ArrayList<>();
        bare(s, Form.CUERVO);
        float tall = s.p.getBbHeight();
        for (Form form : Form.values()) {
            wear(s, form);
            check(wrong, Math.abs(s.p.getBbHeight() - form.size().height()) < 0.01 && Math.abs(s.p.getBbWidth() - form.size().width()) < 0.01, form.id + " mide " + one(s.p.getBbHeight()));
            Forms.leave(s.p, null);
            check(wrong, Math.abs(s.p.getBbHeight() - tall) < 0.01, "al dejar " + form.id + " mide " + one(s.p.getBbHeight()));
        }

        s.p.doTick(); // el primer tick da la Mesa de Alquimia a quien ya tiene nivel: que no caiga en mitad de la cuenta
        bare(s, Form.LOBO);
        var bag = s.p.getInventory();
        for (int i = 0; i < bag.getContainerSize(); i += 5) bag.setItem(i, new ItemStack(Items.COBBLESTONE, i + 1));
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.setDamageValue(7);
        bag.setItem(3, sword);
        List<ItemStack> before = new ArrayList<>();
        for (int i = 0; i < bag.getContainerSize(); i++) before.add(bag.getItem(i).copy());
        Forms.become(s.p, Form.LOBO);
        for (int i = 0; i < 10; i++) s.p.doTick();
        Forms.leave(s.p, null);
        for (int i = 0; i < before.size(); i++) check(wrong, ItemStack.matches(before.get(i), bag.getItem(i)), "la casilla " + i + " vuelve con " + bag.getItem(i));

        bare(s, Form.CUERVO);
        Forms.become(s.p, Form.CUERVO);
        s.p.setPos(s.at(0, 8, 0));
        for (int i = 0; i < 5; i++) s.p.doTick();
        float health = s.p.getHealth();
        Forms.leave(s.p, null);
        check(wrong, s.p.hasEffect(MobEffects.SLOW_FALLING), "en el aire cae a plomo");
        for (int i = 0; i < 300 && !s.p.onGround(); i++) s.p.doTick();
        s.p.doTick();
        check(wrong, s.p.onGround() && s.p.getHealth() >= health && !s.p.hasEffect(MobEffects.SLOW_FALLING), "no baja entero hasta el suelo");

        // Las caídas: el cuervo ni las nota; el lobo, desde muy alto.
        for (Form form : new Form[] {Form.CUERVO, Form.LOBO}) {
            wear(s, form);
            s.p.setHealth(s.p.getMaxHealth());
            s.p.causeFallDamage(11, 1, s.p.damageSources().fall());
            check(wrong, s.p.getHealth() == s.p.getMaxHealth(), form.id + " se hace daño cayendo de once bloques");
            s.p.invulnerableTime = 0;
            s.p.causeFallDamage(25, 1, s.p.damageSources().fall());
            check(wrong, s.p.getHealth() < s.p.getMaxHealth() == (form == Form.LOBO), form.id + " cae mal de veinticinco bloques");
        }
        finish(helper, s, wrong);
    }

    /** Lo propio de cada una: el lobo y la orca llevan a una persona, el eco atraviesa paredes y el cuervo señala lo que mira. */
    @GameTest(template = FLOOR, batch = "formas_lo_suyo", skyAccess = true, timeoutTicks = 100)
    public static void eachOneHasItsOwn(GameTestHelper helper) {
        Stage s = new Stage(helper);
        List<String> wrong = new ArrayList<>();
        ServerPlayer friend = MockPlayers.connect(s.level);
        friend.setGameMode(GameType.SURVIVAL);
        friend.setPos(s.at(1.5, 0, 0));
        for (Form form : Form.values()) {
            wear(s, form);
            boolean up = Carrier.mount(friend, s.p);
            check(wrong, up == form.carries(), form.id + (up ? " lleva" : " no lleva") + " a alguien encima");
            if (!up) continue;
            check(wrong, s.p.getFirstPassenger() == friend, form.id + " no lo tiene encima");
            Forms.handle(s.p, Forms.USE, true);
            check(wrong, !friend.isPassenger(), form.id + " no puede bajarlo");
            Carrier.mount(friend, s.p);
            Forms.leave(s.p, null);
            check(wrong, !friend.isPassenger(), "al dejar de ser " + form.id + " sigue llevándolo");
        }
        s.p.server.getPlayerList().remove(friend);

        wear(s, Form.MURCIELAGO);
        BlockPos wall = BlockPos.containing(s.at(0, 0, 2));
        for (int y = 0; y < 3; y++) s.level.setBlockAndUpdate(wall.above(y), Blocks.STONE.defaultBlockState());
        check(wrong, Murcielago.around(s.p).contains(s.a), "el eco no atraviesa una pared");
        for (int y = 0; y < 3; y++) s.level.setBlockAndUpdate(wall.above(y), Blocks.AIR.defaultBlockState());
        s.a.setPos(s.at(0, NenConfig.COMMON.formEchoRange.get() + 3, 0));
        check(wrong, !Murcielago.around(s.p).contains(s.a), "el eco llega demasiado lejos");

        wear(s, Form.CUERVO);
        s.a.setPos(s.at(-3, 0, 0));
        s.look(s.at(0, 0, 3));
        Vec3 seen = Cuervo.place(s.p);
        check(wrong, seen != null && seen.distanceTo(s.at(0, 0, 3)) < 1.5, "el cuervo señala " + seen);
        s.look(s.at(0, 50, 0));
        check(wrong, Cuervo.place(s.p) == null, "el cuervo señala el cielo");
        finish(helper, s, wrong);
    }

    /** Todo lo que se enseña de una forma tiene sus textos, y cada casilla, su dibujo. */
    @GameTest(template = FLOOR, batch = "formas_reglas")
    public static void everyFormHasItsIconsAndTexts(GameTestHelper helper) {
        TreeSet<String> missing = new TreeSet<>();
        List<String> keys = new ArrayList<>();
        for (Form form : Form.values()) {
            keys.addAll(form.keys());
            for (FormSkill skill : FormKits.skills(form)) {
                keys.addAll(List.of(skill.key(), skill.descKey()));
                if (FormTests.class.getResource("/assets/" + MyHunterXH.MOD_ID + "/textures/gui/form/" + skill.id() + ".png") == null) missing.add(skill.id() + ".png");
            }
            if (!form.travels && FormKits.skills(form).size() != Form.SLOTS) missing.add("las cuatro casillas de " + form.id);
        }
        for (String why : List.of("none", "wait", "now", "place", "wall", "water", "room", "moved", "hit", "released", "knocked", "over", "muffled", "far", "aura", "dry", "nobody", "hook", "unknown")) {
            keys.add("form.myhunterxh.no." + why);
        }
        for (String key : keys) if (!Language.getInstance().has(key)) missing.add(key);
        if (!missing.isEmpty()) helper.fail("Faltan: " + missing);
        helper.succeed();
    }

    /** Su modelo está entero: las animaciones que pide quien lo dibuja, con lo que duran, y los huesos que mueve. En las de mirar, la cabeza la coloca siempre la animación. */
    @GameTest(template = FLOOR, batch = "formas_reglas")
    public static void everyFormHasItsBody(GameTestHelper helper) throws Exception {
        List<String> wrong = new ArrayList<>();
        for (Form form : Form.values()) {
            for (String file : List.of("textures/entity/" + form.model + ".png", "textures/entity/" + form.model + "_glowmask.png")) {
                check(wrong, FormTests.class.getResource("/assets/" + MyHunterXH.MOD_ID + "/" + file) != null, "falta " + file);
            }
            Set<String> bones = BodyTests.bones(form.model).keySet();
            List<String> needs = new ArrayList<>(List.of("head"));
            if (form == Form.ARMAZON) needs.addAll(List.of("right_fist", "right_hand", "right_guard", "right_jet", "core"));
            if (form.carries()) needs.add("seat");
            if (form == Form.LOBO) needs.add("neck");
            for (String bone : needs) check(wrong, bones.contains(bone), form.id + " no tiene " + bone);
            JsonObject clips = BodyTests.clips(form.model);
            for (FormClip clip : FormClip.all(form)) {
                JsonObject is = clips.getAsJsonObject(clip.name());
                if (is == null) {
                    wrong.add(form.id + " no tiene " + clip.name());
                    continue;
                }
                double lasts = is.get("animation_length").getAsDouble();
                check(wrong, Math.abs(lasts - clip.seconds()) < 0.011, form.id + " " + clip.name() + " dura " + lasts + " y no " + clip.seconds());
                check(wrong, clip.loops() == (is.has("loop") && "true".equals(is.get("loop").getAsString())), form.id + " " + clip.name() + (clip.loops() ? " no va en bucle" : " va en bucle"));
            }
        }
        if (!wrong.isEmpty()) helper.fail(String.join("; ", wrong));
        helper.succeed();
    }

    // ── Las de pelea, ataque a ataque ─────────────────────────────────────────

    /** Lo que se hace en cada tick y lo que tiene que haber pasado al final. */
    private record Trial(Form form, String name, int ticks, BiConsumer<Stage, Integer> during, Function<Stage, String> after) {}

    private static final List<Trial> TRIALS = new ArrayList<>();

    private static void trial(Form form, String name, int ticks, BiConsumer<Stage, Integer> during, Function<Stage, String> after) { TRIALS.add(new Trial(form, name, ticks, during, after)); }

    private static BiConsumer<Stage, Integer> tap(int slot) { return (s, t) -> { if (t == 2) press(s, slot); }; }

    private static void press(Stage s, int what) { Forms.handle(s.p, what, true); }

    /** Lo que le queda de la forma, en ticks. */
    private static int left(Stage s) { return Forms.of(s.p) instanceof Shift f ? f.left() : 0; }

    private static boolean rests(Stage s, int slot) { return Forms.of(s.p) instanceof Shift f && f.isResting(slot); }

    static {
        trial(Form.ARMAZON, "clic", 60, (s, t) -> { if (t % 4 == 0) press(s, Forms.STRIKE); }, s -> s.hits(9));
        trial(Form.ARMAZON, "puno_suelto", 40, (s, t) -> {
            if (t == 0) {
                s.a.setPos(s.at(0, 0, 5));
                s.b.setPos(s.at(-3, 0, 0));
                s.look(s.a);
            }
            tap(Armazon.FIST).accept(s, t);
        }, s -> s.hits(5.5) + s.check(s.p.distanceTo(s.a) < 3.2, "no lo trae: se queda a " + one(s.p.distanceTo(s.a))));
        trial(Form.ARMAZON, "propulsores", 60, (s, t) -> {
            tap(Armazon.LEAP).accept(s, t);
            if (s.p.getY() > s.spot.y + 1.5) s.saw.add("vuela");
        }, s -> s.hitsBoth(4.5) + s.sees("vuela") + s.has("bound"));
        // Un golpe de pie y otro cerrado, que es de lo que va.
        trial(Form.ARMAZON, "cerrarse", 70, (s, t) -> {
            switch (t) {
                case 0 -> s.bite(6);
                case 1 -> s.health = s.hurt;
                case 2 -> press(s, Armazon.SHUT);
                case 10 -> {
                    s.hurt = 0;
                    s.bite(6);
                    if (s.p.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0) s.saw.add("quieto");
                }
                default -> { }
            }
        }, s -> s.check(s.hurt > 0 && s.hurt < s.health * 0.45, "cerrado recibe " + one(s.hurt) + ", y de pie " + one(s.health)) + s.sees("quieto")
                + s.check(rests(s, Armazon.SHUT) && s.p.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0, "no se abre solo"));
        trial(Form.ARMAZON, "abrir_pecho", 50, tap(Armazon.CHEST), s -> s.hits(13.5) + s.check(left(s) < Form.ARMAZON.length() - 20 * NenConfig.COMMON.formFrameCost.get() - 40, "no gasta la forma"));
        trial(Form.ARMAZON, "nadie lo empuja", 5, (s, t) -> {
            if (t == 2) s.p.knockback(2, 1, 0);
            if (Math.abs(s.p.getDeltaMovement().x) > 0.05) s.saw.add("se mueve");
        }, s -> s.check(!s.saw.contains("se mueve"), "lo empujan"));

        trial(Form.RAMPAGE, "clic", 60, (s, t) -> { if (t % 4 == 0) press(s, Forms.STRIKE); }, s -> s.hitsBoth(5));
        trial(Form.RAMPAGE, "agarrar", 40, tap(Rampage.GRAB), s -> s.hits(3.5) + s.check(s.pulled > 1, "no lo lanza"));
        trial(Form.RAMPAGE, "agarrar a alguien enorme", 50, (s, t) -> {
            if (t == 0) {
                s.a.discard();
                s.b.setPos(s.at(-3, 0, 0));
                s.a = s.foe(EntityType.IRON_GOLEM, s.at(0, 0, 4));
                s.look(s.a);
                s.zero();
            }
            tap(Rampage.GRAB).accept(s, t);
        }, s -> s.hits(3.5) + s.check(s.p.position().distanceTo(s.spot) > 0.8, "no va hasta él") + s.check(s.a.position().distanceTo(s.at(0, 0, 4)) < 0.5, "lo mueve"));
        trial(Form.RAMPAGE, "engancharse", 60, (s, t) -> {
            BlockPos wall = BlockPos.containing(s.at(0, 2, 5));
            if (t == 0) {
                s.a.setPos(s.at(-3, 0, 0));
                s.b.setPos(s.at(-3, 0, 1));
                s.level.setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
                s.look(wall.getCenter());
            }
            if (t == 2 || t == 30) {
                s.look(wall.getCenter());
                press(s, Rampage.HOOK);
            }
            if (t == 20 && !rests(s, Rampage.HOOK)) s.saw.add("le queda otra");
            if (s.p.getZ() > s.spot.z + 2 && s.p.getY() > s.spot.y + 0.5) s.saw.add("sube");
            if (t == 59) s.level.setBlockAndUpdate(wall, Blocks.AIR.defaultBlockState());
        }, s -> s.sees("le queda otra", "sube") + s.check(rests(s, Rampage.HOOK), "no se gasta con la segunda"));
        trial(Form.RAMPAGE, "abanico", 30, tap(Rampage.FAN), s -> s.hitsBoth(4.5));
        trial(Form.RAMPAGE, "atracon", 30, (s, t) -> {
            if (t == 0) {
                s.health(s.a, 499); // con menos de 500 nadie lo vuelve a llenar
                s.a.setHealth(120);
                s.p.setHealth(5);
                s.zero();
                s.health = left(s);
            }
            tap(Rampage.BITE).accept(s, t);
        }, s -> s.hits(5.5) + s.check(s.healed > 0, "no cura") + s.check(left(s) > s.health - 31 + 20 * NenConfig.COMMON.formBiteSeconds.get() - 5, "no da tiempo"));
        trial(Form.RAMPAGE, "tumbar a alguien", 20, (s, t) -> {
            if (t == 0) {
                s.health(s.a, 1);
                s.health = left(s);
            }
            if (t == 2) press(s, Forms.STRIKE);
        }, s -> s.check(!s.a.isAlive(), "no lo tumba") + s.check(left(s) > s.health - 21 + 20 * NenConfig.COMMON.formKill.get() - 5, "no da tiempo"));
    }

    /** En su cuerpo, con todo a cero y con esa forma puesta. */
    private static Shift wear(Stage s, Form form) {
        bare(s, form);
        Shift f = Forms.become(s.p, form);
        s.look(s.a); // los ojos ya no están a la misma altura
        s.measure(f);
        s.zero();
        return f;
    }

    /** Lo mismo, pero en su cuerpo y con lo suyo a mano. */
    private static void bare(Stage s, Form form) {
        Forms.leave(s.p, null);
        Races.become(s.p, form.race, HunterClan.NONE);
        s.reset(null, 0);
    }

    @GameTest(template = FLOOR, batch = "formas_ataques", skyAccess = true, timeoutTicks = 20_000)
    public static void everySkillWorks(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (Form form : Form.values()) {
            for (FormSkill skill : FormKits.skills(form)) if (TRIALS.stream().noneMatch(t -> t.form == form && t.name.startsWith(skill.id()))) wrong.add(skill.id() + " no tiene prueba");
        }
        Stage s = new Stage(helper);
        int[] now = {0, 0};
        int failures = Forms.failures();
        helper.onEachTick(() -> {
            if (now[0] >= TRIALS.size()) {
                check(wrong, Forms.failures() == failures, "alguna forma falla, mira el registro");
                finish(helper, s, wrong);
                return;
            }
            Trial trial = TRIALS.get(now[0]);
            int t = now[1]++;
            if (t == 0) wear(s, trial.form);
            trial.during.accept(s, t);
            s.p.doTick(); // sin conexión real nadie le hace avanzar
            s.observe();
            if (t < trial.ticks) return;
            String missing = trial.after.apply(s);
            MyHunterXH.LOGGER.info("FORMA {} {} | daño {} y {} puntos | empuja {}, sube {} | cura {}, recibe {} | {} | {}{}", trial.form.id, trial.name, one(s.pointsA()), one(s.pointsB()),
                    one(s.pulled), one(s.lifted), one(s.healed), one(s.hurt), s.onA, s.saw, missing.isEmpty() ? "" : " | FALLA:" + missing);
            if (!missing.isEmpty()) wrong.add(trial.form.id + " " + trial.name + ":" + missing);
            now[0]++;
            now[1] = 0;
        });
    }

    private static void finish(GameTestHelper helper, Stage s, List<String> wrong) {
        Forms.leave(s.p, null);
        FusionTests.finish(helper, s, wrong);
    }

    // ── Las de pelea, enteras ─────────────────────────────────────────────────

    /** Una manera de gastar los 45 segundos. {@code form} es la raza de quien pelea; sin {@code worn}, lo hace en su cuerpo. */
    private record Bout(Form form, boolean worn, boolean chest, String name) {}

    private static final List<Bout> BOUTS = List.of(
            new Bout(Form.ARMAZON, false, false, "sin transformarse"), new Bout(Form.ARMAZON, true, false, "con el pecho al final"),
            new Bout(Form.ARMAZON, true, true, "con el pecho siempre que puede, y el resto en su cuerpo"),
            new Bout(Form.RAMPAGE, false, false, "sin transformarse"), new Bout(Form.RAMPAGE, true, false, "entera"));

    /**
     * Los 45 segundos de cada una, con los que se tarda en transformarse, y al lado los mismos de esa persona en su cuerpo. Ni quita más, ni se queda en
     * la mitad. Contra uno solo: a dos les da a los dos, y aquí solo se cuenta lo que se lleva uno.
     */
    @GameTest(template = FLOOR, batch = "formas_enteras", skyAccess = true, timeoutTicks = 30_000)
    public static void aFightFormHitsLikeYourself(GameTestHelper helper) {
        boolean breaks = NenConfig.COMMON.impactBlockDamage.get();
        NenConfig.COMMON.impactBlockDamage.set(false);
        int failures = Forms.failures(), turn = (int) Math.round(20 * NenConfig.COMMON.formTurn.get()), whole = turn + Form.ARMAZON.length();
        Stage s = new Stage(helper);
        List<String> wrong = new ArrayList<>();
        int[] now = {0, 0};
        double[] own = new double[1], worn = new double[1];
        Hand[] mine = {null};
        helper.onEachTick(() -> {
            if (now[0] >= BOUTS.size()) {
                NenConfig.COMMON.impactBlockDamage.set(breaks);
                check(wrong, Forms.failures() == failures, "alguna forma falla, mira el registro");
                finish(helper, s, wrong);
                return;
            }
            Bout bout = BOUTS.get(now[0]);
            int t = now[1]++;
            if (t == 0) {
                bare(s, bout.form);
                if (!bout.worn) mine[0] = Hand.measuring(s.p, Hand.Plan.ALL);
            }
            if (bout.worn && t == turn) wear(s, bout.form);
            if (t == 0 || bout.worn && t == turn) s.b.discard();
            // Como en la prueba de las parejas: siempre a tres pasos, y con un golpe flojo cada dos segundos.
            s.p.setHealth(s.p.getMaxHealth());
            if (s.p.onGround() && Math.abs(s.p.position().distanceTo(s.a.position()) - 2.6) > 1.1) s.p.teleportTo(s.spot.x, s.spot.y, s.spot.z);
            s.a.setPos(s.at(0, 0, 3));
            s.look(s.a);
            if (t % 40 == 20) s.bite(1);
            Shift f = Forms.of(s.p);
            if (f != null) {
                play(s, f, t, bout.chest);
                worn[0] = s.lostA;
            } else if (!bout.worn || bout.chest && t > turn) {
                if (mine[0] == null) mine[0] = Hand.measuring(s.p, Hand.Plan.ALL); // se le ha acabado a mitad: sigue en su cuerpo
                mine[0].play(s.a);
            }
            s.p.doTick();
            s.observe();
            if (t < whole) return;
            if (mine[0] != null) mine[0].end();
            mine[0] = null;
            if (!bout.worn) own[0] = s.lostA;
            double part = s.lostA / own[0];
            MyHunterXH.LOGGER.info("FORMA {} {}: {} de daño en {} s, {} % de lo que hace en su cuerpo{}", bout.form.id, bout.name, one(s.lostA), whole / 20, Math.round(100 * part),
                    bout.worn ? "; transformado, " + one(worn[0]) : "");
            // Quien abre el pecho en cuanto puede pelea casi la mitad en su cuerpo, con todo descansado: a esa manera se le perdona un poco.
            if (part > (bout.chest ? 1.1 : 1)) wrong.add(bout.form.id + " " + bout.name + " quita más que en su cuerpo: " + Math.round(100 * part) + " %");
            if (part < 0.65) wrong.add(bout.form.id + " " + bout.name + " se queda en el " + Math.round(100 * part) + " %");
            if (bout.worn && Forms.isWorn(s.p)) wrong.add(bout.form.id + " no se acaba");
            if (bout.form == Form.RAMPAGE && bout.worn && s.p.getFoodData().getFoodLevel() > NenConfig.COMMON.formRampageHunger.get()) wrong.add("Rampage no acaba con hambre");
            now[0]++;
            now[1] = 0;
        });
    }

    /** Sin soltar el clic y con cada casilla en cuanto está, de una en una. El pecho, al final: antes se come parte de la forma. */
    private static void play(Stage s, Shift f, int t, boolean chest) {
        if (t % 4 == 0) press(s, Forms.STRIKE);
        if (t % 10 != 5) return;
        boolean frame = f.form == Form.ARMAZON;
        if (frame && (chest || f.left() <= 45) && !f.isResting(Armazon.CHEST)) {
            press(s, Armazon.CHEST);
            return;
        }
        for (int slot : frame ? new int[] {Armazon.LEAP, Armazon.FIST} : new int[] {Rampage.FAN, Rampage.BITE, Rampage.GRAB}) {
            if (f.isResting(slot)) continue;
            press(s, slot);
            return;
        }
    }

    /** Cada enemigo alarga Rampage, pero nunca más allá de su tope. */
    @GameTest(template = FLOOR, batch = "formas_tope", timeoutTicks = 100)
    public static void rampageHasItsLimit(GameTestHelper helper) {
        Stage s = new Stage(helper);
        List<String> wrong = new ArrayList<>();
        Shift f = wear(s, Form.RAMPAGE);
        int most = 20 * NenConfig.COMMON.formMost.get();
        for (int i = 0; i < 50; i++) f.gain(20 * NenConfig.COMMON.formKill.get(), most);
        check(wrong, f.left() == most, "llega a " + f.left() + " ticks, y el tope son " + most);
        s.p.getFoodData().setFoodLevel(20);
        Forms.leave(s.p, null);
        check(wrong, s.p.getFoodData().getFoodLevel() == NenConfig.COMMON.formRampageHunger.get(), "acaba con " + s.p.getFoodData().getFoodLevel() + " de comida");
        finish(helper, s, wrong);
    }
}
