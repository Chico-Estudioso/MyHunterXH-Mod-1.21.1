package com.myhunterxh.plot.caja;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.OpenPlotPagePacket;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.tomb.Notes;
import com.myhunterxh.tomb.Show;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * La quinta, y van los tres. Hablan los dos desde la entrada: Temprano acierta todo lo que dice y no sabe por qué; Osvaldo lleva gafas y está descubriendo el
 * mundo. Y al volver, la caja.
 */
public final class LastTomb extends Crypt {

    static final List<Kind> ROOMS = List.of(Kind.DOORS, Kind.AIR, Kind.SLABS);

    private final CastEntity osvaldo, temprano;
    private final BlockPos box;
    private Display locks;

    LastTomb(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, s, level, ROOMS, false, SiempreLlegaAntes.FIFTH);
        key(s);
        Direction front = inwards().getOpposite();
        BlockPos stump = BlockPos.containing(porch(5.5, 2));
        blocks.set(stump, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
        box = stump.above();
        blocks.set(box, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, front));
        locks(s.note(READ) != 0 ? Camp.LOCKS : Camp.LOCKS - 1);
        osvaldo = place(Cast.OSVALDO_GAFAS, porch(4.5, 1), p.position());
        temprano = place(Cast.TEMPRANO, porch(0, 1.2), s.note(KEY) == 0 ? p.position() : porch(-4, 1.2));
    }

    private void locks(int open) {
        Direction front = inwards().getOpposite();
        if (locks != null) locks.discard();
        locks = tomb.add(Show.paper(level, Vec3.atCenterOf(box).add(0, -1.1, 0).relative(front, 0.53), front.toYRot(), Camp.locks(open), 0.8F, 0xFFD23C, 0));
    }

    // ── Dentro ────────────────────────────────────────────────────────────────

    @Override
    public void arrives(ServerPlayer p, Gallery g) {
        line = Notes.of(g, 1);
        SiempreLlegaAntes.aside(p, "5.knows." + (g.index + 1), line);
    }

    @Override public void bottom(ServerPlayer p) { SiempreLlegaAntes.aside(p, "5.leaves"); }

    @Override
    public void altar(ServerPlayer p) {
        if (!take(p)) return;
        temprano.face(porch(-4, 1.2)); // de espaldas, cortando pan
        SiempreLlegaAntes.hint(p, "5.key");
    }

    @Override
    protected void live(ServerPlayer p, PlotState s) { if (s.note(KEY) != 0 && s.note(READ) == 0 && isOutside() && age % 60 == 0 && !StoryDialogue.isPlaying(p)) SiempreLlegaAntes.hint(p, "5.back"); }

    // ── La caja ───────────────────────────────────────────────────────────────

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) { if (pos.equals(box)) talk(p, s, osvaldo); }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        if (s.note(KEY) == 0) {
            who.face(p.position());
            SiempreLlegaAntes.say(p, null, "5.meet#4");
        } else if (who == temprano) SiempreLlegaAntes.hint(p, "5.busy");
        else if (s.note(READ) != 0) choose(p);
        else {
            osvaldo.face(Vec3.atCenterOf(box));
            SiempreLlegaAntes.say(p, this::opens, "5.click");
        }
    }

    private void opens(ServerPlayer p) {
        if (Plots.of(p) != this || state(p).note(READ) != 0) return;
        locks(Camp.LOCKS);
        sound(Vec3.atCenterOf(box), SoundEvents.CHEST_OPEN, 0.8F);
        PacketDistributor.sendToPlayer(p, new OpenPlotPagePacket(plot.id()));
    }

    /** Ha cerrado la carta. */
    void read(ServerPlayer p, PlotState s) {
        if (s.note(KEY) == 0 || s.note(READ) != 0) return;
        s.note(READ, 1);
        NenCapabilityProvider.sync(p);
        SiempreLlegaAntes.say(p, this::choose, "5.read#2");
    }

    private void choose(ServerPlayer p) {
        if (Plots.of(p) == this) SiempreLlegaAntes.ask(p, Cast.OSVALDO_GAFAS, "5.ask", this::chosen, SiempreLlegaAntes.option("give", "5.ask.give"), SiempreLlegaAntes.option("empty", "5.ask.empty"));
    }

    private void chosen(ServerPlayer p, String pick) {
        PlotState s = state(p);
        if (Plots.of(p) != this || !s.is(SiempreLlegaAntes.FIFTH) || s.note(READ) == 0) return;
        boolean given = pick.equals("give");
        temprano.face(p.position());
        temprano.triggerAnim(given ? "talk_left" : "greet");
        SiempreLlegaAntes.go(p, s, given ? SiempreLlegaAntes.SIXTH : SiempreLlegaAntes.OWN);
        SiempreLlegaAntes.say(p, null, given ? "5.give#6" : "5.empty#4");
    }
}
