package com.myhunterxh.plot.fase;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.Dossiers;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.plot.Script;
import com.myhunterxh.story.StoryChoices;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** «La fase que quitaron», la trama de Cazador. El guion, frase por frase, en {@code docs/archivados/GUION-LA-FASE-QUE-QUITARON.md}. */
public final class LaFaseQueQuitaron implements Script {

    /** Las partes, por orden. */
    public static final String WATCH = "watch", PREY = "prey", RUTH = "ruth", KASIMIR = "kasimir", LIA = "lia", ARCHIVE = "archive", LETTER = "letter", NIGHT = "night",
            CORSO = "corso", CHOICE = "choice", DUEL = "duel", WALK = "walk";

    private static final List<String> BEATS = List.of(WATCH, PREY, RUTH, KASIMIR, LIA, ARCHIVE, LETTER, NIGHT, CORSO, CHOICE, DUEL, WALK);

    /** Lo que se recuerda: el número que le tocó a quien juega y cómo acabó. */
    public static final String NUMBER = "number", END = "end";
    private static final int HUNTED = 1, PASSED = 2;
    /** Los números que ya tenía alguien en la foto. */
    private static final int NUMBERS = 404;

    // ── Lo que deja ───────────────────────────────────────────────────────────

    /** El número que lleva en la Tarjeta, o 0 si aún no le ha tocado ninguno. */
    public static int number(INenCapability cap) { return Plot.FASE.state(cap).note(NUMBER); }

    /** Terminada, de una manera o de otra: hay quien ya solo se atreve con quien pudo con él. */
    public static boolean isOver(INenCapability cap) { return Plot.FASE.state(cap).note(END) != 0; }

    /** Le dio la última chapa en vez de quitarle la suya. */
    public static boolean hasPassed(INenCapability cap) { return Plot.FASE.state(cap).note(END) == PASSED; }

    // ── Los capítulos ─────────────────────────────────────────────────────────

    @Override
    public String again() { return "again"; }

    @Override
    public List<String> beats() { return BEATS; }

    @Override
    public boolean hasPlace(String beat) { return BEATS.contains(beat) && !beat.equals(LETTER); }

    @Override
    public boolean follows(String beat) { return beat.equals(NIGHT); }

    @Override
    public void begin(ServerPlayer p, PlotState s, int chapter) {
        switch (chapter) {
            case 1 -> {
                Corral.forget(s);
                to(p, WATCH, "1.call#2");
            }
            case 2 -> {
                Hideout.forget(s);
                to(p, RUTH, "2.call");
            }
            case 3 -> {
                s.note(Archive.FILED, 0);
                to(p, ARCHIVE, "3.call");
            }
            case 4 -> {
                LongNight.forget(s);
                if (s.note(NUMBER) == 0) s.note(NUMBER, number(p));
                Plots.stay(p, Plot.FASE, LETTER);
                Plots.say(p, Plot.FASE, null, "4.card");
                Plots.tell(p, Plot.FASE.tr("4.number", s.note(NUMBER)));
                Plots.say(p, Plot.FASE, null, "4.note#2");
            }
            default -> {
                s.note(LastFire.TUGS, 0);
                to(p, CORSO, "5.call");
            }
        }
    }

    /** Uno que no saliera en la foto. */
    private static int number(ServerPlayer p) {
        int n;
        do n = 1 + p.getRandom().nextInt(NUMBERS); while (Face.byNumber(n) != null);
        return n;
    }

    /** Lo apunta y pone la brújula, y luego lo cuenta. */
    static void to(ServerPlayer p, String beat, String... lines) {
        Plots.go(p, Plot.FASE, beat);
        Plots.say(p, Plot.FASE, null, lines);
    }

    @Override
    public @Nullable Scene scene(ServerPlayer p, PlotState s, ServerLevel level) {
        return switch (s.beat()) {
            case WATCH, PREY -> new Corral(p, s, level);
            case RUTH, KASIMIR, LIA -> new Hideout(p, s, level);
            case ARCHIVE -> new Archive(p, level);
            case NIGHT -> new LongNight(p, s, level);
            case CORSO, CHOICE, DUEL, WALK -> new LastFire(p, s, level);
            default -> null;
        };
    }

    /** Ya le ha tocado: en cuanto sea de noche y esté al raso, empieza. */
    @Override
    public void idle(ServerPlayer p, PlotState s) {
        if (!s.is(LETTER) || !s.isClose() && !(Dossiers.isNight(p.level()) && p.level().canSeeSky(p.blockPosition()))) return;
        s.moveTo(p.blockPosition());
        Plots.stay(p, Plot.FASE, NIGHT);
        Plots.say(p, Plot.FASE, null, "4.starts#2");
    }

    /** Ha señalado una cara de la foto. */
    @Override
    public void press(ServerPlayer p, PlotState s, String action) {
        if (s.is(ARCHIVE) && action.startsWith("face:") && Plots.of(p) instanceof Archive it) it.point(p, s, action.substring(5));
    }

    // ── II: dónde esperaba ────────────────────────────────────────────────────

    /** Ha visto lo que veía él desde ahí. */
    static void seen(ServerPlayer p, String beat) {
        if (!state(p).is(beat)) return;
        switch (beat) {
            case RUTH -> to(p, KASIMIR, "2.next");
            case KASIMIR -> to(p, LIA, "2.last");
            default -> {
                Plots.rest(p, Plot.FASE);
                Plots.say(p, Plot.FASE, null, "2.abel#2");
            }
        }
    }

    // ── V: cómo acaba ─────────────────────────────────────────────────────────

    static void end(ServerPlayer p, boolean passed) {
        PlotState s = state(p);
        if (!s.is(DUEL) && !s.is(WALK)) return;
        s.note(END, passed ? PASSED : HUNTED);
        Plots.rest(p, Plot.FASE);
        Happenings.pay(p, NenConfig.COMMON.fasePay.get(), true);
        Plots.say(p, Plot.FASE, null, passed ? "5.passed#6" : "5.hunted#4", passed ? "5.passed.photo" : "5.hunted.photo", passed ? "5.passed.gain" : "5.hunted.gain");
    }

    // ── Para sus escenas ──────────────────────────────────────────────────────

    static PlotState state(ServerPlayer p) { return Plot.FASE.state(NenCapabilityProvider.get(p)); }

    static StoryChoices.Option option(String id, String key) { return new StoryChoices.Option(id, Plot.FASE.tr(key), Plot.FASE.tr(key + ".what")); }

    /** Pregunta con la cara de alguien. {@code closed}: si cierra sin contestar. */
    static void ask(ServerPlayer p, Cast who, String text, BiConsumer<ServerPlayer, String> pick, @Nullable Runnable closed, StoryChoices.Option... options) {
        StoryChoices.ask(p, who.actor(), who.label(), Plot.FASE.tr(text), List.of(options), pick, closed);
    }

    static void say(ServerPlayer p, @Nullable Consumer<ServerPlayer> after, String... keys) { Plots.say(p, Plot.FASE, after, keys); }

    static void hint(ServerPlayer p, String key, Object... args) { p.displayClientMessage(Plot.FASE.tr(key, args), true); }

    /** Una barra de diez trozos con lo que va. */
    static String bar(double part) {
        int full = Math.clamp(Math.round(part * 10), 0, 10);
        return "▮".repeat(full) + "▯".repeat(10 - full);
    }
}
