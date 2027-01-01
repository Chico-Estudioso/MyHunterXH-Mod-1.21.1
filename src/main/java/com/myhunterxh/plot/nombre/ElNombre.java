package com.myhunterxh.plot.nombre;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.heist.Crew;
import com.myhunterxh.heist.Heists;
import com.myhunterxh.heist.Signature;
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

/** «El nombre», la trama de Forajido. El guion, frase por frase, en {@code docs/archivados/GUION-EL-NOMBRE.md}. Los golpes de cada día los lleva {@link Heists}. */
public final class ElNombre implements Script {

    /** Las partes, por orden. Todas pasan en algún sitio. */
    public static final String MEET = "meet", PAWN = "pawn", CHAMBER = "chamber", DOUBT = "doubt", PAPERS = "papers", VERDICT = "verdict", BAIT = "bait", NIGHT = "night", TRUTH = "truth", LAST = "last", FIRES = "fires";

    private static final List<String> BEATS = List.of(MEET, PAWN, CHAMBER, DOUBT, PAPERS, VERDICT, BAIT, NIGHT, TRUTH, LAST, FIRES);

    /** Lo que se recuerda: quiénes fueron al primer golpe, con qué firma (desde uno) y cómo acabó. */
    public static final String CREW = "crew", SIGN = "sign", END = "end";
    private static final int KEPT = 1, BURNT = 2;

    // ── Lo que deja ───────────────────────────────────────────────────────────

    /** Ya ha dado el primero con ellos: puede dar el suyo cada día. */
    public static boolean hasCrew(INenCapability cap) { return Plot.NOMBRE.state(cap).chapter() > 1; }

    /** Con qué firma. Quien no ha elegido todavía, con la primera. */
    public static Signature sign(INenCapability cap) { return Signature.of(Plot.NOMBRE.state(cap).note(SIGN) - 1); }

    public static boolean isOver(INenCapability cap) { return Plot.NOMBRE.state(cap).note(END) != 0; }

    /** Se quedó el nombre: entra donde quiere, y de vez en cuando vienen a por él. */
    public static boolean isNobody(INenCapability cap) { return Plot.NOMBRE.state(cap).note(END) == KEPT; }

    /** Lo quemó: van los tres a todo. */
    public static boolean isFree(INenCapability cap) { return Plot.NOMBRE.state(cap).note(END) == BURNT; }

    /** ¿Lo está mirando la guardia de una escena? Entonces la barra de la alarma es de la escena. */
    public static boolean isWatched(ServerPlayer p) { return Plots.of(p) instanceof Job job && job.isWatching(); }

    // ── Los capítulos ─────────────────────────────────────────────────────────

    @Override
    public String again() { return "again"; }

    @Override
    public List<String> beats() { return BEATS; }

    @Override
    public boolean hasPlace(String beat) { return true; }

    /** A quien está en mitad de un golpe no se le llama. */
    @Override
    public boolean canBegin(ServerPlayer p) { return !Heists.of(NenCapabilityProvider.get(p)).isOpen(); }

    @Override
    public void begin(ServerPlayer p, PlotState s, int chapter) {
        String beat = switch (chapter) {
            case 1 -> MEET;
            case 2 -> CHAMBER;
            case 3 -> DOUBT;
            case 4 -> BAIT;
            default -> TRUTH;
        };
        for (String key : List.of(PawnShop.RING, ThreeLocks.ASKED, ThreeLocks.DONE, Bonfire.HEARD, Customs.READ, Bait.TRIED)) s.note(key, 0);
        if (beat.equals(TRUTH)) s.note(SevenFires.BURNT, 0);
        Plots.go(p, Plot.NOMBRE, beat);
        say(p, null, chapter == 1 ? "1.call#3" : chapter == 2 ? "2.call#2" : chapter + ".call");
    }

    @Override
    public @Nullable Scene scene(ServerPlayer p, PlotState s, ServerLevel level) {
        return switch (s.beat()) {
            case MEET, DOUBT, VERDICT, TRUTH -> new Bonfire(p, s, level);
            case PAWN -> new PawnShop(p, s, level);
            case CHAMBER, LAST -> new ThreeLocks(p, s, level);
            case PAPERS -> new Customs(p, s, level);
            case BAIT -> new Bait(p, s, level);
            case NIGHT -> new FourWindows(p, s, level);
            case FIRES -> new SevenFires(p, s, level);
            default -> null;
        };
    }

    // ── Cómo acaba ────────────────────────────────────────────────────────────

    static void end(ServerPlayer p, boolean kept) {
        PlotState s = state(p);
        if (!s.is(kept ? LAST : FIRES)) return;
        s.note(END, kept ? KEPT : BURNT);
        Plots.rest(p, Plot.NOMBRE);
        Happenings.pay(p, NenConfig.COMMON.nombrePay.get(), true);
        say(p, null, kept ? "5.kept#4" : "5.burnt#5", "5.photo", kept ? "5.kept.gain" : "5.burnt.gain");
    }

    // ── Para sus escenas ──────────────────────────────────────────────────────

    static PlotState state(ServerPlayer p) { return Plot.NOMBRE.state(NenCapabilityProvider.get(p)); }

    /** ¿Vino al primer golpe? */
    static boolean came(PlotState s, Crew who) { return who.isIn(s.note(CREW)); }

    static StoryChoices.Option option(String id, String key) { return new StoryChoices.Option(id, Plot.NOMBRE.tr(key), Plot.NOMBRE.tr(key + ".what")); }

    /** Pregunta con la cara de alguien. {@code closed}: si cierra sin contestar. */
    static void ask(ServerPlayer p, Cast who, String text, BiConsumer<ServerPlayer, String> pick, @Nullable Runnable closed, StoryChoices.Option... options) {
        StoryChoices.ask(p, who.actor(), who.label(), Plot.NOMBRE.tr(text), List.of(options), pick, closed);
    }

    static void say(ServerPlayer p, @Nullable Consumer<ServerPlayer> after, String... keys) { Plots.say(p, Plot.NOMBRE, after, keys); }

    static void hint(ServerPlayer p, String key, Object... args) { p.displayClientMessage(Plot.NOMBRE.tr(key, args), true); }
}
