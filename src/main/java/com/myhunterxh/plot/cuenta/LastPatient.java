package com.myhunterxh.plot.cuenta;

import com.myhunterxh.clinic.Dose;
import com.myhunterxh.clinic.Pulse;
import com.myhunterxh.clinic.Tent;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.Dust;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Lázaro en el suelo con once males encima, y una niña en el banco con el que no tiene remedio. O se le cierra la técnica y se queda uno toda la noche, o lo hace una vez más. */
public final class LastPatient extends Scene {

    private static final double REACH = 16;
    /** Lo que va haciendo el pulso de Mina según pasa la noche. */
    private static final List<Pulse> NIGHT = List.of(Pulse.SKIP, Pulse.DOUBLE, Pulse.SLOW, Pulse.CALM);
    private static final int KNOT = 0xFF8A3C;

    private final ShutClinic room;
    private final CastEntity him, mina;

    LastPatient(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.CUENTA, level, LaMismaCuenta.LAST, LaMismaCuenta.GIRL, LaMismaCuenta.NIGHT);
        room = new ShutClinic(level, blocks, mid, Tent.facing(mid, p.position()));
        mina = place(Cast.MINA, room.bench(), room.ahead(room.bench()));
        mina.setPosture(Posture.SIT);
        Vec3 floor = room.stand(0, 1);
        him = place(Cast.LAZARO, floor, room.ahead(floor));
        if (s.is(LaMismaCuenta.LAST)) him.setPosture(Posture.SIT);
        else beside();
    }

    /** Ya se tiene en pie: al lado del banco. */
    private void beside() {
        Vec3 by = room.stand(1, 4);
        him.setPosture(Posture.NONE);
        him.moveTo(by.x, by.y, by.z, him.getYRot(), 0);
        him.face(mina.position());
    }

    static Pulse pulse(int round) { return NIGHT.get(Math.clamp(round, 0, NIGHT.size() - 1)); }

    @Override protected boolean isQuiet() { return true; }
    @Override public BlockPos mark() { return room.bag; }
    @Override public String phase() { return state(player()).beat(); }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        if (p.tickCount % 10 != 0) return;
        if (s.is(LaMismaCuenta.LAST)) { // uno por cada mal que sigue encendido
            int lit = Doses.lit(s.note(LaMismaCuenta.STEP)).size();
            Vec3 at = him.position().add(0, 0.6, 0);
            if (lit > 0) level.sendParticles(Dust.of(KNOT, 0.8F), at.x, at.y, at.z, lit, 0.3, 0.4, 0.3, 0);
        } else burst(ParticleTypes.SNOWFLAKE, mina.position().add(0, 0.5, 0), s.is(LaMismaCuenta.NIGHT) ? NIGHT.size() - s.note(LaMismaCuenta.STEP) : 4, 0.25, 0.01);
    }

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) { if (pos.equals(room.bag) && s.is(LaMismaCuenta.LAST)) talk(p, s, him); }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        if (s.is(LaMismaCuenta.LAST)) {
            if (who == mina) LaMismaCuenta.say(p, null, "5.wait");
            else if (Doses.isDone(s.note(LaMismaCuenta.STEP))) calm(p);
            else if (LaMismaCuenta.meets(s, 0)) LaMismaCuenta.open(p, LaMismaCuenta.DOSES);
            else LaMismaCuenta.say(p, q -> { if (isHere(q, LaMismaCuenta.LAST)) LaMismaCuenta.open(q, LaMismaCuenta.DOSES); }, "5.floor#3");
        } else if (s.is(LaMismaCuenta.GIRL)) {
            if (LaMismaCuenta.isFelt(s, 0)) choice(p);
            else if (who == him) LaMismaCuenta.say(p, null, "5.go");
            else {
                mina.triggerAnim("talk_left");
                if (LaMismaCuenta.meets(s, 1)) feel(p);
                else LaMismaCuenta.say(p, this::feel, "5.girl#2");
            }
        } else if (who == him) LaMismaCuenta.say(p, null, "5.scrub");
        else feel(p);
    }

    private boolean isHere(ServerPlayer p, String beat) { return Plots.of(p) == this && state(p).is(beat); }
    private void feel(ServerPlayer p) { if (Plots.of(p) == this && !state(p).is(LaMismaCuenta.LAST)) LaMismaCuenta.open(p, LaMismaCuenta.PULSE + 0); }

    // ── Once a la vez ─────────────────────────────────────────────────────────

    void dose(ServerPlayer p, PlotState s, String id) {
        Dose dose = Dose.byId(id);
        if (!s.is(LaMismaCuenta.LAST) || dose == null || Doses.isDone(s.note(LaMismaCuenta.STEP)) || !p.position().closerThan(mid, REACH)) return;
        int before = s.note(LaMismaCuenta.STEP), now = Doses.give(s.note(LaMismaCuenta.SEED), before, dose);
        s.note(LaMismaCuenta.STEP, now);
        NenCapabilityProvider.sync(p);
        him.triggerAnim("greet");
        p.playNotifySound(SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8F, Integer.bitCount(now) > Integer.bitCount(before) ? 1.2F : 0.7F);
        if (Doses.isDone(now)) calm(p);
    }

    private void calm(ServerPlayer p) {
        LaMismaCuenta.say(p, q -> {
            if (!isHere(q, LaMismaCuenta.LAST)) return;
            state(q).note(LaMismaCuenta.FELT, 0);
            state(q).note(LaMismaCuenta.STEP, 0);
            beside();
            Plots.stay(q, plot, LaMismaCuenta.GIRL);
        }, "5.calm#2");
    }

    // ── La última página ──────────────────────────────────────────────────────

    /** Le ha cogido el pulso a Mina. */
    void felt(ServerPlayer p, PlotState s) {
        if (!s.is(LaMismaCuenta.GIRL) || LaMismaCuenta.isFelt(s, 0) || !p.position().closerThan(mid, REACH)) return;
        s.note(LaMismaCuenta.FELT, 1);
        NenCapabilityProvider.sync(p);
        LaMismaCuenta.say(p, this::choice, "5.page", "5.winter#3");
    }

    private void choice(ServerPlayer p) {
        if (!isHere(p, LaMismaCuenta.GIRL) || StoryChoices.openTicket(p) != 0) return;
        LaMismaCuenta.ask(p, Cast.LAZARO, "5.ask", (q, which) -> {
            if (!isHere(q, LaMismaCuenta.GIRL)) return;
            if (which.equals("keep")) keep(q);
            else close(q);
        }, LaMismaCuenta.option("close", "5.close"), LaMismaCuenta.option("keep", "5.keep"));
    }

    /** Una vez más, y se lo queda quien juega. */
    private void keep(ServerPlayer p) {
        LaMismaCuenta.say(p, q -> {
            if (!isHere(q, LaMismaCuenta.GIRL)) return;
            burst(ParticleTypes.SNOWFLAKE, q.position().add(0, 1, 0), 60, 0.5, 0.05);
            sound(q.position(), SoundEvents.PLAYER_HURT_FREEZE, 0.8F);
            mina.setPosture(Posture.NONE);
            room.sign("sign.open");
            LaMismaCuenta.end(q, false);
        }, "5.keep.hands#3");
    }

    /** No moverá ningún mal más. Y a Mina hay que pasarla la noche a mano. */
    private void close(ServerPlayer p) {
        LaMismaCuenta.say(p, q -> {
            if (!isHere(q, LaMismaCuenta.GIRL)) return;
            state(q).note(LaMismaCuenta.STEP, 0);
            Plots.stay(q, plot, LaMismaCuenta.NIGHT);
            feel(q);
        }, "5.close.hands#3");
    }

    // ── La noche ──────────────────────────────────────────────────────────────

    /** Una ronda más con su pulso. A la cuarta, amanece. */
    void hold(ServerPlayer p, PlotState s) {
        if (!s.is(LaMismaCuenta.NIGHT) || !p.position().closerThan(mid, REACH)) return;
        int round = s.note(LaMismaCuenta.STEP) + 1;
        s.note(LaMismaCuenta.STEP, round);
        NenCapabilityProvider.sync(p);
        mina.triggerAnim("talk_left");
        if (round < NIGHT.size()) LaMismaCuenta.say(p, this::feel, "5.night." + round);
        else dawn(p);
    }

    private void dawn(ServerPlayer p) {
        mina.setPosture(Posture.NONE);
        room.sign("sign.open");
        LaMismaCuenta.end(p, true);
    }

    @Override
    public void clean() {
        room.clean();
        super.clean();
    }
}
