package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.gametest.FusionTests.Stage;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.FormKits;
import com.myhunterxh.race.form.FormSkill;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.race.form.Shift;
import com.myhunterxh.race.form.kit.Armazon;
import com.myhunterxh.race.form.kit.Rampage;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

import static com.myhunterxh.gametest.FusionTests.check;
import static com.myhunterxh.gametest.FusionTests.one;

/**
 * La forma de cada raza. De las de pelea: que cada ataque haga lo que dice y que, en lo que duran, no quiten más que la misma persona con su espada
 * y sus dos mejores técnicas. Deja una línea {@code FORMA} por cada cosa.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FormTests {

    private static final String FLOOR = "test_floor";

    private FormTests() {}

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
        trial(Form.ARMAZON, "abrir_pecho", 50, tap(Armazon.CHEST), s -> s.hits(18) + s.check(left(s) < Form.ARMAZON.length() - 20 * NenConfig.COMMON.formFrameCost.get() - 40, "no gasta la forma"));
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
                s.a = s.foe(EntityType.IRON_GOLEM, s.at(0, 0, 5));
                s.look(s.a);
                s.zero();
            }
            tap(Rampage.GRAB).accept(s, t);
        }, s -> s.hits(3.5) + s.check(s.p.position().distanceTo(s.spot) > 1, "no va hasta él") + s.check(s.a.position().distanceTo(s.at(0, 0, 5)) < 0.5, "lo mueve"));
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

    @GameTest(template = FLOOR, batch = "formas_ataques", timeoutTicks = 20_000)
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

    /** Los 45 segundos de cada una y, al lado, los mismos 45 de esa persona en su cuerpo. Ni quita más, ni se queda en la mitad. */
    @GameTest(template = FLOOR, batch = "formas_enteras", timeoutTicks = 30_000)
    public static void aFightFormHitsLikeYourself(GameTestHelper helper) {
        boolean breaks = NenConfig.COMMON.impactBlockDamage.get();
        NenConfig.COMMON.impactBlockDamage.set(false);
        int failures = Forms.failures(), whole = Form.ARMAZON.length();
        Stage s = new Stage(helper);
        List<String> wrong = new ArrayList<>();
        int[] now = {0, 0};
        double[] own = new double[1];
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
                if (bout.worn) {
                    wear(s, bout.form);
                } else {
                    bare(s, bout.form);
                    s.arm();
                }
            }
            // Como en la prueba de las parejas: siempre a tres pasos, y con un golpe flojo cada dos segundos.
            s.p.setHealth(s.p.getMaxHealth());
            if (s.p.onGround() && Math.abs(s.p.position().distanceTo(s.a.position()) - 2.6) > 1.1) s.p.teleportTo(s.spot.x, s.spot.y, s.spot.z);
            s.a.setPos(s.at(0, 0, 3));
            s.look(s.a);
            if (t % 40 == 20) s.bite(1);
            Shift f = Forms.of(s.p);
            if (f != null) {
                play(s, f, t, bout.chest);
            } else {
                if (bout.worn && s.p.getMainHandItem().isEmpty()) s.arm(); // se le ha acabado antes: sigue como siempre
                FusionTests.unfused(s, new double[4]);
            }
            s.p.doTick();
            s.observe();
            if (t < whole) return;
            if (!bout.worn) own[0] = s.lostA;
            double part = s.lostA / own[0];
            MyHunterXH.LOGGER.info("FORMA {} {}: {} de daño en {} s, {} % de lo que hace en su cuerpo", bout.form.id, bout.name, one(s.lostA), whole / 20, Math.round(100 * part));
            if (part > 1) wrong.add(bout.form.id + " " + bout.name + " quita más que en su cuerpo: " + Math.round(100 * part) + " %");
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
