package com.myhunterxh.plot.caja;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.OpenPlotPagePacket;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** La mesa de Osvaldo, llena de papeles. Hay que decir cuáles son de la misma mano. Equivocarse no cuesta nada: era la receta de las lentejas. */
public final class Letters extends Scene {

    private static final int LOCKS = 3;
    private static final double REACH = 16;

    private final Camp camp;
    private final BlockPos desk;
    private final CastEntity osvaldo;

    Letters(ServerPlayer p, ServerLevel level) {
        super(p, Plot.CAJA, level, SiempreLlegaAntes.LETTER);
        Vec3 to = p.position().subtract(mid);
        Direction front = to.horizontalDistanceSqr() < 1 ? Direction.NORTH : Direction.getNearest(to.x, 0, to.z);
        camp = new Camp(level, blocks, mid, front, LOCKS);
        desk = camp.pos(1, 0, 2);
        camp.put(camp.pos(1, -1, 2), Blocks.COARSE_DIRT.defaultBlockState());
        camp.put(desk, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        osvaldo = place(Cast.OSVALDO_HOY, camp.stand(1, 1), p.position());
    }

    @Override public BlockPos mark() { return desk; }
    @Override protected boolean isQuiet() { return true; }

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) {
        if (pos.equals(desk)) talk(p, s, osvaldo);
        else if (pos.equals(camp.photo)) SiempreLlegaAntes.say(p, null, "1.photo");
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        osvaldo.triggerAnim("talk_both");
        if (s.note(SiempreLlegaAntes.ROUND) >= Hand.ROUNDS) told(p);
        else if (s.note(SiempreLlegaAntes.ROUND) == 0) SiempreLlegaAntes.say(p, this::open, "4.table");
        else open(p);
    }

    private void open(ServerPlayer p) { if (Plots.of(p) == this && state(p).is(SiempreLlegaAntes.LETTER)) PacketDistributor.sendToPlayer(p, new OpenPlotPagePacket(Plot.CAJA.id())); }

    /** Ha dicho cuál es. Si no lo es, se desdobla y se ve qué era. */
    void point(ServerPlayer p, PlotState s, int which) {
        int round = s.note(SiempreLlegaAntes.ROUND);
        if (round >= Hand.ROUNDS || !p.position().closerThan(mid, REACH)) return;
        boolean right = Hand.right(s.note(Crypt.SEED), round) == which;
        p.playNotifySound(right ? SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT : SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, right ? 0.9F + round * 0.1F : 0.7F);
        if (!right) return;
        s.note(SiempreLlegaAntes.ROUND, ++round);
        NenCapabilityProvider.sync(p);
        if (round >= Hand.ROUNDS) told(p);
    }

    /** Los tres eran planos. Los de las tumbas. */
    private void told(ServerPlayer p) {
        SiempreLlegaAntes.say(p, q -> {
            PlotState s = state(q);
            if (Plots.of(q) != this || !s.is(SiempreLlegaAntes.LETTER)) return;
            SiempreLlegaAntes.go(q, s, SiempreLlegaAntes.HOUSE);
            SiempreLlegaAntes.say(q, null, "4.go#2");
        }, "4.plans#3");
    }

    @Override
    public void clean() {
        camp.clean();
        super.clean();
    }
}
