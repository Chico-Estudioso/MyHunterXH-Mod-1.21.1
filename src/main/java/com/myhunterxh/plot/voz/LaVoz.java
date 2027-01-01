package com.myhunterxh.plot.voz;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.lost.Caller;
import com.myhunterxh.lost.Lost;
import com.myhunterxh.lost.LostState.Trouble;
import com.myhunterxh.lost.Trail;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.plot.Script;
import com.myhunterxh.story.StoryChoices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** «La voz», la trama de Buscador. El guion, frase por frase, en {@code docs/archivados/GUION-LA-VOZ.md}. Las llamadas las lleva {@link Lost}. */
public final class LaVoz implements Script {

    /** Las partes, por orden. */
    public static final String CALL = "call", FOUND = "found", WHERE = "where", CAMP = "camp", ROOM = "room", PLATE = "plate", EYES = "eyes", ASKS = "asks", SEEK = "seek", HOUSE = "house",
            WALK = "walk", COUNT = "count";

    private static final List<String> BEATS = List.of(CALL, FOUND, WHERE, CAMP, ROOM, PLATE, EYES, ASKS, SEEK, HOUSE, WALK, COUNT);
    private static final Set<String> PLACES = Set.of(CAMP, ROOM, PLATE, EYES, HOUSE, WALK, COUNT);

    /** Lo que se recuerda: el mapa que le ha tocado, dónde está ella y qué se ve desde ahí, lo que ya se le ha contado y cómo acabó. */
    public static final String SEED = "seed", GROUND = "ground", SOUND = "sound", SUN = "sun", ASKED = "asked", END = "end";
    private static final String CHOSEN = "chosen", X = "x", Z = "z", AGAIN = "again";
    private static final int TOLD = 1, KEPT = 2;
    /** Los sitios con guardia. */
    private static final TagKey<Structure> GUARDED = TagKey.create(Registries.STRUCTURE, MyHunterXH.id("grounds"));
    /** Las preguntas que hace ella, y las que se le ofrecen a cada una. */
    public static final int QUESTIONS = 3, OPTIONS = 3, SUNS = 3;
    /** Desde aquí ya no es «no está lejos», y las vueltas que se dan para encontrar otro sitio igual. */
    private static final double FAR = 700;
    private static final int TRIES = 40;
    /** Lo que espera a quien cierra sin contestarle, en segundos. */
    private static final int PATIENCE = 45;

    // ── Lo que deja ───────────────────────────────────────────────────────────

    /** Ya ha encontrado al primero: Estrada le pasa a más gente. */
    public static boolean hasStarted(INenCapability cap) { return Plot.VOZ.state(cap).chapter() > 1; }

    /** ¿Tiene un capítulo a medias? */
    public static boolean isBusy(INenCapability cap) { return Plot.VOZ.state(cap).isOpen(); }

    public static boolean isOver(INenCapability cap) { return Plot.VOZ.state(cap).note(END) != 0; }

    /** Le dijo a Elvira dónde estaba, y se quedó con su mapa. Si no, con sus llamadas. */
    public static boolean hasMap(INenCapability cap) { return Plot.VOZ.state(cap).note(END) == TOLD; }

    /** Lo de cada día: un sitio con guardia que nadie ha pisado, o un escondrijo. */
    public static void gift(ServerPlayer p, INenCapability cap) {
        if (!hasMap(cap)) {
            say(p, q -> {
                INenCapability now = NenCapabilityProvider.get(q);
                if (!Lost.canGift(now, Bounties.day(q.server.overworld()))) return;
                Lost.given(q);
                Lost.begin(q, Caller.CACHE, Trouble.NONE, state(q).isClose());
            }, "gift.call");
            return;
        }
        ServerLevel level = p.server.overworld();
        BlockPos from = p.level() == level ? p.blockPosition() : level.getSharedSpawnPos();
        BlockPos at = level.findNearestMapStructure(GUARDED, from, NenConfig.COMMON.gpsSearchRadiusChunks.get(), true);
        if (at == null) {
            Plots.tell(p, Plot.VOZ.tr("gift.none"));
            return;
        }
        Lost.given(p);
        Compass.point(p, Level.OVERWORLD, at, Plot.VOZ.key("gift.place"));
        Plots.tell(p, Plot.VOZ.tr("gift.map", HappeningKind.tr("wind." + Happenings.wind(from, at)), Math.round(Math.hypot(at.getX() - from.getX(), at.getZ() - from.getZ()))));
        NenCapabilityProvider.sync(p);
    }

