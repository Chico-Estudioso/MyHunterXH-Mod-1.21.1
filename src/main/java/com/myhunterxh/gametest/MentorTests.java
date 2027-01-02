package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.exam.HunterExam;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuSheets;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.custom.CustomHatsuCast;
import com.myhunterxh.hatsu.umbrella.HatsuUmbrellas;
import com.myhunterxh.mentor.BondState;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Learning;
import com.myhunterxh.mentor.NextTechnique;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.lesson.FocusLesson;
import com.myhunterxh.mentor.lesson.Lesson;
import com.myhunterxh.mentor.lesson.LessonKind;
import com.myhunterxh.mentor.lesson.Lessons;
import com.myhunterxh.mentor.lesson.StanceLesson;
import com.myhunterxh.mentor.lesson.VeiledLesson;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.mentor.meet.Tells;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.skills.AuraActivation;
import com.myhunterxh.nen.skills.SkillTree;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.technique.GyoHandler;
import com.myhunterxh.nen.technique.Mastery;
import com.myhunterxh.nen.technique.RenHandler;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.nen.technique.TenHandler;
import com.myhunterxh.nen.technique.ZetsuHandler;
import com.myhunterxh.network.MentorActionPacket;
import com.myhunterxh.network.MentorActionPacket.Action;
import com.myhunterxh.network.OpenStoryChoicePacket;
import com.myhunterxh.phone.GonStory;
import com.myhunterxh.phone.NeteroStory;
import com.myhunterxh.phone.PhoneContacts;
import com.myhunterxh.phone.PhoneContacts.Contact;
import com.myhunterxh.phone.Visits;
import com.myhunterxh.race.birth.BirthHatsu;
import com.myhunterxh.race.birth.Births;
import com.myhunterxh.story.FirstStep;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.underworld.UnderworldChapter;
import com.myhunterxh.story.underworld.UnderworldStory;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Los instructores: quién enseña y cuándo, el vínculo, lo que pide cada rama y que no se mueran. {@link #lessonsAndVisits} juega las seis
 * lecciones como una persona y deja una línea {@code LECCION} por cada una: de ahí salen las marcas de {@code BALANCE.md}.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MentorTests {

    private static final String FLOOR = "test_floor";

    private MentorTests() {}

    private static ServerPlayer player(GameTestHelper helper, NenType type, int level) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        p.setPos(helper.absoluteVec(new Vec3(3.5, 2, 3.5)));
        p.setGameMode(GameType.SURVIVAL);
        MockPlayers.ready(p);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setNenUnlocked(true);
        cap.setNenType(type);
        cap.setHunterXP(NenProgression.xpForLevel(level));
        NenProgression.recalculate(cap);
        return p;
    }

    private static void leave(ServerPlayer p) { p.server.getPlayerList().remove(p); }

    /** De quién sabe en un rango: a quien conoce y de quien le han hablado. */
    private static List<Teacher> knownOf(INenCapability cap, MentorRank rank) {
        return java.util.Arrays.stream(Teacher.values()).filter(t -> t.rank() == rank && (Bonds.knows(cap, t) || cap.meet().hasHeard(t))).toList();
    }

    /** Va a ver a todos de los que le han hablado. */
    private static void visit(ServerPlayer p, INenCapability cap) { for (Teacher t : List.copyOf(cap.meet().heard())) Bonds.meet(p, cap, t); }

    // ── Reglas ────────────────────────────────────────────────────────────────

    /** Cada uno enseña cuando toca, y nadie que esté en la isla lo hace antes de perder. */
    @GameTest(template = FLOOR)
    public static void teachersOpenInOrder(GameTestHelper helper) {
        ServerPlayer p = player(helper, NenType.UNKNOWN, 1);
        INenCapability cap = NenCapabilityProvider.get(p);
        for (Teacher t : Teacher.values()) {
            if (Bonds.refusal(p, cap, t) == null) helper.fail(t + " enseña a quien no sabe su tipo de Nen");
        }
        cap.setNenType(NenType.TRANSMUTER);
        for (Teacher t : Teacher.values()) {
            boolean teaches = Bonds.refusal(p, cap, t) == null;
            if (teaches != (t.rank() == MentorRank.PRINCIPIANTE)) helper.fail("Recién salido del examen, " + t + (teaches ? " ya" : " no") + " enseña");
        }
        cap.setHunterRank(HunterRank.STAR_3);
        for (Teacher t : Teacher.values()) {
            boolean teaches = Bonds.refusal(p, cap, t) == null;
            boolean open = t.gate == Teacher.Gate.OPEN;
            if (teaches != open) helper.fail("Con tres estrellas y nada más, " + t + (teaches ? " ya" : " no") + " enseña");
        }
        p.getInventory().add(new ItemStack(ModItems.SILVA_CARD.get()));
        if (Bonds.refusal(p, cap, Teacher.SILVA) != null) helper.fail("Silva no recibe ni con su carta");
        cap.addMentorContact("meruem"); // las partidas de antes pueden tenerlo
        if (Bonds.knows(cap, Teacher.MERUEM)) helper.fail("Se puede llamar a Meruem sin haberlo vencido");
        cap.markBossDefeated("meruem");
        if (!Bonds.knows(cap, Teacher.MERUEM) || !Bonds.passed(cap, Teacher.MERUEM) || Bonds.refusal(p, cap, Teacher.MERUEM) != null) {
            helper.fail("Meruem no enseña a quien lo ha vencido");
        }
        if (Bonds.refusal(p, cap, Teacher.GING) != null) helper.fail("Ging no enseña con Greed Island abierta");
        leave(p);
        helper.succeed();
    }

    /** Gon habla de uno de tu tipo y manda a verle, luego habla de otro; Netero abre los rangos de uno en uno y nunca a un jefe de la isla. */
    @GameTest(template = FLOOR)
    public static void everyTypeGetsTeachers(GameTestHelper helper) {
        for (NenType type : NenType.values()) {
            if (type == NenType.UNKNOWN) continue;
            ServerPlayer p = player(helper, type, 1);
            INenCapability cap = NenCapabilityProvider.get(p);
            GonStory.call(p);
            List<Teacher> first = knownOf(cap, MentorRank.PRINCIPIANTE);
            if (first.size() != 1 || first.get(0).type() != type) helper.fail("A quien es " + type + " Gon le habla de " + first);
            if (!cap.meet().is(first.get(0))) helper.fail("A quien es " + type + " Gon no le manda a ver a " + first + ", sino a " + cap.meet().current());
            GonStory.call(p);
            if (knownOf(cap, MentorRank.PRINCIPIANTE).size() != 1) helper.fail("Gon habla de alguien cada vez que se le llama");
            Bonds.meet(p, cap, first.get(0));
            cap.learnHatsu(first.get(0).umbrella().rootTechniqueId());
            cap.addMissionsCompleted(1);
            GonStory.call(p);
            if (knownOf(cap, MentorRank.PRINCIPIANTE).size() != 2) helper.fail("Gon no habla de nadie más a quien es " + type);
            if (PhoneContacts.unlocked(cap, Contact.NETERO)) helper.fail("Netero llega antes de tiempo");
            cap.setHunterXP(NenProgression.xpForLevel(GonStory.neteroReadyLevel()));
            NenProgression.recalculate(cap);
            GonStory.call(p);
            if (!PhoneContacts.unlocked(cap, Contact.NETERO)) helper.fail("Gon no pasa el número de Netero a nivel " + GonStory.neteroReadyLevel());

            cap.setHunterRank(HunterRank.STAR_3);
            cap.setStoryStage(UnderworldStory.START_STAGE);
            for (MentorRank rank : new MentorRank[] {MentorRank.AVANZADO, MentorRank.MAESTRO}) {
                NeteroStory.call(p);
                if (!knownOf(cap, rank).isEmpty()) helper.fail("Netero abre " + rank + " sin que nadie responda por quien es " + type);
                visit(p, cap);
                Teacher close = Bonds.known(cap, MentorRank.values()[rank.ordinal() - 1]).findFirst().orElseThrow();
                cap.addMentorLoyalty(close.id, Bonds.Level.DISCIPULO.need());
                NeteroStory.call(p);
                List<Teacher> now = knownOf(cap, rank);
                if (now.size() != 1 || now.get(0).gate == Teacher.Gate.BOSS) helper.fail("Netero presenta en " + rank + " a " + now + " a quien es " + type);
                if (type.hexDistance(now.get(0).type()) > Bonds.reach(type) + 1) helper.fail(now + " no le sirve de nada a quien es " + type);
            }
            leave(p);
        }
        helper.succeed();
    }

    /** Netero no se queda sin gente mientras la haya: cada persona que le tiene confianza vale un número, y uno solo. Así se conoce a todos. */
    @GameTest(template = FLOOR)
    public static void nobodyIsLeftWithoutAWay(GameTestHelper helper) {
        for (NenType type : NenType.hexagon()) {
            ServerPlayer p = player(helper, type, 30);
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setHunterRank(HunterRank.STAR_3);
            cap.setStoryStage(UnderworldStory.START_STAGE);
            Bonds.meet(p, cap, Objects.requireNonNull(Bonds.next(cap, MentorRank.PRINCIPIANTE)));
            while (Bonds.strangers(cap).findAny().isPresent()) {
                long before = Bonds.strangers(cap).count();
                NeteroStory.call(p);
                if (Bonds.strangers(cap).count() != before) helper.fail("Netero da números sin que nadie responda por quien es " + type);
                Teacher close = java.util.Arrays.stream(Teacher.values()).filter(t -> Bonds.knows(cap, t) && !Bonds.is(cap, t, Bonds.Level.DISCIPULO)).findFirst().orElse(null);
                if (close == null) helper.fail("A quien es " + type + " le faltan " + Bonds.strangers(cap).toList() + " y no tiene con quién ganárselos");
                cap.addMentorLoyalty(close.id, Bonds.Level.DISCIPULO.need());
                NeteroStory.call(p);
                if (Bonds.strangers(cap).count() != before - 1) helper.fail("Con la confianza de " + close + ", Netero no habla de nadie a quien es " + type + ": faltan " + Bonds.strangers(cap).toList());
                visit(p, cap);
            }
            leave(p);
        }
        // Y quien ya ha hablado de los suyos habla de alguien de su rango.
        ServerPlayer p = player(helper, NenType.TRANSMUTER, 30);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setHunterRank(HunterRank.STAR_3);
        for (Teacher own : Tells.of(Teacher.SILVA)) Meetings.hear(p, cap, own, "gon");
        Bonds.meet(p, cap, Teacher.SILVA);
        Bonds.add(p, cap, Teacher.SILVA, Bonds.Level.ALUMNO.need());
        if (knownOf(cap, MentorRank.MAESTRO).size() != 3) helper.fail("Silva habla de " + cap.meet().heard());
        NenCapability loaded = new NenCapability();
        cap.bonds().vouch(Teacher.SILVA);
        loaded.deserializeNBT(helper.getLevel().registryAccess(), ((NenCapability) cap).serializeNBT(helper.getLevel().registryAccess()));
        if (!loaded.bonds().hasVouched(Teacher.SILVA)) helper.fail("Al volver a entrar, Netero cuenta dos veces a la misma persona");
        leave(p);
        helper.succeed();
    }

    /** La única técnica que no enseña alguien de su tipo: las Ramas son de Conjurador y van con Virsical, que es del tipo de al lado. Así están en su ficha. */
    private static final String NEXT_DOOR = "branches";

    /** Todo Hatsu lo enseña alguien de su tipo, y nadie más. Los del cuerpo no: el de nacimiento viene solo y el otro lo dan en su aldea. Los que esperan sitio, nadie. */
    @GameTest(template = FLOOR)
    public static void everyHatsuCanBeLearned(GameTestHelper helper) {
        for (HatsuTechnique t : HatsuRegistry.all()) {
            if (t instanceof BirthHatsu) continue;
            HatsuUmbrellas.Umbrella u = HatsuUmbrellas.forTechnique(t.id());
            if (HatsuSheets.isWaiting(t.id())) {
                if (u != null) helper.fail(t.id() + " espera sitio y ya lo enseña " + u.mentorId());
                continue;
            }
            if (u == null) helper.fail("Nadie enseña " + t.id());
            else if (t.id().equals(NEXT_DOOR) ? u.type().hexDistance(t.type()) != 1 : u.type() != t.type()) helper.fail(t.id() + " es de " + t.type() + " y lo enseña " + u.mentorId() + ", que es de " + u.type());
            if (HatsuUmbrellas.all().stream().filter(each -> each.nodes().stream().anyMatch(n -> n.techniqueId().equals(t.id()))).count() > 1) helper.fail(t.id() + " lo enseñan dos");
        }
        helper.succeed();
    }

    /** El Hatsu de su aldea se pone en la barra como los demás, pero no hace las veces del primero de un instructor ni cambia cuál toca después. */
    @GameTest(template = FLOOR)
    public static void theVillageHatsuIsNotALesson(GameTestHelper helper) {
        ServerPlayer p = player(helper, NenType.TRANSMUTER, 30);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setHunterRank(HunterRank.STAR_2);
        NextTechnique before = NextTechnique.of(cap);
        Births.teach(p);
        if (Loadout.slot(cap, Births.villageOf(cap.race().race()).id()) != 0) helper.fail("No se pone en la barra: " + cap.getEquippedHatsus());
        if (!FirstStep.ready(cap).isEmpty() || FirstStep.Stage.of(cap) != FirstStep.Stage.CALL) helper.fail("Cuenta como su primer Hatsu: " + FirstStep.Stage.of(cap));
        if (!Objects.equals(before, NextTechnique.of(cap))) helper.fail("Tocaba " + before + " y ahora " + NextTechnique.of(cap));
        for (NenType type : NenType.hexagon()) { // los de otras razas suenan a algún tipo: tampoco se ofrecen
            cap.setNenType(type);
            if (UnderworldStory.veinHatsus(cap).stream().anyMatch(BirthHatsu.class::isInstance)) helper.fail("La Vena ofrece uno del cuerpo a quien es " + type);
        }
        leave(p);
        helper.succeed();
    }

    /**
     * Ocho instructores tienen una cuarta técnica, que es lo que más cuesta de su rama: ni en el Árbol ni en su pantalla cabe una quinta. Los doce que llegaron después enseñan de una
     * a tres, menos Nobunaga, que no enseña ningún Hatsu.
     */
    @GameTest(template = FLOOR)
    public static void eightTeachersHaveAFourth(GameTestHelper helper) {
        List<String> fourths = new ArrayList<>();
        for (Teacher t : Teacher.values()) {
            List<HatsuUmbrellas.Node> nodes = t.umbrella().nodes();
            boolean late = t.ordinal() > Teacher.GING.ordinal();
            if (t == Teacher.NOBUNAGA ? !nodes.isEmpty() : nodes.size() < (late ? 1 : 3) || nodes.size() > (late ? 3 : 4)) helper.fail(t + " enseña " + nodes.size());
            for (HatsuUmbrellas.Node n : nodes) {
                if (HatsuUmbrellas.isRare(n.techniqueId()) != (nodes.indexOf(n) == 3)) helper.fail("La Vena se equivoca con " + n.techniqueId());
                if (nodes.indexOf(n) == 3) fourths.add(n.techniqueId());
            }
        }
        if (fourths.size() != 8) helper.fail("Las cuartas son " + fourths);

        ServerPlayer p = player(helper, NenType.TRANSMUTER, 30);
        INenCapability cap = NenCapabilityProvider.get(p);
        HatsuUmbrellas.Umbrella u = Teacher.KILLUA.umbrella();
        HatsuUmbrellas.Node last = u.nodes().getLast();
        cap.setHatsuTreeUnlocked(true);
        cap.addCompletedTrust(Teacher.KILLUA.id);
        Learning.open(p, cap, Teacher.KILLUA);
        int uses = NenConfig.COMMON.branchUses.get() * 3, bond = NenConfig.COMMON.branchBond.get() * 3;
        for (int i = 1; i < uses; i++) cap.incrementAbilityUsage(u.rootTechniqueId());
        Bonds.add(p, cap, Teacher.KILLUA, bond);
        cap.setMaxAura(Math.max(cap.getMaxAura(), Objects.requireNonNull(HatsuRegistry.get(last.techniqueId())).trainingCost()));
        cap.setCurrentAura(cap.getMaxAura());
        Learning.learn(p, u.id(), last.techniqueId());
        if (cap.hasLearnedHatsu(last.techniqueId())) helper.fail("La cuarta de Killua se aprende con " + (uses - 1) + " usos");
        cap.incrementAbilityUsage(u.rootTechniqueId());
        Learning.learn(p, u.id(), last.techniqueId());
        if (!cap.hasLearnedHatsu(last.techniqueId())) helper.fail("La cuarta de Killua no se aprende: " + Learning.needs(p, cap, u, last));
        leave(p);
        helper.succeed();
    }

    /** Haciéndole caso siempre a «Tu próxima técnica» se pasa de no conocer a nadie a saberlo todo, y la lista de misiones la cuenta en cada paso. */
    @GameTest(template = FLOOR)
    public static void theNextTechniqueLeadsToAll(GameTestHelper helper) {
        ServerPlayer p = player(helper, NenType.TRANSMUTER, 100);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setHunterRank(HunterRank.STAR_3);
        cap.setHatsuTreeUnlocked(true);
        cap.setStoryStage(UnderworldStory.START_STAGE); // como quien acaba de renacer
        cap.setStoryChapter(UnderworldChapter.ENCARGO.id());
        p.getInventory().add(new ItemStack(ModItems.SILVA_CARD.get()));
        NextTechnique first = NextTechnique.of(cap);
        if (first == null || first.stage() != NextTechnique.Stage.CALL) helper.fail("Sin conocer a nadie, lo primero es " + first);
        follow(helper, p, cap);
        for (Teacher t : Teacher.values()) if (t.gate == Teacher.Gate.BOSS) cap.markBossDefeated(t.id);
        follow(helper, p, cap);
        for (HatsuTechnique t : HatsuRegistry.all()) if (!(t instanceof BirthHatsu) && !HatsuSheets.isWaiting(t.id()) && !cap.hasLearnedHatsu(t.id())) helper.fail("Haciendo caso a la misión no se llega a " + t.id());
        leave(p);
        helper.succeed();
    }

    /** Hace lo que pide la misión hasta que no pide nada. */
    private static void follow(GameTestHelper helper, ServerPlayer p, INenCapability cap) {
        for (int i = 0; i < 300; i++) {
            NextTechnique now = NextTechnique.of(cap);
            // De quien le han hablado va en su propia misión; lo demás, en «Tu próxima técnica».
            MissionLog.Kind where = now != null && now.stage() == NextTechnique.Stage.MEET ? MissionLog.Kind.MEET : MissionLog.Kind.TECHNIQUE;
            MissionLog.Entry told = MissionLog.of(cap, MissionLog.Live.NONE).stream().filter(e -> e.kind() == where && (where != MissionLog.Kind.MEET || e.who().equals(now.teacher().id))).findFirst().orElse(null);
            if ((now == null) != (told == null)) helper.fail("La lista dice " + told + " y toca " + now);
            if (now == null) return;
            if (told.have() > told.need()) helper.fail("Va por " + told.amount() + " en " + now);
            switch (now.stage()) {
                case CALL -> NeteroStory.call(p);
                case MEET -> Bonds.meet(p, cap, now.teacher());
                case BOND -> Bonds.add(p, cap, now.teacher(), Bonds.Level.DISCIPULO.need() - Bonds.points(cap, now.teacher()));
                case OPEN -> {
                    cap.addCompletedTrust(now.teacher().id);
                    Learning.open(p, cap, now.teacher());
                }
                case LEARN -> {
                    for (int k = cap.getAbilityUsage(now.node().parentTechniqueId()); k < Learning.uses(now.node()); k++) cap.incrementAbilityUsage(now.node().parentTechniqueId());
                    Bonds.add(p, cap, now.teacher(), Math.max(0, Learning.bond(now.node()) - Bonds.points(cap, now.teacher())));
                    p.getInventory().add(new ItemStack(ModItems.NEN_GEM.get(), 3));
                    p.getInventory().add(new ItemStack(ModItems.STAR_FRAGMENT.get()));
                    cap.setMaxAura(Math.max(cap.getMaxAura(), now.technique().trainingCost()));
                    cap.setCurrentAura(cap.getMaxAura());
                    Learning.learn(p, now.branch().id(), now.node().techniqueId());
                }
            }
            if (now.equals(NextTechnique.of(cap)) && now.stage() != NextTechnique.Stage.CALL) helper.fail("Se hace lo que pide y sigue pidiendo lo mismo: " + now);
        }
        helper.fail("La misión da vueltas: " + NextTechnique.of(cap));
    }

    /** Solo una lección pide una técnica, y lo dice antes de empezar. */
    @GameTest(template = FLOOR)
    public static void lessonsSayWhatTheyAskFor(GameTestHelper helper) {
        ServerPlayer p = player(helper, NenType.TRANSMUTER, SkillTree.GYO.getRequiredLevel() - 1);
        INenCapability cap = NenCapabilityProvider.get(p);
        for (LessonKind kind : LessonKind.values()) if (kind.isWithin(cap) != (kind != LessonKind.OCULTO)) helper.fail("Sin Gyo, " + kind + (kind.isWithin(cap) ? "" : " no") + " se puede hacer");
        cap.setHunterXP(NenProgression.xpForLevel(SkillTree.GYO.getRequiredLevel()));
        NenProgression.recalculate(cap);
        if (!LessonKind.OCULTO.isWithin(cap)) helper.fail("Con Gyo sigue apagada");
        leave(p);
        helper.succeed();
    }

    /** La Vena deja elegir entre las cuartas de los instructores; a quien no le queda ninguno, le da otro. Lo elegido acaba en la barra, y solo se cobra una vez. */
    @GameTest(template = FLOOR)
    public static void theVeinLetsYouChoose(GameTestHelper helper) {
        ServerPlayer p = player(helper, NenType.CONJURER, 30);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setHunterRank(HunterRank.STAR_2);
        if (UnderworldStory.veinHatsus(cap).size() != 1) helper.fail("A un Conjurador le ofrece " + UnderworldStory.veinHatsus(cap).size());
        cap.setNenType(NenType.TRANSMUTER);
        List<HatsuTechnique> all = UnderworldStory.veinHatsus(cap);
        if (all.size() != 3) helper.fail("A un Transmutador le ofrece " + all.stream().map(HatsuTechnique::id).toList());

        cap.setStoryStage(UnderworldStory.START_STAGE);
        cap.setStoryChapter(UnderworldChapter.TALLER.id());
        cap.setStoryProgress(1); // como quien cerró la pantalla sin elegir
        UnderworldStory.call(p);
        pick(helper, p, "underworld.myhunterxh.vena.hatsu");
        if (cap.getStoryProgress() != 1) helper.fail("Mirar los Hatsus ya gasta el premio");
        HatsuTechnique wanted = all.getLast();
        pick(helper, p, wanted.nameKey());
        if (!cap.hasLearnedHatsu(wanted.id()) || Loadout.slot(cap, wanted.id()) != 0) helper.fail("Elige " + wanted.id() + " y se queda con " + cap.getLearnedHatsu() + " y " + cap.getEquippedHatsus());
        if (cap.getLearnedHatsu().size() != 1 || cap.getStoryProgress() != 0) helper.fail("El premio se puede cobrar otra vez");
        leave(p);
        helper.succeed();
    }

    /** Contesta a la última pregunta con la opción que lleve ese texto. */
    private static void pick(GameTestHelper helper, ServerPlayer p, String key) {
        OpenStoryChoicePacket asked = MissionTests.sent(p, OpenStoryChoicePacket.class).getLast();
        for (int i = 0; i < asked.labels().size(); i++) {
            if (!names(asked.labels().get(i), key)) continue;
            StoryChoices.answer(p, asked.ticket(), i);
            return;
        }
        helper.fail("No está la opción " + key + " entre " + asked.labels().stream().map(Component::getString).toList());
    }

    private static boolean names(Component c, String key) {
        return c.getContents() instanceof TranslatableContents t && t.getKey().equals(key) || c.getSiblings().stream().anyMatch(s -> names(s, key));
    }

    /** Lo que se aprende va solo a la primera ranura libre; con las ocho llenas no echa a nadie, y a quien lo quitó no se le vuelve a poner. */
    @GameTest(template = FLOOR)
    public static void whatYouLearnGoesOnTheBar(GameTestHelper helper) {
        ServerPlayer p = player(helper, NenType.EMITTER, 30);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setEquippedHatsus(List.of("", "nen_ball"));
        Loadout.learn(cap, "nen_wave");
        Loadout.learn(cap, "nen_volley");
        if (Loadout.slot(cap, "nen_wave") != 0 || Loadout.slot(cap, "nen_ball") != 1 || Loadout.slot(cap, "nen_volley") != 2) helper.fail("La barra queda " + cap.getEquippedHatsus());
        cap.setEquippedHatsus(List.of());
        Loadout.learn(cap, "nen_wave");
        if (Loadout.slot(cap, "nen_wave") >= 0) helper.fail("Se vuelve a poner el que se quitó a mano");
        List<String> full = List.of("a", "b", "c", "d", "e", "f", "g", "h");
        cap.setEquippedHatsus(full);
        Loadout.learn(cap, "medical_nen");
        if (!cap.hasLearnedHatsu("medical_nen") || !cap.getEquippedHatsus().equals(full)) helper.fail("Con la barra llena queda " + cap.getEquippedHatsus());
        leave(p);
        helper.succeed();
    }

    /** El vínculo sube una vez al día por cada cosa, presenta colegas, y se guarda. */
    @GameTest(template = FLOOR)
    public static void bondsGrowSlowly(GameTestHelper helper) {
        ServerPlayer p = player(helper, NenType.TRANSMUTER, 10);
        INenCapability cap = NenCapabilityProvider.get(p);
        Bonds.meet(p, cap, Teacher.KILLUA);
        ItemStack cookies = new ItemStack(Items.COOKIE, 5);
        if (!Bonds.gift(p, cap, Teacher.KILLUA, cookies) || cookies.getCount() != 4) helper.fail("Killua no acepta galletas");
        int once = Bonds.points(cap, Teacher.KILLUA);
        if (once != NenConfig.COMMON.bondFavourite.get()) helper.fail("Su regalo favorito da " + once);
        Bonds.gift(p, cap, Teacher.KILLUA, cookies);
        if (Bonds.points(cap, Teacher.KILLUA) != once || cookies.getCount() != 4) helper.fail("Se le puede atiborrar a galletas");
        if (Bonds.giftValue(Teacher.KILLUA, new ItemStack(Items.DIRT)) != 0) helper.fail("La tierra vale como regalo");
        if (Bonds.giftValue(Teacher.KILLUA, new ItemStack(Items.NETHERITE_INGOT)) <= Bonds.giftValue(Teacher.KILLUA, new ItemStack(Items.GOLD_INGOT))) {
            helper.fail("La netherita vale lo mismo que el oro");
        }

        int xp = cap.getHunterXP();
        for (int i = 0; i < 3; i++) Bonds.lessonDone(p, Teacher.values()[i], 3);
        int gained = cap.getHunterXP() - xp, level = NenProgression.xpForLevel(11) - NenProgression.xpForLevel(10);
        if (gained <= 0 || gained > level / 4) helper.fail("Tres lecciones de oro dan " + gained + " de los " + level + " que pide el nivel");
        if (!Bonds.passed(cap, Teacher.KILLUA)) helper.fail("Una lección no basta para la prueba de Killua");
        if (knownOf(cap, MentorRank.PRINCIPIANTE).size() < 4) helper.fail("Con más trato no habla de nadie");

        var registries = helper.getLevel().registryAccess();
        NenCapability loaded = new NenCapability();
        loaded.deserializeNBT(registries, ((NenCapability) cap).serializeNBT(registries));
        if (Bonds.points(loaded, Teacher.KILLUA) != Bonds.points(cap, Teacher.KILLUA) || loaded.bonds().lessons(Teacher.KILLUA) != 1
                || !loaded.bonds().done(Teacher.KILLUA, BondState.Daily.GIFT, Bonds.today(p))) helper.fail("El vínculo no se guarda");

        cap.addMentorLoyalty("killua", 1000);
        String root = Teacher.KILLUA.umbrella().rootTechniqueId();
        if (Bonds.costMult(cap, root) >= 1 || Bonds.cooldownMult(cap, root) >= 1) helper.fail("El vínculo al máximo no sirve de nada");
        if (Bonds.costMult(cap, Teacher.GON.umbrella().rootTechniqueId()) < 1) helper.fail("El vínculo con Killua abarata lo de Gon");
        leave(p);
        helper.succeed();
    }

    /** Una rama pide todo lo que enseña su lista, y no se puede saltar nada mandando el paquete a mano. */
    @GameTest(template = FLOOR)
    public static void branchesAskForEverything(GameTestHelper helper) {
        ServerPlayer p = player(helper, NenType.ENHANCER, 30);
        INenCapability cap = NenCapabilityProvider.get(p);
        HatsuUmbrellas.Umbrella u = Teacher.GON.umbrella();
        HatsuUmbrellas.Node next = u.nodes().stream().filter(n -> n.depth() == 1).findFirst().orElseThrow();
        HatsuTechnique tech = Objects.requireNonNull(HatsuRegistry.get(next.techniqueId()));

        Learning.open(p, cap, Teacher.GON);
        Learning.learn(p, u.id(), u.rootTechniqueId());
        if (!cap.getLearnedHatsu().isEmpty()) helper.fail("Gon abre su rama sin prueba");
        Bonds.lessonDone(p, Teacher.GON, 1);
        Learning.open(p, cap, Teacher.GON);
        if (!cap.hasLearnedHatsu(u.rootTechniqueId())) helper.fail("Gon no enseña su primera técnica tras la prueba");

        List<Runnable> steps = List.of(
                () -> cap.setHatsuTreeUnlocked(true),
                () -> cap.setHunterRank(tech.rank().getMinHunterRank()),
                () -> { for (int i = 0; i < NenConfig.COMMON.branchUses.get(); i++) cap.incrementAbilityUsage(u.rootTechniqueId()); },
                () -> cap.addMentorLoyalty("gon", NenConfig.COMMON.branchBond.get()),
                () -> {
                    p.getInventory().add(new ItemStack(ModItems.NEN_GEM.get(), 8));
                    p.getInventory().add(new ItemStack(ModItems.STAR_FRAGMENT.get(), 4));
                },
                () -> {
                    cap.setMaxAura(Math.max(cap.getMaxAura(), tech.trainingCost()));
                    cap.setCurrentAura(cap.getMaxAura());
                });
        cap.setCurrentAura(0);
        for (int i = 0; i < steps.size(); i++) {
            Learning.learn(p, u.id(), next.techniqueId());
            if (cap.hasLearnedHatsu(next.techniqueId())) helper.fail("La rama de Gon se aprende faltando el requisito " + i);
            steps.get(i).run();
        }
        Learning.learn(p, u.id(), next.techniqueId());
        if (!cap.hasLearnedHatsu(next.techniqueId())) {
            helper.fail("La rama de Gon no se aprende con todo: " + Learning.needs(p, cap, u, next).stream().filter(n -> !n.met()).toList());
        }
        leave(p);
        helper.succeed();
    }

    /** Todo lo que dicen los instructores está escrito en los dos idiomas. */
    @GameTest(template = FLOOR)
    public static void teachersHaveTheirWords(GameTestHelper helper) {
        for (String lang : List.of("es_es", "en_us")) {
            JsonObject texts;
            try (var in = MentorTests.class.getResourceAsStream("/assets/myhunterxh/lang/" + lang + ".json")) {
                texts = JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(in), StandardCharsets.UTF_8)).getAsJsonObject();
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
            List<String> keys = new ArrayList<>();
            for (Teacher t : Teacher.values()) {
                keys.add("mentor.myhunterxh.where." + t.id);
                keys.add("mentor.myhunterxh.say.here." + t.id);
                keys.add("entity.myhunterxh." + t.id);
            }
            for (LessonKind kind : LessonKind.values()) {
                keys.add("lesson.myhunterxh." + kind.id);
                keys.add("lesson.myhunterxh." + kind.id + ".how");
            }
            for (Contact c : Contact.values()) keys.add("phone.myhunterxh.contact." + c.id);
            for (Bonds.Level l : Bonds.Level.values()) {
                String bond = "mentor.myhunterxh.bond." + l.name().toLowerCase(java.util.Locale.ROOT);
                keys.addAll(l == Bonds.Level.DESCONOCIDO ? List.of(bond) : List.of(bond, bond + ".perk", bond + ".gain"));
            }
            keys.addAll(List.of("lesson.myhunterxh.no_skill", "screen.myhunterxh.mentor.lesson.locked", "screen.myhunterxh.mentor.bond_gain", "screen.myhunterxh.mentor.technique",
                    "screen.myhunterxh.tree.closed", "screen.myhunterxh.tree.look", "screen.myhunterxh.tree.need.uses.tip", "screen.myhunterxh.tree.need.sum", "screen.myhunterxh.tree.need.sum.item",
                    "screen.myhunterxh.tree.need.sum.root", "screen.myhunterxh.phone.contact.teaches", "screen.myhunterxh.phone.contact.asks", "screen.myhunterxh.hatsu_loadout.uses"));
            for (String key : keys) if (!texts.has(key)) helper.fail("Falta " + key + " en " + lang);
        }
        helper.succeed();
    }

    // ── En el mundo ───────────────────────────────────────────────────────────

    private static final double RUN = 0.27;

    /** Un llano de piedra en el aire, lejos del resto de pruebas, con un jugador que tarda lo que una persona. */
    private static final class Yard {
        final GameTestHelper helper;
        final ServerPlayer p;
        final INenCapability cap;
        final ServerLevel level;
        final Vec3 middle;
        final List<String> wrong = new ArrayList<>();
        NenMentor teacher;
        Vec3 push = Vec3.ZERO, seen = Vec3.ZERO;
        int clock, since, before;
        StanceLesson.Order last;

        Yard(GameTestHelper helper, ServerPlayer p) {
            this.helper = helper;
            this.p = p;
            this.cap = NenCapabilityProvider.get(p);
            this.level = helper.getLevel();
            BlockPos c = helper.absolutePos(new BlockPos(3, 40, 3));
            this.middle = Vec3.atBottomCenterOf(c);
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) level.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, true);
            for (BlockPos pos : BlockPos.betweenClosed(c.offset(-22, -1, -22), c.offset(22, -1, 22))) level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
            place(middle.add(0, 0, 4));
        }

        void free() {
            BlockPos c = BlockPos.containing(middle);
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) level.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, false);
            leave(p);
        }

        void check(boolean ok, String text) { if (!ok) wrong.add(text); }

        void place(Vec3 at) { p.setPos(at.x, middle.y, at.z); }

        void walk(Vec3 to, double speed) {
            Vec3 go = to.subtract(p.position()).multiply(1, 0, 1);
            place(p.position().add(go.length() <= speed ? go : go.normalize().scale(speed)));
        }

        void look(Vec3 at, double turn) {
            Vec3 go = at.subtract(p.getEyePosition());
            float yaw = (float) Math.toDegrees(Math.atan2(go.z, go.x)) - 90, pitch = (float) -Math.toDegrees(Math.atan2(go.y, go.horizontalDistance()));
            p.setYRot((float) net.minecraft.util.Mth.approachDegrees(p.getYRot(), yaw, (float) turn));
            p.setXRot((float) net.minecraft.util.Mth.approach(p.getXRot(), pitch, (float) turn));
            p.setYHeadRot(p.getYRot());
        }

        void summon(Teacher t) {
            if (teacher != null) teacher.discard();
            teacher = Objects.requireNonNull(t.entity().create(level));
            teacher.moveTo(middle.x, middle.y, middle.z, 0, 0);
            teacher.setPersistenceRequired();
            level.addFreshEntity(teacher);
            place(middle.add(0, 0, 4));
            push = Vec3.ZERO;
            cap.setNenActivated(true);
            cap.setCurrentAura(cap.getMaxAura());
            p.setHealth(p.getMaxHealth());
        }

        void strike(NenMentor who, float damage) {
            who.invulnerableTime = 0;
            who.hurt(p.damageSources().playerAttack(p), damage);
        }

        void act(Action what) { MentorActionPacket.act(p, teacher, what); }

        /** Lo que haría alguien que entiende la lección, con sus reflejos y su velocidad. */
        void play(Lesson lesson, LessonKind kind) {
            double far = teacher.position().subtract(p.position()).horizontalDistance();
            switch (kind) {
                case GOLPES -> {
                    if (far > 2) walk(teacher.position(), RUN);
                    if (clock % 13 == 0 && far < 3.5) strike(teacher, 4);
                }
                case AGUANTE -> {
                    if (cap.getActiveTechnique() != NenTechnique.TEN) TenHandler.activate(p, cap); // quien aún no lo domina se queda sin él
                    walk(middle, 0.2);
                }
                case PILLA -> walk(teacher.position(), RUN);
                case OCULTO -> {
                    if (!Unseen.looks(p) && cap.getGyoCooldownTicks() <= 0) GyoHandler.activate(p, cap);
                    // La que ve más cerca y viene hacia él: se quita por el lado que le pilla más a mano. Sin ver nada, da vueltas.
                    VeiledLesson.Shot next = null;
                    for (VeiledLesson.Shot s : ((VeiledLesson) lesson).visible()) {
                        Vec3 to = p.position().subtract(s.at()).multiply(1, 0, 1);
                        if (to.length() < 6 && to.dot(s.way()) > 0 && (next == null || to.length() < p.position().subtract(next.at()).horizontalDistance())) next = s;
                    }
                    if (next != null) {
                        Vec3 side = new Vec3(-next.way().z, 0, next.way().x).normalize();
                        double off = p.position().subtract(next.at()).dot(side);
                        if (Math.abs(off) < 1.6) walk(p.position().add(side.scale(off >= 0 ? 2 : -2)), RUN);
                    } else if (!Unseen.looks(p)) {
                        double turn = clock * 0.05;
                        walk(middle.add(Math.cos(turn) * 3, 0, Math.sin(turn) * 3), RUN);
                    }
                }
                case POSTURAS -> {
                    StanceLesson.Order asked = ((StanceLesson) lesson).asking();
                    since = asked != last ? 0 : since + 1;
                    last = asked;
                    if (asked == null || since % 13 != 12 || asked.isHeld(cap)) return;
                    if (asked.stance() == null) AuraActivation.toggle(p, cap);
                    else switch (asked.stance()) {
                        case TEN -> TenHandler.activate(p, cap);
                        case REN -> RenHandler.activate(p, cap);
                        case ZETSU -> ZetsuHandler.activate(p, cap);
                        default -> Stances.enter(p, cap, NenTechnique.valueOf(asked.stance().name()));
                    }
                }
                case DESCARGA -> { if (((FocusLesson) lesson).mark() != null) look(((FocusLesson) lesson).mark(), 9); }
                case SOMBRAS -> {
                    since = teacher.position().distanceTo(seen) > 1 ? 0 : since + 1;
                    seen = teacher.position();
                    if (since < 34) return; // lo ve brillar y reacciona
                    if (far > 2.5) walk(teacher.position(), RUN);
                    else strike(teacher, 4);
                }
            }
        }

        /** El empujón que le ha dado el servidor, que en el juego mueve el cliente. */
        void shoved() {
            Vec3 given = p.getDeltaMovement().multiply(1, 0, 1); // la marca de golpe ya se ha borrado al mandarla
            if (given.lengthSqr() > 0.01) push = given;
            p.setDeltaMovement(Vec3.ZERO);
            if (push.lengthSqr() < 1e-4) return;
            place(p.position().add(push));
            push = push.scale(0.546);
        }
    }

    private static BooleanSupplier once(Runnable action) {
        return () -> { action.run(); return true; };
    }

    private static BooleanSupplier wait(int n) {
        int[] left = {n};
        return () -> left[0]-- <= 0;
    }

    private static BooleanSupplier until(Yard y, String what, int most, BooleanSupplier done) {
        int[] left = {most};
        return () -> {
            boolean ok = done.getAsBoolean();
            if (!ok && left[0]-- > 0) return false;
            y.check(ok, what);
            return true;
        };
    }

    /** Las lecciones quieto y jugadas, los golpes de más, un duelo y una visita. */
    @GameTest(template = FLOOR, batch = "instructores", timeoutTicks = 20_000)
    public static void lessonsAndVisits(GameTestHelper helper) {
        Yard y = new Yard(helper, player(helper, NenType.ENHANCER, 30));
        y.cap.setHunterRank(HunterRank.STAR_3);
        List<BooleanSupplier> steps = new ArrayList<>();
        steps.add(wait(60)); // que el terreno empiece a moverse
        for (LessonKind kind : LessonKind.values()) {
            Teacher t = java.util.Arrays.stream(Teacher.values()).filter(o -> o.lesson == kind && o.gate != Teacher.Gate.BOSS).findFirst().orElseThrow();
            steps.add(once(() -> Bonds.meet(y.p, y.cap, t))); // sin conocerse no hay lección
            for (boolean plays : new boolean[] {false, true}) {
                int[] score = {0};
                lesson(y, steps, t, plays, score);
                steps.add(once(() -> {
                    int bond = Bonds.points(y.cap, t) - y.before;
                    MyHunterXH.LOGGER.info("LECCION {} {} | puntos {} de {}, {} y {} | vínculo +{}", kind, plays ? "jugada" : "quieto", score[0],
                            kind.marks()[0].get(), kind.marks()[1].get(), kind.marks()[2].get(), bond);
                    if (plays) y.check(score[0] >= kind.marks()[1].get(), kind + ": jugándola bien solo da " + score[0]);
                    else y.check(score[0] < kind.marks()[0].get() && bond == 0, kind + ": se aprueba sin hacer nada, con " + score[0]);
                    y.check(!y.teacher.isBusy(), kind + ": su instructor se queda ocupado");
                    int practised = java.util.Arrays.stream(Mastery.values()).mapToInt(y.cap.mastery()::uses).sum();
                    if (kind == LessonKind.POSTURAS) y.check(practised == (plays ? NenConfig.COMMON.craftEach.get() : 0), "La lección de posturas " + (plays ? "jugada" : "sin hacer nada") + " cuenta " + practised + " usos");
                    for (Mastery m : Mastery.values()) y.cap.mastery().set(m, 0);
                }));
            }
        }

        // Pegarle: avisa, se enfada y acaba con la rodilla en el suelo, pero ni se muere ni da experiencia.
        int[] xp = {0};
        steps.add(once(() -> {
            y.summon(Teacher.LEORIO);
            xp[0] = y.cap.getHunterXP();
        }));
        steps.add(wait(5));
        steps.add(once(() -> {
            float health = y.teacher.getHealth();
            y.strike(y.teacher, 5);
            y.check(y.teacher.getHealth() == health && !y.teacher.isBusy(), "Un golpe suelto ya cuenta como pelea");
        }));
        steps.add(wait(15));
        steps.add(once(() -> {
            y.strike(y.teacher, 5);
            y.check(y.teacher.isMentorHostile(), "Pegarle dos veces no le importa");
            y.strike(y.teacher, 100_000);
        }));
        steps.add(wait(10));
        steps.add(once(() -> {
            y.check(y.teacher.isAlive() && !y.teacher.isMentorHostile() && y.teacher.isBusy(), "Al caer no hinca la rodilla");
            y.strike(y.teacher, 100_000);
            y.check(y.teacher.isAlive(), "Se le remata con la rodilla en el suelo");
        }));
        steps.add(wait(120));
        steps.add(once(() -> {
            y.check(!y.teacher.isBusy(), "No se levanta");
            y.check(y.cap.getHunterXP() - xp[0] < NenProgression.xpForLevel(31) - NenProgression.xpForLevel(30), "Pegarle da " + (y.cap.getHunterXP() - xp[0]) + " XP");

            y.summon(Teacher.HISOKA);
            y.cap.setSparCooldownTicks(0);
        }));

        // Un duelo ganado es la prueba de Hisoka.
        steps.add(wait(5));
        steps.add(once(() -> {
            y.act(Action.OPEN);
            y.check(!y.cap.hasUnlockedUmbrella(Teacher.HISOKA.umbrella().id()), "Hisoka abre su rama sin prueba");
            y.act(Action.DUEL);
            y.check(y.teacher.isBusy(), "El duelo no empieza");
            y.strike(y.teacher, 100_000);
        }));
        steps.add(until(y, "El duelo no acaba", 60, () -> Bonds.passed(y.cap, Teacher.HISOKA)));
        steps.add(until(y, "No se levanta tras el duelo", 100, () -> !y.teacher.isBusy()));
        steps.add(once(() -> {
            y.check(y.p.getInventory().contains(new ItemStack(ModItems.GACHA_TOKEN.get())), "La primera victoria del día no da ficha");
            y.act(Action.OPEN);
            y.check(y.cap.hasLearnedHatsu(Teacher.HISOKA.umbrella().rootTechniqueId()), "Hisoka no enseña tras perder el duelo");
            y.teacher.discard();
        }));

        // Llamar a alguien: viene andando desde donde no se le ve y se marcha solo.
        steps.add(until(y, "El combate no se acaba nunca", 1_200, () -> !CustomHatsuCast.isInCombat(y.cap)));
        int stay = NenConfig.COMMON.visitSeconds.get();
        steps.add(once(() -> {
            NenConfig.COMMON.visitSeconds.set(40);
            y.place(y.middle);
            y.p.setYRot(0);
            y.p.setXRot(0);
            y.check(Visits.call(y.p, Teacher.RAZOR) == null, "Viene Razor sin haberlo vencido");
            Bonds.meet(y.p, y.cap, Teacher.KILLUA);
            y.teacher = Visits.call(y.p, Teacher.KILLUA);
            y.check(y.teacher != null, "Killua no viene");
            if (y.teacher == null) return;
            y.check(y.teacher.distanceTo(y.p) > 10, "Killua aparece encima");
            y.check(y.teacher.getZ() < y.p.getZ() + 5, "Killua aparece delante de los ojos");
            y.check(Visits.call(y.p, Teacher.KILLUA) == null, "Vienen dos a la vez");
            y.check(!y.teacher.shouldBeSaved(), "La visita se guarda con el mundo");
        }));
        steps.add(until(y, "Killua no llega andando", 300, () -> y.teacher == null || y.teacher.distanceTo(y.p) < 4));
        steps.add(until(y, "Killua no se va", 1_400, () -> y.teacher == null || y.teacher.isRemoved()));
        steps.add(once(() -> y.check(Visits.guestOf(y.p) == null, "Killua se ha ido pero sigue de visita")));

        go(y, steps, () -> NenConfig.COMMON.visitSeconds.set(stay));
    }

    /** Los pasos de una lección, de llamar a su puerta a que acabe. En {@code score} queda lo que ha sacado. */
    private static void lesson(Yard y, List<BooleanSupplier> steps, Teacher t, boolean plays, int[] score) {
        steps.add(once(() -> y.summon(t)));
        steps.add(wait(5));
        steps.add(once(() -> {
            y.before = Bonds.points(y.cap, t);
            y.last = null;
            y.act(Action.LESSON);
            y.check(Lessons.of(y.p) != null, t + ": la lección no empieza");
        }));
        steps.add(until(y, t + ": la lección no acaba", 900, () -> {
            Lesson lesson = Lessons.of(y.p);
            if (lesson == null) return true;
            score[0] = lesson.score();
            y.shoved();
            if (plays && lesson.hasBegun()) y.play(lesson, t.lesson);
            return false;
        }));
    }

    private static void go(Yard y, List<BooleanSupplier> steps, Runnable after) {
        int[] step = {0};
        y.helper.onEachTick(() -> {
            y.clock++;
            if (step[0] < steps.size()) {
                if (steps.get(step[0]).getAsBoolean()) step[0]++;
                y.p.doTick(); // sin conexión real nadie le hace avanzar
                return;
            }
            after.run();
            y.free();
            if (!y.wrong.isEmpty()) y.helper.fail(String.join(" | ", y.wrong));
            y.helper.succeed();
        });
    }

    /**
     * Quien acaba de aprobar el Examen puede con la primera lección de los seis principiantes, con su nivel y las posturas que tiene de verdad, y sale de cada uno
     * con su primer Hatsu en la barra. Las Posturas, además, a cada nivel en el que se aprende una.
     */
    @GameTest(template = FLOOR, batch = "instructores_novato", timeoutTicks = 20_000)
    public static void newcomersPassTheirFirstLesson(GameTestHelper helper) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        p.setPos(helper.absoluteVec(new Vec3(3.5, 2, 3.5)));
        p.setGameMode(GameType.SURVIVAL);
        MockPlayers.ready(p);
        HunterExam.get().completeFinal(p);
        Yard y = new Yard(helper, p);
        List<BooleanSupplier> steps = new ArrayList<>();
        steps.add(wait(60));
        steps.add(once(() -> y.check(y.cap.getHunterLevel() == 1 && y.cap.getHunterRank() == HunterRank.HUNTER, "Se aprueba con nivel " + y.cap.getHunterLevel() + " y " + y.cap.getHunterRank())));
        for (Teacher t : Teacher.values()) {
            if (t.rank() != MentorRank.PRINCIPIANTE) continue;
            steps.add(once(() -> {
                y.cap.setNenType(t.type());
                Bonds.meet(y.p, y.cap, t); // como quien ya tenía su número de antes: le vale una lección
            }));
            novice(y, steps, t);
            steps.add(once(() -> {
                y.check(Bonds.passed(y.cap, t), "La prueba de " + t + " no se pasa recién salido del Examen");
                y.act(Action.OPEN);
                String first = t.umbrella().rootTechniqueId();
                y.check(y.cap.hasLearnedHatsu(first) && Loadout.slot(y.cap, first) >= 0, t + " no le deja " + first + " en la barra");
            }));
        }
        for (SkillTree at : List.of(SkillTree.TEN, SkillTree.REN, SkillTree.ZETSU)) {
            steps.add(once(() -> {
                y.cap.bonds().load(new CompoundTag()); // otro día
                y.cap.setHunterXP(NenProgression.xpForLevel(at.getRequiredLevel()));
                NenProgression.recalculate(y.cap);
            }));
            novice(y, steps, Teacher.KURAPIKA);
        }
        go(y, steps, () -> { });
    }

    private static void novice(Yard y, List<BooleanSupplier> steps, Teacher t) {
        int[] score = {0};
        lesson(y, steps, t, true, score);
        steps.add(once(() -> {
            LessonKind kind = t.lesson;
            MyHunterXH.LOGGER.info("LECCION {} novato, nivel {} con {} | puntos {} de {}, {} y {} | vínculo +{}", kind, y.cap.getHunterLevel(), t, score[0],
                    kind.marks()[0].get(), kind.marks()[1].get(), kind.marks()[2].get(), Bonds.points(y.cap, t) - y.before);
            y.check(score[0] >= kind.marks()[0].get(), t + ", a nivel " + y.cap.getHunterLevel() + ": jugando bien " + kind + " solo da " + score[0]);
        }));
    }
}
