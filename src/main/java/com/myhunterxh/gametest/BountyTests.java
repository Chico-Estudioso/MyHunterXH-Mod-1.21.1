package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.bounty.BountyState;
import com.myhunterxh.bounty.BountyState.Clue;
import com.myhunterxh.bounty.BountyState.Step;
import com.myhunterxh.bounty.Look;
import com.myhunterxh.bounty.Poster;
import com.myhunterxh.bounty.Pursuit;
import com.myhunterxh.bounty.Pursuits;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.WantedEntity;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.RivalSheet;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.RivalSheets;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.cartel.CartelEnBlanco;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.story.StoryChoices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.LongStream;

/** Los carteles de «Se busca»: que las tres pistas basten siempre, y un caso jugado entero por cada camino. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BountyTests {

    private static final String FLOOR = "test_floor", BATCH = "bounty";
    /** Lo que corre alguien esprintando, en bloques por segundo. */
    private static final double SPRINT = 5.6;

    private BountyTests() {}

    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }
    private static INenCapability cap(ServerPlayer p) { return NenCapabilityProvider.get(p); }
    private static BountyState bounty(ServerPlayer p) { return Bounties.of(cap(p)); }

    // ── Los carteles ──────────────────────────────────────────────────────────

    /** Las otras tres se le parecen en dos cosas y fallan en una distinta cada una: con las tres pistas solo queda una persona. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void threeCluesAreEnough(GameTestHelper helper) {
        int[] seats = new int[4];
        for (long seed = 0; seed < 4000; seed++) {
            Poster.Case it = new Poster(seed * 7919, 1).open();
            Look wanted = it.wanted();
            check(helper, it.suspects().size() == 4 && it.suspects().get(it.guilty()).equals(wanted), "Quien se busca no está en su sitio: " + it);
            int outfit = 0, trinket = 0, aura = 0;
            for (int i = 0; i < 4; i++) {
                Look one = it.suspects().get(i);
                check(helper, one.outfit() != it.witness().outfit(), "Quien lo vio viste como alguien de los cuatro");
                if (i == it.guilty()) continue;
                boolean sameOutfit = one.outfit() == wanted.outfit(), sameTrinket = one.trinket() == wanted.trinket(), sameAura = one.aura() == wanted.aura();
                check(helper, (sameOutfit ? 1 : 0) + (sameTrinket ? 1 : 0) + (sameAura ? 1 : 0) == 2, "Se parece demasiado o demasiado poco: " + one + " a " + wanted);
                if (!sameOutfit) outfit++;
                if (!sameTrinket) trinket++;
                if (!sameAura) aura++;
            }
            check(helper, outfit == 1 && trinket == 1 && aura == 1, "Hay una pista que sobra: " + it);
            Look seen = Look.unpack(wanted.pack());
            check(helper, seen.outfit() == wanted.outfit() && seen.face() == wanted.face() && seen.tone() == wanted.tone() && seen.trinket() == wanted.trinket() && seen.aura() == null, "Se ve otra cosa, o se cuenta su aura: " + seen);
            seats[it.guilty()]++;
        }
        for (int n : seats) check(helper, n > 700, "Casi siempre está en el mismo sitio: " + java.util.Arrays.toString(seats));
        helper.succeed();
    }

    /**
     * La cara del cartel: una de las tres de su peligro, y la misma en las cuatro personas del fuego, cada una de otro color. El color de quien se busca puede
     * ser cualquiera, así que no delata a nadie; y quien lo vio tiene otra cara.
     */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void theFaceSaysNothing(GameTestHelper helper) {
        int[] drawn = new int[Look.FACES], tones = new int[Look.TONES], first = new int[4], witness = new int[Look.FACES];
        for (int danger = 1; danger <= Poster.TOP; danger++) for (long seed = 0; seed < 2000; seed++) {
            Poster poster = new Poster(seed * 7919, danger);
            Poster.Case it = poster.open();
            int face = poster.portrait();
            check(helper, face / Poster.PORTRAITS + 1 == danger, "Un retrato de peligro " + (face / Poster.PORTRAITS + 1) + " en un cartel de peligro " + danger);
            check(helper, it.suspects().stream().allMatch(one -> one.face() == face), "Alguien del fuego no tiene la cara del cartel: " + it);
            check(helper, it.suspects().stream().map(Look::tone).distinct().count() == 4, "Dos del fuego son del mismo color: " + it);
            check(helper, it.witness().face() != face, "Quien lo vio tiene la cara del cartel");
            drawn[face]++;
            tones[it.wanted().tone()]++;
            witness[it.witness().face()]++;
            for (int i = 0; i < 4; i++) if (it.suspects().get(i).tone() == 0) first[i]++;
        }
        for (int n : drawn) check(helper, n > 500, "Hay retratos que casi no salen: " + Arrays.toString(drawn));
        for (int n : tones) check(helper, n > 2200, "Quien se busca es casi siempre del mismo color: " + Arrays.toString(tones));
        for (int n : first) check(helper, n > 2200, "Los colores del retrato caen casi siempre en el mismo sitio: " + Arrays.toString(first));
        for (int n : witness) check(helper, n > 400, "Quien lo vio tiene casi siempre la misma cara: " + Arrays.toString(witness));
        for (Look.Outfit outfit : Look.Outfit.values()) {
            there(helper, "textures/gui/bounty/outfit_" + outfit.id() + ".png");
            for (int face = 0; face < Look.FACES; face++) for (int tone = 0; tone < Look.TONES; tone++) there(helper, Look.texture(outfit, face, tone).getPath());
        }
        for (int face = 0; face < Look.FACES; face++) {
            there(helper, "textures/gui/bounty/face_" + face + ".png");
            there(helper, "textures/painting/wanted_" + (face + 1) + ".png");
        }
        for (String sheet : new String[] {"sheet_es", "sheet_en", "figures"}) there(helper, "textures/gui/bounty/" + sheet + ".png");
        helper.succeed();
    }

    private static void there(GameTestHelper helper, String path) {
        String at = "/assets/" + MyHunterXH.MOD_ID + "/" + path;
        check(helper, BountyTests.class.getResource(at) != null, "Falta " + at);
    }

    /** Tres al día, de fácil a difícil, los mismos a los dos lados y otros mañana. Los más peligrosos, según el grado. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void postersOfTheDay(GameTestHelper helper) {
        for (int n = 0; n < 300; n++) {
            UUID who = new UUID(n * 31L + 7, n * 17L);
            List<Poster> today = Poster.today(who, n, Poster.DAILY), more = Poster.today(who, n, Poster.DAILY + 1);
            check(helper, more.subList(0, Poster.DAILY).equals(today) && more.size() == Poster.DAILY + 1 && more.getLast().danger() >= 4, "El cuarto cartel cambia los otros tres, o no es de los difíciles: " + more);
            check(helper, more.stream().map(x -> x.open().name()).distinct().count() == more.size() && more.stream().map(x -> x.open().crime()).distinct().count() == more.size(), "El mismo apodo, o el mismo delito, dos veces en un día: " + more);
            check(helper, more.stream().map(Poster::portrait).distinct().count() == more.size(), "La misma cara en dos carteles del mismo día: " + more);
            check(helper, today.equals(Poster.today(who, n, Poster.DAILY)) && !today.equals(Poster.today(who, n + 1, Poster.DAILY)), "Los carteles no cambian de un día a otro, o cambian solos");
            check(helper, today.size() == Poster.DAILY && today.get(0).danger() <= 2 && today.get(1).danger() >= 2 && today.get(1).danger() <= 3 && today.get(2).danger() >= 3 && today.get(2).danger() <= Poster.TOP, "Peligros: " + today);
        }
        ServerPlayer p = HappeningTests.join(helper, 30);
        INenCapability cap = cap(p);
        long day = Bounties.day(p.serverLevel());
        Poster easy = new Poster(1, 1), hard = new Poster(1, 3);
        check(helper, Bounties.refusal(cap, 0, easy, day) == null && Bounties.refusal(cap, 0, hard, day) != null, "Sin ser Cazarrecompensas se llega más allá, o no se llega a los fáciles");
        cap.setHunterRole(HunterRole.BOUNTY);
        check(helper, Bounties.refusal(cap, 0, hard, day) == null && Bounties.most(cap) == 3, "El primer grado no abre los de peligro 3");
        cap.addRolePrestige(HunterRole.BOUNTY, 1000);
        check(helper, Bounties.most(cap) == Poster.TOP, "El último grado no los abre todos");
        Bounties.handle(p, "take:0");
        check(helper, bounty(p).step() == Step.WITNESS && bounty(p).isTaken(0, day) && !bounty(p).isTaken(1, day), "No coge el cartel que se le dice");
        check(helper, Pouch.count(p, s -> s.is(ModItems.NEN_CUFFS.get())) == 0, "Le dan las esposas antes de llegar: si cae por el camino, las pierde");
        Bounties.handle(p, "take:1");
        check(helper, !bounty(p).isTaken(1, day), "Deja coger dos a la vez");
        BountyState again = new BountyState();
        again.load(bounty(p).save());
        check(helper, again.save().equals(bounty(p).save()), "No se guarda igual que se lee");
        Bounties.handle(p, "drop");
        Bounties.handle(p, "take:0");
        check(helper, !bounty(p).isOpen(), "Deja coger el mismo dos veces en un día");
        for (String odd : new String[] {"take:9", "take:", "take:-1", "take:00", "nada", ""}) Bounties.handle(p, odd);
        check(helper, !bounty(p).isOpen(), "Se cree lo que le mande la pantalla");
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    // ── Un caso entero ────────────────────────────────────────────────────────

    /** Alguien con un cartel, y todo lo suyo en mitad de esta sala. */
    private static final class Hunt {
        final GameTestHelper helper;
        final ServerPlayer p;
        final BlockPos at;

        Hunt(GameTestHelper helper, int danger) {
            this.helper = helper;
            p = HappeningTests.join(helper, 30);
            at = helper.absolutePos(new BlockPos(4, 2, 4));
            cap().setHunterRole(HunterRole.BOUNTY);
            p.setPos(helper.absoluteVec(new Vec3(1.5, 2, 1.5)));
            Bounties.pin(p, at);
            Bounties.summon(p, danger);
        }

        INenCapability cap() { return BountyTests.cap(p); }
        BountyState state() { return bounty(p); }
        Pursuit now() { return Pursuits.of(p); }
        WantedEntity wanted() { return now().wanted(); }
        int cuffs() { return Pouch.count(p, s -> s.is(ModItems.NEN_CUFFS.get())); }

        void until(String state) { helper.assertTrue(now() != null && now().state().equals(state), "Se esperaba " + state + " y está en " + (now() == null ? "nada" : now().state())); }

        void talk(WantedEntity who, int pick) {
            Pursuits.talk(p, who);
            check(helper, StoryChoices.openTicket(p) != 0, "No contesta: " + now().state());
            StoryChoices.answer(p, StoryChoices.openTicket(p), pick);
        }

        void hit(WantedEntity who, float amount) {
            who.invulnerableTime = 0;
            who.hurt(p.damageSources().playerAttack(p), amount);
        }

        WantedEntity innocent() { return now().people().stream().filter(w -> w != wanted()).findFirst().orElseThrow(); }

        void bye() {
            Bounties.handle(p, "drop");
            Bounties.pin(p, null);
            p.server.getPlayerList().remove(p);
        }
    }

    /** Escuchando la historia: las tres pistas, por sorpresa, corre una vez, se le ponen las esposas y se entrega. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 1200)
    public static void caseByTheBook(GameTestHelper helper) {
        Hunt h = new Hunt(helper, 1);
        int[] jenny = new int[1];
        Vec3[] last = new Vec3[1];
        double[] run = new double[3];
        List<WantedEntity> four = new ArrayList<>();
        helper.startSequence().thenWaitUntil(() -> h.until("witness/wait")).thenExecute(() -> {
            check(helper, h.now().people().size() == 1, "No hay una sola persona esperando");
            check(helper, h.cap().getFollowed().equals("bounty"), "No sale en pantalla qué toca");
            h.talk(h.now().people().getFirst(), 0);
            check(helper, h.state().step() == Step.CAMP && h.state().knows(Clue.OUTFIT) && h.state().clues() == 1 && !h.state().isWarned(), "Al escuchar no se sabe cómo viste, o se ha corrido la voz");
        }).thenWaitUntil(() -> h.until("camp/wait")).thenExecute(() -> {
            check(helper, helper.getLevel().getBlockState(h.now().where()).is(Blocks.CAMPFIRE), "No está la hoguera");
            BlockPos fire = h.now().where();
            h.p.gameMode.useItemOn(h.p, helper.getLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(fire), Direction.UP, fire, false));
            check(helper, h.state().knows(Clue.TRINKET) && !h.state().knows(Clue.AURA) && h.state().step() == Step.CAMP, "Registrar la hoguera no dice lo que lleva, o dice de más");
            h.cap().setGyoActiveTicks(200);
        }).thenWaitUntil(() -> h.until("fire/wait")).thenExecute(() -> {
            four.addAll(h.now().people());
            check(helper, h.state().clues() == 3, "Se ha llegado al fuego sin las tres pistas");
            Look wanted = h.state().poster().open().wanted();
            List<WantedEntity> fits = h.now().people().stream().filter(w -> w.look().outfit() == wanted.outfit() && w.getMainHandItem().is(wanted.trinket().stack().getItem())
                    && NenCapabilityProvider.get(w).getNenType() == wanted.aura()).toList();
            check(helper, h.now().people().size() == 4 && fits.size() == 1 && fits.getFirst() == h.wanted(), "Con las tres pistas encajan " + fits.size());
            check(helper, h.now().people().stream().allMatch(w -> w.getPosture() == Posture.SIT && !w.hasCustomName()), "Alguien no está sentado, o ya lleva el nombre puesto");
            h.talk(h.wanted(), 1);
            h.until("fire/wait");
            h.talk(h.wanted(), 0);
            h.until("fire/fight");
            check(helper, h.wanted().getHealth() < h.wanted().getMaxHealth() * 0.8, "Por sorpresa y está entero");
            check(helper, !NenCapabilityProvider.get(h.wanted()).isNenActivated(), "Por sorpresa y ya lleva el aura encendida");
            h.p.setInvulnerable(true);
            h.hit(h.wanted(), 1);
            check(helper, h.wanted().getHealth() < h.wanted().getMaxHealth() * NenConfig.COMMON.bountySurprise.get(), "Señalado, y los golpes no le hacen nada");
            h.wanted().setHealth(h.wanted().getMaxHealth() * 0.3F);
        }).thenWaitUntil(() -> h.until("fire/run")).thenExecute(() -> {
            // La sala es de siete por siete y está cerrada: quien persigue se pone en el rincón que él tenga más cerca, para que siempre tenga la sala entera por delante.
            Vec3 in = h.wanted().position().subtract(helper.absoluteVec(Vec3.ZERO));
            h.p.setPos(helper.absoluteVec(new Vec3(in.x < 3.5 ? 1 : 6, 2, in.z < 3.5 ? 1 : 6)));
            run[2] = h.wanted().distanceTo(h.p);
        }).thenExecuteAfter(20, () -> last[0] = h.wanted().position()).thenExecuteFor(100, () -> {
            Vec3 pos = h.wanted().position();
            double step = pos.subtract(last[0]).horizontalDistance();
            run[0] += step;
            run[1] = Math.max(run[1], h.wanted().distanceTo(h.p));
            last[0] = pos;
        }).thenExecute(() -> {
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "BUSCADO huye a %.1f bloques por segundo y pasa de estar a %.1f a estar a %.1f; quien esprinta va a %.1f", run[0] / 5, run[2], run[1], SPRINT));
            check(helper, run[0] / 5 < SPRINT, "Corre más que quien lo persigue: " + run[0] / 5);
            check(helper, run[2] < 4 && run[1] > 5, "Dice que corre y no cruza la sala: de " + run[2] + " a " + run[1]);
            h.wanted().setHealth(h.wanted().getMaxHealth() * 0.05F);
        }).thenWaitUntil(() -> h.until("fire/cornered")).thenExecute(() -> {
            float life = h.wanted().getHealth();
            h.hit(h.wanted(), 5000);
            check(helper, h.wanted().isAlive() && h.wanted().getHealth() == life && h.wanted().getPosture() == Posture.KNEEL, "Se le puede rematar sin fuerzas, o no se arrodilla");
            jenny[0] = h.cap().getJenny();
            Pursuits.talk(h.p, h.wanted());
            h.until("cuffed/cuffed");
            check(helper, h.cuffs() == 0, "Las esposas no se gastan");
            check(helper, Compass.goal(h.p) == null, "Con él esposado, la brújula sigue señalando el fuego");
            check(helper, StoryChoices.openTicket(h.p) != 0, "No pregunta qué hacer");
            int pay = Bounties.worth(h.cap(), 1).jenny();
            StoryChoices.answer(h.p, StoryChoices.openTicket(h.p), 0);
            check(helper, !h.state().isOpen() && h.state().caught() == 1, "No se cierra el caso al entregarlo");
            check(helper, h.cap().getJenny() - jenny[0] == pay && pay > 0, "Pagan " + (h.cap().getJenny() - jenny[0]) + " y el cartel ponía " + pay);
            check(helper, h.cap().getActiveRolePrestige() == Bounties.points(1), "Puntos: " + h.cap().getActiveRolePrestige());
        }).thenWaitUntil(() -> {
            helper.assertTrue(h.now() == null && !helper.getLevel().getBlockState(h.at).is(Blocks.CAMPFIRE), "No se recoge la hoguera");
            helper.assertTrue(four.size() == 4 && four.stream().allMatch(WantedEntity::isRemoved), "Queda gente del cartel");
        }).thenExecute(h::bye).thenSucceed();
    }

    /** Con prisas y señalando a quien no es: está avisado, pelea entero, se rehace si no se le ponen las esposas y, si cae, pagan menos. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 1200)
    public static void caseInAHurry(GameTestHelper helper) {
        Hunt h = new Hunt(helper, 2);
        int[] jenny = new int[1];
        helper.startSequence().thenWaitUntil(() -> h.until("witness/wait")).thenExecute(() -> {
            h.talk(h.now().people().getFirst(), 1);
            check(helper, h.state().step() == Step.FIRE && h.state().isWarned() && h.state().clues() == 1, "Meter prisa no lleva derecho al fuego, o no se corre la voz");
        }).thenWaitUntil(() -> h.until("fire/wait")).thenExecute(() -> {
            WantedEntity other = h.innocent();
            h.hit(other, 5000);
            check(helper, other.isAlive() && other.getHealth() == other.getMaxHealth(), "Se puede hacer daño a quien no es");
            h.until("fire/fight");
            check(helper, h.wanted().getHealth() == h.wanted().getMaxHealth() && NenCapabilityProvider.get(h.wanted()).isNenActivated(), "Señalando a quien no es también se le coge por sorpresa");
            check(helper, h.wanted().hasCustomName() && !other.hasCustomName(), "No se sabe quién es");
            h.p.setInvulnerable(true);
            for (int i = 0; i < 20 && h.now().state().equals("fire/fight"); i++) h.hit(h.wanted(), 100_000);
            h.until("fire/cornered");
            check(helper, h.wanted().getHealth() == 1, "El primer golpe de más acaba con él");
        }).thenWaitUntil(() -> h.until("fire/fight")).thenExecute(() -> {
            check(helper, h.wanted().getHealth() > 1 && h.wanted().getPosture() == Posture.NONE, "No recupera el aliento");
            jenny[0] = h.cap().getJenny();
            int pay = Bounties.less(h.cap(), 2).jenny(), whole = Bounties.worth(h.cap(), 2).jenny();
            check(helper, pay > 0 && pay < whole / 2, "Pagan casi lo mismo por no traerlo vivo: " + pay + " de " + whole);
            for (int i = 0; i < 20 && h.wanted().isAlive(); i++) h.hit(h.wanted(), 100_000);
            check(helper, !h.wanted().isAlive(), "No hay manera de vencerlo");
        }).thenWaitUntil(() -> helper.assertTrue(!h.state().isOpen(), "Ha caído y el caso sigue abierto")).thenExecute(() -> {
            check(helper, h.state().caught() == 0 && h.cap().getJenny() - jenny[0] >= Bounties.less(h.cap(), 2).jenny(), "No pagan lo que dice el cartel");
            check(helper, h.cap().getActiveRolePrestige() == 1, "Puntos: " + h.cap().getActiveRolePrestige());
            h.bye();
        }).thenSucceed();
    }

    /** Sin aura y por la espalda no hay pelea. Dejarlo ir no paga nada, y el siguiente caso empieza con una pista. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 1200)
    public static void quietHandAndMercy(GameTestHelper helper) {
        Hunt h = new Hunt(helper, 3);
        int[] jenny = new int[1];
        WantedEntity[] held = new WantedEntity[1];
        helper.startSequence().thenWaitUntil(() -> h.until("witness/wait")).thenExecute(() -> h.talk(h.now().people().getFirst(), 1)).thenWaitUntil(() -> h.until("fire/wait")).thenExecute(() -> {
            Stances.enter(h.p, h.cap(), NenTechnique.ZETSU);
            h.p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.NEN_CUFFS.get()));
            Vec3 back = h.wanted().position().subtract(Vec3.directionFromRotation(0, h.wanted().getYRot()).scale(1.5));
            h.p.setPos(back);
            jenny[0] = h.cap().getJenny();
            Pursuits.talk(h.p, h.wanted());
            h.until("cuffed/cuffed");
            held[0] = h.wanted();
        }).thenExecuteAfter(200, () -> { // se lo piensa: los demás ya se han ido, y la pregunta sigue valiendo
            check(helper, h.now().people().equals(List.of(held[0])) && !held[0].isRemoved(), "Al irse los demás vuelve a salir todo, y la respuesta se pierde");
            StoryChoices.answer(h.p, StoryChoices.openTicket(h.p), 1);
            check(helper, !h.state().isOpen() && h.state().favours() == 1 && h.state().caught() == 0 && h.cap().getJenny() == jenny[0], "Dejarlo ir paga, o no se queda a deber nada");
            Bounties.summon(h.p, 1);
            check(helper, h.state().knows(Clue.TRINKET) && h.state().clues() == 1 && h.state().favours() == 0, "Quien debía una no la devuelve");
            h.bye();
        }).thenSucceed();
    }

    /** Con la lista de Nero en la mano, dejar ir a quien no ha hecho nada se paga igual que entregarlo. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 1200)
    public static void theListPays(GameTestHelper helper) {
        Hunt h = new Hunt(helper, 2);
        Bounties.handle(h.p, "drop");
        Poster clean = LongStream.range(1, 200).mapToObj(seed -> new Poster(seed, 2)).filter(Poster::isInnocent).findFirst().orElseThrow();
        check(helper, !Bounties.knowsInnocent(h.cap(), clean), "Sin la lista ya se sabe quién no ha hecho nada");
        Plot.CARTEL.state(h.cap()).note(CartelEnBlanco.END, 2);
        Bounties.begin(h.p, clean, true);
        helper.startSequence().thenWaitUntil(() -> h.until("witness/wait")).thenExecute(() -> h.talk(h.now().people().getFirst(), 1)).thenWaitUntil(() -> h.until("fire/wait")).thenExecute(() -> {
            h.talk(h.wanted(), 0);
            h.p.setInvulnerable(true);
            for (int i = 0; i < 20 && h.now().state().equals("fire/fight"); i++) h.hit(h.wanted(), 100_000);
            Pursuits.talk(h.p, h.wanted());
            h.until("cuffed/cuffed");
            int jenny = h.cap().getJenny(), pay = Bounties.worth(h.cap(), 2).jenny();
            StoryChoices.answer(h.p, StoryChoices.openTicket(h.p), 1);
            check(helper, h.cap().getJenny() - jenny == pay && h.state().favours() == 1 && h.cap().getActiveRolePrestige() == Bounties.points(2), "Con la lista, dejarlo ir paga " + (h.cap().getJenny() - jenny) + " de " + pay);
            h.bye();
        }).thenSucceed();
    }

    /** Al perderlo de vista hay que buscarlo otra vez, ya con nombre y sin las otras tres. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 1200)
    public static void lostAndFoundAgain(GameTestHelper helper) {
        Hunt h = new Hunt(helper, 1);
        helper.startSequence().thenWaitUntil(() -> h.until("witness/wait")).thenExecute(() -> h.talk(h.now().people().getFirst(), 1)).thenWaitUntil(() -> h.until("fire/wait")).thenExecute(() -> {
            h.talk(h.wanted(), 0);
            h.p.setPos(h.p.position().add(NenConfig.COMMON.bountyLost.get() + 6, 0, 0));
        }).thenWaitUntil(() -> helper.assertTrue(h.state().step() == Step.HUNT, "Se aleja y sigue la pelea")).thenExecute(() -> {
            h.p.getInventory().clearContent();
            h.p.setPos(helper.absoluteVec(new Vec3(1.5, 2, 1.5)));
        }).thenWaitUntil(() -> helper.assertTrue(h.now() != null && h.state().step() == Step.HUNT && h.now().people().size() == 1, "No vuelve a aparecer")).thenWaitUntil(() -> h.until("hunt/fight")).thenExecute(() -> {
            check(helper, h.wanted().hasCustomName() && h.state().hasRun(), "Vuelve como si nada");
            check(helper, h.cuffs() == 1, "Quien pierde las esposas se queda sin manera de cogerlo");
            h.bye();
        }).thenSucceed();
    }

    // ── Cuánto pega ───────────────────────────────────────────────────────────

    /** Con el equipo de cada nivel: los de peligro 1 se ganan y cada peligro es más duro que el anterior. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void dangerIsWhatItSays(GameTestHelper helper) {
        for (int level : new int[] {8, 30, 60, 100}) {
            ServerPlayer p = HappeningTests.join(helper, level);
            StringBuilder line = new StringBuilder();
            double before = 0;
            for (int danger = 1; danger <= Poster.TOP; danger++) {
                WantedEntity foe = ModWorldNpcs.BUSCADO.get().create(helper.getLevel());
                foe.setPos(p.position().add(2, 0, 2));
                foe.dress(new Poster(level, danger).open().wanted());
                foe.measure(p, danger, NenType.ENHANCER, RandomSource.create(level));
                RivalSheet sheet = RivalSheets.read(p, foe);
                double life = foe.getMaxHealth(), blow = foe.getAttributeValue(Attributes.ATTACK_DAMAGE);
                line.append(String.format(Locale.ROOT, " | %d: %.0f de vida, golpe %.1f, %s", danger, life, blow, sheet.verdict()));
                check(helper, life * blow > before, "El peligro " + danger + " no es más duro que el anterior a nivel " + level);
                check(helper, danger > 1 || sheet.verdict() != RivalSheet.Verdict.HUYE, "A nivel " + level + " el más fácil ya no se puede");
                before = life * blow;
                foe.discard();
            }
            MyHunterXH.LOGGER.info("BUSCADO nivel {}{}", level, line);
            p.server.getPlayerList().remove(p);
        }
        helper.succeed();
    }
}
