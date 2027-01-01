package com.myhunterxh.plot.cartel;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.bounty.Poster;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.core.Direction;

/** El fuego de Vispen: lo que se sabe de alguien sin preguntarle, y el primer cartel. */
final class VesnaFire extends Scene {

    VesnaFire(ServerPlayer p, ServerLevel level) {
        super(p, Plot.CARTEL, level, CartelEnBlanco.FIRE);
        blocks.set(at, Blocks.CAMPFIRE.defaultBlockState());
        blocks.set(at.east(2), Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
        blocks.set(at.west(2), Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
        place(Cast.VESNA, ground(0, -1.9), mid).setPosture(Posture.SIT);
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        who.triggerAnim("talk_right");
        // Uno a la vez: el suyo no se mezcla con otro.
        if (Bounties.of(NenCapabilityProvider.get(p)).isOpen()) Plots.say(p, plot, null, "1.busy");
        else Plots.say(p, plot, q -> {
            if (Plots.of(q) != this || Bounties.of(NenCapabilityProvider.get(q)).isOpen()) return;
            Plots.stay(q, plot, CartelEnBlanco.LESSON);
            Bounties.begin(q, Poster.LESSON, s.isClose());
        }, "1.fire#4");
    }
}
