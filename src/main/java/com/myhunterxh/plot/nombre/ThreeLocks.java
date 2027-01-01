package com.myhunterxh.plot.nombre;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * La cámara de los Tres Candados. La primera vez hay que contar un robo que no se ha hecho, y todo lo que hace falta saber está en la sala. La última, hay que
 * firmar en el libro de visitas con toda la guardia dentro; pero quien lleva el nombre tiene una ventaja: en cuanto te pierden de vista, ya no se acuerdan de ti.
 */
public final class ThreeLocks extends Job {

    /** Las preguntas contestadas, y si ya ha firmado en el libro. */
    public static final String ASKED = "asked", DONE = "signed";
    public static final int QUESTIONS = 3;
    /** Lo que se le ofrece a cada una; la primera es la buena. El orden en el que salen cambia con la pregunta. */
    private static final List<List<String>> ANSWERS = List.of(List.of("sky", "door", "dig"), List.of("tea", "hit", "dress"), List.of("page", "heavy", "blind"));
    private static final int WIDE = 6, DEEP = 6, HIGH = 5;
    private static final double OUT = 16;

    private final boolean last;
    private final CastEntity remedios;
    private final BlockPos book, dust;
    private final List<BlockPos> cups = new ArrayList<>(), gold = new ArrayList<>();
    private boolean done, met;

    ThreeLocks(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, level, s.beat());
        last = s.is(ElNombre.LAST);
        done = s.note(DONE) != 0;
        box(WIDE, DEEP, HIGH, Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS, Blocks.STONE_BRICKS);
        for (int y = 0; y < 3; y++) put(0, y, DEEP, Blocks.AIR);
        for (int y = 0; y < 3; y++) for (int x : new int[] {-1, 1}) put(x, y, DEEP, y == 1 ? Blocks.GOLD_BLOCK : Blocks.IRON_BLOCK); // los candados
        put(0, 3, DEEP, Blocks.GOLD_BLOCK);
        // El tragaluz. Debajo, lo que se cayó.
        put(-3, HIGH, -2, Blocks.AIR);
        dust = spot(-3, 0, -2);
        for (int x : new int[] {-2, 2}) for (int z : new int[] {-1, 2}) for (int y = 0; y < HIGH; y++) put(x, y, z, Blocks.CHISELED_STONE_BRICKS);
        if (!last) blocks.set(dust, Blocks.WHITE_CARPET.defaultBlockState());
        for (int i = 0; i < 5; i++) {
            BlockPos pile = spot(3 + i % 2, i / 2, -DEEP + 1 + i % 2);
            if (i / 2 > 0 && i % 2 == 1) continue;
            blocks.set(pile, Blocks.GOLD_BLOCK.defaultBlockState());
            gold.add(pile);
        }
        for (int z = 0; z < 2; z++) {
            put(WIDE - 2, 0, z, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
            put(WIDE - 1, 0, z, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
            for (int x = WIDE - 2; x < WIDE; x++) {
                BlockPos cup = spot(x, 1, z);
                blocks.set(cup, Blocks.FLOWER_POT.defaultBlockState());
                cups.add(cup);
            }
        }
        book = spot(0, 0, -DEEP + 1);
        blocks.set(book, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, front).setValue(LecternBlock.HAS_BOOK, true));
        hang(0, HIGH - 1, 0);
        hang(0, HIGH - 1, -4);
        hang(0, HIGH - 1, 4);
        if (last) {
            remedios = place(Cast.REMEDIOS, outside(3, DEEP + 2), p.position()); // en la puerta
            guard(Cast.GUARDIA, stand(-4, 4), stand(-4, -4), stand(-1, -4), stand(-4, -4));
            guard(Cast.GUARDIA, stand(4, -3), stand(4, 4), stand(0, 4), stand(4, 4));
            guard(Cast.GUARDIA, stand(0, 1), stand(0, -3));
            if (done) paint(p, book);
            return;
        }
        remedios = place(Cast.REMEDIOS, stand(0, -1), p.position());
        place(Cast.GUARDIA, stand(3, -1), stand(0, -1));
        place(Cast.CAPO, stand(-1, 1), p.position());
        place(Cast.CAPO, stand(1, 2), p.position());
    }

    @Override public String phase() { return !last ? "told" : done ? "out" : "in"; }
    @Override public BlockPos mark() { return book; }
    @Override protected boolean isWatching() { return last && !isLeaving(); }
    @Override protected boolean isNobody() { return last; }
    @Override protected int street() { return DEEP; }

