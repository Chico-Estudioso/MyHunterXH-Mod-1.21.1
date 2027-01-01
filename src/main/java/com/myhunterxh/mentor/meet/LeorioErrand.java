package com.myhunterxh.mentor.meet;

import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryChoices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Leorio, en una tienda con cola. Los números se le han caído y no sirven: hay que preguntar a los cuatro y decirle quién lleva más rato. Todos dicen la verdad, y con lo que
 * dicen solo puede ser una persona.
 */
public final class LeorioErrand extends Errand {

    /** Quienes esperan, sin nombre: solo el número que llevan. */
    private static final List<Cast> FACES = List.of(Cast.GENARO, Cast.TOMASA, Cast.CELIA, Cast.BARTOLO);
    public static final int QUEUE = FACES.size();
    private static final int ASKING = 0x9FB4C8;
    /** Con tantos fallos, quien lleva más rato lo dice sin más. */
    private static final int PLAIN = 2;

    LeorioErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) {
        super(p, level, firm(p, level, want), teacher);
        tent();
        bring(Vec3.atBottomCenterOf(at), mid.add(0, 0, 6));
        for (int i = 0; i < QUEUE; i++) {
            Vec3 seat = ground(i * 1.6 - 2.4, 4.5);
            blocks.set(BlockPos.containing(seat), Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
            CastEntity who = place(FACES.get(i), BlockPos.containing(seat).getBottomCenter().add(0, 0.5, -0.1), mid);
            who.setPosture(AbstractNenNpc.Posture.SIT);
            who.setCustomName(name(state(p), i));
        }
    }

    /** Lona blanca y una camilla, abierta por delante. */
    private void tent() {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            BlockPos pos = at.offset(x, 0, z);
            boolean wall = Math.abs(x) == 2 || z == -2, post = Math.abs(x) == 2 && Math.abs(z) == 2;
            for (int y = 0; y <= 2; y++) blocks.set(pos.above(y), (post ? Blocks.SPRUCE_FENCE : wall ? x == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL : Blocks.AIR).defaultBlockState());
            blocks.set(pos.above(3), (x == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL).defaultBlockState());
            blocks.set(pos.below(), Blocks.SPRUCE_PLANKS.defaultBlockState());
        }
        blocks.set(at.offset(0, 2, 0), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        blocks.set(at.offset(-1, 0, -1), Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.EAST).setValue(BedBlock.PART, BedPart.FOOT));
        blocks.set(at.offset(0, 0, -1), Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.EAST).setValue(BedBlock.PART, BedPart.HEAD));
        blocks.set(at.offset(1, 0, -1), Blocks.BREWING_STAND.defaultBlockState());
        blocks.settle();
    }

    // ── La cola ───────────────────────────────────────────────────────────────

    /** Por orden de llegada: el primero es quien lleva más rato. Sale del número de la partida, así que al volver es el mismo. */
    public static List<Integer> order(long seed) {
        RandomSource r = RandomSource.create(seed);
        List<Integer> left = new ArrayList<>(List.of(0, 1, 2, 3)), out = new ArrayList<>();
        while (!left.isEmpty()) out.add(left.remove(r.nextInt(left.size())));
        return out;
    }

    /** El número que lleva cada uno: no dice nada, y nunca se repite. */
    public static int number(long seed, int who) { return 11 + (int) Math.floorMod(seed >>> 8, 7L) + (who * 3 + (int) Math.floorMod(seed, 4L)) % 4 * 13; }

    private static Component name(MeetState s, int who) { return Meetings.tr("leorio.patient", number(s.seed(), who)); }

    private Component clue(MeetState s, int who) {
        List<Integer> order = order(s.seed());
        int place = order.indexOf(who);
        return switch (place) {
            case 0 -> s.tries() >= PLAIN ? tr("clue.plain") : tr("clue.first", number(s.seed(), order.get(2)));
            case 1 -> tr("clue.second", number(s.seed(), order.get(0)));
            case 2 -> tr("clue.third", number(s.seed(), order.get(1)));
            default -> tr("clue.last");
        };
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "ask", QUEUE);
        say(p, "ask#3");
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        if (age() % 40 == 0 && s.have() < s.need()) hint(p, "how");
    }

    /** Le pregunta a uno de la cola. */
    @Override
    protected void spoken(ServerPlayer p, CastEntity who) {
        MeetState s = state(p);
        int which = FACES.indexOf(who.cast());
        if (which < 0) return;
        who.face(p.position());
        Component name = name(s, which), line = s.isAsked() ? clue(s, which) : tr("queue");
        Speech.remark(p, new Speaker(name.getString(), ASKING, who.actor(), Speaker.Kind.PERSON, false), Component.translatable("meet.myhunterxh.leorio.says", name, line));
        if (!s.isAsked() || s.has(which)) return;
        s.mark(which);
        progress(p, s.have() + 1);
    }

    /** A Leorio se le dice quién, cuando ya se ha preguntado a todos. */
    @Override
    protected void again(ServerPlayer p, MeetState s) {
        if (s.have() < s.need()) {
            say(p, "again");
            return;
        }
        List<StoryChoices.Option> options = new ArrayList<>();
        for (int i = 0; i < QUEUE; i++) options.add(new StoryChoices.Option("" + i, name(s, i), Component.empty()));
        StoryChoices.ask(p, teacher.id, teacher.display(), tr("who"), options, (who, id) -> pick(who, Integer.parseInt(id)), null);
    }

    private void pick(ServerPlayer p, int who) {
        MeetState s = state(p);
        if (!s.is(teacher) || !s.isAsked()) return;
        if (order(s.seed()).getFirst() == who) {
            done(p, "done#2");
            return;
        }
        fail(p); // vuelven a llegar en otro orden: los números son los mismos
        s.reseed(shuffle(s.seed()));
        say(p, "wrong");
    }

    /** Otro orden de llegada con los mismos números. */
    private static long shuffle(long seed) {
        long next = seed;
        do next += 7L * 256 * 4; while (order(next).getFirst().equals(order(seed).getFirst()));
        return next;
    }
}
