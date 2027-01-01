package com.myhunterxh.mentor.meet;

import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.story.StoryChoices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Shizuku no vive en ningún sitio: está en cualquier ruina donde haya un libro abierto. Hay que presentarse tres veces, en tres días, porque para ella siempre es la primera. Lo que
 * se lleva no se pierde por irse a ver a otro.
 */
public final class ShizukuErrand extends Errand {

    public static final int TIMES = 3;
    private static final int HALF = 4;

    ShizukuErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) {
        super(p, level, firm(p, level, want), teacher);
        ruin();
        BlockPos book = at.relative(Direction.WEST, 2);
        blocks.set(book, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.EAST).setValue(LecternBlock.HAS_BOOK, true));
        bring(Vec3.atBottomCenterOf(book.east()), Vec3.atBottomCenterOf(book));
    }

    /** Tres esquinas de lo que fue una sala, cada una caída a su altura. */
    private void ruin() {
        for (Direction side : new Direction[] {Direction.NORTH, Direction.EAST, Direction.SOUTH}) {
            Direction next = side.getClockWise();
            BlockPos corner = at.relative(side, HALF).relative(next, HALF);
            for (int i = 0; i < 4; i++) for (int y = 0; y < 3 - i + (side == Direction.EAST ? 1 : 0); y++) {
                put(corner.relative(next.getOpposite(), i).above(y), y + i);
                if (i > 0) put(corner.relative(side.getOpposite(), i).above(y), y + i + 1);
            }
        }
    }

    private void put(BlockPos pos, int which) {
        blocks.set(pos, (which % 3 == 0 ? Blocks.CRACKED_STONE_BRICKS : which % 3 == 1 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState());
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        if (s.introduced() >= TIMES) s.stranger();
        aim(p, "greet", TIMES);
        progress(p, s.introduced());
        again(p, s);
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) { if (age() % 200 == 0 && hasBeen(p, s)) hint(p, "tomorrow"); }

    /** ¿Se ha presentado ya hoy? */
    private static boolean hasBeen(ServerPlayer p, MeetState s) { return s.introducedOn() == Bonds.today(p); }

    /** Cada vez, lo mismo que la primera. */
    @Override
    protected void again(ServerPlayer p, MeetState s) {
        if (!hasBeen(p, s)) {
            say(p, this::choose, "ask#2");
            return;
        }
        say(p, "again");
        hint(p, "tomorrow");
    }

    private void choose(ServerPlayer p) {
        MeetState s = state(p);
        if (!s.is(teacher) || !s.isAsked() || hasBeen(p, s)) return;
        List<StoryChoices.Option> options = new ArrayList<>();
        options.add(new StoryChoices.Option("name", tr("name", p.getDisplayName()), Component.empty()));
        if (s.have() > 0) options.add(new StoryChoices.Option("before", tr("before"), Component.empty()));
        StoryChoices.ask(p, teacher.id, teacher.display(), tr("who"), options, this::answered, null);
    }

    private void answered(ServerPlayer p, String id) {
        MeetState s = state(p);
        if (!s.is(teacher) || !s.isAsked() || hasBeen(p, s)) return;
        if (id.equals("before")) {
            slip(p);
            say(p, this::choose, "never");
            return;
        }
        s.introduce(Bonds.today(p));
        progress(p, s.introduced());
        if (s.have() >= s.need()) {
            done(p, "done#3");
            return;
        }
        say(p, "bye");
        hint(p, "tomorrow");
    }
}
