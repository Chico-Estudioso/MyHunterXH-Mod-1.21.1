package com.myhunterxh.plot.caja;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.dimension.Landing;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.TombPacket;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.tomb.Tomb;
import com.myhunterxh.tomb.TombPlan;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Kind;
import com.myhunterxh.tomb.TombPlan.Zone;
import com.myhunterxh.tomb.Tombs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/** Una de las tumbas de la trama. En vez de vasijas hay un pedestal, así que equivocarse no cuesta nada. Lo que ya haya saltado, saltado está al volver. */
public abstract class Crypt extends Scene implements Tomb.Host {

    static final String SEED = "seed";
    private static final String TURN = "turn", SPRUNG = "sprung", OPENED = "opened", BEEN = "been";
    /** Ya tiene lo del pedestal. */
    public static final String KEY = "key";
    /** Ha leído lo de la caja; ya está escondida; y las losas que ha elegido, en dos mitades. */
    static final String READ = "read", HID = "hid", LAID = "laid", LAID_TOO = "laid2";

    public final Tomb tomb;
    /** Lo del pedestal, mientras siga ahí. */
    protected @Nullable Display prize;
    /** Lo que se lee en el panel. */
    protected Component line = CommonComponents.EMPTY;
    protected int age;
    private Zone zone = Zone.OUT;

    /** Otra tumba: lo de la anterior se olvida. */
    static void fresh(PlotState s, int seed) {
        for (String key : List.of(TURN, SPRUNG, OPENED, BEEN, KEY, READ, HID, LAID, LAID_TOO)) s.note(key, 0);
        s.note(SEED, seed);
    }

    Crypt(ServerPlayer p, PlotState s, ServerLevel level, List<Kind> rooms, boolean blind, String... beats) { this(p, s, level, rooms, blind, false, beats); }

    Crypt(ServerPlayer p, PlotState s, ServerLevel level, List<Kind> rooms, boolean blind, boolean fourth, String... beats) {
        super(p, Plot.CAJA, level, beats);
        Rotation turn = s.note(TURN) > 0 ? Rotation.values()[(s.note(TURN) - 1) % 4] : Bounties.isPinned(owner) ? Rotation.NONE : Tomb.way(level, at, rooms.size());
        s.note(TURN, turn.ordinal() + 1);
        TombPlan plan = new TombPlan(s.note(SEED), rooms, Tomb.top(level, at), blind);
        if (fourth) plan.fourth();
        tomb = new Tomb(owner, level, at, turn, plan, this).bare();
        tomb.resume(s.note(SPRUNG), tomb.broken(), 0, s.note(OPENED), s.note(BEEN) != 0);
    }

    // ── Dónde está cada cosa ──────────────────────────────────────────────────

    /** Delante de la puerta: a la izquierda de quien entra son los {@code x} altos (la puerta, de 1 a 4), y {@code out}, lo lejos que se está de ella. */
    protected Vec3 porch(double x, double out) { return tomb.world(x, tomb.plan.top, tomb.plan.outZ() - out); }
    /** Lo mismo, donde ya es campo. */
    protected Vec3 field(double x, double out) { return Happening.ground(level, porch(x, out)); }
    protected Vec3 door() { return porch(2.5, 0); }
    /** El lado del mundo al que se entra. */
    protected Direction inwards() { return Direction.fromYRot(tomb.yaw(Direction.SOUTH)); }

    public Zone zone() { return zone; }
    protected boolean isOutside() { return zone == Zone.OUT; }
    @Override public String phase() { return zone.name().toLowerCase(Locale.ROOT); }
    @Override public BlockPos mark() { return tomb.altar(); }
    @Override protected boolean isQuiet() { return true; }
    @Override public boolean lets(ServerPlayer p) { return p.getUUID().equals(owner) && !isLeaving(); }

    /** Lo que se ha puesto encima de la tumba o a su puerta es de la escena. */
    @Override
    public boolean touches(ServerPlayer p, BlockPos pos) {
        if (!blocks.has(pos)) return false;
        if (!StoryDialogue.isPlaying(p)) touch(p, state(p), pos);
        return true;
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    @Override
    protected final void tick(ServerPlayer p, PlotState s) {
        if (age++ == 0 && !level.noCollision(p)) Landing.to(p, level, door(), tomb.yaw(Direction.SOUTH), 0); // se ha puesto encima de quien juega
        tomb.tick(List.of(p));
        zone = tomb.zone(p);
        s.note(SPRUNG, tomb.sprung());
        s.note(OPENED, tomb.opened());
        if (tomb.isOpen()) s.note(BEEN, 1);
        Gallery g = tomb.gallery(p);
        Tombs.show(p, isOutside() ? null : new TombPacket(g == null ? 0 : g.index + 1, tomb.plan.rooms.size(), -1, line));
        live(p, s);
    }

    protected void live(ServerPlayer p, PlotState s) {}

    @Override
    public void arrives(ServerPlayer p, Gallery g) { line = Tombs.tr("says." + g.kind.id()); }

    @Override
    public void sprung(ServerPlayer p, Tomb.Why why, boolean broke) { p.displayClientMessage(Tombs.sprung(why, random.nextInt(2)), true); }

    // ── El pedestal ───────────────────────────────────────────────────────────

    /** Con una llave encima, si aún no se la ha llevado. */
    protected void key(PlotState s) { prize = tomb.pedestal(s.note(KEY) == 0 ? new ItemStack(Items.TRIAL_KEY) : ItemStack.EMPTY); }

    /** Se la lleva. False si ya no estaba. */
    protected boolean take(ServerPlayer p) {
        PlotState s = state(p);
        if (s.note(KEY) != 0) return false;
        s.note(KEY, 1);
        if (prize != null) prize.discard();
        prize = null;
        sound(Vec3.atCenterOf(tomb.altar()), SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F);
        NenCapabilityProvider.sync(p);
        return true;
    }

    @Override
    public void clean() {
        super.clean(); // lo que se puso encima, primero
        tomb.clean();
    }
}
