package com.myhunterxh.plot.cuenta;

import com.myhunterxh.clinic.Clinic;
import com.myhunterxh.clinic.ClinicState;
import com.myhunterxh.clinic.Ill;
import com.myhunterxh.clinic.Patient;
import com.myhunterxh.clinic.Pulse;
import com.myhunterxh.clinic.Ward;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.OpenPlotPagePacket;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.plot.Script;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** «La misma cuenta», la trama de Médico. El guion, frase por frase, en {@code docs/archivados/GUION-LA-MISMA-CUENTA.md}. Las consultas de cada día las lleva {@link Clinic}. */
public final class LaMismaCuenta implements Script {

    /** Las partes, por orden. Todas pasan en algún sitio. */
    public static final String FIRST = "first", THIRD = "third", VILLAGE = "village", SICK = "sick", LEDGER = "ledger", WAITING = "waiting", LIST = "list", LAST = "last", GIRL = "girl", NIGHT = "night";

    private static final List<String> BEATS = List.of(FIRST, THIRD, VILLAGE, SICK, LEDGER, WAITING, LIST, LAST, GIRL, NIGHT);

    /** Lo que se recuerda: cómo acabó; la semilla de la libreta y de los remedios; a quiénes se les ha hablado y tomado el pulso; y por dónde va lo de cada parte. */
    public static final String END = "end", SEED = "seed", MET = "met", FELT = "felt", STEP = "step", HIS = "his";
    private static final int NOTEBOOK = 1, WINTER = 2;

    /** Las pantallas que se abren desde aquí. */
    public static final String PAGE = "cuenta:", PULSE = "pulse:", PAIRS = "ledger", DOSES = "doses";

    // ── Lo que deja ───────────────────────────────────────────────────────────

    /** Ya ha pasado la primera consulta: Leorio le manda más. */
    public static boolean hasBag(INenCapability cap) { return Plot.CUENTA.state(cap).chapter() > 1; }

    /** Tiene un capítulo a medias. */
    public static boolean isBusy(INenCapability cap) { return Plot.CUENTA.state(cap).isOpen(); }

    public static boolean isOver(INenCapability cap) { return Plot.CUENTA.state(cap).note(END) != 0; }

    /** Se quedó toda la noche: tiene el cuaderno de Lázaro. */
    public static boolean hasNotebook(INenCapability cap) { return Plot.CUENTA.state(cap).note(END) == NOTEBOOK; }

    /** Se quedó el Invierno. */
    public static boolean hasWinter(INenCapability cap) { return Plot.CUENTA.state(cap).note(END) == WINTER; }

    /** Para probar las consultas con cuaderno sin jugarla entera. */
    public static void finished(INenCapability cap) { Plot.CUENTA.state(cap).note(END, NOTEBOOK); }

    /** La carpa de un capítulo, si está en una. */
    public static @Nullable Ward ward(ServerPlayer p) { return Plots.of(p) instanceof Infirmary it ? it.ward : null; }

    // ── De quién es cada pulso ────────────────────────────────────────────────

    /** A quiénes se les puede tomar en esa parte, por orden. */
    public static List<Cast> people(String beat) {
        return switch (beat) {
            case VILLAGE -> Feast.PEOPLE;
            case WAITING -> WaitingRoom.PEOPLE;
            case GIRL, NIGHT -> List.of(Cast.MINA);
            default -> List.of();
        };
    }

    /** El de esa persona. El de Mina se va calmando según pasa la noche. */
    public static Pulse pulse(PlotState s, int who) {
        return switch (s.beat()) {
            case VILLAGE -> Feast.pulse(who);
            case WAITING -> WaitingRoom.pulse(who);
            case NIGHT -> LastPatient.pulse(s.note(STEP));
            default -> Ill.INVIERNO.pulse;
        };
    }

    public static boolean isFelt(PlotState s, int who) { return (s.note(FELT) >> who & 1) != 0; }

    // ── Los capítulos ─────────────────────────────────────────────────────────

    @Override
    public String again() { return "again"; }

    @Override
    public List<String> beats() { return BEATS; }

    @Override
    public boolean hasPlace(String beat) { return true; }

    /** A quien está en mitad de una consulta no se le llama. */
    @Override
    public boolean canBegin(ServerPlayer p) { return !Clinic.of(NenCapabilityProvider.get(p)).isOpen(); }

    @Override
    public void begin(ServerPlayer p, PlotState s, int chapter) {
        ClinicState clinic = Clinic.of(NenCapabilityProvider.get(p));
        for (String key : List.of(MET, FELT, STEP)) s.note(key, 0);
        s.note(SEED, p.getRandom().nextInt(Integer.MAX_VALUE));
        switch (chapter) {
            case 1 -> {
                s.note(END, 0);
                s.note(HIS, 0);
                clinic.admit(FirstConsult.patients(), FirstConsult.HOURS, true);
            }
            case 3 -> clinic.admit(Borrowed.patients(), Borrowed.HOURS, true);
            default -> { }
        }
        Plots.go(p, Plot.CUENTA, switch (chapter) {
            case 1 -> FIRST;
            case 2 -> VILLAGE;
            case 3 -> SICK;
            case 4 -> WAITING;
            default -> LAST;
        });
        say(p, null, chapter == 1 ? "1.call#3" : chapter == 4 ? "4.call#2" : chapter + ".call");
    }

