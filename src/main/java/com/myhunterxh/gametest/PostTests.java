package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.caldera.Towns;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.meet.Meeting;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.mentor.meet.Reunion;
import com.myhunterxh.mentor.post.Affair;
import com.myhunterxh.mentor.post.Post;
import com.myhunterxh.mentor.post.PostState;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.phone.Visits;
import com.myhunterxh.robe.Sticker;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.worldgen.Calderas;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/** Los mensajes de los instructores y los ocho asuntos entre dos, jugados de principio a fin. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PostTests {

    private static final String FLOOR = "test_floor", BATCH = "asuntos";
    private static final int FAR = 61_000, APART = 1024, LONG = 8_000;
    /** Segundos de sobra para que llegue el mensaje del día, si va a llegar. */
    private static final int AGES = 8_000;

    private PostTests() {}

    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    /** Tiene su número, o le ha vencido, y este vínculo. */
    private static void befriend(INenCapability cap, Teacher t, Bonds.Level level) {
        if (t.gate == Teacher.Gate.BOSS) cap.markBossDefeated(t.id);
        else cap.addMentorContact(t.id);
        cap.addMentorLoyalty(t.id, level.need() - Bonds.points(cap, t));
    }

    // ── Los textos ────────────────────────────────────────────────────────────

    /** Todo lo que pueden decir está escrito en los dos idiomas, y nada de lo escrito se queda sin decir. */
    @GameTest(template = FLOOR)
    public static void everyWordIsWritten(GameTestHelper helper) throws IOException {
        Set<String> keys = new TreeSet<>(List.of("post.myhunterxh.arrived", "post.myhunterxh.favour", "post.myhunterxh.next", "post.myhunterxh.goal", "post.myhunterxh.where.call", "post.myhunterxh.where.both",
                "post.myhunterxh.mended"));
        for (Teacher t : Teacher.values()) for (int i = 0; i < Post.ASK; i++) keys.add(key(Post.note(t, i)));
        for (Affair a : Affair.values()) {
            keys.add(key(Post.note(a.first, Post.ASK)));
            keys.add(key(Post.note(a.first, Post.AFTER)));
            keys.add(key(a.tr("title")));
            for (int step = 1; step <= Affair.SCENE; step++) keys.addAll(List.of(key(a.tr(step + ".goal")), key(a.tr(step + ".text"))));
            for (int step = 1; step <= Affair.TRIPS; step++) a.answer(step).forEach(line -> keys.add(key(line)));
            a.scene().forEach(line -> keys.add(key(line)));
        }
        for (String only : List.of("2.choose", "2.yes", "2.yes.detail", "2.no", "2.no.detail", "2.yes.answer.1", "2.yes.answer.2", "2.no.answer.1", "2.no.answer.2")) keys.add(key(Affair.COPIA.tr(only)));
        keys.add(key(Affair.CARTAS.tr("4.wait")));
        for (String lang : List.of("es_es", "en_us")) {
            try (var in = new InputStreamReader(PostTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/lang/" + lang + ".json"), StandardCharsets.UTF_8)) {
                JsonObject all = JsonParser.parseReader(in).getAsJsonObject();
                List<String> missing = keys.stream().filter(k -> !all.has(k)).toList();
                check(helper, missing.isEmpty(), "Faltan en " + lang + ": " + missing);
                List<String> spare = all.keySet().stream().filter(k -> (k.startsWith("note.") || k.startsWith("affair.") || k.startsWith("post.")) && !keys.contains(k)).toList();
                check(helper, spare.isEmpty(), "Están escritos en " + lang + " y no los dice nadie: " + spare);
                // Cada línea con nombre es de uno de los dos, o es lo que se ve.
                for (Affair a : Affair.values()) for (String k : keys) {
                    if (!k.startsWith("affair.myhunterxh." + a.id() + ".") || !k.contains(".answer.") && !k.contains(".scene.")) continue;
                    Speaker who = Speaker.of(all.get(k).getAsString());
                    check(helper, who.kind() == Speaker.Kind.SCENE || a.has(Teacher.byId(who.face())), "En " + k + " habla " + who.name());
                }
            }
        }
        helper.succeed();
    }

    private static String key(Component line) { return ((TranslatableContents) line.getContents()).getKey(); }

    /** Nadie está en dos asuntos, y en cada uno los recados van y vienen. */
    @GameTest(template = FLOOR)
    public static void everyAffairIsBetweenTwo(GameTestHelper helper) {
        Set<Teacher> seen = EnumSet.noneOf(Teacher.class);
        for (Affair a : Affair.values()) {
            check(helper, seen.add(a.first) && seen.add(a.second), "En " + a + " hay alguien que ya está en otro");
            check(helper, a.to(1) == a.second && a.to(2) == a.first && a.to(3) == a.second && a.has(a.host) && a.to(Affair.SCENE) == a.host, "Los recados de " + a + " no van y vienen");
            check(helper, a.host.gate != Teacher.Gate.BOSS, "La escena de " + a + " es en casa de quien no tiene");
            check(helper, Affair.of(a.first) == a && Affair.of(a.second) == a, a + " no se encuentra por los suyos");
        }
        helper.succeed();
    }

    // ── Los mensajes ──────────────────────────────────────────────────────────

    /** Uno al día como mucho; a más vínculo, más se les escapa; y sin repetirse. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void theyWriteOnceADay(GameTestHelper helper) {
        ServerPlayer p = HappeningTests.join(helper, 20);
        INenCapability cap = NenCapabilityProvider.get(p);
        PostState s = cap.post();
        for (int i = 0; i < AGES; i++) Post.second(p, cap);
        check(helper, s.day() != Bonds.today(p), "Le escribe alguien sin conocer a nadie");
        befriend(cap, Teacher.SHIZUKU, Bonds.Level.CONOCIDO);
        for (int i = 0; i < AGES; i++) Post.second(p, cap);
        check(helper, s.last(Teacher.SHIZUKU).equals(List.of(0)) && s.isUnread(Teacher.SHIZUKU) && s.day() == Bonds.today(p), "En un día llegan " + s.last(Teacher.SHIZUKU));
        Post.read(p, "shizuku");
        check(helper, !s.isUnread(Teacher.SHIZUKU), "Leído, sigue sin leer");
        check(helper, Post.write(p, cap) && s.last(Teacher.SHIZUKU).equals(List.of(1, 0)), "El segundo no es el segundo: " + s.last(Teacher.SHIZUKU));
        check(helper, !Post.write(p, cap), "Con Trato ya habla de la otra persona: " + s.last(Teacher.SHIZUKU));
        befriend(cap, Teacher.SHIZUKU, Bonds.Level.ALUMNO);
        check(helper, Post.write(p, cap) && Post.write(p, cap) && !Post.write(p, cap), "Con Enseñanza le quedan dos por decir");
        check(helper, s.last(Teacher.SHIZUKU).equals(List.of(3, 2, 1)), "No se guardan los tres últimos: " + s.last(Teacher.SHIZUKU));
        // El humo que se dejó de ver: así se sabe de la Caldera apagada.
        befriend(cap, Teacher.MOREL, Bonds.Level.ALUMNO);
        for (int i = 0; i < 2; i++) Post.write(p, cap);
        check(helper, !Towns.isTold(p), "Ya sabe de La Caldera");
        Post.write(p, cap);
        check(helper, Towns.isTold(p), "Morel cuenta lo del humo y no se entera de nada");
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    /** Un asunto cada vez, de quien ya se fía y solo si los dos están donde se les pueda encontrar. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void oneFavourAtATime(GameTestHelper helper) {
        ServerPlayer p = HappeningTests.join(helper, 20);
        INenCapability cap = NenCapabilityProvider.get(p);
        PostState s = cap.post();
        befriend(cap, Teacher.NOBUNAGA, Bonds.Level.DISCIPULO);
        befriend(cap, Teacher.GON, Bonds.Level.DISCIPULO);
        check(helper, Arrays.stream(Affair.values()).noneMatch(a -> a.canStart(cap)), "Le mandan con quien no puede encontrar");
        befriend(cap, Teacher.UVOGIN, Bonds.Level.CONOCIDO);
        befriend(cap, Teacher.GING, Bonds.Level.CONOCIDO);
        befriend(cap, Teacher.MACHI, Bonds.Level.ALUMNO);
        check(helper, Affair.ESPERA.canStart(cap) && Affair.PADRE.canStart(cap) && !Affair.HERMANOS.canStart(cap), "No piden un recado quienes toca");
        Post.write(p, cap);
        check(helper, s.step(Affair.ESPERA) == 1 && s.last(Teacher.NOBUNAGA).equals(List.of(Post.ASK)), "El recado no va por delante de lo demás");
        for (int i = 0; i < 30; i++) Post.write(p, cap);
        check(helper, Arrays.stream(Affair.values()).filter(s::isOpen).count() == 1, "Le piden dos cosas a la vez");
        check(helper, favours(cap).size() == 1 && favours(cap).getFirst().who().equals("uvogin"), "En las misiones sale " + favours(cap));
        // A quien espera a otra cosa no se le cuenta.
        s.go(Affair.ESPERA, Affair.SCENE);
        s.hold(Affair.ESPERA, true);
        check(helper, favours(cap).getFirst().state() == MissionLog.State.LATER, "Lo que no se puede hacer aún no lo dice");
        Post.write(p, cap);
        check(helper, s.step(Affair.PADRE) == 1 && favours(cap).getFirst().who().equals("ging"), "Con uno parado no llega otro, o no sale el primero");
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    private static List<MissionLog.Entry> favours(INenCapability cap) { return MissionLog.of(cap, MissionLog.Live.NONE).stream().filter(e -> e.kind() == MissionLog.Kind.FAVOUR).toList(); }

    /** Se guarda entero, y al renacer solo queda lo que se arregló. */
    @GameTest(template = FLOOR)
    public static void onlyWhatIsMendedSurvives(GameTestHelper helper) {
        NenCapability cap = new NenCapability(), back = new NenCapability(), after = new NenCapability();
        var registries = helper.getLevel().registryAccess();
        PostState s = cap.post();
        s.add(Teacher.MACHI, 1);
        s.add(Teacher.MACHI, 0);
        s.wrote(7);
        s.mend(Affair.PARTIDA);
        s.go(Affair.CARTAS, 4);
        s.settle(Affair.CARTAS, new BlockPos(-30, 70, 900));
        s.hold(Affair.CARTAS, true);
        back.deserializeNBT(registries, cap.serializeNBT(registries));
        check(helper, back.post().save().equals(s.save()) && back.post().last(Teacher.MACHI).equals(List.of(0, 1)) && back.post().isUnread(Teacher.MACHI) && back.post().day() == 7
                && back.post().step(Affair.CARTAS) == 4 && back.post().isWaiting(Affair.CARTAS) && new BlockPos(-30, 70, 900).equals(back.post().spot(Affair.CARTAS)), "Al guardar se pierde algo: " + back.post().save());
        after.deserializeNBT(registries, Rebirth.reborn(cap.serializeNBT(registries), "", 0.5, registries));
        PostState next = after.post();
        check(helper, next.isMended(Affair.PARTIDA) && next.isOld(Affair.PARTIDA) && next.mended() == 1, "Lo arreglado no sigue arreglado");
        check(helper, !next.isOpen(Affair.CARTAS) && next.last(Teacher.MACHI).isEmpty() && !next.isUnread(Teacher.MACHI), "Se acuerdan de quien ha renacido: " + next.save());
        helper.succeed();
    }

    // ── Los ocho ──────────────────────────────────────────────────────────────

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void hermanos(GameTestHelper helper) { new Courier(helper, Affair.HERMANOS, 0).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void espera(GameTestHelper helper) { new Courier(helper, Affair.ESPERA, 0).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void copiaSaying(GameTestHelper helper) { new Courier(helper, Affair.COPIA, 0).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void copiaNotSaying(GameTestHelper helper) { new Courier(helper, Affair.COPIA, 1).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void cartas(GameTestHelper helper) { new Courier(helper, Affair.CARTAS, 0).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void partida(GameTestHelper helper) { new Courier(helper, Affair.PARTIDA, 0).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void maestras(GameTestHelper helper) { new Courier(helper, Affair.MAESTRAS, 0).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void vecinos(GameTestHelper helper) { new Courier(helper, Affair.VECINOS, 0).run(); }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void padre(GameTestHelper helper) { new Courier(helper, Affair.PADRE, 0).run(); }

    /** Le llega el recado, va, vuelve y acaba viendo la escena. A quien solo viene llamándole, le llama. */
    private static final class Courier extends Walker {

        /** Lo que puede tardar cada paso, en segundos, y a dónde se va para que se recoja todo. */
        private static final int LEG = 90, AWAY = 140, GONE = 60;

        private final Affair a;
        private final int answer;
        private int leg, since, late, asks, over = -1;
        private boolean asked, guest, freed;

        Courier(GameTestHelper helper, Affair a, int answer) {
            super(helper, new BlockPos(FAR + a.ordinal() * APART, 0, FAR + answer * APART), 60, HunterRole.NONE);
            this.a = a;
            this.answer = answer;
        }

        private PostState state() { return cap().post(); }

        @Override
        void begin() {
            cap().setExamCompleted(true);
            cap().setHunterRank(HunterRank.STAR_3);
            cap().unlockUmbrella(Teacher.GON.umbrella().id()); // ya no empieza de cero
            cap().learnHatsu(Teacher.GON.umbrella().rootTechniqueId());
            befriend(cap(), a.first, Bonds.Level.DISCIPULO);
            befriend(cap(), a.second, Bonds.Level.CONOCIDO);
            state().wrote(Bonds.today(p)); // que no se adelante ninguno
            p.setInvulnerable(true);
            stand(0, -12);
            Bounties.pin(p, at);
        }

        @Override
        void tick() {
            if (ticks < 5 || over >= 0 && settle()) return;
            if (ticks == 5) {
                check(Post.write(p, cap()) && state().step(a) == 1 && state().last(a.first).equals(List.of(Post.ASK)), "No le piden el recado: va por " + state().step(a));
                next();
                return;
            }
            check(ticks - since < LEG * 20, a + " se queda parado en " + leg + (Meetings.of(p) == null ? ", sin nadie a quien ver" : ""));
            if (state().isMended(a)) {
                if (Meetings.of(p) instanceof Reunion it) guest |= it.guest() != null;
                if (!StoryDialogue.isPlaying(p)) mended();
                return;
            }
            if (state().step(a) != leg) {
                check(state().step(a) == leg + 1 && Compass.goal(p) == null, "Del paso " + leg + " se va al " + state().step(a) + ", o la brújula sigue puesta");
                next();
                return;
            }
            if (StoryDialogue.isPlaying(p)) return;
            if (StoryChoices.openTicket(p) != 0) {
                if (++late < 20) return; // lo lee
                late = 0;
                asks++;
                StoryChoices.answer(p, StoryChoices.openTicket(p), answer);
                return;
            }
            if (state().isWaiting(a)) {
                check(a == Affair.CARTAS && Towns.isHeld(level) && favours(cap()).getFirst().state() == MissionLog.State.LATER, a + " espera a no se sabe qué");
                if (!freed) Towns.settle(level, Calderas.Kind.TAKEN, true);
                freed = true;
                return;
            }
            Teacher to = a.to(leg);
            NenMentor who = null;
            if (to.gate == Teacher.Gate.BOSS) {
                if (!asked) {
                    check(!Post.hasPlace(cap(), a), to + " no tiene sitio y se le pone brújula");
                    check(Visits.call(p, to) != null, "Se llama a " + to + " y no viene");
                }
                asked = true;
                who = Visits.guestOf(p);
            } else {
                if (!asked) {
                    check(Meetings.of(p) == null || Meetings.of(p).teacher != to, to + " ya está ahí sin haber ido a ver a nadie");
                    Post.point(p, to.id);
                    check(Compass.goal(p) != null && state().spot(a) != null, "La brújula no lleva a " + to);
                }
                asked = true;
                Meeting it = Meetings.of(p);
                if (it != null && it.teacher == to) who = it.host();
            }
            if (who == null) return;
            step(who.position(), 1.6);
            if (leg < Affair.SCENE && p.position().closerThan(who.position(), 2)) p.interactOn(who, InteractionHand.MAIN_HAND); // la escena empieza sola
        }

        /** A por el siguiente paso, que tiene que estar entre las misiones. */
        private void next() {
            if (leg > 0 && a.to(leg).gate == Teacher.Gate.BOSS) Visits.dismiss(p);
            leg = state().step(a);
            since = ticks;
            asked = false;
            stand(0, -12);
            List<MissionLog.Entry> now = favours(cap());
            check(now.size() == 1 && now.getFirst().who().equals(a.to(leg).id), "En el paso " + leg + " la misión es " + now);
        }

        private void mended() {
            over = ticks;
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "ASUNTO %s: %.0f s sin leer nada, con %d preguntas%s", a.id(), ticks / 20.0, asks, freed ? ", y la Caldera libre" : ""));
            check(cap().robe().earned().contains(Sticker.valueOf(a.name())), "No da su pegatina");
            check(guest == (a.guest() != null), guest ? "Viene quien no toca" : "Falta una persona en la escena");
            check(favours(cap()).isEmpty() && Compass.goal(p) == null, "Arreglado, sigue entre las misiones");
            check((asks > 0) == (a == Affair.COPIA), "Le preguntan " + asks + " veces");
            List<String> said = cap().speech().entries().stream().map(e -> Component.Serializer.fromJson(e.text(), p.registryAccess()).getString()).toList();
            check(!said.isEmpty() && said.stream().noneMatch(t -> t.contains("myhunterxh.")), "Alguien dice algo sin escribir: " + said);
            p.setPos(mid.x, mid.y, mid.z + AWAY);
        }

        /** Se recoge todo; y en la otra vida sigue arreglado, y se lo cuentan una sola vez. */
        private boolean settle() {
            if (ticks - over < GONE) return true;
            check(Meetings.of(p) == null, "No se va");
            AABB near = new AABB(at).inflate(40);
            check(level.getEntitiesOfClass(NenMentor.class, near).isEmpty() && level.getEntitiesOfClass(ItemEntity.class, near).isEmpty(), "Se queda algo sin recoger");
            state().load(state().nextLife());
            check(Post.write(p, cap()) && state().last(a.first).equals(List.of(Post.AFTER)) && !state().isOpen(a), "En la otra vida no cuenta nada, o vuelve a empezar: " + state().last(a.first));
            for (int i = 0; i < 20; i++) Post.write(p, cap());
            check(state().last(a.first).stream().noneMatch(n -> n == Post.AFTER || n == Post.ASK), "Lo cuenta dos veces");
            Bounties.pin(p, null);
            finish();
            return true;
        }
    }
}