    // ── Los capítulos ─────────────────────────────────────────────────────────

    @Override
    public String again() { return "again"; }

    @Override
    public List<String> beats() { return BEATS; }

    @Override
    public boolean hasPlace(String beat) { return PLACES.contains(beat); }

    @Override
    public boolean follows(String beat) { return beat.equals(EYES); }

    /** A quien está buscando a alguien no se le llama. */
    @Override
    public boolean canBegin(ServerPlayer p) { return !Lost.of(NenCapabilityProvider.get(p)).isOpen(); }

    @Override
    public void begin(ServerPlayer p, PlotState s, int chapter) {
        switch (chapter) {
            case 1 -> on(p, CALL, "1.call#3");
            case 2 -> {
                s.note(ColdCamp.READ, 0);
                on(p, WHERE, "2.call");
            }
            case 3 -> {
                s.note(SEED, 1 + p.getRandom().nextInt(1 << 20));
                s.note(TwoPlates.DRAWN, 0);
                s.note(TwoPlates.MISSES, 0);
                Plots.go(p, Plot.VOZ, ROOM);
                say(p, null, "3.call#2");
            }
            case 4 -> {
                s.note(Stare.SEEN, 0);
                choose(p, s);
                s.moveTo(p.blockPosition());
                on(p, EYES, "4.call");
            }
            default -> {
                if (s.note(CHOSEN) == 0) choose(p, s);
                s.note(ASKED, 0);
                on(p, ASKS, "5.call");
            }
        }
    }

    /** Lo apunta, sin moverse de donde está, y luego lo cuenta. */
    private static void on(ServerPlayer p, String beat, String... lines) {
        Plots.stay(p, Plot.VOZ, beat);
        say(p, null, lines);
    }

    @Override
    public @Nullable Scene scene(ServerPlayer p, PlotState s, ServerLevel level) {
        return switch (s.beat()) {
            case CAMP -> new ColdCamp(p, level);
            case ROOM, PLATE -> new TwoPlates(p, level);
            case EYES -> new Stare(p, s, level);
            case HOUSE, WALK, COUNT -> new MapRoom(p, s, level);
            default -> null;
        };
    }

    /** Lo que pasa por el Teléfono. Si se cortó, se repite. */
    @Override
    public void idle(ServerPlayer p, PlotState s) {
        if (now(p) < s.note(AGAIN)) return;
        switch (s.beat()) {
            case CALL -> phone(p, s, Caller.NICO);
            case FOUND -> heard(p);
            case WHERE -> phone(p, s, Caller.VOICE);
            case ASKS -> ask(p);
            case SEEK -> phone(p, s, Caller.NORA);
            default -> { }
        }
    }

    /** Ha señalado un hueco del mapa. */
    @Override
    public void press(ServerPlayer p, PlotState s, String action) {
        if (!s.is(ROOM) || !action.startsWith("hole:") || !(Plots.of(p) instanceof TwoPlates it)) return;
        for (int i = 0; i < MapSheet.HOLES; i++) if (action.equals("hole:" + i)) it.point(p, s, i);
    }

    private static void phone(ServerPlayer p, PlotState s, Caller who) {
        if (Lost.of(NenCapabilityProvider.get(p)).isOpen()) return;
        Lost.begin(p, who, Trouble.NONE, s.isClose(), who == Caller.NORA ? near(p, s) : Bounties.somewhere(p, s.isClose()));
    }

