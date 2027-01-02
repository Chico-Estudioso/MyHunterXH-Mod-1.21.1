package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Learning;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.meet.KilluaErrand;
import com.myhunterxh.mentor.meet.LeorioErrand;
import com.myhunterxh.mentor.meet.MeetState;
import com.myhunterxh.mentor.meet.Meeting;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.mentor.meet.PairoErrand;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.race.birth.Births;
import com.myhunterxh.story.FirstStep;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/** Cómo se conoce a un instructor: los encargos de los seis primeros de principio a fin, jugados como una persona que al principio se equivoca, y lo demás que puede pasar. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MeetTests {

    private static final String FLOOR = "test_floor", BATCH = "encargos";
    private static final int FAR = 43_000, APART = 1024, LONG = 6_000;
    /** Lo más que puede tardar uno de los seis primeros, en segundos. */
    private static final int SHORT = 150;

    private MeetTests() {}

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void gon(GameTestHelper helper) { new Visit(helper, Teacher.GON).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void killua(GameTestHelper helper) { new Visit(helper, Teacher.KILLUA).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void leorio(GameTestHelper helper) { new Visit(helper, Teacher.LEORIO).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void kurapika(GameTestHelper helper) { new Visit(helper, Teacher.KURAPIKA).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void illumi(GameTestHelper helper) { new Visit(helper, Teacher.ILLUMI).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void pairo(GameTestHelper helper) { new Visit(helper, Teacher.PAIRO).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theOthersKeepTheirTrial(GameTestHelper helper) { new Rounds(helper).run(); }

    /** Cambia la hora del mundo: va solo. */
    @GameTest(template = FLOOR, batch = "encargo_noche", timeoutTicks = LONG)
    public static void illumiComesAtNight(GameTestHelper helper) { new Night(helper).run(); }

    // ── De principio a fin ────────────────────────────────────────────────────

    /** Recién aprobado, coge la llamada de Gon, va, falla una vez en lo que se puede fallar y acaba con su primer Hatsu. */
    private static final class Visit extends Walker {

        private static final int AWAY = 140, GONE = 60;

        final Teacher who;
        final Map<BlockPos, BlockState> before = new HashMap<>();
        Vec3 push = Vec3.ZERO;
        int away = -1, late, asks, pulls, over, fails, had;
        boolean blind, erred;

        Visit(GameTestHelper helper, Teacher who) {
            super(helper, new BlockPos(FAR, 0, FAR + who.ordinal() * APART), 1, HunterRole.NONE);
            this.who = who;
        }

        MeetState state() { return cap().meet(); }

        @Override
        void begin() {
            cap().setExamCompleted(true);
            cap().setNenType(who.type());
            p.setInvulnerable(true);
            back();
            Bounties.pin(p, at);
            for (BlockPos pos : BlockPos.betweenClosed(at.offset(-9, -3, -9), at.offset(9, 6, 20))) before.put(pos.immutable(), level.getBlockState(pos));
        }

        /** Por donde se llega: a Killua, por la escalera; a Pairo, por la entrada. */
        void back() {
            if (who == Teacher.KILLUA) stand(-12, 0);
            else stand(0, who == Teacher.PAIRO ? -12 : 12);
        }

        @Override
        void tick() {
            if (ticks < 5 || over > 0 && settle()) return;
            if (ticks == 5) {
                check(FirstStep.isAt(cap(), FirstStep.Stage.CALL), "Recién aprobado toca " + FirstStep.Stage.of(cap()));
                check(Meetings.answer(p), "Gon no está llamando");
                check(state().is(who) && at.equals(state().spot()), "Gon le manda a ver a " + state().current() + ", en " + state().spot());
                check(FirstStep.isAt(cap(), FirstStep.Stage.GO), "Con la llamada cogida toca " + FirstStep.Stage.of(cap()));
                check(Compass.goal(p) != null, "No se le pone la brújula");
                return;
            }
            check(ticks < SHORT * 20, "El encargo de " + who + " no se acaba en " + SHORT + " s: va por " + state().goal() + ", " + state().have() + " de " + state().need() + " y " + state().tries() + " fallos");
            if (Births.learned(cap()) > 0) {
                learned();
                return;
            }
            fails = Math.max(fails, state().tries());
            if (away >= 0 && leave()) return;
            Meeting it = Meetings.of(p);
            if (it == null || StoryDialogue.isPlaying(p) || state().at(MeetState.Step.DONE)) return; // entre que acaba de hablar y le enseña puede pasar un tick
            if (StoryChoices.openTicket(p) != 0) pick();
            else if (!state().isAsked()) greet(it);
            else {
                check(FirstStep.isAt(cap(), FirstStep.Stage.ERRAND), "Con su encargo en marcha toca " + FirstStep.Stage.of(cap()));
                work(it);
            }
        }

        /** Se le acerca y le habla. Illumi no está a la vista: basta con llegar. */
        void greet(Meeting it) {
            NenMentor host = it.host();
            if (host == null) {
                step(mid, 1, WALK);
                return;
            }
            if (who == Teacher.KILLUA) climb(host.position());
            else step(host.position(), 1.6);
            if (p.position().closerThan(host.position(), 2)) p.interactOn(host, InteractionHand.MAIN_HAND);
        }

        /** Por la escalera, mirando que haya dónde pisar en cada paso. */
        void climb(Vec3 to) {
            step(to, 1.5);
            int block = (int) Math.floor(p.getX() + 0.3) - at.getX(), high = block >= -3 ? 3 : block == -4 ? 2 : block == -5 ? 1 : 0;
            p.setPos(p.getX(), mid.y + high, p.getZ());
            check(level.noCollision(p) && !level.noCollision(p, p.getBoundingBox().move(0, -0.6, 0)), "A Killua no se sube: falla en " + (p.getX() - mid.x));
        }

        void pick() {
            if (++late < 20) return; // lo lee
            late = 0;
            asks++;
            int option = switch (who) {
                case LEORIO -> erred ? LeorioErrand.order(state().seed()).getFirst() : LeorioErrand.order(state().seed()).getLast();
                case KURAPIKA -> erred ? 1 : 0;
                default -> 0; // Illumi: sin dinero solo se puede una cosa; y con él, pagar va primero
            };
            erred = true;
            StoryChoices.answer(p, StoryChoices.openTicket(p), option);
        }

        void work(Meeting it) {
            switch (who) {
                case GON -> hold();
                case KILLUA -> grab((KilluaErrand) it);
                case LEORIO -> ask(it);
                case KURAPIKA -> { if (state().goal().equals("back")) greet(it); }
                case PAIRO -> cross((PairoErrand) it);
                default -> { } // Illumi habla él
            }
        }

        /** Se agacha a su lado y vuelve cada vez que el pez le aparta. */
        void hold() {
            Vec3 given = p.getDeltaMovement().multiply(1, 0, 1);
            if (given.lengthSqr() > 0.05) {
                push = given;
                pulls++;
            }
            p.setDeltaMovement(Vec3.ZERO);
            p.setShiftKeyDown(true);
            if (push.lengthSqr() > 1e-3) { // el empujón que le ha dado el servidor, que en el juego mueve el cliente
                p.setPos(p.position().add(push));
                push = push.scale(0.546);
                late = ticks + REACT;
            } else if (ticks > late) step(mid, 1.2, WALK * 0.3);
        }

        /** La primera vez, sin esperar; después, cuando mira a otro lado, con lo que tarda una persona. */
        void grab(KilluaErrand it) {
            NenMentor host = Objects.requireNonNull(it.host());
            late = it.isOff() ? late + 1 : 0;
            if (!erred && !it.isOff() || late == REACT) {
                erred = true;
                p.interactOn(host, InteractionHand.MAIN_HAND);
            }
        }

        /** Pregunta a los cuatro, y con dos ya hechos se marcha lejos y vuelve. */
        void ask(Meeting it) {
            if (state().have() == 2 && away < 0) {
                away = 0;
                return;
            }
            List<CastEntity> queue = it.people();
            for (int i = 0; i < queue.size(); i++) {
                if (state().has(i)) continue;
                step(queue.get(i).position(), 1.5);
                if (p.position().closerThan(queue.get(i).position(), 2.2) && ticks % 20 == 0) it.talk(p, queue.get(i));
                return;
            }
            greet(it);
        }

        /** True mientras está lejos. */
        boolean leave() {
            if (away > GONE) return false;
            if (away++ == 0) p.setPos(mid.x, mid.y, mid.z + AWAY);
            if (away == GONE) {
                check(Meetings.of(p) == null, "Se ha ido y lo de " + who + " sigue puesto");
                clean();
                back();
            }
            if (away <= GONE) return true;
            check(state().have() == 2 && state().isAsked(), "Al volver hay que empezar de nuevo: " + state().have());
            return false;
        }

        /** La primera vez, de frente contra las campanas; después, por los huecos. */
        void cross(PairoErrand it) {
            MeetState s = state();
            Vec3 me = p.position().subtract(mid);
            blind |= p.hasEffect(MobEffects.BLINDNESS);
            int row = Math.max(0, (int) Math.floor((me.z - 0.9) / 3)); // pasada una fila, la siguiente
            if (row >= it.rows()) {
                step(mid.add(me.x, 0, it.length() + 0.5), 0, 0.12);
                return;
            }
            int x = -3;
            while (PairoErrand.isGap(s.seed(), s.tries(), row, x) != erred) x++;
            double to = erred ? x + 0.5 : x;
            if (Math.abs(me.x - to) > 0.05) step(mid.add(to, 0, me.z), 0, 0.12);
            else step(mid.add(to, 0, me.z + 1), 0, 0.12);
            erred |= s.tries() > 0;
        }

        /** Ya lo sabe: lo que tiene que haber quedado. */
        void learned() {
            over = ticks;
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "ENCARGO %s: %.0f s sin leer nada, de la llamada al primer Hatsu; %d fallos, %d preguntas%s", who.id, ticks / 20.0, fails, asks,
                    who == Teacher.GON ? ", " + pulls + " tirones" : ""));
            check(Bonds.knows(cap(), who) && Bonds.passed(cap(), who), "Le enseña y no le da su número");
            check(cap().hasLearnedHatsu(who.umbrella().rootTechniqueId()), "Aprende otra cosa");
            check(state().current() == null && !state().hasHeard(who), "Sigue pendiente de ir a ver a " + state().current() + state().heard()); // de otros sí le habla
            check(FirstStep.isAt(cap(), FirstStep.Stage.CAST), "Con su primer Hatsu toca " + FirstStep.Stage.of(cap()));
            check(Compass.goal(p) == null, "La brújula sigue puesta");
            check(who == Teacher.ILLUMI || fails > 0 || who == Teacher.GON, "No ha salido mal ninguna vez: la prueba no prueba que se pueda repetir");
            check(who != Teacher.PAIRO || blind && !p.hasEffect(MobEffects.BLINDNESS), blind ? "Se queda a ciegas" : "Cruza con los ojos abiertos");
            check(who != Teacher.GON || pulls > 2, "El pez no tira");
            List<String> said = cap().speech().entries().stream().map(e -> Component.Serializer.fromJson(e.text(), p.registryAccess()).getString()).toList();
            check(!said.isEmpty() && said.stream().noneMatch(t -> t.contains("myhunterxh.")), "Alguien dice algo sin escribir: " + said);
            if (who != Teacher.ILLUMI) {
                p.setPos(mid.x, mid.y, mid.z + AWAY);
                return;
            }
            check(state().debt() == Bonds.price(), "Le debe " + state().debt());
            check(MissionLog.of(cap(), MissionLog.Live.NONE).stream().anyMatch(e -> e.kind() == MissionLog.Kind.DEBT), "La deuda no está en la lista");
            had = cap().getJenny();
            cap().addJenny(Bonds.price());
            Meetings.remind(p, at);
        }

        /** Se recoge todo lo que había puesto; y a Illumi se le paga. True: aún no ha acabado. */
        boolean settle() {
            if (who == Teacher.ILLUMI && state().debt() > 0) {
                check(ticks - over < 600, "Illumi no cobra");
                if (StoryChoices.openTicket(p) != 0) pick();
                return true;
            }
            check(who != Teacher.ILLUMI || cap().getJenny() == had, "Tenía " + had + ", y pagando se queda con " + cap().getJenny());
            if (ticks - over < GONE || Meetings.of(p) != null && ticks - over < 900) return true;
            check(Meetings.of(p) == null, "No se va");
            clean();
            Bounties.pin(p, null);
            finish();
            return true;
        }

        void clean() {
            before.forEach((pos, was) -> {
                BlockState now = level.getBlockState(pos);
                check(now == was || now.is(BlockTags.DIRT) && was.is(BlockTags.DIRT), "Al recoger queda " + now + " en " + pos.subtract(at)); // la hierba tapada se seca
            });
        }
    }

    /** Una noche, quien no tiene sitio está detrás. */
    private static final class Night extends Walker {

        private final long was;

        Night(GameTestHelper helper) {
            super(helper, new BlockPos(FAR, 0, FAR - APART), 10, HunterRole.NONE);
            was = level.getDayTime();
        }

        @Override
        void begin() {
            cap().setExamCompleted(true);
            cap().unlockUmbrella(Teacher.GON.umbrella().id()); // ya no empieza de cero: le enseñó Gon
            cap().learnHatsu(Teacher.GON.umbrella().rootTechniqueId());
            cap().addMentorContact(Teacher.GON.id);
            cap().addCompletedTrust(Teacher.GON.id);
            p.setInvulnerable(true);
            stand(0, 0);
            level.setDayTime(was - was % 24000 + 6000);
            Meetings.hear(p, cap(), Teacher.ILLUMI, "gon");
            Meetings.handle(p, "illumi");
            check(cap().meet().is(Teacher.ILLUMI) && cap().meet().spot() == null, "Illumi está en " + cap().meet().spot());
            check(Compass.goal(p) == null, "La brújula señala a quien no tiene sitio");
            check(MissionLog.of(cap(), MissionLog.Live.NONE).stream().anyMatch(e -> e.kind() == MissionLog.Kind.MEET && e.who().equals("illumi")), "No está entre las misiones");
        }

        @Override
        void tick() {
            check(ticks < 1200, "Illumi no aparece");
            if (ticks == 60) {
                check(Meetings.of(p) == null, "Aparece de día");
                level.setDayTime(level.getDayTime() - level.getDayTime() % 24000 + 18000);
            }
            if (StoryChoices.openTicket(p) != 0 && ticks % 20 == 0) StoryChoices.answer(p, StoryChoices.openTicket(p), 0);
            if (!Bonds.passed(cap(), Teacher.ILLUMI)) return;
            check(cap().meet().debt() > 0, "No se lo apunta");
            level.setDayTime(was);
            finish();
        }
    }

    /** Los que conservan la prueba de siempre: se les encuentra, se les saluda y queda su número. Su prueba es la de siempre. */
    private static final class Rounds extends Walker {

        private final List<Teacher> left = new ArrayList<>(Arrays.stream(Teacher.values()).filter(t -> t.gate != Teacher.Gate.BOSS && t.trial != Teacher.Trial.ERRAND).toList());
        private int since;

        Rounds(GameTestHelper helper) { super(helper, new BlockPos(FAR, 0, FAR - 2 * APART), 60, HunterRole.NONE); }

        @Override
        void begin() {
            cap().setExamCompleted(true);
            cap().setHunterRank(HunterRank.STAR_3);
            cap().markBossDefeated("meruem"); // con la isla abierta
            cap().unlockUmbrella(Teacher.GON.umbrella().id());
            cap().learnHatsu(Teacher.GON.umbrella().rootTechniqueId());
            p.getInventory().add(new ItemStack(ModItems.SILVA_CARD.get()));
            p.setInvulnerable(true);
            stand(0, 0);
            Bounties.pin(p, at);
            next();
        }

        private void next() {
            since = ticks;
            if (left.isEmpty()) {
                Bounties.pin(p, null);
                finish();
                return;
            }
            Teacher t = left.getFirst();
            Meetings.hear(p, cap(), t, "netero");
            check(MissionLog.of(cap(), MissionLog.Live.NONE).stream().anyMatch(e -> e.kind() == MissionLog.Kind.MEET && e.who().equals(t.id)), "De " + t + " no hay misión");
            Meetings.handle(p, t.id);
            check(cap().meet().is(t) && Compass.goal(p) != null, "La brújula no lleva a " + t);
        }

        @Override
        void tick() {
            if (left.isEmpty()) return;
            Teacher t = left.getFirst();
            check(ticks - since < 600, t + " no está en su sitio");
            Meeting it = Meetings.of(p);
            NenMentor host = it == null || it.teacher != t ? null : it.host();
            if (host == null) return;
            step(host.position(), 1.6);
            if (!p.position().closerThan(host.position(), 2)) return;
            p.interactOn(host, InteractionHand.MAIN_HAND);
            check(Bonds.knows(cap(), t) && !Bonds.passed(cap(), t), "Al saludar a " + t + (Bonds.knows(cap(), t) ? " ya ha pasado su prueba" : " no queda su número"));
            check(cap().meet().current() == null && !cap().meet().hasHeard(t) && Compass.goal(p) == null, "Ya conoce a " + t + " y le sigue mandando allí");
            left.removeFirst();
            next();
        }
    }

    // ── Reglas ────────────────────────────────────────────────────────────────

    private static ServerPlayer player(GameTestHelper helper, NenType type) {
        ServerPlayer p = HappeningTests.join(helper, 1);
        cap(p).setExamCompleted(true);
        cap(p).setNenType(type);
        return p;
    }

    private static INenCapability cap(ServerPlayer p) { return NenCapabilityProvider.get(p); }

    private static void bye(ServerPlayer p) { p.server.getPlayerList().remove(p); }

    /** Cada tipo tiene a alguien suyo desde el principio, y sin ningún Puesto cerca también está en algún sitio. */
    @GameTest(template = FLOOR)
    public static void everyTypeHasSomewhereToGo(GameTestHelper helper) {
        for (NenType type : NenType.hexagon()) {
            ServerPlayer p = player(helper, type);
            Teacher own = Meetings.first(cap(p));
            if (own == null || own.type() != type || own.rank() != MentorRank.PRINCIPIANTE) helper.fail("A quien es " + type + " le toca " + own);
            Meetings.hear(p, cap(p), own, "gon");
            Meetings.go(p, own);
            if (cap(p).meet().spot() == null || Compass.goal(p) == null) helper.fail("Sin Puestos cerca, " + own + " no está en ningún sitio");
            bye(p);
        }
        helper.succeed();
    }

    /** Lo que tiene a medias está ahí al volver a entrar; y al renacer se olvida, como las caras. */
    @GameTest(template = FLOOR)
    public static void itIsKept(GameTestHelper helper) {
        ServerPlayer p = player(helper, NenType.EMITTER);
        MeetState s = cap(p).meet();
        Meetings.hear(p, cap(p), Teacher.LEORIO, "gon");
        Meetings.hear(p, cap(p), Teacher.BISCUIT, "netero");
        s.begin(Teacher.LEORIO, new BlockPos(4, 70, -9), 1234L, false);
        s.step(MeetState.Step.ASKED);
        s.aim("ask", LeorioErrand.QUEUE);
        s.mark(2);
        s.setHave(1);
        s.owe(700);
        s.introduce(3);
        s.carry(340);
        s.settle(new BlockPos(7, 71, 30));
        NenCapability back = new NenCapability();
        back.deserializeNBT(p.registryAccess(), ((NenCapability) cap(p)).serializeNBT(p.registryAccess()));
        MeetState got = back.meet();
        if (!got.save().equals(s.save())) helper.fail("Se guarda " + s.save() + " y vuelve " + got.save());
        if (!got.is(Teacher.LEORIO) || !got.isAsked() || !got.has(2) || got.have() != 1 || got.debt() != 700 || got.introduced() != 1 || got.introducedOn() != 3 || got.doll() != 340 || !new BlockPos(7, 71, 30).equals(got.home()) || !got.heard().equals(s.heard())) helper.fail("Vuelve otra cosa: " + got.save());
        bye(p);
        helper.succeed();
    }

    /** Una partida de antes: con quien ya se conocía se sigue como estaba, y su lección de siempre también vale. */
    @GameTest(template = FLOOR)
    public static void oldSavesLoseNothing(GameTestHelper helper) {
        ServerPlayer p = player(helper, NenType.ENHANCER);
        INenCapability cap = cap(p);
        cap.addMentorContact("gon");
        if (FirstStep.teacher(cap) != Teacher.GON || !FirstStep.isAt(cap, FirstStep.Stage.GO)) helper.fail("A quien ya conocía a Gon le toca " + FirstStep.Stage.of(cap));
        Meetings.go(p, Teacher.GON);
        if (!cap.meet().is(Teacher.GON)) helper.fail("A quien tenía su número no se le puede hacer el encargo");
        Bonds.lessonDone(p, Teacher.GON, 1);
        if (!Bonds.passed(cap, Teacher.GON) || cap.meet().current() != null) helper.fail("Con la lección de antes no basta");
        Learning.open(p, cap, Teacher.GON);
        if (!cap.hasLearnedHatsu(Teacher.GON.umbrella().rootTechniqueId())) helper.fail("No aprende con quien ya conocía");
        if (Meetings.canGo(cap, Teacher.GON)) helper.fail("A quien ya le ha enseñado se le vuelve a mandar");
        // Ya había pasado la prueba de alguien, y conocía a otros: nada de eso vuelve a pedirse.
        cap.addMentorContact("biscuit");
        Meetings.hear(p, cap, Teacher.BISCUIT, "gon");
        if (cap.meet().hasHeard(Teacher.BISCUIT)) helper.fail("Le hablan de quien ya conoce");
        bye(p);
        helper.succeed();
    }

    /** Illumi enseña primero; y a quien es de su tipo opuesto, el encargo le da el número y no le rompe nada. */
    @GameTest(template = FLOOR)
    public static void payingLaterIsFine(GameTestHelper helper) {
        ServerPlayer p = player(helper, NenType.MANIPULATOR);
        INenCapability cap = cap(p);
        cap.meet().owe(Bonds.price());
        if (Bonds.pay(p, cap, Teacher.ILLUMI) || cap.meet().debt() != Bonds.price()) helper.fail("Se paga sin dinero");
        cap.addJenny(Bonds.price() + 5);
        if (!Bonds.pay(p, cap, Teacher.ILLUMI) || cap.meet().debt() != 0 || cap.getJenny() != 5) helper.fail("Pagando quedan " + cap.getJenny() + " y se deben " + cap.meet().debt());
        if (Bonds.pay(p, cap, Teacher.ILLUMI) && cap.getJenny() != 5) helper.fail("Se paga dos veces");
        bye(p);
        helper.succeed();
    }

    /** Un encargo nuevo no se queda a medias: quien dice que lo tiene lo tiene hecho, y con todos sus textos. */
    @GameTest(template = FLOOR)
    public static void everyErrandIsFinished(GameTestHelper helper) throws IOException {
        Map<String, JsonObject> all = new HashMap<>();
        for (String code : List.of("es_es", "en_us")) {
            try (var in = MeetTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/lang/" + code + ".json")) {
                all.put(code, JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(in), StandardCharsets.UTF_8)).getAsJsonObject());
            }
        }
        Set<String> needed = new TreeSet<>();
        for (Teacher t : Teacher.values()) {
            if (t.trial != Teacher.Trial.ERRAND) continue;
            if (!Meetings.isBuilt(t)) helper.fail(t + " tiene encargo y no está en Meetings.MAKERS");
            String own = "meet.myhunterxh." + t.id + ".";
            needed.add("mentor.myhunterxh.trial.errand." + t.id);
            if (t.rank() == MentorRank.PRINCIPIANTE) needed.add(own + "near");
            if (all.get("es_es").keySet().stream().noneMatch(k -> k.startsWith(own + "goal."))) helper.fail("Lo que pide " + t + " no sale en las misiones: falta " + own + "goal.<cuál>");
        }
        for (JsonObject one : all.values()) for (String key : one.keySet()) {
            if (key.startsWith("meet.myhunterxh.")) needed.add(key);
            if (key.startsWith("meet.myhunterxh.") && key.contains(".goal.") && !key.endsWith(".text")) needed.add(key + ".text");
        }
        all.forEach((code, one) -> {
            List<String> missing = needed.stream().filter(k -> !one.has(k)).toList();
            if (!missing.isEmpty()) helper.fail("Faltan en " + code + ": " + missing);
        });
        helper.succeed();
    }
}
