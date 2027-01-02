package com.myhunterxh.mission;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.bounty.BountyState;
import com.myhunterxh.beast.BeastBook;
import com.myhunterxh.fusion.Pair;
import com.myhunterxh.boss.BossDef;
import com.myhunterxh.boss.Bosses;
import com.myhunterxh.card.Cards;
import com.myhunterxh.clinic.Clinic;
import com.myhunterxh.clinic.ClinicState;
import com.myhunterxh.clinic.Patient;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.company.Clans;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.dimension.continent.Realm;
import com.myhunterxh.dossier.DossierState;
import com.myhunterxh.dossier.Dossiers;
import com.myhunterxh.dossier.Rogue;
import com.myhunterxh.expedition.Districts;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.heist.HeistState;
import com.myhunterxh.heist.Heists;
import com.myhunterxh.letter.Glyph;
import com.myhunterxh.lost.Lost;
import com.myhunterxh.lost.LostState;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Learning;
import com.myhunterxh.mentor.NextTechnique;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.meet.MeetState;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.mentor.post.Affair;
import com.myhunterxh.mentor.post.Post;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.nen.mau.MauRegistry;
import com.myhunterxh.nen.mau.MauTechnique;
import com.myhunterxh.nen.mau.MauUnlocks;
import com.myhunterxh.nen.system.HunterAttributes;
import com.myhunterxh.nen.system.StarTrials;
import com.myhunterxh.nen.technique.Mastery;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.caja.SiempreLlegaAntes;
import com.myhunterxh.plot.cuenta.LaMismaCuenta;
import com.myhunterxh.plot.nombre.ElNombre;
import com.myhunterxh.plot.voz.LaVoz;
import com.myhunterxh.profession.Professions;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.birth.Births;
import com.myhunterxh.race.gift.Gifts;
import com.myhunterxh.story.FirstStep;
import com.myhunterxh.story.StoryGuide;
import com.myhunterxh.story.underworld.UnderworldChapter;
import com.myhunterxh.story.underworld.UnderworldEnding;
import com.myhunterxh.tomb.TombState;
import com.myhunterxh.tomb.Tombs;
import com.myhunterxh.village.Kin;
import com.myhunterxh.village.Villages;
import com.myhunterxh.village.tale.Beat;
import com.myhunterxh.village.tale.Tale;
import com.myhunterxh.village.tale.Tales;
import com.myhunterxh.weapon.Arm;
import com.myhunterxh.weapon.Venom;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * Todo lo que alguien tiene abierto, en un solo sitio: la historia, lo que lleva a medias, lo que puede hacer cuando quiera y lo que ya ha hecho. De aquí
 * salen la pestaña de Misiones del Teléfono, la Solicitud del Examen y lo que se sigue en pantalla. Un sistema nuevo que dé algo que hacer se apunta aquí:
 * un {@link Kind}, su línea en {@link #of} y sus textos. Solo mira lo que también sabe el cliente; lo demás llega en {@link Live}.
 */
public final class MissionLog {

    /** Los apartados de la lista, por orden. */
    public enum Group { STORY, OPEN, FREE, DONE }

    /** Qué es cada línea. Su nombre es el que se guarda al seguirla. */
    public enum Kind {
        STORY(Group.STORY), STEP(Group.STORY), AHEAD(Group.STORY),
        JOB(Group.OPEN), NO_JOB(Group.OPEN), PLOT(Group.OPEN), DOSSIER(Group.OPEN), LOST(Group.OPEN), HEIST(Group.OPEN), TOMB(Group.OPEN), CONSULT(Group.OPEN), ORIGIN(Group.OPEN), TECHNIQUE(Group.OPEN), BOUNTY(Group.OPEN), HAPPENING(Group.OPEN), STAR(Group.OPEN), CLAN(Group.OPEN), MEET(Group.OPEN), DEBT(Group.OPEN), FAVOUR(Group.OPEN),
        POINTS(Group.FREE), PROFESSION(Group.FREE), POSTERS(Group.FREE), DOSSIERS(Group.FREE), CALLS(Group.FREE), HEISTS(Group.FREE), TOMBS(Group.FREE), CONSULTS(Group.FREE), LESSONS(Group.FREE), FOUND(Group.FREE), HUNT(Group.FREE), COLISEUM(Group.FREE), CARDS(Group.FREE), CALDERA(Group.FREE), FURNADOOM(Group.FREE), PEOPLE(Group.FREE), LETTERS(Group.FREE), MASTERY(Group.FREE), MAUS(Group.FREE), ARMS(Group.FREE), VENOMS(Group.FREE), POACHERS(Group.FREE), AFFAIRS(Group.FREE), GIFT(Group.FREE),
        BEASTS(Group.OPEN), PAST(Group.DONE);

        public final Group group;

        Kind(Group group) { this.group = group; }

        public String id() { return name().toLowerCase(Locale.ROOT); }

        /** ¿Se puede dejar fija en pantalla? La de la historia ya sale sola. */
        public boolean canFollow() { return (group == Group.OPEN || group == Group.FREE) && this != NO_JOB; }

        public static @Nullable Kind byId(String id) { return Arrays.stream(values()).filter(k -> k.id().equals(id)).findFirst().orElse(null); }
    }

    public enum State { NOW, OPEN, DONE, LATER }

    /** Una misión. {@code step} solo lo tienen las primeras; {@code hidden}, de la que todavía no se cuenta nada; {@code who}, el instructor del que va, o "". */
    public record Entry(Kind kind, @Nullable FirstStep step, State state, Component title, Component text, int have, int need, int color, boolean hidden, Supplier<ItemStack> icon, String who) {
        public Entry(Kind kind, @Nullable FirstStep step, State state, Component title, Component text, int have, int need, int color, boolean hidden, Supplier<ItemStack> icon) {
            this(kind, step, state, title, text, have, need, color, hidden, icon, "");
        }
        public Group group() { return state == State.DONE ? Group.DONE : kind.group; }
        public String amount() { return !hidden && (need > 1 || kind == Kind.JOB) ? have + "/" + need : ""; }
    }

    /** El encargo que se lleva, contado. */
    public record Job(Component what, int have, int need, int color) {}

    /** Solo viaja el objetivo que se sigue, nunca la colección entera. */
    public record Bond(String id, int affection, int wins) {
        public static final Bond NONE = new Bond("", 0, -1);

        public static Bond of(INenCapability cap) {
            BeastBook book = cap.beasts();
            Pair pair = book.testing() == null ? book.selected() : book.testing();
            if (pair == null || book.pledged() != null) return NONE;
            return new Bond(pair.id, cap.fusion().harmony(pair), book.testing() == null ? -1 : book.victories());
        }
    }

    /** Lo que cambia por momentos y cada lado mira a su manera. {@code job}, {@code story} y {@code happening} pueden faltar; {@code clan} vacío es que no hay consejo; {@code watch}, que Furnadoom sigue esperando. */
    public record Live(@Nullable StoryGuide.Step story, @Nullable Job job, @Nullable HappeningKind happening, boolean settled, int seconds, Component clan, boolean caldera, boolean watch, long day, Bond bond) {
        public static final Live NONE = new Live(null, null, null, false, 0, CommonComponents.EMPTY, false, false, 0, Bond.NONE);
    }

    private static final int GOLD = 0xFFFFD23C, GREY = 0xFF62626E, GREEN = 0xFF8FE6A0, CYAN = 0xFF55CCFF, HUNT = 0xFFD98E4A, CARD = 0xFFCC88FF, STEAM = 0xFFC8A070, BOUNTY = 0xFFFF9A5A, HUNTER = 0xFFE8C860, LOST = 0xFF9AD8C0, HEIST = 0xFFB388FF, TOMB = 0xFFE0C48A, CLINIC = 0xFFFF9AA8, RAVEN = 0xFFB79CFF, BLADE = 0xFFC8D4E8, INK = 0xFFB48CFF, LOVE = 0xFFE08CFF;

    private MissionLog() {}

    public static Component tr(String key, Object... args) { return Component.translatable("mission.myhunterxh." + key, args); }

    // ── La lista ──────────────────────────────────────────────────────────────

    public static List<Entry> of(INenCapability cap, Live live) {
        List<Entry> out = new ArrayList<>(), past = new ArrayList<>();
        boolean over = FirstStep.isOver(cap);
        if (over) story(cap, live, out, past);
        else first(cap, out, past);
        origin(cap, live, out, past);
        meet(cap, over, out);
        favours(cap, out);
        technique(cap, over, out);
        job(cap, live, out);
        plot(cap, out, past);
        dossier(cap, out);
        lost(cap, out);
        heist(cap, out);
        tomb(cap, out);
        consult(cap, out);
        bounty(cap, out);
        if (over) star(cap, out);
        if (cap.isNenUnlocked()) {
            clan(cap, live, out);
            beast(cap, live.bond, out);
            free(cap, live, over, out);
        }
        out.addAll(past);
        out.sort(Comparator.comparing(Entry::group)); // conserva el orden dentro de cada apartado
        return out;
    }

    private static void beast(INenCapability cap, Bond bond, List<Entry> out) {
        Pair pair = Pair.byId(bond.id);
        if (pair == null) return;
        int goal = bond.affection < BeastBook.INTRO ? BeastBook.INTRO : BeastBook.TRIAL;
        String key = bond.affection < BeastBook.INTRO ? "first" : bond.affection < BeastBook.TRIAL ? "intro"
                : cap.innate().isReborn() ? "ready" : "later";
        Component text = Component.translatable("beasts.myhunterxh." + key, BeastBook.INTRO);
        int have = Math.min(goal, bond.affection);
        if (bond.wins >= 0) {
            goal = BeastBook.GOAL;
            have = bond.wins;
            text = Component.translatable("beasts.myhunterxh." + (have >= goal ? "passed" : "challenge"));
        }
        out.add(line(Kind.BEASTS, tr("beasts", Component.translatable(pair.key())), text, have, goal,
                0xFF000000 | pair.color, () -> new ItemStack(ModItems.GACHA_TOKEN.get())));
    }

    /** La que se ha elegido seguir en pantalla, si todavía está. */
    public static @Nullable Entry followed(INenCapability cap, Live live) {
        Kind kind = Kind.byId(cap.getFollowed());
        if (kind == null || !kind.canFollow()) return null;
        return of(cap, live).stream().filter(e -> e.kind == kind && e.state != State.DONE).findFirst().orElse(null);
    }

    private static Entry line(Kind kind, Component title, Component text, int have, int need, int color, Supplier<ItemStack> icon) {
        return new Entry(kind, null, State.OPEN, title, text, have, need, color, false, icon);
    }

    private static Entry past(Component title, Component text) {
        return new Entry(Kind.PAST, null, State.DONE, title, text, 1, 1, GREEN, false, () -> new ItemStack(Items.WRITTEN_BOOK));
    }

    // ── La historia ───────────────────────────────────────────────────────────

    /** Del Examen a Netero, de una en una. */
    private static void first(INenCapability cap, List<Entry> out, List<Entry> past) {
        FirstStep now = FirstStep.current(cap);
        for (FirstStep s : FirstStep.values()) {
            State state = s.isDone(cap) ? State.DONE : s == now ? State.NOW : State.LATER;
            // A quien no ha pasado el Examen no se le cuenta lo de después.
            boolean hidden = !cap.isNenUnlocked() && s.ordinal() > FirstStep.EXAMEN.ordinal();
            (state == State.DONE ? past : out).add(new Entry(Kind.STEP, s, state, hidden ? Component.literal("???") : s.title(cap), hidden ? tr("hidden") : s.text(cap), s.have(cap), s.need(cap),
                    state == State.DONE ? GREEN : state == State.NOW ? StoryGuide.EXAM : GREY, hidden, () -> icon(s, hidden)));
        }
    }

    private static ItemStack icon(FirstStep step, boolean hidden) {
        return new ItemStack(hidden ? ModItems.EXAM_SHEET.get() : switch (step) {
            case COPA -> ModItems.SILVER_CUP_LEAF.get();
            case ENCARGO -> ModBlocks.MISSION_BOARD.get().asItem();
            case NIVEL -> ModItems.NEN_BOOK.get();
            case ESTRELLA -> ModItems.STAR_FRAGMENT.get();
            default -> ModItems.EXAM_SHEET.get();
        });
    }

    /** Las partes de la historia. Los nombres son los que ya usa {@link StoryGuide}. */
    private enum Arc { EXAMEN, MAFIAS, ISLA, PALACIO, CONTINENTE, MURALLA, DESPUES }

    private static Arc now(INenCapability cap) {
        if (Recall.mustChoose(cap)) return Arc.PALACIO;
        if (UnderworldEnding.of(cap) == null) return Arc.MAFIAS;
        int lives = cap.innate().rebirths();
        if (lives == 0) return Bosses.allDefeated(cap) ? Arc.PALACIO : Arc.ISLA;
        return lives == Districts.ACT_THREE ? Arc.CONTINENTE : lives == Districts.ACT_FOUR ? Arc.MURALLA : Arc.DESPUES;
    }

    /** ¿Terminado, en esta vida o en otra? */
    private static boolean isPast(INenCapability cap, Arc arc, Arc now) {
        int lives = cap.innate().rebirths();
        return arc != now && switch (arc) {
            case EXAMEN -> true;
            case MAFIAS -> lives > 0 || UnderworldEnding.of(cap) != null;
            case ISLA -> lives > 0 || Bosses.allDefeated(cap);
            case PALACIO -> lives > 0;
            case CONTINENTE -> lives > Districts.ACT_THREE;
            case MURALLA -> lives > Districts.ACT_FOUR;
            case DESPUES -> false;
        };
    }

    /** Lo que toca ahora, lo que queda de esta parte y, abajo del todo, por lo que ya se ha pasado. */
    private static void story(INenCapability cap, Live live, List<Entry> out, List<Entry> past) {
        if (live.story != null) {
            out.add(new Entry(Kind.STORY, null, State.NOW, Component.literal(live.story.title()), Component.literal(live.story.text()), 0, 1, live.story.color(), false, () -> new ItemStack(Items.WRITABLE_BOOK)));
        }
        Arc now = now(cap);
        List<Component> done = new ArrayList<>();
        int left = 0;
        switch (now) {
            case MAFIAS -> {
                UnderworldChapter at = UnderworldChapter.of(cap);
                for (UnderworldChapter c : UnderworldChapter.values()) if (at != null && c.ordinal() < at.ordinal()) done.add(Component.literal(c.title));
                left = at == null ? 0 : Math.max(0, UnderworldChapter.COUNT - at.number());
            }
            case ISLA -> {
                for (BossDef b : Bosses.ordered()) {
                    if (cap.hasDefeatedBoss(b.id())) done.add(b.type().get().getDescription());
                    else left++;
                }
                left = Math.max(0, left - 1); // al siguiente ya lo nombra la historia
            }
            case CONTINENTE, MURALLA -> {
                for (Realm r : now == Arc.CONTINENTE ? Realm.inner() : Realm.outer()) {
                    if (Districts.isFree(cap.expedition(), r)) done.add(Component.translatable(r.key()));
                    else left++;
                }
                left = Math.max(0, left - 1);
            }
            default -> { }
        }
        String more = left == 0 ? "ahead" : "ahead." + now.name().toLowerCase(Locale.ROOT);
        if (now != Arc.DESPUES || left > 0) {
            out.add(new Entry(Kind.AHEAD, null, State.LATER, left == 0 ? tr(more) : tr(more, left), tr("ahead.text"), 0, 1, GREY, true, () -> new ItemStack(Items.FILLED_MAP)));
        }
        for (int i = done.size() - 1; i >= 0; i--) past.add(past(done.get(i), tr("past.text"))); // lo último, lo primero
        Arc[] arcs = Arc.values();
        for (int i = arcs.length - 1; i >= 0; i--) {
            if (!isPast(cap, arcs[i], now)) continue;
            UnderworldEnding end = arcs[i] == Arc.MAFIAS ? UnderworldEnding.of(cap) : null;
            past.add(past(tr("arc." + arcs[i].name().toLowerCase(Locale.ROOT)), end == null ? tr("past.arc") : Component.literal(end.summary)));
        }
    }

    // ── Lo que se lleva a medias ──────────────────────────────────────────────

    private static void job(INenCapability cap, Live live, List<Entry> out) {
        if (cap.hasMission() && live.job != null) {
            out.add(line(Kind.JOB, tr("job"), live.job.what, live.job.have, live.job.need, live.job.color, () -> new ItemStack(Items.COMPASS)));
        } else if (cap.isNenUnlocked() && (FirstStep.isOver(cap) || FirstStep.current(cap) != FirstStep.ENCARGO)) {
            out.add(new Entry(Kind.NO_JOB, null, State.LATER, tr("no_job"), tr("no_job.text"), 0, 1, GREY, false, () -> new ItemStack(Items.PAPER)));
        }
        if (live.happening != null) {
            HappeningKind h = live.happening;
            out.add(line(Kind.HAPPENING, h.title(), live.settled ? tr("happening.done") : tr("happening.text", h.desc(), String.format(Locale.ROOT, "%d:%02d", live.seconds / 60, live.seconds % 60)), 0, 1, h.color, h::icon));
        }
    }

    /** De quién le han hablado, el encargo de quien está viendo y lo que debe. La persona que le va a enseñar el primer Hatsu no: esa es de las primeras misiones. */
    private static void meet(INenCapability cap, boolean over, List<Entry> out) {
        MeetState s = cap.meet();
        Teacher first = !over && FirstStep.current(cap) == FirstStep.HATSU ? FirstStep.teacher(cap) : null;
        List<Teacher> all = new ArrayList<>(s.heard());
        if (s.current() != null) {
            all.remove(s.current());
            all.addFirst(s.current());
        }
        for (Teacher t : all) {
            if (t == first || !s.is(t) && !Meetings.canGo(cap, t)) continue;
            boolean busy = s.is(t) && s.isAsked();
            Component shut = Bonds.shut(cap, t), text = busy ? FirstStep.goalText(cap) : shut != null ? tr("meet.later", shut) : s.is(t) && s.spot() == null ? Meetings.tr("nowhere", t.display())
                    : tr(s.is(t) ? "meet.going" : "meet.text", Meetings.where(cap, t));
            out.add(new Entry(Kind.MEET, null, shut != null && !busy ? State.LATER : State.OPEN, busy ? FirstStep.goal(cap) : tr("meet", t.display()), text, busy ? s.have() : 0, busy ? s.need() : 1,
                    0xFF000000 | t.type().getColor(), false, () -> new ItemStack(ModItems.HUNTER_PHONE.get()), t.id));
        }
        if (s.debt() > 0) {
            out.add(new Entry(Kind.DEBT, null, State.OPEN, tr("debt", Teacher.ILLUMI.display()), tr("debt.text"), Math.min(s.debt(), cap.getJenny()), s.debt(), 0xFF000000 | Teacher.ILLUMI.type().getColor(), false,
                    () -> new ItemStack(Items.GOLD_NUGGET), Teacher.ILLUMI.id));
        }
    }

    /** Lo que lleva de un instructor a otro: a quién, qué es y dónde está. */
    private static void favours(INenCapability cap, List<Entry> out) {
        // Primero, los que se pueden llevar ya.
        for (Affair a : Arrays.stream(Affair.values()).sorted(Comparator.comparing(cap.post()::isWaiting)).toList()) {
            if (!cap.post().isOpen(a)) continue;
            Teacher to = a.to(cap.post().step(a));
            out.add(new Entry(Kind.FAVOUR, null, cap.post().isWaiting(a) ? State.LATER : State.OPEN, Post.goal(cap.post(), a), Post.goalText(cap, a), cap.post().step(a) - 1, Affair.SCENE, 0xFF000000 | to.type().getColor(), false,
                    () -> new ItemStack(Items.PAPER), to.id));
        }
    }

    /**
     * La próxima técnica: los usos y el vínculo que le faltan o, si no le queda ninguna, a quién llamar. Con el voto hecho no sale: lo que enseñan los
     * instructores duerme. Mientras aprende el primer Hatsu, ya lo cuentan las primeras misiones.
     */
    private static void technique(INenCapability cap, boolean over, List<Entry> out) {
        if (cap.getNenType() == NenType.UNKNOWN || !over && Births.learned(cap) == 0 || cap.expedition().vow().isSworn()) return;
        NextTechnique goal = NextTechnique.of(cap);
        // A Netero todavía no le conoce; y de quien le han hablado ya tiene su propia misión.
        if (goal == null || !over && goal.stage() == NextTechnique.Stage.CALL || goal.stage() == NextTechnique.Stage.MEET) return;
        Teacher t = goal.teacher();
        Supplier<ItemStack> icon = () -> new ItemStack(goal.stage() == NextTechnique.Stage.LEARN ? ModItems.NEN_BOOK.get() : ModItems.HUNTER_PHONE.get());
        out.add(switch (goal.stage()) {
            case LEARN -> {
                List<Learning.Need> path = Learning.path(cap, goal.branch(), goal.node());
                int met = (int) path.stream().filter(Learning.Need::met).count();
                yield line(Kind.TECHNIQUE, tr("technique"), tr(met == path.size() ? "technique.ready" : "technique.learn", Component.translatable(goal.technique().nameKey()), t.display()),
                        met, path.size(), 0xFF000000 | goal.technique().type().getColor(), icon);
            }
            case OPEN -> line(Kind.TECHNIQUE, tr("technique"), tr(Bonds.passed(cap, t) ? "technique.passed" : t.gate == Teacher.Gate.CARD ? "technique.card" : "technique.open", t.display(), t.trialText()),
                    Bonds.trialProgress(cap, t), t.times, 0xFF000000 | t.type().getColor(), icon);
            case MEET, CALL -> line(Kind.TECHNIQUE, tr("technique.call"), tr(Arrays.stream(Teacher.values()).noneMatch(known -> Bonds.knows(cap, known)) ? "technique.call.first" : "technique.call.more"), 0, 1, GOLD, icon);
            case BOND -> line(Kind.TECHNIQUE, tr("technique"), tr("technique.bond", Bonds.Level.DISCIPULO.label(), t.display()), Bonds.points(cap, t), Bonds.Level.DISCIPULO.need(),
                    0xFF000000 | t.type().getColor(), icon);
        });
    }

    /** La trama de su profesión: qué toca, o cuándo sigue. */
    private static void plot(INenCapability cap, List<Entry> out, List<Entry> past) {
        for (Plot told : Plot.values()) if (told.state(cap).isOver()) past.add(past(told.title(), tr("past.plot")));
        Plot plot = Plot.of(cap);
        if (plot == null) return;
        PlotState s = plot.state(cap);
        if (s.isOver() || s.chapter() == 0) return;
        int color = 0xFF000000 | plot.role.getColor();
        Component title = tr("plot.chapter", plot.title(), Professions.roman(s.chapter()));
        if (s.isOpen()) out.add(line(Kind.PLOT, title, plot.tr("next." + s.beat()), s.chapter() - 1, Plot.CHAPTERS, color, () -> new ItemStack(Items.WRITABLE_BOOK)));
        else out.add(new Entry(Kind.PLOT, null, State.LATER, title, Professions.grade(cap) < s.chapter() ? tr("plot.wait", Professions.roman(s.chapter())) : tr("plot.soon"), s.chapter() - 1, Plot.CHAPTERS, GREY, false, () -> new ItemStack(Items.WRITABLE_BOOK)));
    }

    /** «¿De dónde vengo?», y lo que le guardan los suyos cuando ya manda en la aldea. Antes de la visión no se dice nada. */
    private static void origin(INenCapability cap, Live live, List<Entry> out, List<Entry> past) {
        Hollow home = Tales.home(cap);
        if (home == null || cap.village().tale(home).is(Beat.VISION)) return;
        Tale t = cap.village().tale(home);
        Component elder = Kin.ELDER.who(home, 0).label();
        if (t.is(Beat.CHIEF)) {
            past.addFirst(past(Tales.tr("title"), tr("past.plot")));
            long left = NenConfig.COMMON.taleGift.get() - (live.day - t.gift());
            out.add(line(Kind.PEOPLE, Villages.label(home), left <= 0 ? Tales.tr("people.gift", elder) : Tales.tr("people.wait", Tales.days(left)), 0, 1, RAVEN, () -> new ItemStack(ModItems.RAVEN_MEDALLION.get())));
            return;
        }
        Component wait = Tales.missing(cap, t);
        if (wait == null && !t.isTold()) wait = t.is(Beat.MARK) || t.is(Beat.PAGE) ? Tales.tr("wait.call") : t.is(Beat.TRAIL) && t.nights() == 0 ? Tales.tr("wait.night") : null;
        Component text = wait != null ? wait : Tales.tr("mission." + t.beat().id() + (t.is(Beat.PAGE) && t.has(Tale.Once.COPY) ? ".copy" : ""), elder);
        out.add(new Entry(Kind.ORIGIN, null, wait != null ? State.LATER : State.OPEN, Tales.tr("title"), text, t.beat().ordinal() - 1, Beat.CHIEF.ordinal() - 1, wait != null ? GREY : RAVEN, false,
                () -> new ItemStack(t.isPast(Beat.TRAIL) ? ModItems.RAVEN_FEATHER.get() : Items.SPYGLASS)));
    }

    /** El expediente que se lleva, y qué toca. */
    private static void dossier(INenCapability cap, List<Entry> out) {
        DossierState s = Dossiers.of(cap);
        if (s.isOpen()) out.add(line(Kind.DOSSIER, tr("dossier", Dossiers.name(cap, s.rogue())), Dossiers.tr("next." + s.step().id()), s.clues(), Rogue.Clue.values().length, HUNTER, () -> new ItemStack(Items.WRITABLE_BOOK)));
    }

    /** A quién se busca, y lo que ha contado. */
    private static void lost(INenCapability cap, List<Entry> out) {
        LostState s = Lost.of(cap);
        if (!s.isOpen()) return;
        Component notes = Lost.notes(s);
        Component text = s.is(LostState.Step.ASKING) ? tr("lost.asking") : notes.getString().isEmpty() ? tr("lost.text") : tr("lost.notes", notes);
        out.add(line(Kind.LOST, tr("lost", s.caller().label()), text, 0, 1, LOST, () -> new ItemStack(ModItems.HUNTER_PHONE.get())));
    }

    /** El golpe a medias: lo que queda por hacer. */
    private static void heist(INenCapability cap, List<Entry> out) {
        HeistState s = Heists.of(cap);
        if (s.isOpen()) out.add(line(Kind.HEIST, tr("heist", s.place().label()), tr(s.is(HeistState.Step.FLEEING) ? "heist.run" : s.hasTaken() ? "heist.out" : s.isHard() ? "heist.hard" : "heist.in"), s.hasTaken() ? 1 : 0, 2, HEIST, () -> new ItemStack(Items.TRIPWIRE_HOOK)));
    }

    /** El mapa que se lleva, y los trozos que tiene. */
    private static void tomb(INenCapability cap, List<Entry> out) {
        TombState s = Tombs.of(cap);
        if (s.isOpen()) out.add(line(Kind.TOMB, tr("tomb"), tr(s.hasBeen() ? "tomb.out" : s.isWhole() ? "tomb.door" : "tomb.zone"), s.pieces(), TombState.PIECES, TOMB, () -> new ItemStack(Items.DECORATED_POT)));
    }

    /** La consulta que se lleva, y las horas que quedan. */
    private static void consult(INenCapability cap, List<Entry> out) {
        ClinicState s = Clinic.of(cap);
        if (s.isOpen()) out.add(line(Kind.CONSULT, tr("consult"), tr("consult.text", s.hours()), (int) s.patients().stream().filter(Patient::isDone).count(), s.size(), CLINIC, () -> new ItemStack(ModItems.NEN_BANDAGES.get())));
    }

    /** El cartel que se lleva, y qué toca. */
    private static void bounty(INenCapability cap, List<Entry> out) {
        BountyState s = Bounties.of(cap);
        if (s.isOpen()) out.add(line(Kind.BOUNTY, tr("bounty", s.poster().name()), Bounties.tr("next." + s.step().id()), s.clues(), BountyState.Clue.values().length, BOUNTY, () -> new ItemStack(ModItems.NEN_CUFFS.get())));
    }

    /** La próxima estrella: con prueba, lo que pide; sin ella, la experiencia que falta. */
    private static void star(INenCapability cap, List<Entry> out) {
        HunterRank trial = StarTrials.next(cap), now = cap.getHunterRank(), top = HunterRank.values()[HunterRank.values().length - 1];
        HunterRank next = trial != null ? trial : now == top ? null : HunterRank.values()[now.ordinal() + 1];
        if (next == null) return;
        int have = Math.min(cap.getHunterXP(), next.getXpThreshold());
        if (trial == null) out.add(line(Kind.STAR, tr("star", next.getDisplayName()), tr("star.xp"), have, next.getXpThreshold(), GOLD, () -> new ItemStack(ModItems.STAR_FRAGMENT.get())));
        else {
            List<StarTrials.Task> tasks = StarTrials.tasks(cap, trial);
            int met = (int) tasks.stream().filter(t -> t.goal().met()).count();
            out.add(line(Kind.STAR, tr("star", next.getDisplayName()), tr("star.text"), met, tasks.size(), GOLD, () -> new ItemStack(ModItems.STAR_FRAGMENT.get())));
        }
    }

    // ── El clan, y lo de cuando se quiera ─────────────────────────────────────

    private static void clan(INenCapability cap, Live live, List<Entry> out) {
        Supplier<ItemStack> icon = () -> new ItemStack(ModBlocks.CLAN_BANNER.get());
        if (cap.stars().clan() > 0) {
            if (!live.clan.getString().isEmpty()) out.add(line(Kind.CLAN, tr("clan"), live.clan, 0, 1, GREEN, icon));
        } else if (Clans.canFound(cap) && cap.innate().rebirths() >= NenConfig.COMMON.clanRebirths.get()) {
            out.add(line(Kind.FOUND, tr("found"), tr("found.text", NenConfig.COMMON.clanCost.get()), 0, 1, GREEN, icon));
        }
    }

    /** La postura o la técnica de aura que tiene más cerca de subir de grado, y qué es usarla bien. */
    private static void mastery(INenCapability cap, boolean over, List<Entry> out) {
        boolean begun = Arrays.stream(Mastery.values()).anyMatch(m -> cap.mastery().uses(m) > 0);
        if (!over && !begun || Arrays.stream(Mastery.values()).noneMatch(m -> m.skill.isUnlocked(cap))) return;
        Mastery next = Mastery.next(cap);
        Supplier<ItemStack> icon = () -> new ItemStack(ModItems.HUNTER_CARD.get());
        if (next == null) {
            if (Arrays.stream(Mastery.values()).allMatch(m -> m.grade(cap) == Mastery.DOMINADA)) out.add(line(Kind.MASTERY, tr("mastery"), tr("mastery.done"), 1, 1, CYAN, icon));
            return;
        }
        out.add(line(Kind.MASTERY, tr("mastery"), tr(begun ? "mastery.text" : "mastery.first", next.title(), next.how()), cap.mastery().uses(next), next.needs(next.grade(cap) + 1), CYAN, icon));
    }

    /** Las Maus que le faltan, y de dónde sale cada una. Con las cuatro ya no hay nada que hacer. */
    private static void maus(INenCapability cap, boolean over, List<Entry> out) {
        int mine = MauUnlocks.owned(cap).size(), all = MauRegistry.of(cap.getNenType()).size();
        if (mine == all || !over && mine < 2) return;
        List<Component> left = new ArrayList<>();
        for (MauUnlocks.Source from : MauUnlocks.Source.values()) for (MauTechnique m : MauUnlocks.missing(cap, from)) left.add(tr("maus.from." + from.id, m.title()));
        out.add(line(Kind.MAUS, tr("maus"), tr(Loadout.mauKey(cap, "maus.text"), ComponentUtils.formatList(left, c -> c)), mine, all, 0xFF000000 | cap.getNenType().getColor(), () -> new ItemStack(ModItems.AURA_CORE.get())));
    }

    /** Las cuatro armas y, cuando ya sabe usar una, los venenos. Dice cuáles faltan. */
    private static void arms(INenCapability cap, boolean over, List<Entry> out) {
        List<Component> left = Arrays.stream(Arm.values()).filter(a -> !a.isUsed(cap)).map(Arm::label).toList();
        int all = Arm.values().length, used = all - left.size();
        if (over || used > 0) out.add(line(Kind.ARMS, tr("arms"), left.isEmpty() ? tr("arms.done") : tr(used == 0 ? "arms.first" : "arms.text", ComponentUtils.formatList(left, c -> c)), used, all, BLADE, () -> new ItemStack(Arm.KATANA.item())));
        List<Component> vials = Arrays.stream(Venom.values()).filter(v -> !v.isUsed(cap)).map(Venom::label).toList();
        int kinds = Venom.values().length, tried = kinds - vials.size();
        if (used > 0 || tried > 0) out.add(line(Kind.VENOMS, tr("venoms"), vials.isEmpty() ? tr("venoms.done") : tr("venoms.text", ComponentUtils.formatList(vials, c -> c)), tried, kinds, GREEN, () -> new ItemStack(Venom.LENTO.item())));
    }

    /** Nada de esto corre prisa. A quien está con las primeras misiones solo se le enseña lo que ya ha empezado. */
    private static void free(INenCapability cap, Live live, boolean over, List<Entry> out) {
        int points = HunterAttributes.pointsFree(cap);
        if (points > 0) out.add(line(Kind.POINTS, tr("points"), tr("points.text", points), 0, 1, GOLD, () -> new ItemStack(ModItems.HUNTER_CARD.get())));
        HunterRole job = cap.getHunterRole();
        if (job != HunterRole.NONE) {
            int have = cap.getActiveRolePrestige(), grade = Professions.grade(cap), need = grade == Professions.TOP ? have : Professions.pointsFor(grade + 1);
            out.add(line(Kind.PROFESSION, tr("profession.yours", Component.translatable(job.getTranslationKey()), Professions.roman(grade)), Component.translatable(job.getTranslationKey() + ".earns"),
                    have, need, 0xFF000000 | job.getColor(), () -> new ItemStack(ModItems.HUNTER_CARD.get())));
        } else if (over) out.add(line(Kind.PROFESSION, tr("profession"), tr("profession.text"), 0, 1, GOLD, () -> new ItemStack(ModItems.HUNTER_CARD.get())));
        if (cap.post().mended() < Affair.values().length && !cap.getMentorContacts().isEmpty()) {
            out.add(line(Kind.AFFAIRS, tr("affairs"), tr("affairs.text"), cap.post().mended(), Affair.values().length, LOVE, () -> new ItemStack(Items.PAPER)));
        }
        // Lo que solo tiene su raza, hasta que lo conozca entero.
        Race race = cap.race().race();
        int knows = Gifts.have(cap), all = Gifts.need(cap);
        if (over && knows < all) out.add(line(Kind.GIFT, tr("gift"), tr("gift." + race.id, Math.round(NenConfig.COMMON.racePuddleFar.get())), knows, all, 0xFF000000 | race.color, race::emblem));
        int letters = cap.letters().known();
        if (letters < Glyph.values().length && (over || letters > 0)) {
            out.add(line(Kind.LETTERS, tr("letters"), tr(letters == 0 ? "letters.first" : "letters.text"), letters, Glyph.values().length, INK, () -> new ItemStack(ModItems.NEN_BRUSH.get())));
        }
        BountyState bounty = Bounties.of(cap);
        if (!bounty.isOpen() && (over || bounty.caught() > 0)) {
            int taken = (int) IntStream.range(0, Bounties.daily(cap)).filter(i -> bounty.isTaken(i, live.day)).count();
            out.add(line(Kind.POSTERS, tr("posters"), taken < Bounties.daily(cap) ? tr("posters.text", Bounties.daily(cap)) : tr("posters.done"), taken, Bounties.daily(cap), BOUNTY, () -> new ItemStack(ModItems.NEN_CUFFS.get())));
        }
        if (cap.getHunterRole() == HunterRole.HUNTER && !Dossiers.of(cap).isOpen()) {
            int known = (int) Arrays.stream(Rogue.values()).filter(r -> Dossiers.of(cap).beaten(r) > 0).count();
            boolean any = Arrays.stream(Rogue.values()).anyMatch(r -> Dossiers.refusal(cap, r, live.day) == null);
            out.add(line(Kind.DOSSIERS, tr("dossiers"), tr(any ? "dossiers.text" : "dossiers.done"), known, Rogue.values().length, HUNTER, () -> new ItemStack(Items.WRITABLE_BOOK)));
        }
        if (cap.getHunterRole() == HunterRole.SEEKER && LaVoz.hasStarted(cap) && !Lost.of(cap).isOpen()) {
            int today = Math.min(Lost.daily(), Lost.of(cap).today(live.day));
            out.add(line(Kind.CALLS, tr("calls"), tr(Lost.canGift(cap, live.day) ? LaVoz.hasMap(cap) ? "calls.map" : "calls.gift" : today < Lost.daily() ? "calls.text" : "calls.done"), today, Lost.daily(), LOST, () -> new ItemStack(ModItems.HUNTER_PHONE.get())));
        }
        if (cap.getHunterRole() == HunterRole.OUTLAW && ElNombre.hasCrew(cap) && !Heists.of(cap).isOpen()) {
            int today = Math.min(Heists.daily(), Heists.of(cap).today(live.day));
            out.add(line(Kind.HEISTS, tr("heists"), tr(Heists.canPlan(cap, live.day) ? "heists.text" : Heists.canDare(cap, live.day) ? "heists.hard" : "heists.done"), today, Heists.daily(), HEIST, () -> new ItemStack(Items.TRIPWIRE_HOOK)));
        }
        if (cap.getHunterRole() == HunterRole.TREASURE && SiempreLlegaAntes.hasKey(cap) && !SiempreLlegaAntes.isBusy(cap) && !Tombs.of(cap).isOpen()) {
            int today = Math.min(Tombs.daily(), Tombs.of(cap).today(live.day));
            out.add(line(Kind.TOMBS, tr("tombs"), tr(Tombs.canAsk(cap, live.day) ? Tombs.of(cap).spare() > 0 ? "tombs.spare" : "tombs.text" : "tombs.done"), today, Tombs.daily(), TOMB, () -> new ItemStack(Items.DECORATED_POT)));
        }
        if (cap.getHunterRole() == HunterRole.MEDIC && LaMismaCuenta.hasBag(cap) && !LaMismaCuenta.isBusy(cap) && !Clinic.of(cap).isOpen()) {
            int today = Math.min(Clinic.daily(), Clinic.of(cap).today(live.day));
            out.add(line(Kind.CONSULTS, tr("consults"), tr(Clinic.canAsk(cap, live.day) ? "consults.text" : "consults.done"), today, Clinic.daily(), CLINIC, () -> new ItemStack(ModItems.NEN_BANDAGES.get())));
        }
        if (Arrays.stream(MentorRank.values()).anyMatch(r -> Bonds.known(cap, r).findAny().isPresent())) {
            int most = NenConfig.COMMON.lessonsWithXp.get(), given = Math.min(most, cap.bonds().lessonsOn(live.day));
            out.add(line(Kind.LESSONS, tr("lessons"), tr(given < most ? "lessons.text" : "lessons.done", most - given), given, most, CYAN, () -> new ItemStack(ModItems.HUNTER_PHONE.get())));
        }
        int species = cap.hunt().species(), prey = PreyBook.all().size();
        if (over || species > 0) out.add(line(Kind.HUNT, tr("hunt"), tr(species < prey ? "hunt.text" : "hunt.done"), species, prey, HUNT, () -> new ItemStack(ModItems.HUNTING_KNIFE.get())));
        mastery(cap, over, out);
        maus(cap, over, out);
        arms(cap, over, out);
        int chased = cap.hunt().driven() + cap.hunt().freed(), goal = NenConfig.COMMON.poachGoal.get();
        boolean amber = cap.hunt().knowsAmber(), led = !amber && cap.getHunterLevel() >= NenConfig.COMMON.poachBossLevel.get(); // a su nivel ya puede salir la jefa: se le dice
        if (over || chased > 0) out.add(line(Kind.POACHERS, tr(amber ? "poachers.amber" : "poachers"), tr(chased < goal ? "poachers.text" : led ? "poachers.led" : "poachers.done", cap.hunt().driven(), cap.hunt().freed()), Math.min(chased, goal), goal, HUNT, () -> new ItemStack(Items.IRON_BARS)));
        int floor = cap.getArenaFloor();
        boolean been = cap.coliseum().hasVisited();
        if (over || been) out.add(line(Kind.COLISEUM, floor > 0 ? tr("coliseum.floor", floor) : tr("coliseum"), been ? tr("coliseum.text") : Component.translatable("coliseum.myhunterxh.first_walk"), 0, 1, GOLD, () -> new ItemStack(Items.GOLDEN_SWORD)));
        int cards = (int) cap.getOwnedCards().entrySet().stream().filter(e -> e.getValue() > 0 && Cards.byId(e.getKey()) != null).count();
        if (cards > 0 || Bonds.isIslandOpen(cap)) out.add(line(Kind.CARDS, tr("cards"), tr("cards.text"), cards, Cards.all().size(), CARD, () -> new ItemStack(ModItems.CARD_BOOK.get())));
        if (live.caldera) out.add(line(Kind.CALDERA, Component.translatable("screen.myhunterxh.phone.gps.caldera"), Component.translatable("screen.myhunterxh.phone.gps.caldera.desc"), 0, 1, STEAM, () -> new ItemStack(Items.BLAST_FURNACE)));
        if (live.watch) out.add(line(Kind.FURNADOOM, tr("furnadoom"), tr("furnadoom.text"), 0, 1, STEAM, () -> new ItemStack(Items.IRON_SHOVEL)));
    }
}
