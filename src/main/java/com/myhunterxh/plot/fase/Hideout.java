package com.myhunterxh.plot.fase;

import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Scene;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Donde esperó el 201 a alguien. Hay cuatro sitios desde los que se ve todo, y solo en uno estuvo él: cuál, se saca de lo que cuenta quien perdió la Tarjeta. Al
 * ponerse ahí con el Gyo, se ve lo que vio.
 */
public final class Hideout extends Scene {

    /** Lo que hay que quedarse, lo cerca que hay que estar, y a cuánto se empieza a ver la huella. */
    private static final int STAYS = 20;
    private static final double ON = 1.5, SEEN = 6;
    private static final int PALE = 0xD8E4FF;
    private static final Block[] ROCK = {Blocks.STONE, Blocks.ANDESITE, Blocks.MOSSY_COBBLESTONE, Blocks.COBBLESTONE};
    private static final Block[] FLOWERS = {Blocks.POPPY, Blocks.DANDELION, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.AZURE_BLUET};

    private final String beat;
    private final CastEntity victim;
    private final List<Vec3> spots = new ArrayList<>();
    private int right, on;
    private @Nullable CastEntity echo;

    Hideout(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.FASE, level, s.beat());
        beat = s.beat();
        for (int[] mark : new int[][] {{1, 1}, {-1, 2}, {2, -1}}) blocks.set(BlockPos.containing(ground(mark[0], mark[1])).below(), Blocks.COARSE_DIRT.defaultBlockState());
        victim = switch (beat) {
            case LaFaseQueQuitaron.RUTH -> stream(p);
            case LaFaseQueQuitaron.KASIMIR -> crag(p);
            default -> stones(p);
        };
    }

    private static String told(String beat) { return "told_" + beat; }

    static void forget(PlotState s) { for (String beat : List.of(LaFaseQueQuitaron.RUTH, LaFaseQueQuitaron.KASIMIR, LaFaseQueQuitaron.LIA)) s.note(told(beat), 0); }

    public List<Vec3> spots() { return List.copyOf(spots); }
    public int right() { return right; }

    @Override
    public String phase() { return echo != null ? "echo" : "search"; }

    // ── Los tres sitios ───────────────────────────────────────────────────────

    /** Un arroyo y cuatro matas, una a cada viento. Le dio el sol en la cara al atardecer. */
    private CastEntity stream(ServerPlayer p) {
        for (int z = -4; z <= 4; z++) blocks.set(BlockPos.containing(ground(2 + (z > 1 ? 1 : 0), z)).below(), Blocks.WATER.defaultBlockState());
        for (Direction d : Direction.Plane.HORIZONTAL) {
            Vec3 spot = ground(d.getStepX() * 11, d.getStepZ() * 11);
            BlockPos b = BlockPos.containing(spot);
            Direction side = d.getClockWise();
            for (int y = 0; y < 2; y++) {
                for (int i = -1; i <= 1; i++) leaf(b.relative(d).relative(side, i).above(y));
                for (int i : new int[] {-1, 1}) if (y == 0 || i > 0) leaf(b.relative(side, i).above(y));
            }
            if (d == Direction.WEST) right = spots.size();
            spots.add(spot);
        }
        CastEntity ruth = place(Cast.RUTH, ground(-1.4, 0), p.position());
        ruth.setPosture(Posture.SIT);
        return ruth;
    }

    private void leaf(BlockPos pos) { blocks.set(pos, Blocks.AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true)); }

    /** Cuatro peñas. En una, un nido. */
    private CastEntity crag(ServerPlayer p) {
        right = Math.floorMod(at.getX() * 31 + at.getZ(), 4);
        for (int i = 0; i < 4; i++) {
            int sx = i % 2 == 0 ? -1 : 1, sz = i < 2 ? -1 : 1;
            BlockPos b = BlockPos.containing(ground(sx * 8, sz * 8));
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = -1; y < 3; y++) if (y < 2 || x == 0 || z == 0) blocks.set(b.offset(x, y, z), rock(x + y * 3 + z * 5 + i));
            blocks.set(b.offset(-sx * 2, 0, 0), rock(i));
            blocks.set(b.offset(-sx * 2, 1, 0), rock(i + 1));
            blocks.set(b.offset(-sx * 3, 0, 0), rock(i + 2));
            for (int y = 3; y < 5; y++) blocks.set(b.above(y), Blocks.AIR.defaultBlockState());
            if (i == right) {
                blocks.set(b.offset(0, 3, sz), Blocks.HAY_BLOCK.defaultBlockState());
                blocks.set(b.offset(0, 4, sz), Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, 3));
            }
            spots.add(Vec3.atBottomCenterOf(b.above(3)));
        }
        CastEntity kasimir = place(Cast.KASIMIR, mid, p.position());
        kasimir.setPosture(Posture.SIT);
        return kasimir;
    }

    private static net.minecraft.world.level.block.state.BlockState rock(int i) { return ROCK[Math.floorMod(i, ROCK.length)].defaultBlockState(); }

    /** Piedras, con alguien detrás de una, y cuatro corros de flores. En uno faltan. */
    private CastEntity stones(ServerPlayer p) {
        right = Math.floorMod(at.getX() * 17 + at.getZ(), 4);
        int hides = Math.floorMod(at.getX() + at.getZ() * 13, 4);
        Vec3 behind = mid;
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 4 + i * Math.PI / 2;
            Vec3 where = ground(Math.cos(a) * 5, Math.sin(a) * 5);
            BlockPos b = BlockPos.containing(where);
            for (int x = 0; x < 2; x++) for (int z = 0; z < 2; z++) for (int y = -1; y < 2; y++) if (y < 1 || x + z < 2) blocks.set(b.offset(x, y, z), rock(x + y + z * 3 + i));
            if (i == hides) behind = Happening.ground(level, where.add(Math.cos(a) * 2.4, 0, Math.sin(a) * 2.4));
        }
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int i = spots.size();
            Vec3 spot = ground(d.getStepX() * 10, d.getStepZ() * 10);
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) + Math.abs(z) > 3) continue;
                BlockPos b = BlockPos.containing(Happening.ground(level, spot.add(x, 0, z)));
                boolean bare = i == right && Math.abs(x) + Math.abs(z) < 2;
                blocks.set(b.below(), (bare ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK).defaultBlockState());
                if (!bare) blocks.set(b, FLOWERS[Math.floorMod(x * 3 + z * 7 + i, FLOWERS.length)].defaultBlockState());
            }
            spots.add(spot);
        }
        CastEntity lia = place(Cast.LIA, behind, mid);
        lia.setPosture(Posture.KNEEL);
        return lia;
    }

    // ── Buscarlo ──────────────────────────────────────────────────────────────

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        if (echo != null) return;
        boolean told = s.note(told(beat)) > 0;
        if (!told) {
            // A Lía hay que encontrarla: respira.
            if (beat.equals(LaFaseQueQuitaron.LIA) && p.tickCount % 70 == 0) {
                sound(victim.position(), SoundEvents.PLAYER_BREATH, 1.2F);
                if (sees(p)) burst(Dust.of(PALE, 1), victim.position().add(0, 1, 0), 10, 0.3, 0);
            }
        } else if (sees(p) && p.tickCount % 4 == 0 && p.position().closerThan(spots.get(right), SEEN)) print();
        int here = -1;
        for (int i = 0; i < spots.size(); i++) {
            Vec3 off = p.position().subtract(spots.get(i));
            if (off.horizontalDistance() < ON && Math.abs(off.y) < 1.4) here = i;
        }
        if (here < 0) {
            on = 0;
            return;
        }
        boolean looks = canSee(p) ? sees(p) : p.isShiftKeyDown();
        if (told && here == right && looks) {
            if (++on >= STAYS) show(p);
        } else if (p.tickCount % 5 == 0) LaFaseQueQuitaron.hint(p, !told ? "2.first" : here != right ? "2.wrong" : canSee(p) ? "2.gyo" : "2.crouch");
    }

    /** La huella de quien estuvo tres días ahí sin moverse: dos pies y lo que dejó el aura. */
    private void print() {
        Vec3 spot = spots.get(right);
        for (int side : new int[] {-1, 1}) burst(Dust.of(PALE, 0.9F), spot.add(side * 0.18, 0.08, 0), 3, 0.05, 0);
        burst(Dust.of(PALE, 0.7F), spot.add(0, 0.9, 0), 2, 0.25, 0);
    }

    /** Lo que vio él: llega, pide la Tarjeta por favor y se va. */
    private void show(ServerPlayer p) {
        Vec3 to = victim.position(), side = spots.get(right).subtract(to).multiply(1, 0, 1).normalize();
        echo = place(Cast.NADIR, Happening.ground(level, to.add(side.scale(1.9))), to);
        victim.setPosture(Posture.NONE);
        victim.face(echo.position());
        victim.triggerAnim("attack");
        burst(ParticleTypes.END_ROD, echo.position().add(0, 1, 0), 16, 0.3, 0.02);
        sound(echo.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 0.6F);
        LaFaseQueQuitaron.say(p, q -> {
            fadeEcho();
            LaFaseQueQuitaron.seen(q, beat);
        }, "2." + beat + ".echo#2");
    }

    private void fadeEcho() {
        if (echo == null) return;
        burst(ParticleTypes.END_ROD, echo.position().add(0, 1, 0), 16, 0.3, 0.02);
        remove(echo);
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        if (who != victim || echo != null) return;
        victim.triggerAnim("talk_left");
        if (s.note(told(beat)) > 0) {
            LaFaseQueQuitaron.say(p, null, "2." + beat + ".clue");
            return;
        }
        LaFaseQueQuitaron.say(p, q -> {
            LaFaseQueQuitaron.state(q).note(told(beat), 1);
            NenCapabilityProvider.sync(q);
        }, "2." + beat + (beat.equals(LaFaseQueQuitaron.LIA) ? "#3" : "#2"), "2." + beat + ".clue"); // Lía dice una frase más, la de la silla
    }
}
