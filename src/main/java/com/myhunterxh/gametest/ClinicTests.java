package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.clinic.Clinic;
import com.myhunterxh.clinic.ClinicState;
import com.myhunterxh.clinic.Consult;
import com.myhunterxh.clinic.Dose;
import com.myhunterxh.clinic.Ill;
import com.myhunterxh.clinic.Patient;
import com.myhunterxh.clinic.Pulse;
import com.myhunterxh.clinic.PulseTrack;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.cuenta.Doses;
import com.myhunterxh.plot.cuenta.LaMismaCuenta;
import com.myhunterxh.plot.cuenta.Ledger;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Las consultas del Médico: que el libro no engañe, que las horas den para quien lo lee, que la pantalla no sepa de más y que se cobre lo que toca. Mirar las líneas {@code CONSULTA} de la CI. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public class ClinicTests {

    private static final String FLOOR = "test_floor", BATCH = "consultas";
    private static final int FAR = -76_000, APART = 1024, DRAWS = 1500;

    private ClinicTests() {}

    // ── El libro ──────────────────────────────────────────────────────────────

    /** Con los tres síntomas solo queda un mal, los remedios se usan todos, y en cada sitio del cuerpo hace falta algo más que mirar. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void theBookIsFair(GameTestHelper helper) {
        for (Ill ill : Ill.values()) if (Arrays.stream(Ill.values()).filter(i -> i.fits(ill.knot, ill.pulse, ill.cause)).count() != 1) helper.fail("Hay otro igual que " + ill);
        for (Ill.Knot knot : Ill.Knot.values()) if (Ill.fit(knot, null, null).stream().map(i -> i.dose).distinct().count() < 2) helper.fail("Con mirar ya se sabe qué darle: " + knot);
        for (Dose dose : Dose.values()) if (Ill.CURABLE.stream().noneMatch(i -> i.dose == dose)) helper.fail("No cura nada: " + dose);
        if (Ill.CURABLE.size() != Ill.values().length - 1 || Ill.INVIERNO.dose != null) helper.fail("El Invierno es el único sin remedio");
        helper.succeed();
    }

    /** Quien lee el libro cura a todo el mundo siempre, a la primera y sin que se le vaya quien tiene prisa. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void theHoursAreEnough(GameTestHelper helper) {
        for (int many = 2; many <= 3; many++) for (boolean knows : new boolean[] {false, true}) {
            int left = 0, liars = 0, tight = 0;
            for (int seed = 0; seed < DRAWS; seed++) {
                List<Patient> who = Clinic.draw(RandomSource.create(seed * 7919L), many, knows);
                String what = "La semilla " + seed + " con " + many;
                if (who.stream().map(Patient::who).distinct().count() != many || who.stream().map(Patient::ill).distinct().count() != many) helper.fail(what + " repite");
                if (who.stream().filter(Patient::isUrgent).count() != 1) helper.fail(what + " no tiene a uno con prisa");
                if (!knows && who.stream().noneMatch(Patient::lies)) helper.fail(what + " no tiene a nadie que mienta");
                liars += (int) who.stream().filter(Patient::lies).count();
                int hours = Clinic.hours(many);
                Set<Ill> seen = EnumSet.noneOf(Ill.class);
                for (Patient it : byHurry(who)) {
                    Doctor d = Doctor.of(it);
                    int spent = 0;
                    for (Doctor.Act act = d.next(seen); act != Doctor.Act.GIVE; act = d.next(seen)) {
                        d = act == Doctor.Act.HEAR ? d.hear() : d.ask();
                        spent++;
                    }
                    if (it.isUrgent() && spent >= it.waits()) helper.fail(what + ": quien tiene prisa se va");
                    hours -= spent;
                    seen.add(it.ill());
                }
                if (hours < 0) helper.fail(what + ": no dan las horas");
                left += hours;
                if (hours == 0) tight++;
            }
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "CONSULTA de %d%s: a quien lee el libro le sobran %.1f horas de %d, y ninguna en el %d %% de los días; mienten %.1f", many, knows ? " con el cuaderno" : "",
                    left / (double) DRAWS, Clinic.hours(many), tight * 100 / DRAWS, liars / (double) DRAWS));
        }
        helper.succeed();
    }

    /** Primero, quien tiene prisa. */
    private static List<Patient> byHurry(List<Patient> who) { return who.stream().sorted((a, b) -> Boolean.compare(b.isUrgent(), a.isUrgent())).toList(); }

    /** A la pantalla de quien juega no le llega lo que tiene cada cual, ni si miente. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void theScreenKnowsNoMore(GameTestHelper helper) {
        for (int seed = 0; seed < 50; seed++) {
            ClinicState s = new ClinicState(), back = new ClinicState();
            s.admit(Clinic.draw(RandomSource.create(seed), 3, false), 4, false);
            for (Tag bed : s.view().getList("patients", Tag.TAG_COMPOUND)) {
                CompoundTag tag = (CompoundTag) bed;
                for (String key : List.of("ill", "knot", "pulse", "says")) if (tag.contains(key)) helper.fail("La pantalla sabe " + key + " antes de mirar");
                if (tag.getBoolean("hides")) helper.fail("La pantalla sabe quién miente");
            }
            back.load(s.save());
            if (!back.save().equals(s.save())) helper.fail("No se guarda igual: " + s.save() + " y " + back.save());
            back.load(s.view());
            if (back.patients().stream().anyMatch(it -> it.ill() != null || it.knot() != null || it.pulse() != null || it.says() != null)) helper.fail("De lo que se manda sale más de lo que se sabe");
        }
        helper.succeed();
    }

    // ── El pulso, la libreta y los seis remedios ──────────────────────────────

    /** Cada ritmo se puede seguir aunque se vaya un poco antes o después, no vale con aporrear, y con escucharlo un rato también se sabe. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void everyPulseCanBeFollowed(GameTestHelper helper) {
        for (Pulse pulse : Pulse.values()) {
            for (int off : new int[] {0, -90, 90}) {
                PulseTrack track = new PulseTrack(pulse, 0);
                for (int beat = 0; beat < pulse.needs(); beat++) if (!track.tap(track.at(beat) + (beat % 2 == 0 ? off : -off))) helper.fail("No entra un golpe de " + pulse + " que va " + off);
                if (!track.isFollowed() || track.missed() != 0) helper.fail("No se sigue el " + pulse + " yendo " + off);
            }
            PulseTrack mash = new PulseTrack(pulse, 0), still = new PulseTrack(pulse, 0);
            for (long now = 0; now < PulseTrack.LISTEN; now += 50) {
                mash.tap(now);
                still.update(now);
                if (still.isKnown(now)) helper.fail("El " + pulse + " se sabe solo antes de tiempo");
            }
            if (mash.isFollowed()) helper.fail("El " + pulse + " se sigue aporreando");
            if (!still.isKnown(PulseTrack.WAIT + PulseTrack.LISTEN)) helper.fail("El " + pulse + " no se sabe ni escuchándolo un rato");
        }
        helper.succeed();
    }

    /** En la libreta nadie queda enfrente del suyo, y cada uno tiene pareja. Los seis remedios siempre tienen un orden, se empiece como se empiece. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void everyPuzzleHasAnAnswer(GameTestHelper helper) {
        for (int seed = 0; seed < 500; seed++) {
            int pairs = 0;
            for (int l = 0; l < Ledger.ROWS; l++) {
                if (Ledger.isPair(seed, l, l)) helper.fail("La raya sale sola en la semilla " + seed);
                for (int r = 0; r < Ledger.ROWS; r++) if (Ledger.isPair(seed, l, r)) {
                    if (Ledger.has(pairs, l)) helper.fail("Dos parejas para el mismo en la semilla " + seed);
                    pairs |= 1 << l;
                }
            }
            if (!Ledger.isWhole(pairs)) helper.fail("Alguien se queda sin pareja en la semilla " + seed);
            List<Dose> order = Doses.order(seed);
            for (int from = 0; from < 1 << order.size(); from++) {
                int given = from;
                for (Dose dose : order) given = Doses.give(seed, given, dose);
                if (!Doses.isDone(given) || !Doses.lit(given).isEmpty()) helper.fail("El orden bueno no vale desde " + from + " en la semilla " + seed);
            }
            int back = 0;
            for (Dose dose : order.reversed()) back = Doses.give(seed, back, dose);
            if (Doses.isDone(back)) helper.fail("También vale al revés en la semilla " + seed);
        }
        helper.succeed();
    }

    // ── Pasar consulta ────────────────────────────────────────────────────────

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 2000)
    public static void readingTheBookPays(GameTestHelper helper) { new Day(helper, 0, true).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 2000)
    public static void guessingEndsToo(GameTestHelper helper) { new Day(helper, 1, false).run(); }

    /** Un día de consulta. Quien se ha leído el libro lleva sus remedios y cura a todo el mundo; quien da lo primero que pilla se queda sin horas, y se acaba igual. */
    private static final class Day extends Walker {
        final boolean reads;
        final Set<Ill> seen = EnumSet.noneOf(Ill.class);
        int had, many, spent;

        Day(GameTestHelper helper, int place, boolean reads) {
            super(helper, new BlockPos(FAR, 0, FAR + place * APART), 30, HunterRole.MEDIC);
            this.reads = reads;
        }

        ClinicState state() { return Clinic.of(cap()); }

        @Override
        void begin() {
            stand(0, 12);
            p.setInvulnerable(true);
            Bounties.pin(p, at);
            check(!Clinic.canAsk(cap(), Bounties.day(level)), "Leorio manda gente antes de la primera consulta");
            Clinic.handle(p, "ask");
            check(!state().isOpen(), "Se abre una antes de la primera");
            Plots.jump(p, Plot.CUENTA, Plot.CHAPTERS);
            Plots.rest(p, Plot.CUENTA);
            Plot.CUENTA.state(cap()).note(LaMismaCuenta.END, 2); // se quedó el Invierno: sin cuaderno
        }

        @Override
        void tick() {
            if (ticks < 5) return;
            check(ticks < 1900, "La consulta no se acaba: quedan " + state().hours() + " horas");
            if (ticks == 5) {
                StoryDialogue.clear(p);
                had = cap().getJenny();
                long day = Bounties.day(level);
                check(Clinic.canAsk(cap(), day), "Leorio no le manda a nadie");
                Clinic.handle(p, "ask");
                check(state().isOpen() && !Clinic.canAsk(cap(), day) && state().today(day) == 1, "No se abre la de hoy");
                Plots.jump(p, Plot.CUENTA, Plot.CHAPTERS); // si empieza un capítulo, la de hoy se recoge
                check(!state().isOpen(), "Se queda abierta con un capítulo en marcha");
                Plots.rest(p, Plot.CUENTA);
                Plot.CUENTA.state(cap()).note(LaMismaCuenta.END, 2);
                StoryDialogue.clear(p);
                Clinic.begin(p, at, Clinic.draw(RandomSource.create(reads ? 11 : 12), 3, false));
                many = state().size();
                return;
            }
            Consult it = Clinic.scene(p);
            if (!state().isOpen()) {
                over();
                return;
            }
            if (it == null || ticks % 5 != 0) return;
            List<Patient> who = state().patients();
            Patient now = byHurry(who).stream().filter(x -> !x.isDone()).findFirst().orElse(null);
            if (now == null) return;
            int bed = who.indexOf(now);
            p.setPos(it.ward.tent.stand((bed - 1) * 3, 0));
            if (!now.isLooked()) {
                Clinic.handle(p, "look:" + bed);
                check(!now.isLooked(), "Quien tiene Gyo también ve con el cristal");
                cap().setGyoActiveTicks(40);
                return;
            }
            if (!reads) {
                Clinic.handle(p, Doctor.press(Doctor.Act.GIVE, bed, Doctor.other(now.ill())));
                check(!now.isCured() && now.wrong() > 0, "Le vale cualquier cosa");
                return;
            }
            Doctor.Act act = Doctor.of(now).next(seen);
            if (act != Doctor.Act.GIVE) {
                int hours = state().hours();
                Clinic.handle(p, Doctor.press(act, bed, now.ill()));
                check(state().hours() == hours - 1, "Preguntar no cuesta una hora");
                spent++;
                return;
            }
            Dose dose = Doctor.dose(now);
            String own = "give:" + bed + ":" + now.ill().id() + ":own";
            Clinic.handle(p, own);
            check(!now.isCured(), "Da un remedio suyo sin llevarlo encima");
            p.getInventory().add(new ItemStack(dose.item()));
            Clinic.handle(p, own);
            check(now.isCured() && p.getInventory().countItem(dose.item()) == 0, "El suyo no se gasta, o no cura");
            seen.add(now.ill());
        }

        void over() {
            int paid = cap().getJenny() - had;
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "CONSULTA de %d, %s: %.0f s, %d horas preguntando, %d curados, %d Jenny", many, reads ? "con el libro y remedios propios" : "a ciegas", ticks / 20.0, spent, state().healed(), paid));
            check(reads ? state().healed() == many && state().perfect() == 1 && paid > 0 : state().healed() == 0 && state().perfect() == 0 && paid == 0, "No se cobra lo que toca: " + state().healed() + " curados y " + paid + " Jenny");
            check(Compass.goal(p) == null, "La brújula sigue señalando la carpa");
            check(!Clinic.canAsk(cap(), Bounties.day(level)) && Clinic.canAsk(cap(), Bounties.day(level) + 1), "No es una al día");
            Bounties.pin(p, null);
            finish();
        }
    }

    // ── El Invierno ───────────────────────────────────────────────────────────

    /** A quien se lo quedó, arder le quema la mitad, y mojarse le da hambre. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 200)
    public static void winterStays(GameTestHelper helper) { new Cold(helper).run(); }

    private static final class Cold extends Walker {
        private final List<Float> burns = new ArrayList<>();

        Cold(GameTestHelper helper) { super(helper, new BlockPos(FAR, 0, FAR + 2 * APART), 30, HunterRole.MEDIC); }

        @Override void begin() { stand(0, 0); }

        @Override
        void tick() {
            if (ticks < 5) return;
            for (int end = 0; end <= 2; end++) {
                Plot.CUENTA.state(cap()).note(LaMismaCuenta.END, end);
                check(LaMismaCuenta.hasWinter(cap()) == (end == 2) && LaMismaCuenta.hasNotebook(cap()) == (end == 1), "No se recuerda el final " + end);
                p.setHealth(p.getMaxHealth());
                p.setAbsorptionAmount(0);
                p.invulnerableTime = 0;
                float before = p.getHealth();
                p.hurt(level.damageSources().onFire(), 4);
                burns.add(before - p.getHealth());
            }
            check(burns.get(0) > 0 && Math.abs(burns.get(0) - burns.get(1)) < 0.05F && Math.abs(burns.get(2) - burns.get(0) / 2) < 0.05F, "El Invierno no quita la mitad: " + burns);
            finish();
        }
    }
}
