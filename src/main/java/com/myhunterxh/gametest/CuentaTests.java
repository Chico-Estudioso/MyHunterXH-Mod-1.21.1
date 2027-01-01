package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.clinic.Clinic;
import com.myhunterxh.clinic.ClinicState;
import com.myhunterxh.clinic.Dose;
import com.myhunterxh.clinic.Ill;
import com.myhunterxh.clinic.Patient;
import com.myhunterxh.clinic.Pulse;
import com.myhunterxh.clinic.Ward;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.plot.cuenta.Borrowed;
import com.myhunterxh.plot.cuenta.Doses;
import com.myhunterxh.plot.cuenta.Feast;
import com.myhunterxh.plot.cuenta.FirstConsult;
import com.myhunterxh.plot.cuenta.LaMismaCuenta;
import com.myhunterxh.plot.cuenta.LastPatient;
import com.myhunterxh.plot.cuenta.Ledger;
import com.myhunterxh.plot.cuenta.WaitingRoom;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/**
 * La trama del Médico, jugada entera dos veces: quien mira antes de dar nada y se queda toda la noche, y quien aún no tiene Gyo, se equivoca en todo lo que se puede y se
 * queda el Invierno. Mirar las líneas {@code TRAMA cuenta} de la CI.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public class CuentaTests {

    private static final String FLOOR = "test_floor", BATCH = "trama_cuenta";
    private static final int FAR = -73_000, APART = 1024, LONG = 16_000;

    private CuentaTests() {}

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void oneNightByHerSide(GameTestHelper helper) { new Tale(helper, 0, true).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theWinterIsKept(GameTestHelper helper) { new Tale(helper, 1, false).run(); }

    private static final class Tale extends PlotTale {
        final boolean careful;
        /** Lo que se ha equivocado, y las horas que le han tenido que pagar. */
        int wrong, paid;
        /** Ya ha hecho mal lo de esta parte, una vez. */
        String erred = "";

        Tale(GameTestHelper helper, int place, boolean careful) {
            super(helper, new BlockPos(FAR, 0, FAR + place * APART), careful ? 30 : 10, Plot.CUENTA, 1);
            this.careful = careful;
        }

        @Override
        void begin() {
            super.begin();
            check(!Clinic.canAsk(cap(), Bounties.day(level)), "Leorio manda gente antes de la primera consulta");
        }

        /** Sí, pero solo una vez en cada parte, y solo quien no tiene cuidado. */
        boolean errs() {
            if (careful || erred.equals(now)) return false;
            erred = now;
            wrong++;
            return true;
        }

        @Override
        void pick() {
            jenny = cap().getJenny();
            if (state().is(LaMismaCuenta.GIRL)) {
                check(LaMismaCuenta.isFelt(state(), 0), "Se elige sin haberle tomado el pulso");
                answer(careful ? 0 : 1);
            } else answer(careful ? state().note(LaMismaCuenta.STEP) == 1 ? 2 : 0 : 1 - state().note(LaMismaCuenta.STEP) % 2); // un poco de todo: cada cual tiene su respuesta
        }

        // ── La carpa ──────────────────────────────────────────────────────────

        /** Trata a uno de los que quedan. True si ya no queda ninguno de esos. */
        boolean treat(Scene it, int many) {
            ClinicState s = Clinic.of(cap());
            Ward ward = LaMismaCuenta.ward(p);
            check(ward != null && s.isPlot() && !s.isOpen(), "La de un capítulo cuenta como la de hoy");
            int bed = -1;
            for (int i = many - 1; i >= 0; i--) if (!s.patient(i).isDone()) bed = i;
            if (bed < 0) return true;
            Patient who = s.patient(bed);
            p.setPos(ward.tent.stand((bed - 1) * 3, 0));
            if (part++ == 0) say(it, who.who()); // Leorio lo explica, y se abre su hoja
            else if (!who.isLooked()) {
                if (careful) cap().setGyoActiveTicks(40);
                else Clinic.handle(p, "look:" + bed); // con el cristal
            } else if (!careful && who.wrong() < 3) { // a ciegas hasta que se acaban las horas: alguien paga más
                int hours = s.hours();
                Clinic.handle(p, Doctor.press(Doctor.Act.GIVE, bed, Doctor.other(who.ill())));
                check(!who.isDone() && s.hours() > 0, "Se queda sin horas en " + now);
                if (s.hours() >= hours) paid++;
                wrong++;
            } else {
                Doctor.Act act = Doctor.of(who).next(List.of());
                if (!careful && !who.isAsked()) act = Doctor.Act.ASK; // lo que cuentan también tiene que salir
                int hours = s.hours();
                Clinic.handle(p, Doctor.press(act, bed, who.ill()));
                if (careful && s.hours() > hours) paid++;
                check(act != Doctor.Act.GIVE || who.isCured(), "No se cura con lo suyo");
            }
            return false;
        }

        void first(FirstConsult it) {
            if (state().is(LaMismaCuenta.FIRST)) {
                Clinic.handle(p, "hear:2");
                check(!Clinic.of(cap()).patient(2).isHeard(), "Rita se deja antes que los mayores");
                if (treat(it, 2)) say(it, Cast.TOMASA);
            } else if (!it.phase().equals("passed")) {
                if (part++ == 0) say(it, Cast.RITA); // está dormida
                else if (careful) stand(0, 12); // quien no sale de la carpa también lo acaba viendo
            } else say(it, Cast.RITA);
        }

        void borrowed(Borrowed it) {
            if (state().is(LaMismaCuenta.SICK)) {
                if (treat(it, 3)) say(it, Cast.EUSEBIO);
                return;
            }
            int seed = state().note(LaMismaCuenta.SEED), pairs = state().note(LaMismaCuenta.STEP);
            if (Ledger.isWhole(pairs)) {
                say(it, Cast.GENARO);
                return;
            }
            stand(0, 2);
            for (int l = 0; l < Ledger.ROWS; l++) if (!Ledger.has(pairs, l)) {
                boolean errs = errs();
                for (int r = 0; r < Ledger.ROWS; r++) if (Ledger.isPair(seed, l, r) != errs) {
                    Plots.handle(p, "pair:" + l + ":" + r);
                    check(Ledger.has(state().note(LaMismaCuenta.STEP), l) != errs, errs ? "Vale cualquier pareja" : "No vale la suya");
                    return;
                }
            }
        }

        // ── Los pulsos ────────────────────────────────────────────────────────

        /** Le habla a cada cual, le toma el pulso y señala al que es. */
        void feel(Scene it, Predicate<Pulse> right) {
            List<Cast> who = LaMismaCuenta.people(state().beat());
            stand(0, 5);
            for (int i = 0; i < who.size(); i++) if (!LaMismaCuenta.isFelt(state(), i)) {
                if (errs()) {
                    Plots.handle(p, "this:" + i);
                    return;
                }
                if (part++ % 2 == 0) say(it, who.get(i));
                else Plots.handle(p, "felt:" + i);
                return;
            }
            int good = -1, bad = -1;
            for (int i = 0; i < who.size(); i++) if (right.test(LaMismaCuenta.pulse(state(), i))) good = i;
            else bad = i;
            String before = state().beat();
            if (!careful && !erred.equals(now + "!")) {
                erred = now + "!";
                wrong++;
                Plots.handle(p, "this:" + bad);
                check(state().is(before) && state().isOpen(), "Vale cualquiera");
            } else Plots.handle(p, "this:" + good);
        }

        // ── Lázaro y Mina ─────────────────────────────────────────────────────

        void last(LastPatient it) {
            stand(0, 3);
            switch (state().beat()) {
                case LaMismaCuenta.LAST -> {
                    List<Dose> order = Doses.order(state().note(LaMismaCuenta.SEED));
                    if (part == 0) say(it, Cast.MINA);
                    else if (part == 1) say(it, Cast.LAZARO);
                    else if (!careful && part < 2 + order.size()) { // todos, y al revés
                        Plots.handle(p, "dose:" + order.get(order.size() + 1 - part).id());
                        check(!Doses.isDone(state().note(LaMismaCuenta.STEP)), "Vale en cualquier orden");
                        wrong++;
                    } else if (Doses.isDone(state().note(LaMismaCuenta.STEP))) say(it, Cast.LAZARO);
                    else Plots.handle(p, "dose:" + order.get((part - 2) % order.size()).id());
                    part++;
                }
                case LaMismaCuenta.GIRL -> {
                    if (part == 0) say(it, Cast.LAZARO);
                    else if (part == 1 || LaMismaCuenta.isFelt(state(), 0)) say(it, Cast.MINA);
                    else Plots.handle(p, "felt:0");
                    part++;
                }
                default -> {
                    check(careful && (state().note(LaMismaCuenta.STEP) == 0 || LaMismaCuenta.pulse(state(), 0) != Ill.INVIERNO.pulse), "El pulso de Mina no cambia");
                    if (part++ == 0) say(it, Cast.LAZARO);
                    else Plots.handle(p, "hold");
                }
            }
        }

        // ── Hacer lo que toca ─────────────────────────────────────────────────

        @Override
        void play(@Nullable Scene it) {
            jenny = cap().getJenny();
            switch (it) {
                case null -> stand(0, 12);
                case FirstConsult c -> first(c);
                case Feast f -> feel(f, x -> x != Pulse.HIS);
                case Borrowed b -> borrowed(b);
                case WaitingRoom w -> {
                    if (state().is(LaMismaCuenta.WAITING)) feel(w, x -> x == Pulse.HIS);
                    else say(w, Cast.LAZARO);
                }
                case LastPatient l -> last(l);
                default -> helper.fail("Nadie sabe qué hacer en " + now);
            }
        }

        // ── Cómo queda ────────────────────────────────────────────────────────

        @Override
        String summary() { return (careful ? "se queda toda la noche" : "se queda el Invierno") + ", con " + wrong + " errores y " + paid + " veces que alguien paga más horas"; }

        @Override
        void end() {
            check(careful ? wrong == 0 && paid == 0 : wrong > 15 && paid > 0, "No ha pasado lo que tenía que pasar: " + summary());
            check(LaMismaCuenta.hasNotebook(cap()) == careful && LaMismaCuenta.hasWinter(cap()) != careful, "No se recuerda lo que eligió");
            check(!Clinic.of(cap()).isPlot() && Clinic.of(cap()).patients().isEmpty(), "La carpa de la trama sigue abierta");
            check(Clinic.of(cap()).healed() == 0, "Los de la trama cuentan como los de cada día");
            check(Clinic.canAsk(cap(), Bounties.day(level)), "Acabada, Leorio no manda a nadie");
        }
    }
}
