package com.myhunterxh.plot.nombre;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** El cebo, en un claro, y un seto desde el que mirar. Con oro vienen tres ladrones malísimos; con una espada, su dueño, que no lo es. Y con un libro, se apaga una vela. */
public final class Bait extends Scene {

    private enum Phase { TALKS, WAITS, COMES, SPEAKS, GOES, SNUFFS }

    /** Lo que ya se ha probado: 1, el oro; 2, la espada. */
    public static final String TRIED = "tried";
    private static final int GOLD = 1, SWORD = 2, THIEVES = 3;
    private static final int PAUSE = 30, FLEES = 60, STUCK = 200, DARK = 70;
    private static final double FROM = 16, THERE = 2.2, SCARES = 3.5;

    private final Vec3 back, side;
    private final CastEntity magda;
    private final BlockPos candle;
    private Phase phase = Phase.TALKS;
    private String bait = "";
    private @Nullable CastEntity comes;
    private int turn, timer;

    Bait(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.NOMBRE, level, ElNombre.BAIT);
        Vec3 off = mid.subtract(p.position()).multiply(1, 0, 1);
        back = off.lengthSqr() < 0.5 ? new Vec3(0, 0, 1) : off.normalize();
        side = new Vec3(-back.z, 0, back.x);
        blocks.set(at.below(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        candle = put(ground(side.x * 1.5, side.z * 1.5), lit(true));
        for (int i = -2; i <= 2; i++) for (int y = 0; y < 2; y++) {
            if (i == 2 && y == 1) continue;
            blocks.set(BlockPos.containing(ground(-back.x * 6 + side.x * i, -back.z * 6 + side.z * i)).above(y), Blocks.AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        }
        magda = place(Cast.MAGDA, ground(-back.x * 7.2 + side.x * 0.5, -back.z * 7.2 + side.z * 0.5), mid);
    }

    private BlockPos put(Vec3 where, BlockState what) {
        BlockPos pos = BlockPos.containing(where);
        blocks.set(pos, what);
        return pos;
    }

    private static BlockState lit(boolean on) { return Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, on); }

    @Override
    public String phase() { return phase.name().toLowerCase(Locale.ROOT); }

    public CastEntity magda() { return magda; }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        if (phase != Phase.TALKS || who != magda) {
            ElNombre.hint(p, "4.hush");
            return;
        }
        magda.triggerAnim("talk_both");
        ElNombre.say(p, this::choose, s.note(TRIED) == 0 ? "4.magda" : "4.again");
    }

    private void choose(ServerPlayer p) {
        if (Plots.of(p) == this && phase == Phase.TALKS) ElNombre.ask(p, Cast.MAGDA, "4.choose", this::set, null, ElNombre.option("gold", "4.choose.gold"), ElNombre.option("sword", "4.choose.sword"), ElNombre.option("book", "4.choose.book"));
    }

    /** Lo pone en medio del claro y corre la voz. */
    private void set(ServerPlayer p, String pick) {
        if (Plots.of(p) != this || phase != Phase.TALKS) return;
        bait = pick;
        turn = 0;
        blocks.set(at, switch (pick) {
            case "gold" -> Blocks.GOLD_BLOCK.defaultBlockState();
            case "sword" -> Blocks.ANVIL.defaultBlockState();
            default -> Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.HAS_BOOK, true);
        });
        phase = pick.equals("book") ? Phase.SNUFFS : Phase.WAITS;
        timer = pick.equals("book") ? DARK : PAUSE;
        ElNombre.say(p, null, "4.set." + pick);
    }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        if (StoryDialogue.isPlaying(p)) return;
        switch (phase) {
            case WAITS -> { if (--timer <= 0) come(); }
            case COMES -> walk(p);
            case SPEAKS -> flee();
            case GOES -> { if (--timer <= 0) gone(p, s); }
            case SNUFFS -> { if (--timer <= 0) snuff(p); }
            default -> { }
        }
    }

    // ── Quien viene ───────────────────────────────────────────────────────────

    private void come() {
        boolean gold = bait.equals("gold");
        double a = (turn - 1) * 0.7;
        comes = place(gold ? Cast.LADRON : Cast.DUENO, ground(back.x * FROM * Math.cos(a) + side.x * FROM * Math.sin(a), back.z * FROM * Math.cos(a) + side.z * FROM * Math.sin(a)), mid, turn);
        comes.alone();
        comes.setNoAi(false);
        comes.carry(new ItemStack(gold ? turn == 0 ? Items.BUCKET : turn == 1 ? Items.LEAD : Items.PAPER : Items.WRITTEN_BOOK));
        phase = Phase.COMES;
        timer = STUCK;
    }

    /** Anda hasta el cebo. Si se le asusta antes, se va antes. */
    private void walk(ServerPlayer p) {
        if (comes == null) return;
        if (timer % 10 == 0) comes.getNavigation().moveTo(mid.x, mid.y, mid.z, 0.8);
        if (--timer > 0 && comes.position().subtract(mid).horizontalDistance() > THERE && comes.distanceTo(p) > SCARES) return;
        comes.getNavigation().stop();
        comes.face(mid);
        comes.triggerAnim("talk_left");
        burst(ParticleTypes.CLOUD, comes.position().add(0, 0.3, 0), 8, 0.3, 0.02);
        sound(comes.position(), SoundEvents.ITEM_BREAK, 0.9F);
        phase = Phase.SPEAKS;
        ElNombre.say(p, null, bait.equals("gold") ? "4.gold." + (turn + 1) : "4.sword#2");
    }

    private void flee() {
        phase = Phase.GOES;
        timer = FLEES;
        if (comes == null) return;
        Vec3 away = mid.add(back.scale(FROM + 8));
        comes.hurry(true);
        comes.getNavigation().moveTo(away.x, away.y, away.z, 1.3);
        sound(comes.position(), SoundEvents.VILLAGER_HURT, 1.2F);
    }

    private void gone(ServerPlayer p, PlotState s) {
        if (comes != null) remove(comes);
        comes = null;
        boolean gold = bait.equals("gold");
        if (gold && ++turn < THIEVES) {
            phase = Phase.WAITS;
            timer = PAUSE;
            return;
        }
        s.note(TRIED, s.note(TRIED) | (gold ? GOLD : SWORD));
        blocks.set(at, Blocks.AIR.defaultBlockState());
        phase = Phase.TALKS;
        ElNombre.say(p, this::choose, gold ? "4.gold.end" : "4.sword.end");
    }

    // ── El que era ────────────────────────────────────────────────────────────

    private void snuff(ServerPlayer p) {
        blocks.set(candle, lit(false));
        burst(ParticleTypes.SMOKE, Vec3.atCenterOf(candle), 10, 0.1, 0.01);
        sound(Vec3.atCenterOf(candle), SoundEvents.CANDLE_EXTINGUISH, 0.8F);
        phase = Phase.TALKS;
        Plots.go(p, plot, ElNombre.NIGHT);
        ElNombre.say(p, null, "4.book#2");
    }
}
