package com.myhunterxh.plot.fase;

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
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** El archivo del Examen: Odile, sus estanterías y una foto con siete caras. Lo que se juega va en su pantalla, y se guarda ficha a ficha. */
public final class Archive extends Scene {

    /** Cuántas fichas están ya en su sitio. */
    public static final String FILED = "filed";

    private final Direction front;
    private final BlockPos desk;
    private final CastEntity odile;

    Archive(ServerPlayer p, ServerLevel level) {
        super(p, Plot.FASE, level, LaFaseQueQuitaron.ARCHIVE);
        Vec3 to = p.position().subtract(mid);
        front = Direction.getNearest(to.x, 0, to.z);
        for (int x = -4; x <= 4; x++) for (int z = -3; z <= 2; z++) {
            blocks.set(spot(x, -1, z), Blocks.SPRUCE_PLANKS.defaultBlockState());
            for (int y = 0; y < 3; y++) blocks.set(spot(x, y, z), wall(x, y, z));
            blocks.set(spot(x, 3, z), Blocks.DARK_OAK_SLAB.defaultBlockState());
        }
        for (int x : new int[] {-2, 2}) blocks.set(spot(x, 2, 0), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        desk = spot(0, 0, 1);
        blocks.settle();
        odile = place(Cast.ODILE, Vec3.atBottomCenterOf(spot(0, 0, 0)), p.position());
    }

    private BlockPos spot(int side, int up, int out) { return at.relative(front, out).relative(front.getClockWise(), side).above(up); }

    private net.minecraft.world.level.block.state.BlockState wall(int x, int y, int z) {
        boolean corner = Math.abs(x) == 4 && (z == -3 || z == 2);
        if (corner) return Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
        if (z == -3 || Math.abs(x) == 4 && z < 2) return (y == 2 && (x + z) % 3 == 0 ? Blocks.CHISELED_BOOKSHELF : Blocks.BOOKSHELF).defaultBlockState();
        if (y > 0 || z != 1 || Math.abs(x) > 2) return Blocks.AIR.defaultBlockState();
        return x == 0 ? Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, front.getOpposite()) : Blocks.SPRUCE_PLANKS.defaultBlockState();
    }

    @Override
    public BlockPos mark() { return desk; }

    // ── La foto ───────────────────────────────────────────────────────────────

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) { if (pos.equals(desk)) talk(p, s, odile); }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        odile.triggerAnim("talk_both");
        if (s.note(FILED) == 0) LaFaseQueQuitaron.say(p, Archive::open, "3.odile#3");
        else open(p);
    }

    private static void open(ServerPlayer p) { if (LaFaseQueQuitaron.state(p).is(LaFaseQueQuitaron.ARCHIVE)) PacketDistributor.sendToPlayer(p, new OpenPlotPagePacket(Plot.FASE.id())); }

    /** Ha puesto la ficha que tocaba en esa cara. */
    void point(ServerPlayer p, PlotState s, String face) {
        int filed = s.note(FILED);
        if (filed >= Face.FILES.size() || !p.position().closerThan(mid, 12)) return;
        if (!Face.FILES.get(filed).id().equals(face)) { // no cuesta más que una mirada
            sound(odile.position(), SoundEvents.VILLAGER_NO, 1.2F);
            return;
        }
        s.note(FILED, ++filed);
        p.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, 0.9F + filed * 0.05F);
        NenCapabilityProvider.sync(p);
        if (filed < Face.FILES.size()) return;
        Plots.rest(p, plot);
        LaFaseQueQuitaron.say(p, null, "3.done#5");
    }
}
