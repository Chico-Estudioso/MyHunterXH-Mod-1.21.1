package com.myhunterxh.plot.cuenta;

import com.myhunterxh.clinic.Ill;
import com.myhunterxh.clinic.Patient;
import com.myhunterxh.clinic.Ward;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/** Tres que tienen algo que no les pega: ninguno miente, y lo que cuentan no sale en el libro. Y después, la libreta, para ver de quién era. */
public final class Borrowed extends Infirmary {

    static final int HOURS = 4;
    private static final double REACH = 16;

    private final BlockPos desk;

    Borrowed(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, level, LaMismaCuenta.SICK, LaMismaCuenta.LEDGER);
        desk = tent.pos(2, 0, 0);
        tent.put(desk, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        // Si vuelve con todos curados, aquí siguen: hay que poder hablarles.
        if (s.is(LaMismaCuenta.LEDGER)) for (int i = 0; i < clinic(p).size(); i++) if (ward.one(i) == null) place(clinic(p).patient(i).who(), tent.up(i), tent.stand(0, 6));
    }

    static List<Patient> patients() {
        return List.of(LaMismaCuenta.patient(Cast.GENARO, Ill.PIEDRA, Ill.Cause.DUST, false, "3.says.genaro"), LaMismaCuenta.patient(Cast.TOMASA, Ill.VELA, Ill.Cause.FOOD, false, "3.says.tomasa"),
                LaMismaCuenta.patient(Cast.EUSEBIO, Ill.HERVOR, Ill.Cause.WATER, false, "3.says.eusebio"));
    }

    @Override public BlockPos mark() { return desk; }
    @Override public String phase() { return state(player()).is(LaMismaCuenta.SICK) ? "sick" : "ledger"; }

    @Override
    public void happened(ServerPlayer p, int i, Ward.What what) {
        super.happened(p, i, what);
        PlotState s = state(p);
        if (what != Ward.What.ASKED || s.note(LaMismaCuenta.STEP) != 0) return;
        s.note(LaMismaCuenta.STEP, 1);
        Plots.tell(p, plot.tr("3.odd"));
    }

    @Override
    void cured(ServerPlayer p, PlotState s) {
        LaMismaCuenta.say(p, q -> {
            if (Plots.of(q) != this || !state(q).is(LaMismaCuenta.SICK)) return;
            state(q).note(LaMismaCuenta.STEP, 0);
            Plots.stay(q, plot, LaMismaCuenta.LEDGER);
            LaMismaCuenta.open(q, LaMismaCuenta.PAIRS);
        }, "3.honest#3");
    }

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) {
        if (!pos.equals(desk)) super.touch(p, s, pos);
        else if (s.is(LaMismaCuenta.LEDGER)) book(p, s);
        else LaMismaCuenta.hint(p, "3.early");
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        int bed = ward.bed(who);
        who.triggerAnim("talk_left");
        if (s.is(LaMismaCuenta.LEDGER)) book(p, s);
        else if (bed >= 0 && !clinic(p).patient(bed).isDone()) Ward.open(p, bed);
        else LaMismaCuenta.say(p, null, "3.thanks." + who.cast().id());
    }

    // ── La libreta ────────────────────────────────────────────────────────────

    private void book(ServerPlayer p, PlotState s) {
        if (Ledger.isWhole(s.note(LaMismaCuenta.STEP))) sum(p);
        else LaMismaCuenta.open(p, LaMismaCuenta.PAIRS);
    }

    /** Une esos dos. Si no es lo mismo, la raya no se queda. */
    void pair(ServerPlayer p, PlotState s, int left, int right) {
        int pairs = s.note(LaMismaCuenta.STEP);
        if (!s.is(LaMismaCuenta.LEDGER) || left < 0 || left >= Ledger.ROWS || Ledger.has(pairs, left) || !p.position().closerThan(mid, REACH)) return;
        boolean fits = Ledger.isPair(s.note(LaMismaCuenta.SEED), left, right);
        p.playNotifySound(fits ? SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT : SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, fits ? 1 : 0.7F);
        if (!fits) return;
        s.note(LaMismaCuenta.STEP, pairs | 1 << left);
        NenCapabilityProvider.sync(p);
        if (Ledger.isWhole(s.note(LaMismaCuenta.STEP))) sum(p);
    }

    /** Doce aquí y doce allí. */
    private void sum(ServerPlayer p) { LaMismaCuenta.say(p, q -> { if (Plots.of(q) == this && state(q).is(LaMismaCuenta.LEDGER)) LaMismaCuenta.rest(q); }, "3.sum", "3.moves#2"); }
}