    @Override
    public @Nullable Scene scene(ServerPlayer p, PlotState s, ServerLevel level) {
        return switch (s.beat()) {
            case FIRST, THIRD -> new FirstConsult(p, s, level);
            case VILLAGE -> new Feast(p, s, level);
            case SICK, LEDGER -> new Borrowed(p, s, level);
            case WAITING, LIST -> new WaitingRoom(p, s, level);
            case LAST, GIRL, NIGHT -> new LastPatient(p, s, level);
            default -> null;
        };
    }

    /** {@code felt:2}, ya le ha cogido el pulso; {@code this:2}, es ese; {@code pair:0:3}; {@code dose:te}; {@code hold}, una ronda más sin soltarla. */
    @Override
    public void press(ServerPlayer p, PlotState s, String action) {
        if (StoryDialogue.isPlaying(p)) return;
        String[] a = action.split(":");
        int i = a.length > 1 ? digit(a[1]) : -1;
        switch (Plots.of(p)) {
            case null -> { }
            case Feast it when a[0].equals("felt") -> felt(p, s, i);
            case Feast it when a[0].equals("this") -> it.point(p, s, i);
            case WaitingRoom it when a[0].equals("felt") -> felt(p, s, i);
            case WaitingRoom it when a[0].equals("this") -> it.point(p, s, i);
            case Borrowed it when a[0].equals("pair") && a.length == 3 -> it.pair(p, s, i, digit(a[2]));
            case LastPatient it when a[0].equals("dose") && a.length == 2 -> it.dose(p, s, a[1]);
            case LastPatient it when a[0].equals("felt") -> it.felt(p, s);
            case LastPatient it when a[0].equals("hold") -> it.hold(p, s);
            default -> { }
        }
    }

    private static int digit(String a) { return a.length() == 1 && Character.isDigit(a.charAt(0)) ? a.charAt(0) - '0' : -1; }

    private static void felt(ServerPlayer p, PlotState s, int who) {
        if (who < 0 || who >= people(s.beat()).size() || isFelt(s, who)) return;
        s.note(FELT, s.note(FELT) | 1 << who);
        NenCapabilityProvider.sync(p);
    }

    // ── Cómo acaba ────────────────────────────────────────────────────────────

    /** Se acaba un capítulo: la carpa, si la había, se recoge. */
    static void rest(ServerPlayer p) {
        ClinicState clinic = Clinic.of(NenCapabilityProvider.get(p));
        if (clinic.isPlot()) clinic.close();
        Plots.rest(p, Plot.CUENTA);
    }

    static void end(ServerPlayer p, boolean stayed) {
        PlotState s = state(p);
        if (!s.is(stayed ? NIGHT : GIRL)) return;
        s.note(END, stayed ? NOTEBOOK : WINTER);
        rest(p);
        Happenings.pay(p, NenConfig.COMMON.cuentaPay.get(), true);
        say(p, null, stayed ? "5.night.end#3" : "5.keep.end#2", "5.sign", stayed ? "5.night.gain" : "5.keep.gain");
    }

    // ── Para sus escenas ──────────────────────────────────────────────────────

    static PlotState state(ServerPlayer p) { return Plot.CUENTA.state(NenCapabilityProvider.get(p)); }

    /** ¿Ha hablado ya con esa persona? Desde ahora, sí. */
    static boolean meets(PlotState s, int who) {
        boolean met = (s.note(MET) >> who & 1) != 0;
        s.note(MET, s.note(MET) | 1 << who);
        return met;
    }

    static void open(ServerPlayer p, String page) { PacketDistributor.sendToPlayer(p, new OpenPlotPagePacket(PAGE + page)); }

    static StoryChoices.Option option(String id, String key) { return new StoryChoices.Option(id, Plot.CUENTA.tr(key), Plot.CUENTA.tr(key + ".what")); }

    static void ask(ServerPlayer p, Cast who, String text, BiConsumer<ServerPlayer, String> pick, StoryChoices.Option... options) {
        StoryChoices.ask(p, who.actor(), who.label(), Plot.CUENTA.tr(text), List.of(options), pick, null);
    }

    static void say(ServerPlayer p, @Nullable Consumer<ServerPlayer> after, String... keys) { Plots.say(p, Plot.CUENTA, after, keys); }

    static void hint(ServerPlayer p, String key) { p.displayClientMessage(Plot.CUENTA.tr(key), true); }

    /** Un paciente de la trama, que contesta con sus palabras. */
    static Patient patient(Cast who, Ill ill, Ill.Cause says, boolean hides, String line) { return new Patient(who, ill, 0).says(says, hides).line(Plot.CUENTA.key(line)); }
}
