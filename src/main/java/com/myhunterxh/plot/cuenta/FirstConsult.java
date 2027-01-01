package com.myhunterxh.plot.cuenta;

import com.myhunterxh.clinic.ClinicState;
import com.myhunterxh.clinic.Ill;
import com.myhunterxh.clinic.Patient;
import com.myhunterxh.clinic.Ward;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.tomb.Show;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** La primera consulta. Crimson miente, Tomasa se duerme y Rita no se deja: los mayores, primero. Al día siguiente, Rita ya está bien, y no ha sido nadie de aquí. */
public final class FirstConsult extends Infirmary {

    static final int HOURS = 3;
    private static final int RITA = 2, AWAY = 9, WAITS = 300;
    /** Ya ha pasado alguien. */
    private static final int PASSED = 1;

    private CastEntity rita;
    private int waits;

    FirstConsult(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, level, LaMismaCuenta.FIRST, LaMismaCuenta.THIRD);
        rita = ward.one(RITA);
        if (s.note(LaMismaCuenta.STEP) == PASSED) plays(p);
    }

    static List<Patient> patients() {
        return List.of(LaMismaCuenta.patient(Cast.GENARO, Ill.CARBONILLA, Ill.Cause.WATER, true, "1.says.genaro"), LaMismaCuenta.patient(Cast.TOMASA, Ill.MODORRA, Ill.Cause.FOOD, false, "1.says.tomasa"),
                LaMismaCuenta.patient(Cast.RITA, Ill.TEMBLIQUE, Ill.Cause.DUST, false, "1.says.tomasa"));
    }

    @Override public boolean lets(ServerPlayer p, int i) { return i != RITA; }
    @Override public String phase() { return state(player()).is(LaMismaCuenta.FIRST) ? "sick" : state(player()).note(LaMismaCuenta.STEP) == PASSED ? "passed" : "sleeps"; }

    @Override
    boolean isDone(ServerPlayer p) {
        ClinicState s = clinic(p);
        return s.patient(0).isDone() && s.patient(1).isDone();
    }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        super.tick(p, s);
        if (s.is(LaMismaCuenta.FIRST)) return;
        if (s.note(LaMismaCuenta.STEP) == PASSED) {
            if (rita.tickCount % 24 == 0) {
                rita.triggerAnim("greet");
                burst(ParticleTypes.HAPPY_VILLAGER, rita.position().add(0, 0.8, 0), 3, 0.3, 0);
            }
            return;
        }
        // Mientras no mira nadie. A quien no sale de la carpa también le da el sueño.
        if (p.position().closerThan(mid, AWAY) && ++waits < WAITS) return;
        s.note(LaMismaCuenta.STEP, PASSED);
        plays(p);
        sound(rita.position(), SoundEvents.PLAYER_HURT_FREEZE, 0.7F);
    }

    /** Está fuera, saltando a la comba sin comba. En la mesilla, el vaso se ha helado. */
    private void plays(ServerPlayer p) {
        Vec3 out = tent.stand(3, 3);
        rita.setPosture(Posture.NONE);
        rita.moveTo(out.x, out.y, out.z, rita.getYRot(), 0);
        rita.face(p.position());
        tent.show(Show.block(level, tent.table(RITA), Blocks.ICE.defaultBlockState(), 0.28F));
        burst(ParticleTypes.SNOWFLAKE, tent.seat(RITA).add(0, 0.6, 0), 30, 0.5, 0.02);
    }

    @Override
    void cured(ServerPlayer p, PlotState s) {
        LaMismaCuenta.say(p, q -> { if (Plots.of(q) == this && state(q).is(LaMismaCuenta.FIRST)) Plots.stay(q, plot, LaMismaCuenta.THIRD); }, "1.night", "1.sleep#2");
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        int bed = ward.bed(who);
        if (who == rita) {
            if (s.is(LaMismaCuenta.FIRST)) LaMismaCuenta.say(p, null, "1.last");
            else if (s.note(LaMismaCuenta.STEP) != PASSED) LaMismaCuenta.hint(p, "1.sleeping");
            else {
                rita.face(p.position());
                LaMismaCuenta.say(p, q -> { if (Plots.of(q) == this && state(q).is(LaMismaCuenta.THIRD)) LaMismaCuenta.rest(q); }, "1.well#3", "1.envy");
            }
        } else if (bed >= 0 && clinic(p).patient(bed).isDone()) LaMismaCuenta.say(p, null, "1.thanks." + who.cast().id());
        else if (bed >= 0 && s.is(LaMismaCuenta.FIRST)) {
            who.triggerAnim("talk_left");
            if (s.note(LaMismaCuenta.MET) != 0) Ward.open(p, bed);
            else {
                s.note(LaMismaCuenta.MET, 1);
                LaMismaCuenta.say(p, q -> { if (Plots.of(q) == this) Ward.open(q, bed); }, "1.how#3");
            }
        }
    }
}
