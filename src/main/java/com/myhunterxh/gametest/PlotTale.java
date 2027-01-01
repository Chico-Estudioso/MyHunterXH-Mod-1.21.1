package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/** Alguien que juega una trama entera: cada tick mira en qué parte está y hace lo que toca. Una trama nueva hereda de aquí. */
abstract class PlotTale extends Walker {

    final Plot plot;
    final int first;
    private final StringBuilder log = new StringBuilder();
    /** En qué parte va, cuándo empezó y lo que lleva hecho en ella. */
    String now = "";
    int since, part;
    /** Lo que tenía justo antes de acabarla. */
    int jenny;

    PlotTale(GameTestHelper helper, BlockPos flat, int hunter, Plot plot, int first) {
        super(helper, flat, hunter, plot.role);
        this.plot = plot;
        this.first = first;
    }

    final PlotState state() { return plot.state(cap()); }

    @Override
    void begin() {
        cap().addJenny(1000);
        p.setInvulnerable(true);
        stand(0, 12);
        Bounties.pin(p, at);
        Plots.jump(p, plot, first);
    }

    @Override
    void tick() {
        String beat = state().chapter() + "/" + state().beat();
        if (!beat.equals(now)) {
            if (!now.isEmpty()) log.append(String.format(Locale.ROOT, " %s %.0f s,", now, (ticks - since) / 20.0));
            now = beat;
            since = ticks;
            part = 0;
        }
        Scene it = Plots.of(p);
        if (it != null && !it.covers(state().beat())) it = null; // la de antes, que aún no se ha recogido
        check(ticks - since < most(), "Se queda parado en " + beat + " (" + (it == null ? "sin escena" : it.phase()) + ", " + part + ")");
        if (state().isOver()) {
            over();
            return;
        }
        if (StoryDialogue.isPlaying(p) && !isBusy() || !state().isOpen()) return;
        if (StoryChoices.openTicket(p) != 0) pick();
        else play(it);
    }

    /** Lo que puede tardar como mucho una parte. */
    int most() { return 2400; }

    /** ¿Tiene algo que hacer aunque le estén hablando? */
    boolean isBusy() { return false; }

    /** Le preguntan algo. */
    abstract void pick();

    final void answer(int option) { StoryChoices.answer(p, StoryChoices.openTicket(p), option); }

    /** Nadie le habla: a hacer lo que toca. */
    abstract void play(@Nullable Scene it);

    /** Lo que se cuenta de cómo ha ido. */
    abstract String summary();

    /** Lo que tiene que haber quedado al acabarla. */
    abstract void end();

    final void say(Scene it, Cast who) {
        CastEntity c = it.one(who);
        check(c != null, "No está " + who + " en " + now);
        it.talk(p, c);
    }

    private void over() {
        MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "TRAMA %s desde el capítulo %d: %.0f s en total sin leer nada;%s %s", plot.id(), first, ticks / 20.0, log, summary()));
        check(cap().getJenny() > jenny, "Acabarla no paga nada");
        check(Compass.goal(p) == null, "La brújula sigue señalando algo de la trama");
        // Lo dicho se guarda sin traducir: hay que leerlo como lo leería quien juega
        List<String> said = cap().speech().entries().stream().map(e -> Component.Serializer.fromJson(e.text(), p.registryAccess()).getString()).toList();
        check(!said.isEmpty() && said.stream().noneMatch(t -> t.contains("plot.myhunterxh")), "Alguien dice algo sin escribir: " + said);
        check(MissionLog.of(cap(), MissionLog.Live.NONE).stream().noneMatch(e -> e.kind() == MissionLog.Kind.PLOT), "Sigue en la lista de misiones");
        end();
        Bounties.pin(p, null);
        finish();
    }
}
