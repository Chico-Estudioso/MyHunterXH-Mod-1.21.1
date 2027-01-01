package com.myhunterxh.plot.nombre;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

/**
 * Tu escondite, con cuatro ventanas y el libro en medio. Esta noche la guardia eres tú: se apaga una vela, suena un pestillo y hay que llegar antes de que se
 * abra. Se llegue o no, acaba igual: las cuatro cerradas, el libro en otra parte y un guante encima de tu firma.
 */
public final class FourWindows extends Job {

    private enum Phase { WAITS, RESTS, DARK, LATCH, GLOVE }

    public static final int WINDOWS = 4;
    private static final int HALF = 5, REST = 50;
    /** Lo cerca que hay que estar para llegar a tiempo. */
    private static final double REACH = 2.3;
    /** El hilo que se ve con el Gyo: el de nadie, ni frío ni caliente. */
    private static final int THREAD = 0xC9B8FF;
    private static final int[][] SIDES = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
    /** Por dónde anda la taza. */
    private static final int[][] SHELVES = {{1, -1}, {-1, 1}, {1, 1}, {-1, -1}};

    private final int first, step;
    private final BlockPos table;
    private Phase phase = Phase.WAITS;
    private int turn, timer, caught;

    FourWindows(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, level, ElNombre.NIGHT);
        first = random.nextInt(WINDOWS);
        step = random.nextBoolean() ? 1 : 3; // impar: pasa por las cuatro
        box(HALF, HALF, 3, Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.OAK_LOG, Blocks.SPRUCE_PLANKS);
        // La puerta, a un lado: en medio de cada pared va una ventana.
        for (int y = 0; y < 2; y++) {
            put(0, y, HALF, Blocks.SPRUCE_PLANKS);
            put(3, y, HALF, Blocks.AIR);
        }
        for (int i = 0; i < WINDOWS; i++) {
            put(SIDES[i][0] * HALF, 1, SIDES[i][1] * HALF, Blocks.GLASS);
            put(SIDES[i][0] * (HALF - 1), 0, SIDES[i][1] * (HALF - 1), Blocks.BARREL);
            blocks.set(candle(i), lit(true));
        }
        porch(3, HALF);
        put(0, 2, 0, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        table = at;
        blocks.set(table, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, front).setValue(LecternBlock.HAS_BOOK, true));
        cup(0);
    }

    private static BlockState lit(boolean on) { return Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, on); }

    private BlockPos candle(int i) { return spot(SIDES[i][0] * (HALF - 1), 1, SIDES[i][1] * (HALF - 1)); }
    /** La ventana que toca. */
    private int now() { return (first + turn * step) % WINDOWS; }

    private void cup(int where) {
        for (int i = 0; i < SHELVES.length; i++) {
            put(SHELVES[i][0] * (HALF - 1), 0, SHELVES[i][1] * (HALF - 1), Blocks.BOOKSHELF);
            put(SHELVES[i][0] * (HALF - 1), 1, SHELVES[i][1] * (HALF - 1), i == where ? Blocks.FLOWER_POT : Blocks.AIR);
        }
    }

    @Override public String phase() { return phase.name().toLowerCase(Locale.ROOT); }
    @Override public BlockPos mark() { return table; }
    @Override protected int street() { return HALF; }
    /** No hay de quién esconderse. */
    @Override protected boolean isWatching() { return false; }
    @Override protected boolean isQuiet() { return !isLeaving(); }
    @Override protected void caught(ServerPlayer p, PlotState s) { }
    @Override protected void talk(ServerPlayer p, PlotState s, CastEntity who) { }

    /** Dónde hay que ponerse ahora. Para las pruebas. */
    public Vec3 post() { return stand(SIDES[now()][0] * (HALF - 2), SIDES[now()][1] * (HALF - 2)); }
    public int caught() { return caught; }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        super.tick(p, s);
        if (StoryDialogue.isPlaying(p)) return;
        if (phase == Phase.GLOVE) {
            if (age % 40 == 0) ElNombre.hint(p, "4.table");
            return;
        }
        boolean in = isIn(p, HALF, HALF);
        if (phase == Phase.WAITS) {
            if (!in) {
                if (age % 40 == 0) ElNombre.hint(p, "4.enter");
                return;
            }
            phase = Phase.RESTS;
            timer = REST;
            ElNombre.say(p, null, "4.night");
            return;
        }
        if (!in && phase == Phase.RESTS) { // a quien sale, se le espera
            if (age % 40 == 0) ElNombre.hint(p, "4.enter");
            return;
        }
        Vec3 window = Vec3.atCenterOf(candle(now()));
        // Con el Gyo se ve por dónde viene, antes que nada.
        if (sees(p) && age % 3 == 0) {
            Vec3 from = Vec3.atBottomCenterOf(table).add(0, 0.15, 0), to = window.multiply(1, 0, 1).add(0, from.y, 0);
            for (int i = 2; i <= 10; i++) {
                Vec3 at = from.lerp(to, i / 10.0);
                level.sendParticles(p, Dust.of(THREAD, 0.7F), true, at.x, at.y, at.z, 1, 0.04, 0.02, 0.04, 0);
            }
        }
        timer--;
        switch (phase) {
            case RESTS -> {
                if (timer > 0) return;
                phase = Phase.DARK;
                timer = NenConfig.COMMON.nombreWindow.get();
                blocks.set(candle(now()), lit(false));
                burst(ParticleTypes.SMOKE, window, 8, 0.08, 0.01);
                sound(window, SoundEvents.CANDLE_EXTINGUISH, 0.8F);
            }
            case DARK -> {
                if (timer > 0) return;
                phase = Phase.LATCH;
                timer = NenConfig.COMMON.nombreLatch.get();
                sound(window, SoundEvents.IRON_TRAPDOOR_OPEN, 1.7F);
                ElNombre.hint(p, "4.latch");
            }
            case LATCH -> {
                if (timer % 12 == 0) sound(window, SoundEvents.CHAIN_STEP, 1.5F);
                if (p.position().subtract(window).horizontalDistance() < REACH) closed(p, window, true);
                else if (timer <= 0) closed(p, window, false);
            }
            default -> { }
        }
    }

    /** {@code there}: ha llegado. Una mano en el marco, y se va. Si no, algo ha cambiado de sitio. */
    private void closed(ServerPlayer p, Vec3 window, boolean there) {
        if (there) {
            caught++;
            level.sendParticles(p, ParticleTypes.SQUID_INK, true, window.x + (window.x - mid.x) * 0.2, window.y + 0.2, window.z + (window.z - mid.z) * 0.2, 8, 0.15, 0.1, 0.15, 0.01);
            sound(window, SoundEvents.WOODEN_TRAPDOOR_CLOSE, 1.3F);
        } else {
            cup((turn + 1) % SHELVES.length);
            sound(mid, SoundEvents.DECORATED_POT_PLACE, 1.2F);
        }
        ElNombre.hint(p, there ? "4.almost" : "4.moved." + (1 + turn % 2));
        if (++turn < WINDOWS) {
            phase = Phase.RESTS;
            timer = REST;
            return;
        }
        // A la cuarta, las cuatro siguen cerradas. El libro no está.
        phase = Phase.GLOVE;
        blocks.set(table, Blocks.CHISELED_BOOKSHELF.defaultBlockState());
        paint(p, table);
        sound(mid, SoundEvents.ALLAY_THROW, 0.7F);
        ElNombre.say(p, null, "4.gone");
    }

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) {
        if (phase != Phase.GLOVE || !pos.equals(table) || !s.is(ElNombre.NIGHT)) return;
        sound(Vec3.atCenterOf(table), SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1);
        Plots.rest(p, plot);
        ElNombre.say(p, null, "4.glove#2", caught == WINDOWS ? "4.glove.all" : caught == 0 ? "4.glove.none" : "4.glove.some");
        NenCapabilityProvider.sync(p);
    }
}
