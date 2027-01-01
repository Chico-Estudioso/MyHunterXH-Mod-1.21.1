package com.myhunterxh.plot.cartel;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.mission.Missions;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.plot.Script;
import com.myhunterxh.story.StoryChoices;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

/** «El cartel en blanco», la trama de Cazarrecompensas. El guion, frase por frase, en {@code docs/archivados/GUION-CARTEL-EN-BLANCO.md}. */
public final class CartelEnBlanco implements Script {

    /** Las partes, por orden. */
    public static final String FIRE = "fire", LESSON = "lesson", POSTER = "poster", CALL = "call", CROSS = "cross", PAPER = "paper", REPORT = "report",
            SOUP = "soup", UMBRELLAS = "umbrellas", LETTERS = "letters", TAIL = "tail", MAILBOX = "mailbox", TABLE = "table", SHELVES = "shelves", ENDING = "ending";

    private static final List<String> BEATS = List.of(FIRE, LESSON, POSTER, CALL, CROSS, PAPER, REPORT, SOUP, UMBRELLAS, LETTERS, TAIL, MAILBOX, TABLE, SHELVES, ENDING);
    private static final Set<String> PLACES = Set.of(FIRE, CROSS, PAPER, SOUP, UMBRELLAS, LETTERS, TAIL, MAILBOX, TABLE, SHELVES, ENDING);

    /** Lo que se recuerda: si se le contó lo de la cuarta firma y cómo acabó. */
    public static final String TOLD = "told", END = "end";
    private static final int YES = 1, NO = 2, WRITTEN = 1, LIST = 2;

    // ── Lo que deja ───────────────────────────────────────────────────────────

    /** Escribió lo que hizo Nero: un cartel más cada día. */
    public static boolean hasWritten(INenCapability cap) { return Plot.CARTEL.state(cap).note(END) == WRITTEN; }

    /** Se quedó con la lista: sabe quién no ha hecho nada. */
    public static boolean hasList(INenCapability cap) { return Plot.CARTEL.state(cap).note(END) == LIST; }

    // ── Los capítulos ─────────────────────────────────────────────────────────

    @Override
    public String again() { return "again"; }

    @Override
    public List<String> beats() { return BEATS; }

    @Override
    public boolean hasPlace(String beat) { return PLACES.contains(beat); }

    @Override
    public void begin(ServerPlayer p, PlotState s, int chapter) {
        switch (chapter) {
            case 1 -> to(p, FIRE, "1.call#2");
            case 2 -> {
                Plots.stay(p, Plot.CARTEL, POSTER);
                Plots.say(p, Plot.CARTEL, null, "2.new");
            }
            case 3 -> to(p, SOUP, "3.call#2");
            case 4 -> to(p, TAIL, "4.call");
            default -> to(p, TABLE, "5.call#2");
        }
    }

    /** Lo apunta y pone la brújula, y luego lo cuenta. */
    private static void to(ServerPlayer p, String beat, String line) {
        Plots.go(p, Plot.CARTEL, beat);
        Plots.say(p, Plot.CARTEL, null, line);
    }

    @Override
    public @Nullable Scene scene(ServerPlayer p, PlotState s, ServerLevel level) {
        return switch (s.beat()) {
            case FIRE -> new VesnaFire(p, level);
            case CROSS, PAPER -> new OldCross(p, s, level);
            case SOUP, UMBRELLAS, LETTERS -> new Stall(p, s, level);
            case TAIL, MAILBOX -> new Courier(p, s, level);
            case TABLE, SHELVES, ENDING -> new EliosTable(p, s, level);
            default -> null;
        };
    }

    @Override
    public void idle(ServerPlayer p, PlotState s) {
        switch (s.beat()) {
            // Ha dejado correr el suyo, o se le ha perdido: vuelta a su fuego.
            case LESSON -> { if (!Bounties.of(NenCapabilityProvider.get(p)).isOpen()) to(p, FIRE, "1.dropped"); }
            case CALL -> Plots.say(p, Plot.CARTEL, CartelEnBlanco::pickUp, "2.call#2");
            case REPORT -> Plots.say(p, Plot.CARTEL, CartelEnBlanco::report, "2.report");
            default -> { }
        }
    }

