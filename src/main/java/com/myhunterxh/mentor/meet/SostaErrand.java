package com.myhunterxh.mentor.meet;

import com.myhunterxh.caldera.Towns;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.site.CalderaPlans;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

/**
 * Sosta está en una celda de la Caldera tomada, y se le habla por el hueco de la reja. Pide que se libere el pueblo entero, no solo su celda. Si ya está libre cuando se le conoce, no hay más
 * que hablar. En campo abierto, una jaula: su reja cede con el aura por delante, como la del túnel.
 */
public final class SostaErrand extends TownErrand {

    private static final String FREE = "free", TELL = "tell";
    /** Lo que mide la jaula por la mitad. */
    private static final int CAGE = 2;

    private final Set<BlockPos> bars = new HashSet<>();

    SostaErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.town(p, level, want, teacher)); }

    private SostaErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable Calderas.Spot town) {
        super(p, level, want, teacher, town, CalderaPlans.CELL);
        if (town == null) cage(!state(p).goal().equals(TELL));
        bring(mid, spot(5, -9, -4, 0, -4));
    }

    private void cage(boolean shut) {
        for (int x = -CAGE; x <= CAGE; x++) for (int z = -CAGE; z <= CAGE; z++) {
            BlockPos pos = at.offset(x, 0, z);
            boolean post = Math.abs(x) == CAGE && Math.abs(z) == CAGE, front = z == -CAGE && !post, wall = Math.abs(x) == CAGE || z == CAGE;
            for (int y = 0; y <= 2; y++) {
                boolean hole = x == 0 && y == 1;
                boolean bar = front && shut && !hole;
                blocks.set(pos.above(y), (post ? Blocks.POLISHED_DEEPSLATE : bar ? Blocks.IRON_BARS : wall ? Blocks.DEEPSLATE_BRICKS : Blocks.AIR).defaultBlockState());
                if (bar) bars.add(pos.above(y));
            }
            blocks.set(pos.above(3), Blocks.DEEPSLATE_TILES.defaultBlockState());
        }
        blocks.set(at.offset(1, 0, 1), Blocks.HAY_BLOCK.defaultBlockState());
        blocks.settle();
    }

    /** En Pacífico nadie la ocupa, así que no hay de quién liberarla. */
    private boolean isFree(MeetState s) {
        return town != null ? level.getDifficulty() == Difficulty.PEACEFUL || Towns.fixed(level, Calderas.Kind.TAKEN) >= Towns.parts(Calderas.Kind.TAKEN) : s.goal().equals(TELL);
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        boolean free = isFree(s);
        aim(p, FREE, 1);
        if (free) {
            progress(p, 1);
            done(p, "already", "done.2", "done.3");
        } else say(p, "ask#3");
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        if (s.goal().equals(TELL)) {
            if (age() % 200 == 0) hint(p, "how.tell");
        } else if (isFree(s)) open(p);
        else if (age() % 200 == 0) hint(p, town != null ? "how" : "how.cage");
    }

    private void open(ServerPlayer p) {
        progress(p, 1);
        aim(p, TELL, 1);
        hint(p, "open");
    }

    /** La reja de la jaula. */
    @Override
    protected void touched(ServerPlayer p, BlockPos pos) {
        MeetState s = state(p);
        if (!bars.contains(pos) || !s.is(teacher) || !s.isAsked()) return;
        if (!isStrong(p)) {
            hint(p, "how.cage");
            sound(Vec3.atCenterOf(pos), SoundEvents.CHAIN_HIT, 0.6F);
            return;
        }
        for (BlockPos each : bars) {
            blocks.set(each, Blocks.AIR.defaultBlockState());
            burst(ParticleTypes.CRIT, Vec3.atCenterOf(each), 6, 0.3, 0.2);
        }
        bars.clear();
        sound(Vec3.atCenterOf(pos), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 0.6F);
        open(p);
    }

    @Override
    protected void again(ServerPlayer p, MeetState s) {
        if (!s.goal().equals(TELL)) {
            say(p, "again");
            return;
        }
        progress(p, 1);
        done(p, "done#3");
    }

    /** Para las pruebas: un barrote de la jaula, o null si ya está abierta. */
    public @Nullable BlockPos bar() { return bars.stream().min(Comparator.comparingDouble(b -> b.distSqr(at))).orElse(null); }
}
