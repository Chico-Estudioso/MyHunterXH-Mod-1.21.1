package com.myhunterxh.plot.caja;

import com.myhunterxh.common.config.NenConfig;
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
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.tomb.Tomb;
import com.myhunterxh.tomb.TombPlan;
import com.myhunterxh.tomb.Tombs;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** «Siempre llega antes», la trama de Cazador de Tesoros. El guion, frase por frase, en {@code docs/archivados/GUION-SIEMPRE-LLEGA-ANTES.md}. Las tumbas de cada día las lleva {@link Tombs}. */
public final class SiempreLlegaAntes implements Script {

    /** Las partes, por orden. Todas pasan en algún sitio. */
    public static final String MEET = "meet", FIRST = "first", SECOND = "second", RACE = "race", LETTER = "letter", HOUSE = "house", CELLAR = "cellar", FIFTH = "fifth", SIXTH = "sixth", OWN = "own";

    private static final List<String> BEATS = List.of(MEET, FIRST, SECOND, RACE, LETTER, HOUSE, CELLAR, FIFTH, SIXTH, OWN);

    /** Lo que se recuerda: cómo acabó, y las letras que ya se han acertado. */
    public static final String END = "end", ROUND = "round";
    private static final int GIVEN = 1, EMPTY = 2;

    // ── Lo que deja ───────────────────────────────────────────────────────────

    /** Ya ha salido de la primera: Lance le da mapas. */
    public static boolean hasKey(INenCapability cap) { return Plot.CAJA.state(cap).chapter() > 1; }

    /** Tiene un capítulo a medias. */
    public static boolean isBusy(INenCapability cap) { return Plot.CAJA.state(cap).isOpen(); }

    public static boolean isOver(INenCapability cap) { return Plot.CAJA.state(cap).note(END) != 0; }

    /** Le dio la caja: las notas van firmadas. */
    public static boolean isFriend(INenCapability cap) { return Plot.CAJA.state(cap).note(END) == GIVEN; }

    /** Para probar las notas sin jugarla entera: como si le hubiera dado la caja. */
    public static void finished(INenCapability cap) { Plot.CAJA.state(cap).note(END, GIVEN); }

    /** ¿Está dentro de una de las suyas? Entonces lo del panel lo dice la escena. */
    public static boolean isInside(ServerPlayer p) { return Plots.of(p) instanceof Crypt it && it.zone() != TombPlan.Zone.OUT; }

    // ── Los capítulos ─────────────────────────────────────────────────────────

    @Override
    public String again() { return "again"; }

    @Override
    public List<String> beats() { return BEATS; }

    @Override
    public boolean hasPlace(String beat) { return true; }

    /** A quien está en mitad de un mapa no se le llama. */
    @Override
    public boolean canBegin(ServerPlayer p) { return !Tombs.of(NenCapabilityProvider.get(p)).isOpen(); }

    @Override
    public void begin(ServerPlayer p, PlotState s, int chapter) {
        String beat = switch (chapter) {
            case 1 -> MEET;
            case 2 -> SECOND;
            case 3 -> RACE;
            case 4 -> LETTER;
            default -> FIFTH;
        };
        if (chapter == 1) s.note(END, 0);
        if (chapter == 4) {
            s.note(ROUND, 0);
            s.note(Crypt.SEED, p.getRandom().nextInt(Integer.MAX_VALUE));
        }
        go(p, s, beat);
        say(p, null, chapter == 1 ? "1.call#3" : chapter == 3 ? "3.call#2" : chapter + ".call");
    }

    /** A otro sitio. Si allí hay una tumba, es nueva. */
    static void go(ServerPlayer p, PlotState s, String beat) {
        List<TombPlan.Kind> kinds = kinds(beat);
        if (!kinds.isEmpty()) Crypt.fresh(s, seed(beat, kinds, p.getRandom()));
        Plots.go(p, Plot.CAJA, beat);
    }

