package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.caldera.Folk;
import com.myhunterxh.caldera.Press;
import com.myhunterxh.caldera.Towns;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.company.BuildingKind;
import com.myhunterxh.company.Clan;
import com.myhunterxh.company.ClanActions;
import com.myhunterxh.company.ClanDebug;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.meet.Meeting;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.mentor.meet.RonobanErrand;
import com.myhunterxh.mentor.meet.VirsicalErrand;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.system.StarTrials;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.squad.Occupation;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.site.CalderaPlans;
import com.myhunterxh.worldgen.site.CalderaShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Comparator;
import java.util.List;

/** Las otras dos Calderas, enteras y en su sitio: la tomada se libera, la apagada se enciende por su orden, y las dos acaban como la encendida. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TownTests {

    private static final String FLOOR = "test_floor", BATCH = "towns";
    /** Todo el valle, en trozos de terreno. */
    private static final int WIDE = 4;

    private TownTests() {}

    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    /** Una de verdad, puesta donde le toca, con alguien delante de la fábrica. */
    static final class Visit {
        final GameTestHelper helper;
        final ServerLevel level;
        final Calderas.Spot spot;
        final ServerPlayer p;
        final int unlike;

        Visit(GameTestHelper helper, Calderas.Kind kind, int hunter) {
            this.helper = helper;
            level = helper.getLevel();
            spot = Calderas.spot(level, kind);
            BlockPos c = spot.center();
            check(helper, ServerSmokeTests.place(level, MyHunterXH.id(kind.id), c.getX(), c.getY(), c.getZ(), (CalderaShape.REACH >> 4) + 2), kind.id + " no se genera");
            hold(true);
            unlike = Towns.unlike(level, spot).size();
            p = HappeningTests.join(helper, hunter);
            cap().setExamCompleted(true);
            cap().stars().setEnrolled(true);
            Stances.enter(p, cap(), NenTechnique.ZETSU);
            stand(3, 1, 24);
            Towns.open(level, spot);
        }

        INenCapability cap() { return NenCapabilityProvider.get(p); }
        BlockPos at(int... xyz) { return spot.at(xyz[0], xyz[1], xyz[2]); }
        void stand(int... xyz) { p.setPos(Vec3.atBottomCenterOf(at(xyz))); }
        String state() { return String.valueOf(Towns.state(level, spot.kind())); }
        ChestBlockEntity coffer() { return (ChestBlockEntity) level.getBlockEntity(at(0, -9, 3)); }

        /** Se pone al lado y lo toca con la mano vacía. */
        void click(int... xyz) {
            stand(xyz[0], xyz[1], xyz[2] + 1);
            BlockPos pos = at(xyz);
            p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        }

        /** Va a ver a quien vive ahí. */
        void goes(Teacher who, int... xyz) {
            cap().setNenType(who.type());
            // Con las pruebas de estrella encendidas, la estrella se vuelve a contar en cuanto gana algo: hay que tenerlas pasadas.
            StarTrials.grant(cap(), HunterRank.STAR_3);
            NenProgression.recalculate(cap());
            cap().markBossDefeated("meruem");
            cap().unlockUmbrella(Teacher.GON.umbrella().id());
            cap().learnHatsu(Teacher.GON.umbrella().rootTechniqueId());
            BlockPos seat = at(xyz);
            Meetings.go(p, who, seat);
            check(helper, cap().meet().is(who) && seat.equals(cap().meet().spot()), "No sabe que " + who + " vive ahí: le espera en " + cap().meet().spot());
        }

        /** ¿Le ha enseñado ya lo suyo? */
        boolean knows(Teacher who) { return cap().hasLearnedHatsu(who.umbrella().rootTechniqueId()); }

        /** Por qué no le quiere enseñar, si es por algo. */
        String refusal(Teacher who) { return Bonds.refusal(p, cap(), who) instanceof Component why ? ": " + why.getString() : ""; }

        /** Le habla, si está ahí y no están hablando ya. */
        void talks(Teacher who) {
            Meeting it = Meetings.of(p);
            if (it != null && it.teacher == who && it.host() != null && !StoryDialogue.isPlaying(p) && p.distanceTo(it.host()) < 4) p.interactOn(it.host(), InteractionHand.MAIN_HAND);
        }

        /** Le habla hasta que le pide lo suyo, y ni una vez más: al acabar de hablar le contestaría otra cosa, y luego otra, sin dejar nunca de hablar. */
        void asks(Teacher who) { if (!cap().meet().isAsked()) talks(who); }

        void hold(boolean on) {
            for (int x = -WIDE; x <= WIDE; x++) for (int z = -WIDE; z <= WIDE; z++) level.setChunkForced((spot.center().getX() >> 4) + x, (spot.center().getZ() >> 4) + z, on);
        }

        /** Ya no se distingue de la encendida. */
        void likeTheLit() {
            List<String> left = Towns.unlike(level, spot);
            MyHunterXH.LOGGER.info("CALDERA {}: {} bloques distintos antes y {} después {}", spot.kind().id, unlike, left.size(), left.stream().limit(12).toList());
            check(helper, unlike > 100, "Recién hecha solo tiene " + unlike + " bloques distintos de la encendida");
            check(helper, left.isEmpty(), "Al arreglarla quedan " + left.size() + " bloques sin cambiar: " + left.stream().limit(8).toList());
        }

        void bye() {
            Towns.shut(level, spot.kind());
            hold(false);
            p.server.getPlayerList().remove(p);
        }
    }

    // ── La encendida ──────────────────────────────────────────────────────────

    /** Con todos en su sitio: la casa de Virsical está debajo de la puerta que barre Ronoban, y las virutas andan por la plaza. Cada uno enseña lo suyo. */
    @GameTest(template = FLOOR, batch = BATCH + "_lit", timeoutTicks = 6000)
    public static void theNeighboursAsk(GameTestHelper helper) {
        Visit v = new Visit(helper, Calderas.Kind.LIT, 40);
        helper.startSequence().thenWaitUntil(() -> {
            int[] here = Towns.headcount(Calderas.Kind.LIT);
            helper.assertTrue(here[1] > 0 && here[0] == here[1], "En la encendida hay " + here[0] + " de " + here[1]);
        }).thenExecute(() -> {
            List<NenMentor> all = v.level.getEntitiesOfClass(NenMentor.class, new AABB(v.spot.center()).inflate(70));
            check(helper, all.size() == 2 && all.stream().noneMatch(NenMentor::shouldBeSaved), "Hay " + all.size() + " instructores, o se guardan con el mundo");
            v.stand(-21, 1, 22);
            v.goes(Teacher.VIRSICAL, -21, 1, 19);
        }).thenWaitUntil(() -> {
            v.asks(Teacher.VIRSICAL);
            helper.assertTrue(v.cap().meet().isAsked() && !StoryDialogue.isPlaying(v.p), "Con Virsical no se habla" + v.refusal(Teacher.VIRSICAL));
        }).thenWaitUntil(() -> {
            if (Meetings.of(v.p) instanceof VirsicalErrand dig && !StoryDialogue.isPlaying(v.p)) {
                check(helper, dig.house().equals(Vec3.atBottomCenterOf(v.at(CalderaPlans.BURIED))), "La casa no está debajo de la puerta");
                HomeErrandTests.listen(v.p, dig);
            }
            helper.assertTrue(v.knows(Teacher.VIRSICAL), "Virsical no le enseña lo suyo");
        }).thenExecute(() -> {
            v.p.setShiftKeyDown(false);
            v.stand(-3, 1, 21);
            v.goes(Teacher.RONOBAN, -3, 1, 18);
        }).thenWaitUntil(() -> {
            v.asks(Teacher.RONOBAN);
            helper.assertTrue(v.cap().meet().isAsked() && !StoryDialogue.isPlaying(v.p), "Con Ronoban no se habla" + v.refusal(Teacher.RONOBAN));
        }).thenWaitUntil(() -> {
            if (Meetings.of(v.p) instanceof RonobanErrand sweep && !StoryDialogue.isPlaying(v.p)) {
                if (v.cap().meet().goal().equals("back")) {
                    v.stand(-3, 1, 21);
                    v.talks(Teacher.RONOBAN);
                } else HomeErrandTests.gather(v.p, sweep, v.cap().meet(), true);
            }
            helper.assertTrue(v.knows(Teacher.RONOBAN), "Ronoban no le enseña lo suyo: va por " + v.cap().meet().goal() + ", " + v.cap().meet().have());
        }).thenExecute(() -> {
            MyHunterXH.LOGGER.info("ENCARGO virsical y ronoban, en la Caldera: hechos");
            v.bye();
        }).thenSucceed();
    }

    // ── La tomada ─────────────────────────────────────────────────────────────

    /**
     * Las máquinas quitan aura, menos en Zetsu, y la devuelven al romperlas. Al caer quien manda se van los demás, vuelve todo a su sitio y a su
     * gente, y quien lleva la Prensa da el plano, uno por persona.
     */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 6000)
    public static void theTakenIsFreed(GameTestHelper helper) {
        Visit v = new Visit(helper, Calderas.Kind.TAKEN, 40);
        float[] aura = new float[1];
        int[] posted = new int[1];
        helper.startSequence().thenWaitUntil(() -> {
            Occupation band = Towns.band(Calderas.Kind.TAKEN);
            helper.assertTrue(band != null && band.left() > 0 && band.standing().size() == band.left(), "No están todos los que la ocupan: " + (band == null ? "nadie" : band.standing().size() + " de " + band.left()));
        }).thenExecute(() -> {
            Occupation band = Towns.band(Calderas.Kind.TAKEN);
            posted[0] = band.left();
            MyHunterXH.LOGGER.info("CALDERA tomada: {} en pie en {}, {} máquinas, y a nivel 40 se ve {}", posted[0], band.zones(), band.machinesLeft(), band.verdict(v.p));
            check(helper, band.machinesLeft() == 4 && band.zones().size() == 5 && band.isLed(), "Falta algo de quien la ocupa: " + v.state());
            band.standing().forEach(e -> e.setNoAi(true));
            check(helper, folk(v, Folk.WALKER) == null && folk(v, Folk.KEEPER) != null, "Con ella ocupada sigue la gente en la calle, o falta quien lleva la Prensa");
            // Con el pueblo ocupado la Prensa no va.
            v.stand(0, 1, 2);
            Press.stock(v.p);
            check(helper, Press.piles(v.p).stream().noneMatch(pile -> Press.press(v.p, pile.id())), "La Prensa va con el pueblo ocupado");
            v.p.getInventory().clearContent();
            v.p.setInvulnerable(true);
            v.stand(10, -9, -4); // delante de la reja
            v.goes(Teacher.SOSTA, CalderaPlans.CELL);
        }).thenWaitUntil(() -> {
            v.asks(Teacher.SOSTA);
            helper.assertTrue(v.cap().meet().isAsked() && !StoryDialogue.isPlaying(v.p), "Por el hueco de la reja no se habla con Sosta" + v.refusal(Teacher.SOSTA));
        }).thenExecute(() -> {
            check(helper, Towns.isHeld(v.level), "Con la Caldera ocupada, las cartas de Sosta salen");
            check(helper, v.level.getBlockState(v.at(11, -9, -4)).is(Blocks.IRON_BARS) && v.cap().meet().goal().equals("free"), "La celda está abierta, o no le pide nada");
            v.stand(0, -9, -1);
            aura[0] = v.cap().getCurrentAura();
        }).thenIdle(45).thenExecute(() -> {
            check(helper, v.cap().getCurrentAura() >= aura[0], "En Zetsu las máquinas también quitan aura");
            Stances.enter(v.p, v.cap(), NenTechnique.TEN);
            v.cap().setCurrentAura(aura[0] = v.cap().getMaxAura());
        }).thenIdle(65).thenExecute(() -> {
            float lost = 1 - v.cap().getCurrentAura() / v.cap().getMaxAura();
            MyHunterXH.LOGGER.info("CALDERA tomada: las cuatro máquinas quitan el {} % del aura en tres segundos", Math.round(lost * 100));
            check(helper, lost > 0.05 && lost < 0.4, "Las máquinas quitan " + lost + " del aura en tres segundos");
            aura[0] = v.cap().getCurrentAura();
            v.level.removeBlock(v.at(7, -8, 0), false);
        }).thenWaitUntil(() -> helper.assertTrue(Towns.band(Calderas.Kind.TAKEN).machinesLeft() == 3, "No se entera de que falta una máquina")).thenExecute(() -> {
            check(helper, v.cap().getCurrentAura() > aura[0], "Romper una máquina no devuelve aura");
            // Uno solo: quien manda.
            BlockPos lead = v.at(0, -9, -4);
            WorldNpcEntity boss = Towns.band(Calderas.Kind.TAKEN).standing().stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(Vec3.atBottomCenterOf(lead)))).orElseThrow();
            for (int i = 0; i < 40 && boss.isAlive(); i++) {
                boss.invulnerableTime = 0;
                boss.hurt(v.p.damageSources().playerAttack(v.p), 100000);
            }
            check(helper, !boss.isAlive(), "Quien manda no cae");
        }).thenWaitUntil(() -> helper.assertTrue(v.state().equals("arreglada"), "Sin quien los mande no se van: " + v.state())).thenWaitUntil(() -> {
            helper.assertTrue(Towns.isSettled(v.level, Calderas.Kind.TAKEN), "No acaba de cambiar");
            int[] here = Towns.headcount(Calderas.Kind.TAKEN);
            helper.assertTrue(here[0] == here[1], "Han vuelto " + here[0] + " de " + here[1]);
        }).thenWaitUntil(() -> {
            if (v.knows(Teacher.SOSTA)) return; // al enseñarle lo suyo se acaba el encargo, y ya no va por ninguna parte
            v.stand(10, -9, -4);
            helper.assertTrue(v.cap().meet().goal().equals("tell"), "Liberada la Caldera, el encargo de Sosta va por " + v.cap().meet().goal());
            v.talks(Teacher.SOSTA);
            helper.assertTrue(v.knows(Teacher.SOSTA), "Sosta no le enseña lo suyo");
        }).thenWaitUntil(() -> helper.assertTrue(!Speech.isListening(v.p), "Le siguen hablando, y a quien escucha no le cuentan otra cosa")).thenExecute(() -> {
            MyHunterXH.LOGGER.info("ENCARGO sosta, en la Caldera: liberada y aprendido");
            check(helper, !Towns.isHeld(v.level), "Con la Caldera libre, las cartas de Sosta no salen");
            check(helper, v.level.getBlockState(v.at(11, -9, -4)).isAir(), "La celda sigue cerrada");
            v.likeTheLit();
            check(helper, v.coffer() != null, "El cofre ha desaparecido");
            WorldNpcEntity keeper = folk(v, Folk.KEEPER);
            for (int i = 0; i < 2; i++) Towns.talk(v.p, keeper, Folk.KEEPER);
            int plans = Pouch.count(v.p, s -> s.is(ModItems.PRESS_BLUEPRINT.get()));
            check(helper, plans == 1, "El plano se da una vez y nada más, y tiene " + plans);
            v.stand(0, 1, 2);
            Press.stock(v.p);
            check(helper, Press.piles(v.p).stream().anyMatch(pile -> Press.press(v.p, pile.id())), "Con el pueblo libre la Prensa sigue sin ir");
            check(helper, v.level.getBlockState(v.at(7, -8, 0)).getBlock() != ModBlocks.AURA_EXTRACTOR.get(), "Las máquinas siguen ahí");
            v.bye();
        }).thenSucceed();
    }

    private static WorldNpcEntity folk(Visit v, Folk who) {
        return v.level.getEntitiesOfClass(WorldNpcEntity.class, new AABB(v.spot.center()).inflate(70), e -> e.folk() == who).stream().findFirst().orElse(null);
    }

    // ── La apagada ────────────────────────────────────────────────────────────

    /** El agua, los cuatro hornos y las llaves, con la de la Prensa la última. Saltarse el orden no enciende nada, y hasta que no hay vapor el cofre no se abre. */
    @GameTest(template = FLOOR, batch = BATCH + "_dark", timeoutTicks = 6000)
    public static void theDarkWakesInOrder(GameTestHelper helper) {
        Visit v = new Visit(helper, Calderas.Kind.DARK, 40);
        int coal = NenConfig.COMMON.calderaCoal.get(), all = coal * CalderaPlans.FURNACES.length;
        int[][] mouths = new int[CalderaPlans.FURNACES.length][];
        for (int i = 0; i < mouths.length; i++) mouths[i] = new int[] {CalderaPlans.FURNACES[i], 1, CalderaPlans.MOUTH};
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(v.state().equals("apagada: 000000"), "Aún no se ha enterado de que hay alguien: " + v.state())).thenIdle(25).thenExecute(() -> {
            check(helper, Towns.headcount(Calderas.Kind.DARK)[1] == 1, "En la apagada vive alguien más que Ínfernal");
            v.goes(Teacher.INFERNAL, CalderaPlans.FREE);
        }).thenWaitUntil(() -> {
            v.stand(12, 1, -8); // en la boca del horno
            v.asks(Teacher.INFERNAL);
            helper.assertTrue(v.cap().meet().isAsked() && !StoryDialogue.isPlaying(v.p), "Con Ínfernal no se habla dentro del horno" + v.refusal(Teacher.INFERNAL));
        }).thenExecute(() -> {
            Pouch.give(v.p, new ItemStack(Items.COAL, 64));
            for (int left = all - 64; left > 0; left -= 64) Pouch.give(v.p, new ItemStack(Items.COAL, Math.min(64, left)));
            v.click(mouths[0]);
            v.click(CalderaPlans.VALVES[0]);
            v.click(0, -9, 3);
            check(helper, v.state().equals("apagada: 000000") && Pouch.count(v.p, s -> s.is(Items.COAL)) == Math.max(64, all), "Sin agua ya se enciende algo: " + v.state());
            check(helper, v.coffer().isEmpty(), "El cofre se abre sin vapor");
            v.click(CalderaPlans.SLUICE_LEVER);
            check(helper, v.state().equals("apagada: 100000"), "La compuerta no trae el agua: " + v.state());
            for (int[] mouth : mouths) for (int i = 0; i < 2; i++) v.click(mouth);
            check(helper, v.state().equals("apagada: 111110"), "No se encienden los cuatro hornos: " + v.state());
            check(helper, Pouch.count(v.p, s -> s.is(Items.COAL)) == Math.max(64, all) - all, "Los hornos no gastan " + coal + " de carbón cada uno");
            // Con prisa: la de la Prensa antes que las otras.
            v.p.setHealth(v.p.getMaxHealth());
            v.p.invulnerableTime = 0;
            v.click(CalderaPlans.VALVES[0]);
            v.click(CalderaPlans.VALVES[2]);
            check(helper, v.p.getHealth() < v.p.getMaxHealth() && v.p.isAlive() && v.state().equals("apagada: 111110"), "Saltarse una llave no revienta el vapor");
            for (int[] valve : CalderaPlans.VALVES) v.click(valve);
            check(helper, v.state().equals("arreglada"), "Con las tres llaves abiertas no arranca: " + v.state());
        }).thenWaitUntil(() -> {
            if (v.knows(Teacher.INFERNAL)) return;
            helper.assertTrue(v.cap().meet().goal().equals("tell"), "Encendida, el encargo de Ínfernal va por " + v.cap().meet().goal() + ", " + v.cap().meet().have() + " de " + v.cap().meet().need());
            BlockPos out = v.at(CalderaPlans.FREE);
            check(helper, Meetings.of(v.p).host().blockPosition().distManhattan(out) <= 1, "Ínfernal se queda dentro del horno encendido: " + v.spot.plan(Meetings.of(v.p).host().blockPosition()).toShortString());
            v.stand(12, 1, -4);
            v.talks(Teacher.INFERNAL);
            helper.assertTrue(v.knows(Teacher.INFERNAL), "Ínfernal no le enseña lo suyo");
        }).thenExecute(() -> MyHunterXH.LOGGER.info("ENCARGO infernal, en la Caldera: encendida y aprendido")).thenWaitUntil(() -> helper.assertTrue(Towns.isSettled(v.level, Calderas.Kind.DARK), "No acaba de encenderse")).thenExecute(() -> {
            v.likeTheLit();
            v.click(0, -9, 3);
            check(helper, !v.coffer().isEmpty(), "El cofre está vacío");
            v.p.closeContainer();
            v.coffer().clearContent();
            v.click(0, -9, 3);
            check(helper, v.coffer().isEmpty(), "El cofre se vuelve a llenar");
            v.bye();
        }).thenSucceed();
    }

    // ── La Prensa del clan ────────────────────────────────────────────────────

    /** Sin el plano no se levanta; con él, sí, y el clan se acuerda. */
    @GameTest(template = FLOOR)
    public static void aClanNeedsTheBlueprint(GameTestHelper helper) {
        Clan clan = ClanDebug.start(RandomSource.create(5));
        clan.fame = Clan.fameFor(BuildingKind.PRENSA.needs(1));
        check(helper, ClanActions.refusal(clan, BuildingKind.PRENSA) != null, "La Prensa se levanta sin plano");
        clan.hasPress = true;
        check(helper, Clan.load(clan.save()).hasPress, "El clan se olvida del plano");
        helper.succeed();
    }
}
