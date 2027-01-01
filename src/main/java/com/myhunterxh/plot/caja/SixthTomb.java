package com.myhunterxh.plot.caja;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.tomb.Notes;
import com.myhunterxh.tomb.Show;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Kind;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** La que te hace él: cinco galerías, cinco notas firmadas y los dos esperando al fondo. Al salir, esta vez es el cuarto. */
public final class SixthTomb extends Crypt {

    static final List<Kind> ROOMS = List.of(Kind.DOORS, Kind.SLABS, Kind.CUBE, Kind.DARTS, Kind.AIR);

    private final CastEntity simon;

    SixthTomb(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, s, level, ROOMS, false, true, SiempreLlegaAntes.SIXTH);
        tomb.carve(plot.tr("5.sixth.sign"));
        for (Gallery g : tomb.plan.rooms) tomb.note(g, note(g));
        tomb.pedestal(ItemStack.EMPTY);
        // En la pared del fondo, la foto de antes y otra al lado.
        for (int i = 0; i < 2; i++) tomb.add(Show.paper(level, tomb.world(6.9 + i * 3.2, 1.4, 6.03), tomb.yaw(Direction.SOUTH), plot.tr("5.sixth.photo." + (i + 1)), 0.5F, Show.INK, Show.PAPER));
        Vec3 comes = tomb.stand(tomb.plan.front());
        simon = place(Cast.TEMPRANO, tomb.stand(7.4, 9.5), comes);
        simon.setCustomName(plot.tr("simon"));
        place(Cast.OSVALDO_GAFAS, tomb.stand(9.6, 9.5), comes);
    }

    private Component note(Gallery g) { return Notes.of(g, 1).append("\n").append(plot.tr("5.signed." + (g.index + 1))); }

    @Override public void arrives(ServerPlayer p, Gallery g) { line = Notes.of(g, 1); }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        who.triggerAnim("talk_both");
        if (s.note(KEY) == 0) SiempreLlegaAntes.say(p, this::seen, "5.sixth.meet#4");
        else SiempreLlegaAntes.hint(p, "5.sixth.out");
    }

    @Override public void altar(ServerPlayer p) { if (!StoryDialogue.isPlaying(p)) talk(p, state(p), simon); }

    private void seen(ServerPlayer p) { if (Plots.of(p) == this && take(p)) SiempreLlegaAntes.hint(p, "5.sixth.out"); }

    @Override
    protected void live(ServerPlayer p, PlotState s) { if (s.note(KEY) != 0 && isOutside() && !StoryDialogue.isPlaying(p)) SiempreLlegaAntes.end(p, true); }
}
