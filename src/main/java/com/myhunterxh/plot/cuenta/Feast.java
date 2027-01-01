package com.myhunterxh.plot.cuenta;

import com.myhunterxh.clinic.Pulse;
import com.myhunterxh.clinic.Tent;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Un pueblo que anoche estaba en cama y hoy ha sacado las mesas. Nadie se acuerda de quién ha sido. Cuatro laten igual, y uno no: a ese no le tocó nadie, y lo vio todo. */
public final class Feast extends Scene {

    static final List<Cast> PEOPLE = List.of(Cast.CELIA, Cast.BARTOLO, Cast.PURA, Cast.RITA, Cast.EUSEBIO);
    /** Dónde está cada cual: de lado y hacia fuera. */
    private static final double[][] SPOTS = {{-2, -1}, {0.2, -1}, {2.2, -1}, {-4, 1}, {4, 1}};
    private static final int HALF = 5, TABLE = 3;

    private final Direction front;

    Feast(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.CUENTA, level, LaMismaCuenta.VILLAGE);
        front = Tent.facing(mid, p.position());
        for (int side = -HALF; side <= HALF; side++) for (int out = -3; out <= 3; out++) {
            set(side, -1, out, Math.floorMod(side * 7 + out * 3, 5) == 0 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK);
            for (int up = 0; up < 4; up++) set(side, up, out, Blocks.AIR);
        }
        for (int side = -TABLE; side <= TABLE; side++) put(side, 0, 0, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
        set(-3, 1, 0, Blocks.CAKE);
        set(-1, 1, 0, Blocks.POTTED_POPPY);
        set(1, 1, 0, Blocks.CANDLE_CAKE);
        set(3, 1, 0, Blocks.MELON);
        // Los farolillos, de palo a palo.
        for (int end : new int[] {-HALF, HALF}) for (int up = 0; up < 4; up++) set(end, up, 0, Blocks.SPRUCE_FENCE);
        for (int side = -HALF + 1; side < HALF; side++) {
            set(side, 3, 0, Blocks.SPRUCE_FENCE);
            if (side % 2 == 0) put(side, 2, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        }
        set(-HALF, 0, -2, Blocks.BARREL);
        set(HALF, 0, -2, Blocks.HAY_BLOCK);
        set(HALF, 1, -2, Blocks.JUKEBOX);
        blocks.settle();
        for (int i = 0; i < PEOPLE.size(); i++) place(PEOPLE.get(i), stand(SPOTS[i]), p.position());
    }

    static Pulse pulse(int who) { return PEOPLE.get(Math.floorMod(who, PEOPLE.size())) == Cast.EUSEBIO ? Pulse.CALM : Pulse.HIS; }

    private BlockPos pos(int side, int up, int out) { return at.relative(front, out).relative(front.getClockWise(), side).above(up); }
    private Vec3 stand(double[] spot) { return mid.add(Vec3.atLowerCornerOf(front.getClockWise().getNormal()).scale(spot[0])).add(Vec3.atLowerCornerOf(front.getNormal()).scale(spot[1])); }
    private void set(int side, int up, int out, Block what) { put(side, up, out, what.defaultBlockState()); }
    private void put(int side, int up, int out, BlockState what) { blocks.set(pos(side, up, out), what); }

    @Override protected boolean isQuiet() { return true; }

    @Override
    protected void tick(ServerPlayer p, PlotState s) { if (p.tickCount % 30 == 0) burst(ParticleTypes.NOTE, Vec3.atCenterOf(pos(HALF, 2, -2)), 1, 0.2, 1); }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        int i = PEOPLE.indexOf(who.cast());
        who.face(p.position());
        who.triggerAnim("talk_both");
        if (LaMismaCuenta.meets(s, i)) LaMismaCuenta.open(p, LaMismaCuenta.PULSE + i);
        else LaMismaCuenta.say(p, q -> { if (Plots.of(q) == this) LaMismaCuenta.open(q, LaMismaCuenta.PULSE + i); }, "2.face." + who.cast().id());
    }

    /** Dice que es ese el que no late como los demás. Hay que haberle tomado el pulso. */
    void point(ServerPlayer p, PlotState s, int who) {
        if (who < 0 || who >= PEOPLE.size() || !LaMismaCuenta.isFelt(s, who)) return;
        if (pulse(who) == Pulse.HIS) {
            LaMismaCuenta.say(p, null, "2.same");
            return;
        }
        LaMismaCuenta.say(p, q -> {
            if (Plots.of(q) != this || !state(q).is(LaMismaCuenta.VILLAGE)) return;
            state(q).note(LaMismaCuenta.HIS, 1);
            LaMismaCuenta.rest(q);
        }, "2.saw#3", "2.leorio", "2.fingers");
    }
}
