package com.myhunterxh.plot.caja;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.tomb.Tomb;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

import java.util.List;

/** La primera tumba, con treinta años de campamento al lado. Osvaldo no ha pasado de la entrada, y va diciendo cosas según lo que oiga. */
public final class FirstTomb extends Crypt {

    static final List<Kind> ROOMS = List.of(Kind.SLABS, Kind.DARTS, Kind.AIR);

    private final Camp camp;
    private final CastEntity osvaldo;
    private boolean clean = true;

    FirstTomb(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, s, level, ROOMS, false, SiempreLlegaAntes.MEET, SiempreLlegaAntes.FIRST);
        camp = new Camp(level, blocks, field(9.5, 5), Direction.fromYRot(tomb.yaw(Direction.WEST)), 0);
        osvaldo = place(Cast.OSVALDO_HOY, porch(5.5, 1), p.position());
        key(s);
    }

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) {
        if (pos.equals(camp.box)) SiempreLlegaAntes.hint(p, "1.box");
        else if (pos.equals(camp.photo)) SiempreLlegaAntes.say(p, null, "1.photo");
    }

    // ── Antes de bajar ────────────────────────────────────────────────────────

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        who.face(p.position());
        who.triggerAnim("talk_both");
        if (s.is(SiempreLlegaAntes.MEET)) SiempreLlegaAntes.say(p, this::steps, "1.camp#3");
        else if (s.note(KEY) == 0) SiempreLlegaAntes.say(p, null, "1.enter");
        else opens(p, s);
    }

    /** Clac. */
    private void steps(ServerPlayer p) {
        if (Plots.of(p) != this || !state(p).is(SiempreLlegaAntes.MEET)) return;
        sound(osvaldo.position(), SoundEvents.DECORATED_POT_HIT, 0.6F);
        burst(ParticleTypes.CAMPFIRE_COSY_SMOKE, osvaldo.position(), 6, 0.2, 0.02);
        SiempreLlegaAntes.say(p, this::ask, "1.trap#2");
    }

    private void ask(ServerPlayer p) {
        if (Plots.of(p) == this && state(p).is(SiempreLlegaAntes.MEET)) SiempreLlegaAntes.ask(p, Cast.OSVALDO_HOY, "1.ask", this::answered, SiempreLlegaAntes.option("glasses", "1.ask.glasses"), SiempreLlegaAntes.option("times", "1.ask.times"));
    }

    private void answered(ServerPlayer p, String pick) {
        if (Plots.of(p) != this || !state(p).is(SiempreLlegaAntes.MEET)) return;
        Plots.stay(p, plot, SiempreLlegaAntes.FIRST);
        SiempreLlegaAntes.say(p, null, "1." + pick, "1.enter");
    }

    // ── Dentro ────────────────────────────────────────────────────────────────

    @Override
    public void sprung(ServerPlayer p, Tomb.Why why, boolean broke) {
        super.sprung(p, why, broke);
        if (why == Tomb.Why.STEP) return;
        if (clean) SiempreLlegaAntes.aside(p, "1.heard"); // «Esa es la de siempre»
        clean = false;
    }

    @Override
    public void arrives(ServerPlayer p, Gallery g) {
        super.arrives(p, g);
        if (g.index == ROOMS.size() - 1 && clean) SiempreLlegaAntes.aside(p, "1.silence");
    }

    @Override
    public void bottom(ServerPlayer p) { SiempreLlegaAntes.aside(p, "1.bottom"); }

    @Override
    public void altar(ServerPlayer p) {
        if (state(p).is(SiempreLlegaAntes.MEET)) SiempreLlegaAntes.hint(p, "1.early");
        else if (take(p)) SiempreLlegaAntes.hint(p, "1.key");
    }

    // ── La primera cerradura ──────────────────────────────────────────────────

    private void opens(ServerPlayer p, PlotState s) {
        camp.open(1);
        sound(osvaldo.position(), SoundEvents.CHAIN_PLACE, 1.6F);
        Plots.rest(p, plot);
        SiempreLlegaAntes.say(p, null, "1.click#3");
    }

    @Override
    protected void live(ServerPlayer p, PlotState s) { if (s.note(KEY) != 0 && isOutside() && age % 60 == 0 && !StoryDialogue.isPlaying(p)) SiempreLlegaAntes.hint(p, "1.back"); }

    @Override
    public void clean() {
        camp.clean();
        super.clean();
    }
}
