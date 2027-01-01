package com.myhunterxh.plot.caja;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.tomb.TombPlan;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Kind;
import com.myhunterxh.tomb.TombPlan.Move;
import com.myhunterxh.tomb.TombPlan.Spot;
import com.myhunterxh.worldgen.island.IslandSitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

/**
 * La que le haces tú a él. Hay que esconder la caja donde no la encuentre, y es el mejor del mundo encontrando cosas. Las trampas se eligen losa a losa; y entra él,
 * sin mirar el suelo, y las esquiva todas. Siempre queda un camino: lo pide Osvaldo.
 */
public final class OwnTomb extends Crypt {

    static final List<Kind> ROOMS = List.of(Kind.BARE);
    /** Las trampas que hay que poner como poco, y las que da tiempo. */
    public static final int LEAST = 4, MOST = 8;
    private static final int CELLS = TombPlan.WIDE * TombPlan.LONG, HALF = CELLS / 2;

    private enum Step { LAYS, COMES, FINDS, LEAVES }

    private final CastEntity osvaldo;
    private final boolean[] laid = new boolean[CELLS];
    private Step step = Step.LAYS;
    private Guide guide;
    private boolean tripped;

    OwnTomb(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, s, level, ROOMS, false, SiempreLlegaAntes.OWN);
        tomb.pedestal(s.note(HID) != 0 ? new ItemStack(Items.CHEST) : ItemStack.EMPTY);
        for (int i = 0; i < CELLS; i++) if ((s.note(i < HALF ? LAID : LAID_TOO) >> i % HALF & 1) != 0) lay(i, true);
        osvaldo = place(Cast.OSVALDO_GAFAS, porch(4.5, 1), p.position());
        count();
    }

    @Override public String phase() { return step.name().toLowerCase(Locale.ROOT); }
    @Override public void arrives(ServerPlayer p, Gallery g) { }

    private Gallery room() { return tomb.plan.rooms.getFirst(); }
    public int laid() { int many = 0; for (boolean on : laid) if (on) many++; return many; }
    /** El suelo de esa losa: de ancho y largo, contados por quien entra. */
    public BlockPos tile(int c, int r) { return tomb.pos(room().cellX(c), -1, room().cellZ(r)); }
    /** ¿Hay una trampa en esa losa? */
    public boolean isTrap(BlockPos pos) { for (int i = 0; i < CELLS; i++) if (laid[i] && pos.equals(tile(i % TombPlan.WIDE, i / TombPlan.WIDE))) return true; return false; }
    private void count() { line = plot.tr("5.own.how", laid(), LEAST, MOST); }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        who.face(p.position());
        who.triggerAnim("talk_both");
        if (who == osvaldo) SiempreLlegaAntes.say(p, null, step == Step.LAYS ? "5.own.dig" : "5.own.quiet");
        else SiempreLlegaAntes.hint(p, "5.own.busy");
    }

    // ── Poner las trampas ─────────────────────────────────────────────────────

    private void lay(int cell, boolean on) {
        laid[cell] = on;
        tomb.put(tile(cell % TombPlan.WIDE, cell / TombPlan.WIDE), IslandSitePiece.state(on ? tomb.plan.stone.worn() : tomb.plan.stone.wall()));
    }

    /** La pone o la quita. False si no dejaría pasar. */
    private boolean flip(PlotState s, int cell) {
        laid[cell] = !laid[cell];
        boolean passes = !laid[cell] || path() != null;
        if (!passes) laid[cell] = false;
        else lay(cell, laid[cell]);
        int first = 0, second = 0;
        for (int i = 0; i < HALF; i++) {
            if (laid[i]) first |= 1 << i;
            if (laid[i + HALF]) second |= 1 << i;
        }
        s.note(LAID, first);
        s.note(LAID_TOO, second);
        count();
        return passes;
    }

    @Override
    public boolean touches(ServerPlayer p, BlockPos pos) {
        for (int i = 0; i < CELLS; i++) {
            if (!pos.equals(tile(i % TombPlan.WIDE, i / TombPlan.WIDE))) continue;
            if (step != Step.LAYS) return true;
            if (!laid[i] && laid() >= MOST) SiempreLlegaAntes.hint(p, "5.own.most");
            else if (!flip(state(p), i)) SiempreLlegaAntes.hint(p, "5.own.blocked");
            else sound(Vec3.atCenterOf(pos), laid[i] ? SoundEvents.DECORATED_POT_PLACE : SoundEvents.DECORATED_POT_HIT, 0.8F);
            return true;
        }
        return super.touches(p, pos);
    }

    /** Esconde la caja. Si ha puesto pocas, Osvaldo pone las que faltan. */
    @Override
    public void altar(ServerPlayer p) {
        PlotState s = state(p);
        if (step != Step.LAYS || StoryDialogue.isPlaying(p)) return;
        boolean helps = laid() < LEAST;
        for (int tries = 0; laid() < LEAST && tries < 400; tries++) {
            int cell = random.nextInt(CELLS);
            if (!laid[cell]) flip(s, cell);
        }
        s.note(HID, 1);
        tomb.pedestal(new ItemStack(Items.CHEST));
        sound(Vec3.atCenterOf(tomb.altar()), SoundEvents.CHEST_CLOSE, 0.8F);
        NenCapabilityProvider.sync(p);
        comes(p, helps);
    }

    // ── Y entra él ────────────────────────────────────────────────────────────

    private void comes(ServerPlayer p, boolean helps) {
        step = Step.COMES;
        line = plot.tr("5.own.watch");
        guide = new Guide(tomb, place(Cast.TEMPRANO, porch(2.5, 1.5), door()));
        guide.then(tomb.plan.down());
        guide.then(path());
        guide.then(tomb.plan.after(room()));
        guide.then(List.of(tomb.plan.front()));
        if (helps) SiempreLlegaAntes.say(p, null, "5.own.helps", "5.own.comes#2");
        else SiempreLlegaAntes.say(p, null, "5.own.comes#2");
    }

    /** El camino más corto que no pisa ninguna, de arco a arco; o null, si no lo hay. */
    private List<Spot> path() {
        int[] from = new int[CELLS];
        Arrays.fill(from, -2);
        Deque<Integer> edge = new ArrayDeque<>();
        for (int c : new int[] {2, 1, 3}) if (!laid[c]) { // el arco mide tres
            from[c] = -1;
            edge.add(c);
        }
        while (!edge.isEmpty()) {
            int cell = edge.poll(), c = cell % TombPlan.WIDE, r = cell / TombPlan.WIDE;
            if (r == TombPlan.LONG - 1 && c >= 1 && c <= 3) {
                List<Spot> out = new ArrayList<>();
                for (int i = cell; i >= 0; i = from[i]) out.add(new Spot(room().x(i % TombPlan.WIDE + 0.5), room().z(i / TombPlan.WIDE + 0.5), Move.WALK));
                out.add(room().way().getFirst());
                out = new ArrayList<>(out.reversed());
                out.add(room().way().getLast());
                return out;
            }
            for (int[] to : new int[][] {{c, r + 1}, {c - 1, r}, {c + 1, r}, {c, r - 1}}) {
                if (to[0] < 0 || to[0] >= TombPlan.WIDE || to[1] < 0 || to[1] >= TombPlan.LONG) continue;
                int next = to[1] * TombPlan.WIDE + to[0];
                if (laid[next] || from[next] != -2) continue;
                from[next] = cell;
                edge.add(next);
            }
        }
        return null;
    }

    @Override
    protected void live(ServerPlayer p, PlotState s) {
        if (step == Step.LAYS) {
            if (s.note(HID) != 0 && !StoryDialogue.isPlaying(p)) comes(p, false); // se fue a mitad: vuelve a entrar
            return;
        }
        guide.tick(p);
        switch (step) {
            case COMES -> {
                if (age % 200 == 0) SiempreLlegaAntes.aside(p, "5.own.bread");
                if (!guide.isIdle()) return;
                step = Step.FINDS;
                guide.look(Vec3.atCenterOf(tomb.altar()));
                guide.who.triggerAnim("talk_left");
                SiempreLlegaAntes.say(p, this::leaves, "5.own.finds#3");
            }
            case LEAVES -> {
                if (!tripped && tomb.plan.step(guide.x(), guide.z()) == tomb.plan.trick()) trips(p);
                if (guide.isIdle() && !StoryDialogue.isPlaying(p)) SiempreLlegaAntes.end(p, false);
            }
            default -> { if (age % 20 == 0 && !StoryDialogue.isPlaying(p)) leaves(p); }
        }
    }

    private void leaves(ServerPlayer p) {
        if (step != Step.FINDS) return;
        step = Step.LEAVES;
        tomb.open();
        guide.then(tomb.plan.out());
    }

    /** Por primera vez en su vida, pisa el tercero. */
    private void trips(ServerPlayer p) {
        tripped = true;
        Vec3 head = guide.at().add(0, 2, 0);
        burst(ParticleTypes.SPLASH, head, 60, 0.3, 0.1);
        burst(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BREAD)), head, 30, 0.3, 0.12);
        sound(head, SoundEvents.GENERIC_SPLASH, 1);
        guide.who.triggerAnim("greet");
        SiempreLlegaAntes.hint(p, "5.own.trips");
    }
}
