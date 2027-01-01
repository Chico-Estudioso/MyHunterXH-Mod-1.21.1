package com.myhunterxh.plot.cuenta;

import com.myhunterxh.clinic.Clinic;
import com.myhunterxh.clinic.ClinicState;
import com.myhunterxh.clinic.Tent;
import com.myhunterxh.clinic.Ward;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Un capítulo que pasa en la carpa. Aquí nadie tiene prisa: si se acaban las horas, Leorio paga otras. */
abstract class Infirmary extends Scene implements Ward.Host {

    private static final int EXTRA = 2;

    final Ward ward;
    final Tent tent;

    Infirmary(ServerPlayer p, ServerLevel level, String... beats) {
        super(p, Plot.CUENTA, level, beats);
        tent = new Tent(level, blocks, mid, Tent.facing(mid, p.position()));
        ward = new Ward(level, tent, clinic(p), this);
    }

    static ClinicState clinic(ServerPlayer p) { return Clinic.of(NenCapabilityProvider.get(p)); }

    /** Ya está todo el mundo bien. */
    abstract void cured(ServerPlayer p, PlotState s);

    /** ¿Queda alguien de los que hay que ver? */
    boolean isDone(ServerPlayer p) { return clinic(p).isDone(); }

    @Override protected boolean isQuiet() { return true; }
    @Override public CastEntity seat(Cast who, Vec3 where, Vec3 towards) { return place(who, where, towards); }

    @Override
    protected void tick(ServerPlayer p, PlotState s) { ward.tick(p, clinic(p)); }

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) { if (pos.equals(tent.book)) Ward.open(p, -1); }

    @Override
    public void happened(ServerPlayer p, int i, Ward.What what) {
        if (what == Ward.What.SPENT && !isDone(p)) {
            clinic(p).more(EXTRA);
            Plots.tell(p, plot.tr("more"));
        }
        if (what == Ward.What.CURED && isDone(p)) cured(p, state(p));
    }

    @Override
    public void clean() {
        ward.clean();
        super.clean();
    }
}
