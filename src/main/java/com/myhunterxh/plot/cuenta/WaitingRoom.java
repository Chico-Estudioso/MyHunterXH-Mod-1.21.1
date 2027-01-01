package com.myhunterxh.plot.cuenta;

import com.myhunterxh.clinic.Pulse;
import com.myhunterxh.clinic.Tent;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.story.StoryChoices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

import java.util.List;

/** Cinco personas esperando en una clínica cerrada, y una es quien cura. Nadie recuerda su cara, pero el pulso sí. Después, tres de su lista por colocar. */
public final class WaitingRoom extends Scene {

    static final List<Cast> PEOPLE = List.of(Cast.CELIA, Cast.BARTOLO, Cast.PURA, Cast.EUSEBIO, Cast.LAZARO);
    /** En qué silla está cada cual: él, en la segunda. */
    private static final int[] CHAIR = {0, 2, 3, 4, 1};
    /** Los dos de cada hoja, y quedárselo él. */
    private static final String[][] SHEETS = {{"genaro", "tomasa"}, {"eusebio", "casero"}, {"maestro", "deudor"}};
    private static final String HIM = "him";

    private final ShutClinic room;
    private final CastEntity him;

    WaitingRoom(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.CUENTA, level, LaMismaCuenta.WAITING, LaMismaCuenta.LIST);
        room = new ShutClinic(level, blocks, mid, Tent.facing(mid, p.position()));
        for (int i = 0; i < PEOPLE.size(); i++) if (s.is(LaMismaCuenta.WAITING) || PEOPLE.get(i) == Cast.LAZARO) {
            place(PEOPLE.get(i), room.seat(CHAIR[i]), room.ahead(room.seat(CHAIR[i]))).setPosture(Posture.SIT);
        }
        him = one(Cast.LAZARO);
    }

    static Pulse pulse(int who) {
        return switch (PEOPLE.get(Math.floorMod(who, PEOPLE.size()))) {
            case LAZARO -> Pulse.HIS;
            case BARTOLO -> Pulse.SLOW;
            case EUSEBIO -> Pulse.FAST;
            default -> Pulse.CALM;
        };
    }

    @Override protected boolean isQuiet() { return true; }
    @Override public BlockPos mark() { return room.bag; }

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) { if (s.is(LaMismaCuenta.LIST)) triage(p); }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        int i = PEOPLE.indexOf(who.cast());
        who.triggerAnim("talk_left");
        if (s.is(LaMismaCuenta.LIST)) triage(p);
        else if (LaMismaCuenta.meets(s, i)) LaMismaCuenta.open(p, LaMismaCuenta.PULSE + i);
        else LaMismaCuenta.say(p, q -> { if (Plots.of(q) == this) LaMismaCuenta.open(q, LaMismaCuenta.PULSE + i); }, "4.number." + who.cast().id());
    }

    /** Dice que es ese. Hay que haberle tomado el pulso. */
    void point(ServerPlayer p, PlotState s, int who) {
        if (!s.is(LaMismaCuenta.WAITING) || who < 0 || who >= PEOPLE.size() || !LaMismaCuenta.isFelt(s, who)) return;
        if (PEOPLE.get(who) != Cast.LAZARO) {
            LaMismaCuenta.say(p, null, "4.other");
            return;
        }
        s.note(LaMismaCuenta.STEP, 0);
        Plots.stay(p, plot, LaMismaCuenta.LIST);
        for (Cast c : PEOPLE) if (c != Cast.LAZARO && one(c) != null) remove(one(c));
        burst(ParticleTypes.SNOWFLAKE, him.position().add(0, 1, 0), 20, 0.4, 0.02);
        LaMismaCuenta.say(p, this::triage, "4.found#3", "4.past#5");
    }

    // ── La lista ──────────────────────────────────────────────────────────────

    private boolean isHere(ServerPlayer p) { return Plots.of(p) == this && state(p).is(LaMismaCuenta.LIST); }

    /** La siguiente hoja: uno, otro, o que se lo quede él. */
    private void triage(ServerPlayer p) {
        if (!isHere(p) || StoryChoices.openTicket(p) != 0) return;
        int sheet = state(p).note(LaMismaCuenta.STEP);
        if (sheet >= SHEETS.length) {
            over(p);
            return;
        }
        LaMismaCuenta.ask(p, Cast.LAZARO, "4.sheet." + (sheet + 1), (q, who) -> choose(q, sheet, who), LaMismaCuenta.option(SHEETS[sheet][0], "4.pick." + SHEETS[sheet][0]),
                LaMismaCuenta.option(SHEETS[sheet][1], "4.pick." + SHEETS[sheet][1]), LaMismaCuenta.option(HIM, "4.pick." + HIM));
    }

    private void choose(ServerPlayer p, int sheet, String who) {
        if (!isHere(p) || state(p).note(LaMismaCuenta.STEP) != sheet) return;
        state(p).note(LaMismaCuenta.STEP, sheet + 1);
        NenCapabilityProvider.sync(p);
        him.triggerAnim("talk_both");
        sound(him.position(), SoundEvents.BOOK_PAGE_TURN, 1);
        LaMismaCuenta.say(p, this::triage, "4.back." + who);
    }

    /** No se lo iba a pasar a nadie. */
    private void over(ServerPlayer p) { LaMismaCuenta.say(p, q -> { if (isHere(q)) LaMismaCuenta.rest(q); }, "4.sleeve#4"); }

    @Override
    public void clean() {
        room.clean();
        super.clean();
    }
}
