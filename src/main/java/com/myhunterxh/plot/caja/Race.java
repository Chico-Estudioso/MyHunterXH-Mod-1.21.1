package com.myhunterxh.plot.caja;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.tomb.TombPlan.Gallery;
import com.myhunterxh.tomb.TombPlan.Kind;
import com.myhunterxh.tomb.TombPlan.Spot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * La tercera: no se ve nada, ni con el Gyo, y no hay papeles. Solo hay un panadero que entra delante sin mirar el suelo. Espera en cada arco, y a quien se cae se
 * lo repite. A quien prefiera probar suerte también se le deja pasar: él ya está allí.
 */
public final class Race extends Crypt {

    static final List<Kind> ROOMS = List.of(Kind.SLABS, Kind.AIR, Kind.CUBE);
    /** Lo cerca que hay que estar para que siga, y lo que espera antes de repetirlo. */
    private static final double NEAR = 4.5;
    private static final int PATIENCE = 140;

    private enum Step { MEETS, WAITS, WALKS, REACHED, TAKEN, TALKED }

    private final Guide guide;
    private Step step = Step.MEETS;
    /** En qué galería va, y lo que lleva esperando al final de ella. */
    private int room, waited;

    Race(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, s, level, ROOMS, true, SiempreLlegaAntes.RACE);
        tomb.dark();
        key(s);
        guide = new Guide(tomb, place(Cast.TEMPRANO, porch(3.6, 0.8), p.position()));
        if (s.note(KEY) != 0) step = Step.TALKED;
        line = plot.tr("3.follow");
    }

    @Override public String phase() { return step.name().toLowerCase(Locale.ROOT); }

    /** En qué punto está, para quien juega la prueba. */
    public Vec3 ahead() { return guide.at(); }
    public int room() { return room; }

    @Override public void arrives(ServerPlayer p, Gallery g) { }

    // ── En la puerta ──────────────────────────────────────────────────────────

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        if (step == Step.MEETS) SiempreLlegaAntes.say(p, this::starts, "3.meet#2");
        else if (step == Step.TAKEN) hands(p);
        else if (step == Step.TALKED) SiempreLlegaAntes.hint(p, "3.out");
    }

    private void starts(ServerPlayer p) {
        if (Plots.of(p) != this || step != Step.MEETS) return;
        guide.then(tomb.plan.down());
        to(0);
    }

    /** Hacia el arco de esa galería. */
    private void to(int which) {
        room = which;
        step = Step.WAITS;
        guide.then(List.of(tomb.plan.rooms.get(which).way().getFirst()));
    }

    // ── Dentro ────────────────────────────────────────────────────────────────

    @Override
    protected void live(ServerPlayer p, PlotState s) {
        guide.tick(p);
        if (step == Step.TALKED) {
            if (isOutside() && !StoryDialogue.isPlaying(p) && s.note(KEY) != 0) home(p);
            return;
        }
        Gallery in = tomb.gallery(p);
        // Quien se adelanta se lo encuentra ya allí.
        if (in != null && (in.index > room || step == Step.MEETS)) {
            room = in.index;
            guide.put(in.way().getLast());
            guide.look(p.position());
            step = Step.REACHED;
            waited = 0;
        }
        if (!guide.isIdle()) return;
        Gallery g = tomb.plan.rooms.get(room);
        boolean near = p.position().closerThan(guide.at(), NEAR) && !isOutside();
        switch (step) {
            case WAITS -> {
                guide.look(p.position());
                if (!near) return;
                SiempreLlegaAntes.aside(p, "3.bread." + (room + 1));
                guide.then(g.way());
                step = Step.WALKS;
            }
            case WALKS -> {
                step = Step.REACHED;
                waited = 0;
            }
            case REACHED -> {
                guide.look(p.position());
                if (in != g && near) {
                    guide.then(tomb.plan.after(g));
                    if (room + 1 < tomb.plan.rooms.size()) to(room + 1);
                    else guide.then(List.of(tomb.plan.front()));
                    if (room == g.index) step = Step.TAKEN;
                } else if (++waited > PATIENCE && g.kind != Kind.CUBE) again(p, g, in == g ? g.r(tomb.local(p.position()).z) : 0);
            }
            case TAKEN -> {
                if (prize != null) picks();
                guide.look(p.position());
                if (StoryDialogue.isPlaying(p) || StoryChoices.openTicket(p) != 0) return;
                if (near && waited++ == 0) SiempreLlegaAntes.say(p, this::hands, "3.taken");
                else if (waited > PATIENCE) waited = 0;
            }
            default -> { }
        }
    }

    /** Vuelve por donde ha ido, hasta donde se haya quedado quien le sigue, y lo repite. */
    private void again(ServerPlayer p, Gallery g, double r) {
        List<Spot> way = g.way(), back = new ArrayList<>(way.subList(r >= 4 ? 2 : 0, way.size() - 1)).reversed();
        guide.then(back);
        guide.then(way.subList(r >= 4 ? 2 : 0, way.size()));
        step = Step.WALKS;
        SiempreLlegaAntes.aside(p, "3.again");
    }

    /** Ha llegado al fondo por su cuenta: él, antes. */
    @Override
    public void bottom(ServerPlayer p) {
        if (step == Step.TAKEN || step == Step.TALKED) return;
        room = tomb.plan.rooms.size() - 1;
        guide.put(tomb.plan.front());
        step = Step.TAKEN;
        waited = 0;
    }

    private void picks() {
        prize.discard();
        prize = null;
        waited = 0;
        sound(guide.at(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F);
        guide.who.triggerAnim("talk_left");
    }

    // ── La llave y el bollo ───────────────────────────────────────────────────

    @Override
    public void altar(ServerPlayer p) { if (step == Step.TAKEN) hands(p); }

    private void hands(ServerPlayer p) {
        if (Plots.of(p) != this || step != Step.TAKEN || StoryChoices.openTicket(p) != 0) return;
        SiempreLlegaAntes.ask(p, Cast.TEMPRANO, "3.ask", this::answered, SiempreLlegaAntes.option("how", "3.ask.how"), SiempreLlegaAntes.option("why", "3.ask.why"));
    }

    private void answered(ServerPlayer p, String pick) {
        if (Plots.of(p) != this || step != Step.TAKEN || state(p).note(KEY) != 0) return;
        step = Step.TALKED;
        take(p);
        p.getInventory().placeItemBackInInventory(SiempreLlegaAntes.bun());
        boolean knows = NenCapabilityProvider.get(p).innate().rebirths() > 0;
        if (knows) SiempreLlegaAntes.say(p, this::leads, "3." + pick, "3.name#2", "3.reborn");
        else SiempreLlegaAntes.say(p, this::leads, "3." + pick, "3.name#2");
    }

    /** Y sale delante. */
    private void leads(ServerPlayer p) { if (Plots.of(p) == this) guide.then(tomb.plan.out()); }

    private void home(ServerPlayer p) {
        Plots.rest(p, plot);
        SiempreLlegaAntes.say(p, null, "3.home#2");
    }
}
