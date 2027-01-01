package com.myhunterxh.plot.voz;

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
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** La casa de Elvira, con la mesa puesta para dos. El mapa va en su pantalla, y se guarda trozo a trozo. */
public final class TwoPlates extends Scene {

    /** Los trozos que ya están, y las veces que se ha fallado el de ahora. */
    public static final String DRAWN = "drawn", MISSES = "misses";
    /** Lo que tarda en volver a poner el plato. */
    private static final int BACK = 70;
    private static final BlockState PLATE = Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE.defaultBlockState();

    private final Direction front;
    private final BlockPos desk, second;
    private final CastEntity elvira;
    private int lifted;

    TwoPlates(ServerPlayer p, ServerLevel level) {
        super(p, Plot.VOZ, level, LaVoz.ROOM, LaVoz.PLATE);
        Vec3 to = p.position().subtract(mid);
        front = Direction.getNearest(to.x, 0, to.z);
        for (int x = -4; x <= 4; x++) for (int z = -3; z <= 3; z++) {
            blocks.set(spot(x, -1, z), Blocks.OAK_PLANKS.defaultBlockState());
            for (int y = 0; y < 3; y++) blocks.set(spot(x, y, z), wall(x, y, z));
            blocks.set(spot(x, 3, z), Blocks.SPRUCE_SLAB.defaultBlockState());
        }
        for (int x : new int[] {-2, 2}) blocks.set(spot(x, 2, 0), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        for (int x = -1; x <= 1; x++) blocks.set(spot(x, 0, -1), Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
        blocks.set(spot(-1, 1, -1), PLATE);
        second = spot(1, 1, -1);
        blocks.set(second, PLATE);
        blocks.set(spot(0, 1, -1), Blocks.WHITE_CANDLE.defaultBlockState());
        blocks.set(spot(-2, 0, -1), chair(front.getClockWise().getOpposite()));
        blocks.set(spot(2, 0, -1), chair(front.getClockWise()));
        desk = spot(-3, 0, 1);
        blocks.set(desk, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        blocks.set(spot(3, 0, 1), Blocks.POTTED_CORNFLOWER.defaultBlockState());
        blocks.settle();
        elvira = place(Cast.ELVIRA, Vec3.atBottomCenterOf(spot(0, 0, 1)), p.position());
    }

    private BlockPos spot(int side, int up, int out) { return at.relative(front, out).relative(front.getClockWise(), side).above(up); }

    /** Una silla con el respaldo hacia ahí. */
    private static BlockState chair(Direction back) { return Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, back); }

    private static BlockState wall(int x, int y, int z) {
        boolean side = Math.abs(x) == 4, end = Math.abs(z) == 3;
        if (side && end) return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
        if (z == 3 && Math.abs(x) < 3 || !side && !end) return Blocks.AIR.defaultBlockState(); // abierta por delante: espera a alguien
        if (y == 1 && (side ? z == 0 : Math.abs(x) == 2)) return Blocks.GLASS.defaultBlockState();
        return (y == 0 ? Blocks.COBBLESTONE : Blocks.WHITE_TERRACOTTA).defaultBlockState();
    }

    @Override
    public BlockPos mark() { return desk; }

    // ── El mapa ───────────────────────────────────────────────────────────────

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) { if (pos.equals(desk)) talk(p, s, elvira); }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        elvira.triggerAnim("talk_both");
        if (s.is(LaVoz.PLATE)) paid(p);
        else if (s.note(DRAWN) == 0) LaVoz.say(p, TwoPlates::open, "3.elvira#4");
        else open(p);
    }

    private static void open(ServerPlayer p) { if (LaVoz.state(p).is(LaVoz.ROOM)) PacketDistributor.sendToPlayer(p, new OpenPlotPagePacket(Plot.VOZ.id())); }

    /** Ha dicho en qué hueco cabe. Fallar solo cuesta otra pista. */
    void point(ServerPlayer p, PlotState s, int hole) {
        int drawn = s.note(DRAWN);
        if (drawn >= MapSheet.CALLS || !p.position().closerThan(mid, 12)) return;
        if (new MapSheet(s.note(LaVoz.SEED)).asked(drawn) != hole) {
            s.note(MISSES, s.note(MISSES) + 1);
            NenCapabilityProvider.sync(p);
            return;
        }
        s.note(DRAWN, ++drawn);
        s.note(MISSES, 0);
        p.playNotifySound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1, 0.9F + drawn * 0.08F);
        NenCapabilityProvider.sync(p);
        if (drawn < MapSheet.CALLS) return;
        Plots.stay(p, plot, LaVoz.PLATE);
        LaVoz.say(p, this::ask, "3.done", "3.paid#2");
    }

    // ── El plato ──────────────────────────────────────────────────────────────

    private void paid(ServerPlayer p) { LaVoz.say(p, this::ask, "3.paid.2"); }

    private void ask(ServerPlayer p) {
        if (Plots.of(p) == this && LaVoz.state(p).is(LaVoz.PLATE)) LaVoz.ask(p, Cast.ELVIRA, "3.ask", this::answered, null, LaVoz.option("tell", "3.ask.tell"), LaVoz.option("quiet", "3.ask.quiet"));
    }

    private void answered(ServerPlayer p, String pick) {
        if (Plots.of(p) != this || !LaVoz.state(p).is(LaVoz.PLATE)) return;
        if (pick.equals("tell")) {
            blocks.set(second, Blocks.AIR.defaultBlockState());
            sound(Vec3.atCenterOf(second), SoundEvents.DECORATED_POT_HIT, 1.2F);
            lifted = BACK;
        }
        elvira.triggerAnim("talk_left");
        Plots.rest(p, plot);
        LaVoz.say(p, null, pick.equals("tell") ? "3.tell#2" : "3.quiet", "3.hugo#3");
    }

    /** Lo mira y lo vuelve a poner. */
    @Override
    public boolean fades() {
        if (lifted > 0 && --lifted == 0) {
            blocks.set(second, PLATE);
            sound(Vec3.atCenterOf(second), SoundEvents.DECORATED_POT_PLACE, 1.2F);
        }
        return super.fades();
    }
}