    // ── I: el primer cartel ───────────────────────────────────────────────────

    /** Ha acabado el de Zapatos Nuevos, como sea. */
    public static void lesson(ServerPlayer p, Bounties.End how) {
        if (!state(p).is(LESSON)) return;
        Plots.rest(p, Plot.CARTEL);
        Plots.say(p, Plot.CARTEL, null, switch (how) {
            case DELIVERED -> "1.delivered";
            case FREED -> "1.freed";
            case BEATEN -> "1.beaten";
        }, "1.photo#2");
    }

    // ── II: el que nadie coge ─────────────────────────────────────────────────

    /** ¿Está colgado el que nadie coge? */
    public static boolean isHung(INenCapability cap) { return Plot.CARTEL.state(cap).is(POSTER); }

    /** Lo que pone que paga: más que los otros tres juntos. */
    public static int pays(INenCapability cap) { return (int) Math.round(Missions.pay(cap, "caza", "").jenny() * NenConfig.COMMON.plotPay.get()); }

    @Override
    public void press(ServerPlayer p, PlotState s, String action) {
        if (!action.equals("take") || !s.is(POSTER)) return;
        Plots.stay(p, Plot.CARTEL, CALL);
    }

    private static void pickUp(ServerPlayer p) {
        if (!state(p).is(CALL)) return;
        // Colgar también es una respuesta: que vas a ir.
        ask(p, Cast.VESNA, "2.ask", (q, pick) -> crossroads(q, pick.equals("who") ? "2.who" : "2.go"), () -> crossroads(p, "2.go"), option("who", "2.ask.who"), option("go", "2.ask.go"));
    }

    private static void crossroads(ServerPlayer p, String line) {
        if (!state(p).is(CALL)) return;
        Plots.go(p, Plot.CARTEL, CROSS);
        Plots.say(p, Plot.CARTEL, null, line, "2.where");
    }

    private static void report(ServerPlayer p) {
        if (!state(p).is(REPORT)) return;
        ask(p, Cast.VESNA, "2.report.ask", (q, pick) -> reported(q, pick.equals("tell")), () -> reported(p, false), option("tell", "2.report.tell"), option("hide", "2.report.hide"));
    }

    private static void reported(ServerPlayer p, boolean told) {
        if (!state(p).is(REPORT)) return;
        state(p).note(TOLD, told ? YES : NO);
        Plots.rest(p, Plot.CARTEL);
        if (told) Plots.say(p, Plot.CARTEL, null, "2.told#2");
        else Plots.say(p, Plot.CARTEL, null, "2.hidden");
    }

    // ── V: cómo acaba ─────────────────────────────────────────────────────────

    static boolean hasTold(PlotState s) { return s.note(TOLD) == YES; }

    static void end(ServerPlayer p, boolean written) {
        PlotState s = state(p);
        if (!s.is(ENDING)) return;
        s.note(END, written ? WRITTEN : LIST);
        Plots.rest(p, Plot.CARTEL);
        Happenings.pay(p, (written ? NenConfig.COMMON.plotPay : NenConfig.COMMON.plotPayList).get(), true);
        Plots.say(p, Plot.CARTEL, null, written ? "5.written#3" : "5.torn#3", written ? "5.written.gain" : "5.torn.gain");
    }

    // ── Para sus escenas ──────────────────────────────────────────────────────

    static PlotState state(ServerPlayer p) { return Plot.CARTEL.state(NenCapabilityProvider.get(p)); }

    static StoryChoices.Option option(String id, String key) { return new StoryChoices.Option(id, Plot.CARTEL.tr(key), Plot.CARTEL.tr(key + ".what")); }

    /** Pregunta con la cara de alguien. {@code closed}: si cierra sin contestar. */
    static void ask(ServerPlayer p, Cast who, String text, BiConsumer<ServerPlayer, String> pick, @Nullable Runnable closed, StoryChoices.Option... options) {
        ask(p, who, Plot.CARTEL.tr(text), pick, closed, List.of(options));
    }

    static void ask(ServerPlayer p, Cast who, Component text, BiConsumer<ServerPlayer, String> pick, @Nullable Runnable closed, List<StoryChoices.Option> options) {
        StoryChoices.ask(p, who.actor(), who.label(), text, options, pick, closed);
    }
}