    // ── Lo que hay en la sala ─────────────────────────────────────────────────

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) {
        if (last) {
            if (!pos.equals(book) || done) return;
            done = true;
            s.note(DONE, 1);
            paint(p, book);
            sound(Vec3.atCenterOf(book), SoundEvents.BOOK_PAGE_TURN, 1);
            ElNombre.hint(p, "5.signed");
            return;
        }
        String what = pos.equals(dust) ? "dust" : pos.equals(book) ? "book" : cups.contains(pos) ? "cups" : gold.contains(pos) ? "gold" : pos.getY() > at.getY() + 2 ? null : isDoor(pos) ? "door" : null;
        if (what == null) return;
        sound(Vec3.atCenterOf(pos), pos.equals(book) ? SoundEvents.BOOK_PAGE_TURN : SoundEvents.WOOL_PLACE, 1);
        ElNombre.say(p, null, "2.see." + what);
    }

    private boolean isDoor(BlockPos pos) {
        Block b = level.getBlockState(pos).getBlock();
        return b == Blocks.IRON_BLOCK || b == Blocks.GOLD_BLOCK;
    }

    /** Lo que se puede mirar, para las pruebas y las fotos. */
    public List<BlockPos> clues() { return List.of(dust, cups.getFirst(), book, gold.getFirst()); }

    /** La buena de esa pregunta. */
    public static String right(int question) { return ANSWERS.get(question).getFirst(); }

    // ── Contarlo ──────────────────────────────────────────────────────────────

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        if (last) {
            who.face(p.position());
            ElNombre.hint(p, who == remedios ? "5.remedios" : "1.guard"); // cada vez, como si fuera la primera
            return;
        }
        who.triggerAnim(who == remedios ? "talk_both" : "talk_left");
        if (who != remedios) ElNombre.say(p, null, who.cast() == Cast.GUARDIA ? "2.guard" : "2.capo");
        else if (s.note(ASKED) >= QUESTIONS) choose(p);
        else {
            ElNombre.say(p, this::ask, met || s.note(ASKED) > 0 ? "2.on" : "2.hello");
            met = true;
        }
    }

    private boolean isNow(ServerPlayer p) { return Plots.of(p) == this && ElNombre.state(p).is(ElNombre.CHAMBER); }

    private void ask(ServerPlayer p) {
        int n = ElNombre.state(p).note(ASKED);
        if (!isNow(p) || n >= QUESTIONS) return;
        List<String> all = new ArrayList<>(ANSWERS.get(n));
        java.util.Collections.rotate(all, n + 1);
        ElNombre.ask(p, Cast.REMEDIOS, "2.ask." + n, (q, pick) -> answer(q, n, pick), null, all.stream().map(a -> ElNombre.option(a, "2.ask." + n + "." + a)).toArray(com.myhunterxh.story.StoryChoices.Option[]::new));
    }

    private void answer(ServerPlayer p, int n, String pick) {
        PlotState s = ElNombre.state(p);
        if (!isNow(p) || s.note(ASKED) != n) return;
        if (!pick.equals(right(n))) {
            s.note(ASKED, 0);
            people().forEach(c -> c.triggerAnim("talk_left"));
            burst(ParticleTypes.NOTE, mid.add(0, 2.5, 0), 6, 1.5, 1);
            ElNombre.say(p, null, "2.wrong");
            return;
        }
        s.note(ASKED, n + 1);
        if (n + 1 < QUESTIONS) {
            ElNombre.say(p, this::ask, "2.right." + n);
            return;
        }
        people().forEach(c -> c.triggerAnim("greet"));
        burst(ParticleTypes.HAPPY_VILLAGER, mid.add(0, 1.5, 0), 20, 2, 0);
        ElNombre.say(p, this::choose, "2.page#2");
    }

    private void choose(ServerPlayer p) {
        if (isNow(p)) ElNombre.ask(p, Cast.REMEDIOS, "2.choose", (q, pick) -> {
            if (!isNow(q)) return;
            Plots.rest(q, plot);
            ElNombre.say(q, null, "2." + pick);
        }, null, ElNombre.option("deny", "2.choose.deny"), ElNombre.option("let", "2.choose.let"));
    }

    // ── El que no se puede dar ────────────────────────────────────────────────

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        super.tick(p, s);
        if (!last) {
            if (age % 20 == 0) level.sendParticles(p, ParticleTypes.WHITE_ASH, false, dust.getX() + 0.5, dust.getY() + 2, dust.getZ() + 0.5, 6, 0.2, 1, 0.2, 0);
            return;
        }
        if (!done || alarm.isSeen() || alarm.isShouting()) return;
        if (far(p) > OUT) ElNombre.end(p, true);
        else if (age % 40 == 0) ElNombre.hint(p, "1.leave");
    }

    /** La firma se queda: lo que cuesta es salir. */
    @Override
    protected void caught(ServerPlayer p, PlotState s) { ElNombre.hint(p, done ? "5.caught.signed" : "5.caught"); }
}