    /** Ha llegado adonde decía alguien que no está, o que ya no llama. Lo que hay allí es cosa nuestra. */
    public static void arrived(ServerPlayer p, Caller who, BlockPos at) {
        PlotState s = state(p);
        String beat = who == Caller.VOICE && s.is(WHERE) ? CAMP : who == Caller.NORA && s.is(SEEK) ? HOUSE : null;
        if (beat == null) return;
        s.moveTo(at);
        Plots.stay(p, Plot.VOZ, beat);
    }

    // ── I: la otra ────────────────────────────────────────────────────────────

    /** Ha encontrado a Nico. */
    public static void found(ServerPlayer p) {
        if (!state(p).is(CALL)) return;
        Plots.stay(p, Plot.VOZ, FOUND);
        heard(p);
    }

    private static void heard(ServerPlayer p) {
        say(p, q -> ask(q, Cast.HUGO, "1.ask", LaVoz::wondered, () -> wondered(q, "quiet"), option("who", "1.ask.who"), option("quiet", "1.ask.quiet")), "1.line", "1.voice");
    }

    private static void wondered(ServerPlayer p, String pick) {
        if (!state(p).is(FOUND)) return;
        Plots.rest(p, Plot.VOZ);
        say(p, null, pick.equals("who") ? "1.who#2" : "1.quiet");
    }

    // ── IV y V: dónde está ella ───────────────────────────────────────────────

    /** Elige dónde vive y apunta lo que se ve desde ahí. Todo es verdad menos la ventana, que se hará donde diga. */
    private static void choose(ServerPlayer p, PlotState s) {
        put(s, p.server.overworld(), Bounties.somewhere(p, s.isClose()));
        s.note(SUN, p.getRandom().nextInt(SUNS));
        s.note(CHOSEN, 1);
    }

    private static void put(PlotState s, ServerLevel level, BlockPos at) {
        Trail there = Trail.at(level, at);
        s.note(X, at.getX());
        s.note(Z, at.getZ());
        s.note(GROUND, there.ground());
        s.note(SOUND, there.sound());
    }

    /** Donde se dijo; y si desde entonces se ha ido lejos, un sitio de aquí que se le parezca, para que siga siendo verdad. */
    private static BlockPos near(ServerPlayer p, PlotState s) {
        if (s.isClose()) return Bounties.somewhere(p, true);
        ServerLevel level = p.server.overworld();
        BlockPos from = p.level() == level ? p.blockPosition() : level.getSharedSpawnPos(), best = new BlockPos(s.note(X), from.getY(), s.note(Z));
        if (Math.hypot(best.getX() - from.getX(), best.getZ() - from.getZ()) < FAR) return best;
        int most = -1;
        for (int i = 0; i < TRIES && most < 3; i++) {
            BlockPos at = Bounties.somewhere(p, false);
            Trail there = Trail.at(level, at);
            int alike = (there.ground() == s.note(GROUND) ? 2 : 0) + (there.sound() == s.note(SOUND) ? 1 : 0);
            if (alike <= most) continue;
            most = alike;
            best = at;
        }
        return best;
    }

    /** Lo que contesta quien dice la verdad a cada una de sus tres preguntas. */
    public static int truth(PlotState s, int question) { return s.note(question == 0 ? GROUND : question == 1 ? SOUND : SUN); }

    static Component seen(int question, int which) {
        return switch (question) {
            case 0 -> Lost.tr("note.ground." + Trail.GROUNDS.get(Math.clamp(which, 0, Trail.GROUNDS.size() - 1)));
            case 1 -> Lost.tr("note.sound." + Trail.SOUNDS.get(Math.clamp(which, 0, Trail.SOUNDS.size() - 1)));
            default -> Plot.VOZ.tr("5.sun." + Math.clamp(which, 0, SUNS - 1));
        };
    }

