package com.myhunterxh.plot.caja;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.tomb.Notes;
import com.myhunterxh.tomb.Show;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Kind;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** La segunda. Alguien ha pasado antes y ha dejado papeles. Aquí no se nota nada de nada: hay que hacer caso a quien los ha escrito. */
public final class OpenTomb extends Crypt {

    static final List<Kind> ROOMS = List.of(Kind.DOORS, Kind.SLABS, Kind.DARTS);

    OpenTomb(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, s, level, ROOMS, true, SiempreLlegaAntes.SECOND);
        tomb.dark();
        for (Gallery g : tomb.plan.rooms) tomb.note(g, Notes.of(g, 0));
        tomb.pedestal(ItemStack.EMPTY);
        Vec3 on = Vec3.atBottomCenterOf(tomb.altar()).add(0, 1.3, 0);
        prize = s.note(KEY) != 0 ? null : tomb.add(Show.paper(level, on, tomb.yaw(Direction.SOUTH), plot.tr("2.paper"), 0.5F, Show.INK, Show.PAPER));
        place(Cast.OSVALDO_HOY, porch(4.5, 1), p.position());
    }

    @Override
    public void arrives(ServerPlayer p, Gallery g) { line = Notes.of(g, 0); }

    @Override
    public void altar(ServerPlayer p) { if (take(p)) SiempreLlegaAntes.say(p, null, "2.empty#2"); }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        who.face(p.position());
        who.triggerAnim("talk_both");
        if (s.note(KEY) == 0) SiempreLlegaAntes.say(p, null, "2.meet");
        else SiempreLlegaAntes.say(p, this::ask, "2.read#2");
    }

    private void ask(ServerPlayer p) {
        if (Plots.of(p) == this) SiempreLlegaAntes.ask(p, Cast.OSVALDO_HOY, "2.ask", this::answered, SiempreLlegaAntes.option("early", "2.ask.early"), SiempreLlegaAntes.option("good", "2.ask.good"));
    }

    private void answered(ServerPlayer p, String pick) {
        if (Plots.of(p) != this || !state(p).is(SiempreLlegaAntes.SECOND)) return;
        Plots.rest(p, plot);
        SiempreLlegaAntes.say(p, null, "2." + pick);
    }
}