    private static List<TombPlan.Kind> kinds(String beat) {
        return switch (beat) {
            case MEET, FIRST -> FirstTomb.ROOMS;
            case SECOND -> OpenTomb.ROOMS;
            case RACE -> Race.ROOMS;
            case HOUSE, CELLAR -> Bakery.ROOMS;
            case FIFTH -> LastTomb.ROOMS;
            case SIXTH -> SixthTomb.ROOMS;
            case OWN -> OwnTomb.ROOMS;
            default -> List.of();
        };
    }

    /** Una cualquiera. Debajo del horno, los dardos van todos altos: lo dice la pared. */
    private static int seed(String beat, List<TombPlan.Kind> kinds, RandomSource random) {
        int seed = random.nextInt(Integer.MAX_VALUE / 2);
        while (beat.equals(HOUSE) && !Bakery.isAllHigh(new TombPlan(seed, kinds, TombPlan.DEEP, false))) seed++;
        return seed;
    }

    @Override
    public @Nullable Scene scene(ServerPlayer p, PlotState s, ServerLevel level) {
        if (!s.is(LETTER) && !Tomb.isFree(p.getUUID(), level, s.spot())) return null; // ahí al lado está la de otra persona: cuando se recoja
        return switch (s.beat()) {
            case MEET, FIRST -> new FirstTomb(p, s, level);
            case SECOND -> new OpenTomb(p, s, level);
            case RACE -> new Race(p, s, level);
            case LETTER -> new Letters(p, level);
            case HOUSE, CELLAR -> new Bakery(p, s, level);
            case FIFTH -> new LastTomb(p, s, level);
            case SIXTH -> new SixthTomb(p, s, level);
            case OWN -> new OwnTomb(p, s, level);
            default -> null;
        };
    }

    @Override
    public void press(ServerPlayer p, PlotState s, String action) {
        if (Plots.of(p) instanceof Letters it && action.startsWith("letter:")) {
            for (int i = 0; i < Hand.CHOICES; i++) if (action.equals("letter:" + i)) it.point(p, s, i);
        } else if (Plots.of(p) instanceof LastTomb it && action.equals("read")) it.read(p, s);
    }

    // ── Cómo acaba ────────────────────────────────────────────────────────────

    static void end(ServerPlayer p, boolean given) {
        PlotState s = state(p);
        if (!s.is(given ? SIXTH : OWN)) return;
        s.note(END, given ? GIVEN : EMPTY);
        Plots.rest(p, Plot.CAJA);
        Happenings.pay(p, NenConfig.COMMON.cajaPay.get(), true);
        say(p, null, given ? "5.sixth.end#3" : "5.own.end#2", "5.photo", given ? "5.sixth.gain" : "5.own.gain");
    }

    // ── Para sus escenas ──────────────────────────────────────────────────────

    static PlotState state(ServerPlayer p) { return Plot.CAJA.state(NenCapabilityProvider.get(p)); }

    static StoryChoices.Option option(String id, String key) { return new StoryChoices.Option(id, Plot.CAJA.tr(key), Plot.CAJA.tr(key + ".what")); }

    /** Pregunta con la cara de alguien. */
    static void ask(ServerPlayer p, Cast who, String text, BiConsumer<ServerPlayer, String> pick, StoryChoices.Option... options) {
        StoryChoices.ask(p, who.actor(), who.label(), Plot.CAJA.tr(text), List.of(options), pick, null);
    }

    static void say(ServerPlayer p, @Nullable Consumer<ServerPlayer> after, String... keys) { Plots.say(p, Plot.CAJA, after, keys); }

    /** Algo que se dice de paso. Si ya hay alguien hablando, no se dice. */
    static void aside(ServerPlayer p, String key, Object... args) { if (!StoryDialogue.isPlaying(p)) Plots.tell(p, Plot.CAJA.tr(key, args)); }

    static void hint(ServerPlayer p, String key, Object... args) { p.displayClientMessage(Plot.CAJA.tr(key, args), true); }

    /** Uno de los de la cesta. */
    public static ItemStack bun() {
        ItemStack bun = new ItemStack(Items.BREAD);
        bun.set(DataComponents.CUSTOM_NAME, Tombs.tr("bun").withStyle(st -> st.withItalic(false)));
        return bun;
    }
}