    /** Las respuestas que se ofrecen: la buena y otras, siempre las mismas y en el mismo orden. */
    public static List<Integer> offered(PlotState s, int question) {
        int all = question == 0 ? Trail.GROUNDS.size() : question == 1 ? Trail.SOUNDS.size() : SUNS, right = truth(s, question), step = question == 2 ? 1 : 2 + Math.floorMod(s.note(X), 3);
        List<Integer> out = new ArrayList<>(List.of(right));
        for (int i = 1; out.size() < Math.min(OPTIONS, all); i++) {
            int other = (right + i * step + i / all) % all; // si a saltos no salen bastantes, se corre uno
            if (!out.contains(other)) out.add(other);
        }
        Collections.rotate(out, Math.floorMod(s.note(Z) + question, out.size()));
        return out;
    }

    /** Por una vez, pregunta ella. */
    private static void ask(ServerPlayer p) {
        PlotState s = state(p);
        int n = s.note(ASKED);
        if (!s.is(ASKS) || n >= QUESTIONS) return;
        List<StoryChoices.Option> all = new ArrayList<>();
        for (int which : offered(s, n)) all.add(new StoryChoices.Option(String.valueOf(which), seen(n, which), CommonComponents.EMPTY));
        StoryChoices.ask(p, "", Lost.tr("voice"), Plot.VOZ.tr("5.ask." + n), all, (q, pick) -> told(q, n, pick), () -> {
            s.note(AGAIN, now(p) + PATIENCE);
            say(p, null, "5.later");
        });
    }

    private static void told(ServerPlayer p, int question, String pick) {
        PlotState s = state(p);
        if (!s.is(ASKS) || s.note(ASKED) != question) return;
        if (!pick.equals(String.valueOf(truth(s, question)))) {
            say(p, LaVoz::ask, "5.wrong");
            return;
        }
        s.note(ASKED, question + 1);
        if (question + 1 < QUESTIONS) {
            NenCapabilityProvider.sync(p);
            say(p, LaVoz::ask, "5.right." + question);
            return;
        }
        on(p, SEEK, "5.right." + question, "5.told");
    }

    // ── V: cómo acaba ─────────────────────────────────────────────────────────

    static void end(ServerPlayer p, boolean told) {
        PlotState s = state(p);
        if (!s.is(told ? WALK : COUNT)) return;
        s.note(END, told ? TOLD : KEPT);
        Plots.rest(p, Plot.VOZ);
        Happenings.pay(p, NenConfig.COMMON.vozPay.get(), true);
        say(p, null, told ? "5.home#4" : "5.gone#4", "5.photo#2", told ? "5.home.gain" : "5.gone.gain");
    }

    // ── Para sus escenas ──────────────────────────────────────────────────────

    static PlotState state(ServerPlayer p) { return Plot.VOZ.state(NenCapabilityProvider.get(p)); }

    /** En segundos, que es lo que cabe en una nota. */
    private static int now(ServerPlayer p) { return (int) (p.server.overworld().getGameTime() / 20); }

    static StoryChoices.Option option(String id, String key) { return new StoryChoices.Option(id, Plot.VOZ.tr(key), Plot.VOZ.tr(key + ".what")); }

    /** Pregunta con la cara de alguien. {@code closed}: si cierra sin contestar. */
    static void ask(ServerPlayer p, Cast who, String text, BiConsumer<ServerPlayer, String> pick, @Nullable Runnable closed, StoryChoices.Option... options) {
        StoryChoices.ask(p, who.actor(), who.label(), Plot.VOZ.tr(text), List.of(options), pick, closed);
    }

    static void say(ServerPlayer p, @Nullable Consumer<ServerPlayer> after, String... keys) { Plots.say(p, Plot.VOZ, after, keys); }

    static void hint(ServerPlayer p, String key, Object... args) { p.displayClientMessage(Plot.VOZ.tr(key, args), true); }
}
