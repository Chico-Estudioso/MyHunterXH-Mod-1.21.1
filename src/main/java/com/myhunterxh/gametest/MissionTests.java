package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.exam.HunterExam;
import com.myhunterxh.items.ExamSheetItem;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.network.OpenExamBriefPacket;
import com.myhunterxh.network.StoryStepPacket;
import com.myhunterxh.phone.GonStory;
import com.myhunterxh.story.ExamKit;
import com.myhunterxh.story.FirstStep;
import com.myhunterxh.story.StoryGuide;
import com.myhunterxh.story.underworld.UnderworldChapter;
import com.myhunterxh.story.underworld.UnderworldStory;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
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
import java.util.List;

/** Las misiones de quien empieza: qué toca en cada momento, la Solicitud del Examen, lo que se manda a la pantalla y si se va preparado. */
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

    private static <T extends CustomPacketPayload> List<T> sent(ServerPlayer p, Class<T> kind) {
        List<T> out = new ArrayList<>();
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
        helper.assertTrue(step.have(cap) < step.need(), step + " sale hecha y es la que toca");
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
        cap.learnHatsu("nen_ball");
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
        List<String> keys = new ArrayList<>(List.of("mission.myhunterxh.first.hatsu.teacher", "mission.myhunterxh.kit.ready", "exam.myhunterxh.fail"));
        for (FirstStep s : FirstStep.values()) keys.addAll(List.of("mission.myhunterxh.first." + s.id(), "mission.myhunterxh.first." + s.id() + ".text"));
        for (String kit : List.of("armor", "weapon", "shield", "food", "iron", "golden")) keys.addAll(List.of("mission.myhunterxh.kit." + kit, "mission.myhunterxh.kit." + kit + ".why"));
        for (String trial : List.of("quiz", "arena", "workshop", "netero")) keys.addAll(List.of("exam.myhunterxh." + trial, "exam.myhunterxh." + trial + ".text"));
        for (ExamKit.Verdict v : ExamKit.Verdict.values()) keys.add("exam.myhunterxh.verdict." + v.name().toLowerCase(java.util.Locale.ROOT));
        for (String lang : List.of("es_es", "en_us")) {
            try (var in = new InputStreamReader(MissionTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/lang/" + lang + ".json"), StandardCharsets.UTF_8)) {
                JsonObject all = JsonParser.parseReader(in).getAsJsonObject();
                List<String> missing = keys.stream().filter(k -> !all.has(k)).toList();
                helper.assertTrue(missing.isEmpty(), "Faltan en " + lang + ": " + missing);
            } catch (java.io.IOException e) {
                throw new IllegalStateException(e);
            }
        }
        helper.succeed();
    }
}
