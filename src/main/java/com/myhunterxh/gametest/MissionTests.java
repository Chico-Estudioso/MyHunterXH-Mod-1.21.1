package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.BossDef;
import com.myhunterxh.boss.Bosses;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.exam.HunterExam;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.items.ExamSheetItem;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Learning;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.meet.MeetState;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.mission.MissionLog.Entry;
import com.myhunterxh.mission.MissionLog.Group;
import com.myhunterxh.mission.MissionLog.Kind;
import com.myhunterxh.mission.MissionLog.State;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.network.OpenExamBriefPacket;
import com.myhunterxh.network.StoryStepPacket;
import com.myhunterxh.phone.GonStory;
import com.myhunterxh.phone.PhoneLogic;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.gift.Gifts;
import com.myhunterxh.story.ExamKit;
import com.myhunterxh.story.FirstStep;
import com.myhunterxh.story.StoryGuide;
import com.myhunterxh.story.underworld.UnderworldChapter;
import com.myhunterxh.story.underworld.UnderworldEnding;
import com.myhunterxh.story.underworld.UnderworldStory;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Las misiones: qué toca en cada momento, la lista de todo el juego, la Solicitud del Examen, lo que se manda a la pantalla y si se va preparado. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MissionTests {

    private static final String FLOOR = "test_floor";

    private MissionTests() {}

    private static ServerPlayer newcomer(GameTestHelper helper) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        p.setPos(helper.absoluteVec(new Vec3(1.5, 2, 1.5)));
        p.setGameMode(GameType.SURVIVAL);
        cap(p).setCharacterCreated(true);
        cap(p).setStoryStage(1);
        return p;
    }

    private static INenCapability cap(ServerPlayer p) { return NenCapabilityProvider.get(p); }

    private static void bye(ServerPlayer p) { p.server.getPlayerList().remove(p); }

    /** Lo que se le ha mandado a su pantalla de una clase. */
    static <T extends CustomPacketPayload> List<T> sent(ServerPlayer p, Class<T> kind) {
        List<T> out = new ArrayList<>();
        p.connection.getConnection().flushChannel(); // en mitad de un tick, Minecraft lo guarda y lo manda todo junto al final
        for (Object o : ((EmbeddedChannel) p.connection.getConnection().channel()).outboundMessages()) {
            if (o instanceof ClientboundCustomPayloadPacket packet && kind.isInstance(packet.payload())) out.add(kind.cast(packet.payload()));
        }
        return out;
    }

    private static void at(GameTestHelper helper, ServerPlayer p, FirstStep step, String key) {
        INenCapability cap = cap(p);
        helper.assertTrue(FirstStep.current(cap) == step, "Toca " + FirstStep.current(cap) + " y debería ser " + step);
        helper.assertTrue(StoryGuide.current(cap).key().equals(key), "La historia dice " + StoryGuide.current(cap).key() + " y debería ser " + key);
        for (FirstStep s : FirstStep.values()) helper.assertTrue(s.isDone(cap) == s.ordinal() < step.ordinal(), "En " + step + ", " + s + " no está como debe");
        helper.assertTrue(step.have(cap) < step.need(cap), step + " sale hecha y es la que toca");
    }

    /** De la primera a la última, y lo que anuncia la historia va siempre a la par. */
    @GameTest(template = FLOOR)
    public static void theFirstMissionsGoInOrder(GameTestHelper helper) {
        ServerPlayer p = newcomer(helper);
        INenCapability cap = cap(p);
        at(helper, p, FirstStep.EXAMINADOR, "a1_examen");
        for (int phase = 1; phase <= 4; phase++) {
            cap.setExamPhase(phase);
            at(helper, p, FirstStep.EXAMEN, "a1_examen");
            helper.assertTrue(FirstStep.EXAMEN.have(cap) == phase - 1, "En la prueba " + phase + " lleva " + FirstStep.EXAMEN.have(cap));
        }
        cap.setExamCompleted(true);
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.UNKNOWN);
        at(helper, p, FirstStep.COPA, "a1_copa");
        cap.setNenType(NenType.EMITTER);
        at(helper, p, FirstStep.HATSU, "a1_hatsu");
        // Aprender no basta: hay que lanzarlo, y se dice con qué teclas.
        NenProgression.recalculate(cap);
        // Le dicen quién es y dónde está; va, le pide algo, y lo hace. En cada paso se sabe qué toca.
        Meetings.hear(p, cap, Teacher.LEORIO, "gon");
        at(helper, p, FirstStep.HATSU, "a1_maestro");
        cap.meet().begin(Teacher.LEORIO, p.blockPosition(), 1L, false);
        at(helper, p, FirstStep.HATSU, "a1_maestro");
        cap.meet().step(MeetState.Step.ASKED);
        cap.meet().aim("ask", 4);
        at(helper, p, FirstStep.HATSU, "a1_pedido");
        helper.assertTrue(FirstStep.HATSU.need(cap) == 4 && FirstStep.HATSU.have(cap) == 0, "No se le cuenta lo que lleva del encargo");
        cap.addCompletedTrust(Teacher.LEORIO.id);
        at(helper, p, FirstStep.HATSU, "a1_rama");
        Learning.open(p, cap, Teacher.LEORIO);
        at(helper, p, FirstStep.HATSU, "a1_lanzar");
        String first = Teacher.LEORIO.umbrella().rootTechniqueId();
        helper.assertTrue(first.equals(FirstStep.ready(cap)) && Loadout.slot(cap, first) == 0, "El primer Hatsu no se pone solo en la barra: " + cap.getEquippedHatsus());
        cap.incrementAbilityUsage(first);
        at(helper, p, FirstStep.ENCARGO, "a1_mision");
        cap.setMissionsCompleted(1);
        at(helper, p, FirstStep.NIVEL, "a1_nivel");
        cap.setHunterXP(NenProgression.xpForLevel(GonStory.neteroReadyLevel()));
        NenProgression.recalculate(cap);
        at(helper, p, FirstStep.GON, "a1_gon");
        cap.setStoryStage(NenConfig.COMMON.phoneNeteroStoryStage.get());
        FirstStep last = FirstStep.current(cap);
        helper.assertTrue(last == FirstStep.ESTRELLA || last == FirstStep.NETERO, "Con Netero presentado toca " + last);
        cap.setStoryStage(UnderworldStory.START_STAGE);
        cap.setStoryChapter(UnderworldChapter.ENCARGO.id());
        helper.assertTrue(FirstStep.isOver(cap) && FirstStep.NETERO.isDone(cap), "Con las mafias en marcha siguen saliendo las primeras");
        bye(p);
        helper.succeed();
    }

    /** Recién aprobado, sea del tipo que sea: desde la llamada de Gon hasta lanzarlo, ningún paso se queda sin escribir. Y a quien cobra se le puede deber. */
    @GameTest(template = FLOOR)
    public static void everyBeginningIsWritten(GameTestHelper helper) {
        helper.assertTrue(Bonds.price() <= 2_000, "El primer Hatsu cuesta " + Bonds.price() + " Jenny");
        for (NenType type : NenType.hexagon()) {
            ServerPlayer p = newcomer(helper);
            INenCapability cap = cap(p);
            HunterExam.get().completeFinal(p);
            cap.setNenType(type);
            written(helper, cap);
            GonStory.call(p);
            at(helper, p, FirstStep.HATSU, "a1_maestro");
            written(helper, cap);
            Teacher t = FirstStep.teacher(cap);
            helper.assertTrue(t != null && t.type() == type && cap.meet().is(t), "A quien es " + type + " le mandan con " + t);
            cap.meet().clear(); // ya sabe quién es, y no lleva la brújula
            written(helper, cap);
            Meetings.go(p, t);
            for (String goal : t == Teacher.KURAPIKA ? List.of("secret", "back") : List.of(Map.of(Teacher.GON, "hold", Teacher.KILLUA, "grab", Teacher.LEORIO, "ask", Teacher.ILLUMI, "pay", Teacher.PAIRO, "cross").get(t))) {
                cap.meet().step(MeetState.Step.ASKED);
                cap.meet().aim(goal, 1);
                at(helper, p, FirstStep.HATSU, "a1_pedido");
                written(helper, cap);
            }
            if (t == Teacher.ILLUMI) cap.meet().owe(Bonds.price());
            Bonds.pass(p, cap, t);
            at(helper, p, FirstStep.HATSU, "a1_rama");
            written(helper, cap);
            Learning.open(p, cap, t);
            at(helper, p, FirstStep.HATSU, "a1_lanzar");
            written(helper, cap);
            cap.setEquippedHatsus(List.of()); // lo ha quitado de la barra
            written(helper, cap);
            bye(p);
        }
        helper.succeed();
    }

    private static void written(GameTestHelper helper, INenCapability cap) {
        Set<String> keys = new HashSet<>();
        for (Component c : List.of(FirstStep.HATSU.title(cap), FirstStep.HATSU.text(cap))) if (c.getContents() instanceof TranslatableContents t) keys.add(t.getKey());
        helper.assertTrue(keys.size() == 2, "Falta el título o el texto: " + keys);
        missing(helper, keys);
    }

    /** Se da una vez, no se da a quien ya es Cazador, y se entrega al aprobar. */
    @GameTest(template = FLOOR)
    public static void theSheetIsGivenOnce(GameTestHelper helper) {
        ServerPlayer p = newcomer(helper);
        ExamSheetItem.grant(p);
        helper.assertTrue(sheets(p) == 1, "No le dan la Solicitud");
        p.getInventory().clearContent();
        GameProfile who = p.getGameProfile();
        bye(p);
        p = MockPlayers.connect(helper.getLevel(), who);
        helper.assertTrue(sheets(p) == 0, "Se la dan otra vez al volver a entrar");
        p.getInventory().add(new ItemStack(ModItems.EXAM_SHEET.get()));
        HunterExam.get().completeFinal(p);
        helper.assertTrue(sheets(p) == 0, "Aprueba y se queda con la Solicitud");
        helper.assertTrue(p.getInventory().countItem(ModItems.HUNTER_PHONE.get()) == 1, "Aprueba y no tiene el Teléfono, que es donde siguen las misiones");
        bye(p);
        ServerPlayer old = newcomer(helper);
        cap(old).setExamCompleted(true);
        cap(old).setNenUnlocked(true);
        ExamSheetItem.grant(old);
        helper.assertTrue(sheets(old) == 0, "Se la dan a quien ya aprobó");
        bye(old);
        helper.succeed();
    }

    private static int sheets(ServerPlayer p) { return p.getInventory().countItem(ModItems.EXAM_SHEET.get()); }

    /** A la pantalla se le dice qué toca cuando cambia, y solo entonces. */
    @GameTest(template = FLOOR)
    public static void thePanelIsToldOnlyWhatChanges(GameTestHelper helper) {
        ServerPlayer p = newcomer(helper);
        INenCapability cap = cap(p);
        StoryGuide.check(p, cap);
        helper.assertTrue(sent(p, StoryStepPacket.class).isEmpty(), "Las primeras misiones las sabe la pantalla sola");
        cap.setNenUnlocked(true);
        cap.setExamCompleted(true);
        cap.setNenType(NenType.EMITTER);
        cap.setStoryStage(UnderworldStory.START_STAGE);
        cap.setStoryChapter(UnderworldChapter.ENCARGO.id());
        for (int i = 0; i < 3; i++) StoryGuide.check(p, cap);
        List<StoryStepPacket> told = sent(p, StoryStepPacket.class);
        helper.assertTrue(told.size() == 1, "Se lo dice " + told.size() + " veces");
        StoryGuide.Step step = StoryGuide.decode(told.getFirst().step()), real = StoryGuide.current(cap);
        helper.assertTrue(step != null && step.title().equals(real.title()) && step.text().equals(real.text()), "Le llega otra cosa: " + step);
        bye(p);
        helper.succeed();
    }

    private static List<Kind> kinds(INenCapability cap, MissionLog.Live live) { return MissionLog.of(cap, live).stream().map(Entry::kind).toList(); }

    /** Nadie se queda sin saber qué hacer: del primer minuto al quinto renacer hay algo en la lista, contado en los dos idiomas y sin repetirse. */
    @GameTest(template = FLOOR)
    public static void theListIsNeverEmpty(GameTestHelper helper) {
        ServerPlayer p = newcomer(helper);
        INenCapability cap = cap(p);
        listed(helper, cap, "al empezar");
        helper.assertTrue(kinds(cap, MissionLog.Live.NONE).stream().allMatch(k -> k == Kind.STEP), "Sin Nen se le cuenta algo más que las primeras");
        cap.setExamCompleted(true);
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.EMITTER);
        listed(helper, cap, "recién aprobado");
        for (UnderworldChapter c : UnderworldChapter.values()) {
            cap.setStoryStage(c == UnderworldChapter.FIN ? UnderworldStory.STAGE_RESOLVED : UnderworldStory.START_STAGE);
            cap.setStoryChapter(c.id());
            listed(helper, cap, "en " + c);
            long done = MissionLog.of(cap, told(cap)).stream().filter(e -> e.group() == Group.DONE).count();
            helper.assertTrue(done == c.ordinal() + 1, "En " + c + " hay " + done + " hechas: tienen que ser los capítulos de antes y el Examen");
        }
        cap.setStoryChoice(UnderworldEnding.PROPIO.id);
        for (BossDef b : Bosses.ordered()) {
            listed(helper, cap, "antes de " + b.id());
            helper.assertTrue(kinds(cap, told(cap)).contains(Kind.CARDS), "En la isla no se le habla del Libro de Cartas");
            cap.markBossDefeated(b.id());
        }
        listed(helper, cap, "ante el Palacio");
        for (int lives = 1; lives <= 5; lives++) {
            cap.innate().setRebirths(lives);
            listed(helper, cap, "con " + lives + " renaceres y sin elegir");
            Recall.settle(cap);
            listed(helper, cap, "con " + lives + " renaceres");
            cap.innate().forgetChoices();
        }
        // A cada raza se le cuenta lo suyo hasta que lo conoce entero, y ni a una persona ni a un autómata.
        for (Race race : Race.values()) {
            cap.race().setRace(race);
            listed(helper, cap, "siendo " + race.id);
            helper.assertTrue(kinds(cap, told(cap)).contains(Kind.GIFT) == (Gifts.need(cap) > 0), "A " + race.id + " no se le cuenta lo suyo como toca");
        }
        cap.race().setRace(Race.VAMPIRO);
        cap.race().tryOut(1);
        helper.assertTrue(!kinds(cap, told(cap)).contains(Kind.GIFT), "Después de usarlo se le sigue contando");
        bye(p);
        helper.succeed();
    }

    private static MissionLog.Live told(INenCapability cap) {
        return new MissionLog.Live(FirstStep.isOver(cap) ? StoryGuide.current(cap) : null, null, HappeningKind.PREY, false, 75, Component.literal("Levanta la Sede"), true, true, 0, MissionLog.Bond.of(cap));
    }

    private static void listed(GameTestHelper helper, INenCapability cap, String when) {
        List<Entry> all = MissionLog.of(cap, told(cap));
        helper.assertTrue(all.stream().filter(e -> e.state() == State.NOW).count() == 1, "Tiene que haber una sola que toque ahora, " + when + ": " + all.stream().map(e -> e.kind() + " " + e.state()).toList());
        helper.assertTrue(all.getFirst().state() == State.NOW, "Lo que toca no es lo primero, " + when);
        for (int i = 1; i < all.size(); i++) helper.assertTrue(all.get(i).group().ordinal() >= all.get(i - 1).group().ordinal(), "Los apartados salen mezclados, " + when);
        for (Entry e : all) {
            for (Component c : List.of(e.title(), e.text())) {
                if (c.getContents() instanceof TranslatableContents t) WORDS.add(t.getKey());
                else helper.assertTrue(!c.getString().isBlank(), e.kind() + " sin nada escrito, " + when);
            }
            helper.assertTrue(e.have() <= e.need(), e.kind() + " va por " + e.amount() + ", " + when);
            helper.assertTrue(!e.icon().get().isEmpty(), e.kind() + " sin dibujo, " + when);
        }
        List<Kind> once = all.stream().map(Entry::kind).filter(Kind::canFollow).toList();
        helper.assertTrue(once.size() == Set.copyOf(once).size(), "Algo que se puede seguir sale dos veces, " + when + ": " + once);
        missing(helper, WORDS);
    }

    /** Todo lo que ha salido escrito en la lista. */
    private static final Set<String> WORDS = new HashSet<>();

    /** Se elige cuál se lleva en pantalla; dura al salir y al renacer; y si deja de estar, vuelve la historia. */
    @GameTest(template = FLOOR)
    public static void youChooseWhatToFollow(GameTestHelper helper) {
        ServerPlayer p = newcomer(helper);
        INenCapability cap = cap(p);
        cap.setExamCompleted(true);
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.EMITTER);
        cap.setStoryStage(UnderworldStory.START_STAGE);
        cap.setStoryChapter(UnderworldChapter.ENCARGO.id());
        PhoneLogic.handle(p, "follow:hunt");
        Entry pinned = MissionLog.followed(cap, MissionLog.Live.NONE);
        helper.assertTrue(pinned != null && pinned.kind() == Kind.HUNT, "No se sigue la caza: " + cap.getFollowed());
        NenCapability loaded = new NenCapability();
        loaded.deserializeNBT(p.registryAccess(), ((NenCapability) cap).serializeNBT(p.registryAccess()));
        helper.assertTrue(loaded.getFollowed().equals("hunt") && Rebirth.kept().contains("followed"), "Se pierde al salir o al renacer");
        PhoneLogic.handle(p, "follow:caldera");
        helper.assertTrue(MissionLog.followed(cap, MissionLog.Live.NONE) == null, "Se sigue una que no está en la lista");
        for (String bad : List.of("none", "story", "past", "no_job", "cualquiera")) {
            PhoneLogic.handle(p, "follow:hunt");
            PhoneLogic.handle(p, "follow:" + bad);
            helper.assertTrue(cap.getFollowed().isEmpty(), "Deja seguir «" + bad + "»");
        }
        bye(p);
        helper.succeed();
    }

    /** A la pantalla le llega también lo que aconseja la Sede. */
    @GameTest(template = FLOOR)
    public static void theClanIsOnTheList(GameTestHelper helper) {
        ServerPlayer p = newcomer(helper);
        INenCapability cap = cap(p);
        cap.setExamCompleted(true);
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.EMITTER);
        cap.setStoryStage(UnderworldStory.START_STAGE);
        cap.setStoryChapter(UnderworldChapter.ENCARGO.id());
        cap.setHunterXP(HunterRank.STAR_1.getXpThreshold());
        NenProgression.recalculate(cap);
        helper.assertTrue(kinds(cap, told(cap)).contains(Kind.FOUND) && !kinds(cap, told(cap)).contains(Kind.CLAN), "Con la primera estrella no se le dice que puede fundar un clan");
        cap.stars().note(1, cap.stars().pace());
        helper.assertTrue(kinds(cap, told(cap)).contains(Kind.CLAN) && !kinds(cap, told(cap)).contains(Kind.FOUND), "Con clan no sale lo que aconseja la Sede");
        bye(p);
        helper.succeed();
    }

    /** El consejo mira lo que se lleva puesto y encima. */
    @GameTest(template = FLOOR)
    public static void theKitLooksAtWhatYouCarry(GameTestHelper helper) {
        ServerPlayer p = newcomer(helper);
        verdict(helper, p, ExamKit.Verdict.VERDE, "sin nada");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WOODEN_AXE));
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        verdict(helper, p, ExamKit.Verdict.VERDE, "con hierro y un hacha de madera");
        p.getInventory().add(new ItemStack(Items.IRON_SWORD));
        verdict(helper, p, ExamKit.Verdict.JUSTO, "sin escudo ni comida");
        p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
        p.getInventory().add(new ItemStack(Items.BREAD, 64));
        verdict(helper, p, ExamKit.Verdict.JUSTO, "sin manzanas doradas");
        p.getInventory().add(new ItemStack(Items.GOLDEN_APPLE, NenConfig.COMMON.examKitGolden.get()));
        verdict(helper, p, ExamKit.Verdict.LISTO, "con todo");
        p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        verdict(helper, p, ExamKit.Verdict.JUSTO, "sin el peto");
        p.getInventory().clearOrCountMatchingItems(s -> s.is(Items.GOLDEN_APPLE), -1, p.inventoryMenu.getCraftSlots());
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
        verdict(helper, p, ExamKit.Verdict.LISTO, "de diamante y sin manzanas");
        bye(p);
        helper.succeed();
    }

    private static void verdict(GameTestHelper helper, ServerPlayer p, ExamKit.Verdict want, String how) {
        p.doTick(); // para que cuente lo que lleva puesto
        ExamKit.Verdict got = ExamKit.verdict(p);
        helper.assertTrue(got == want, "Va " + how + " y le dicen " + got + ": " + ExamKit.of(p).stream().map(r -> r.have() + "/" + r.need()).toList());
        helper.assertTrue(want == ExamKit.Verdict.LISTO == ExamKit.of(p).stream().allMatch(ExamKit.Row::isMet), "El consejo no casa con la lista");
    }

    /** Hablarle no apunta a nadie: primero lo explica. Y solo se acepta delante de él. */
    @GameTest(template = FLOOR)
    public static void theExaminerExplainsFirst(GameTestHelper helper) {
        ServerPlayer p = newcomer(helper);
        helper.assertFalse(HunterExam.get().accept(p), "Se puede empezar sin Examinador delante");
        LivingEntity examiner = helper.spawn(ModEntities.EXAMINER.get(), new BlockPos(2, 2, 2));
        p.interactOn(examiner, InteractionHand.MAIN_HAND);
        helper.assertFalse(HunterExam.get().isInExam(p.getUUID()), "Hablarle ya apunta");
        helper.assertTrue(!sent(p, OpenExamBriefPacket.class).isEmpty(), "No enseña lo que viene");
        helper.assertTrue(HunterExam.get().accept(p) && HunterExam.get().isInExam(p.getUUID()), "No se empieza al decir que sí");
        bye(p);
        examiner.discard();
        helper.succeed();
    }

    /** Cada misión y cada consejo tiene sus textos en los dos idiomas. */
    @GameTest(template = FLOOR)
    public static void everyMissionHasItsWords(GameTestHelper helper) {
        List<String> keys = new ArrayList<>(List.of("mission.myhunterxh.first.hatsu.call", "mission.myhunterxh.first.hatsu.go", "mission.myhunterxh.first.hatsu.go.text", "mission.myhunterxh.first.hatsu.go.mark", "mission.myhunterxh.kit.ready", "exam.myhunterxh.fail"));
        for (FirstStep s : FirstStep.values()) keys.addAll(List.of("mission.myhunterxh.first." + s.id(), "mission.myhunterxh.first." + s.id() + ".text"));
        for (String kit : List.of("armor", "armor.metal", "weapon", "shield", "food", "iron", "golden")) keys.addAll(List.of("mission.myhunterxh.kit." + kit, "mission.myhunterxh.kit." + kit + ".why"));
        for (String trial : List.of("quiz", "arena", "workshop", "netero")) keys.addAll(List.of("exam.myhunterxh." + trial, "exam.myhunterxh." + trial + ".text"));
        for (ExamKit.Verdict v : ExamKit.Verdict.values()) keys.add("exam.myhunterxh.verdict." + v.name().toLowerCase(java.util.Locale.ROOT));
        for (Group group : Group.values()) keys.add("mission.myhunterxh.group." + group.name().toLowerCase(java.util.Locale.ROOT));
        for (String word : List.of("follow", "followed", "panel", "panel.short", "panel.on", "panel.off", "panel.tip", "side", "xp", "open.card", "open.hunt", "open.beasts", "open.star", "open.coliseum", "open.tree", "technique", "technique.learn", "technique.ready",
                "meet", "meet.text", "meet.going", "meet.later", "debt", "debt.text", "pick_up", "technique.open", "technique.card", "technique.passed", "technique.call", "technique.call.first", "technique.call.more", "technique.bond")) keys.add("mission.myhunterxh." + word);
        missing(helper, keys);
        helper.succeed();
    }

    private static final Map<String, JsonObject> LANG = new HashMap<>();

    private static void missing(GameTestHelper helper, Collection<String> keys) {
        for (String lang : List.of("es_es", "en_us")) {
            JsonObject all = LANG.computeIfAbsent(lang, MissionTests::read);
            List<String> missing = keys.stream().filter(k -> k.contains("myhunterxh") && !all.has(k)).toList();
            helper.assertTrue(missing.isEmpty(), "Faltan en " + lang + ": " + missing);
        }
    }

    private static JsonObject read(String lang) {
        try (var in = new InputStreamReader(MissionTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/lang/" + lang + ".json"), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(in).getAsJsonObject();
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
