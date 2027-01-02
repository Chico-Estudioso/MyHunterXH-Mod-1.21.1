package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.Ambush;
import com.myhunterxh.dossier.DossierState;
import com.myhunterxh.dossier.DossierState.Step;
import com.myhunterxh.dossier.Dossiers;
import com.myhunterxh.dossier.Rogue;
import com.myhunterxh.dossier.duel.DebtDuel;
import com.myhunterxh.dossier.duel.DoorsDuel;
import com.myhunterxh.dossier.duel.Duel;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.profession.ProfessionState;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Los expedientes del Cazador: uno jugado de principio a fin, y cada criminal dos veces, sabiendo cómo se le gana y sin saberlo. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DossierTests {

    private static final String FLOOR = "test_floor";
    /** Lejos de las demás pruebas, y cada una en su sitio. */
    private static final int FAR = -17_000, APART = 512;
    private static final int LONG = 12_000;

    private DossierTests() {}

    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    /** Cada uno tiene escrito quién es, su regla y sus tres pistas. */
    @GameTest(template = FLOOR)
    public static void everyFileIsWritten(GameTestHelper helper) {
        Language texts = Language.getInstance();
        for (Rogue who : Rogue.values()) {
            for (String part : new String[] {"name", "about", "survivor", "arrive", "hint"}) check(helper, texts.has("dossier.myhunterxh." + who.id() + "." + part), who + ": falta " + part);
            for (Rogue.Clue clue : Rogue.Clue.values()) for (String part : new String[] {"rule.", "clue."}) check(helper, texts.has("dossier.myhunterxh." + who.id() + "." + part + clue.id()), who + ": falta " + part + clue.id());
        }
        for (Step step : Step.values()) if (step != Step.NONE) check(helper, texts.has("dossier.myhunterxh.next." + step.id()) && (step == Step.READY || texts.has("dossier.myhunterxh.goal." + step.id())), "Falta qué hacer en " + step);
        helper.succeed();
    }

    /** El de «Dos Veces», entero: se estudian las tres pistas, se escapa una vez y a la segunda cae. */
    @GameTest(template = FLOOR, batch = "expediente_entero", timeoutTicks = 9000)
    public static void theFileFromStartToEnd(GameTestHelper helper) { new Tale(helper).run(); }

    @GameTest(template = FLOOR, batch = "expediente_pell", timeoutTicks = LONG)
    public static void twice(GameTestHelper helper) { new Bout(helper, Rogue.PELL, 25).run(); }
    @GameTest(template = FLOOR, batch = "expediente_oscos", timeoutTicks = LONG)
    public static void blackout(GameTestHelper helper) { new Bout(helper, Rogue.OSCOS, 25).run(); }
    @GameTest(template = FLOOR, batch = "expediente_haze", timeoutTicks = LONG)
    public static void sevenDoors(GameTestHelper helper) { new Bout(helper, Rogue.HAZE, 40).run(); }
    @GameTest(template = FLOOR, batch = "expediente_varela", timeoutTicks = LONG)
    public static void threeBrothers(GameTestHelper helper) { new Bout(helper, Rogue.VARELA, 40).run(); }
    @GameTest(template = FLOOR, batch = "expediente_roen", timeoutTicks = LONG)
    public static void theStatue(GameTestHelper helper) { new Bout(helper, Rogue.ROEN, 60).run(); }
    @GameTest(template = FLOOR, batch = "expediente_merk", timeoutTicks = LONG)
    public static void theUsurer(GameTestHelper helper) { new Bout(helper, Rogue.MERK, 60).run(); }
    @GameTest(template = FLOOR, batch = "expediente_segunda", timeoutTicks = LONG)
    public static void theSecond(GameTestHelper helper) { new Bout(helper, Rogue.SEGUNDA, 75).run(); }

    // ── Lo que comparten ──────────────────────────────────────────────────────

    /** Cada prueba, en su llano. */
    private abstract static class Field extends Walker {
        Field(GameTestHelper helper, int place, int hunter) { super(helper, new BlockPos(FAR, 0, FAR + place * APART), hunter, HunterRole.HUNTER); }

        final DossierState state() { return Dossiers.of(cap()); }
    }

    // ── El expediente entero ──────────────────────────────────────────────────

    private static final class Tale extends Field {
        Step was = Step.NONE;
        int since, jenny;
        boolean asked, early, slipped;
        /** Donde pone el cebo: lejos de la hoguera de su gente, que tarda en apagarse. */
        final BlockPos spot;

        Tale(GameTestHelper helper) {
            super(helper, 0, 25);
            spot = at.east(30);
        }

        @Override
        void begin() {
            stand(0, 12);
            level.setDayTime(1_000); // si se hace de noche, quien viene de día no viene
            Bounties.pin(p, at);
            p.setInvulnerable(true);
            check(Dossiers.refusal(cap(), Rogue.ROEN, 0) != null && Dossiers.refusal(cap(), Rogue.PELL, 0) == null, "Los grados no abren los expedientes que tocan");
            check(MissionLog.of(cap(), MissionLog.Live.NONE).stream().anyMatch(e -> e.kind() == MissionLog.Kind.DOSSIERS), "A quien es Cazador no se le habla de los expedientes");
            Dossiers.handle(p, "open:roen");
            check(!state().isOpen(), "Se abre uno que pide más grado");
            Dossiers.handle(p, "open:pell");
            check(state().step() == Step.FIELD && Compass.goal(p) != null, "Al abrirlo no se sabe adónde ir");
            check(MissionLog.of(cap(), MissionLog.Live.NONE).stream().anyMatch(e -> e.kind() == MissionLog.Kind.DOSSIER), "No sale en la lista de misiones");
        }

        @Override
        void tick() {
            if (state().step() != was) {
                was = state().step();
                since = ticks;
            }
            Stage it = Dossiers.scene(p);
            check(ticks - since < 3000, "Se queda parado en " + was + (it == null ? ", sin nadie" : " (" + it.phase() + ")") + " a las " + level.getDayTime() % 24_000);
            if (StoryDialogue.isPlaying(p)) return;
            switch (was) {
                case FIELD -> {
                    if (it == null) return;
                    List<Vec3> left = traces(it);
                    if (left.isEmpty()) return;
                    p.setPos(left.getFirst());
                    boolean looks = ticks - since > 10;
                    cap().setGyoActiveTicks(looks ? 40 : 0);
                    p.setShiftKeyDown(looks);
                    check(looks || left.size() == 3, "Las huellas se leen sin mirar");
                }
                case SURVIVOR -> {
                    p.setShiftKeyDown(false);
                    check(state().knows(Rogue.Clue.FIELD), "No apunta lo que ha leído");
                    if (it == null || it.one(Cast.TESTIGO) == null) return;
                    stand(0, 3);
                    CastEntity who = it.one(Cast.TESTIGO);
                    who.hurt(p.damageSources().playerAttack(p), 500);
                    check(who.getHealth() == who.getMaxHealth(), "A quien salió vivo se le puede rematar");
                    if (StoryChoices.openTicket(p) == 0) it.talk(p, who);
                    StoryChoices.answer(p, StoryChoices.openTicket(p), asked ? 1 : 0);
                    check(asked == state().knows(Rogue.Clue.SURVIVOR), asked ? "Preguntando bien no cuenta nada" : "Da igual lo que se le pregunte");
                    asked = true;
                }
                case CREW -> {
                    if (it == null) return;
                    stand(0, 3);
                    if (ticks % 5 == 0) it.people().stream().filter(CastEntity::isAlive).findFirst().ifPresent(c -> {
                        c.invulnerableTime = 0;
                        c.hurt(p.damageSources().playerAttack(p), 10_000);
                    });
                }
                case READY -> {
                    check(state().clues() == 3, "Se llega al final sin las tres pistas");
                    stand(30, 0);
                    Dossiers.handle(p, "bait:" + (Dossiers.isNight(level) ? "night" : "day"));
                    check(state().step() == Step.SET, "No se puede poner el cebo en un llano");
                    early = false;
                    jenny = cap().getJenny();
                }
                case SET -> set(it);
                case NONE -> { if (ticks - since > 5) end(); } // lo recoge un tick después
            }
        }

        static List<Vec3> traces(Stage it) { return Dossiers.traces(it); }

        void set(Stage it) {
            if (!(it instanceof Ambush a)) return;
            stand(30, 3);
            int waited = ticks - since;
            if (!a.isFighting()) {
                if (waited == NenConfig.COMMON.dossierPrepare.get() * 20 - 100) {
                    early = true;
                    check(a.phase().equals("wait") && level.getBlockState(spot).is(Blocks.SPRUCE_FENCE), "Llega sin dar tiempo a preparar el sitio");
                }
                return;
            }
            check(early, "Llega sin dar tiempo a preparar el sitio");
            if (!slipped) { // la primera vez se aleja, y se le escapa. Cuenta lo lejos que esté de él, no del cebo
                slipped = true;
                stand(30 - NenConfig.COMMON.dossierLost.get() - 20, 0);
                return;
            }
            a.duel().foes().forEach(f -> f.setHealth(1));
            if (ticks % 12 == 0) a.duel().foes().stream().findFirst().ifPresent(f -> {
                p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ticks % 24 == 0 ? Items.IRON_SWORD : Items.IRON_AXE));
                f.invulnerableTime = 0;
                f.hurt(p.damageSources().playerAttack(p), 100);
            });
        }

        void end() {
            check(slipped, "No se escapa por mucho que te alejes");
            check(state().beaten(Rogue.PELL) == 1 && cap().getJenny() > jenny, "Cazarlo no cuenta, o no paga");
            check(Dossiers.refusal(cap(), Rogue.PELL, Bounties.day(level)) != null && Dossiers.danger(cap(), Rogue.PELL) == Rogue.PELL.danger + 1, "Se puede repetir el mismo día, o no vuelve más duro");
            check(Compass.goal(p) == null, "La brújula sigue señalando algo");
            check(level.getBlockState(spot).isAir(), "El cebo se queda puesto");
            ProfessionState back = new ProfessionState();
            back.load(cap().profession().save());
            check(back.dossier().beaten(Rogue.PELL) == 1 && !back.dossier().isOpen(), "No se guarda a quién se ha cazado");
            Bounties.pin(p, null);
            finish();
        }
    }

    // ── Los siete duelos ───────────────────────────────────────────────────────

    /** El mismo combate dos veces: primero sin saber la regla y después sabiéndola. */
    private static final class Bout extends Field {
        final Rogue who;
        final int hunter;
        final long was;
        boolean knows, fought, open;
        /** Lo que lanza solo le da a uno: así lo que se compara es la regla, y no a cuántos pilla un Hatsu. */
        Hand hand;
        int bare;
        int swings, took, opens, first;
        float lost, last;
        /** La vida de los que han venido. Cada vez son otros, con más o con menos, así que lo que se compara es lo que se tarda por punto de vida. */
        double life, firstLife;

        Bout(GameTestHelper helper, Rogue who, int hunter) {
            super(helper, 1 + who.ordinal(), hunter);
            this.who = who;
            this.hunter = hunter;
            was = level.getDayTime();
        }

        @Override
        void begin() {
            p.setItemSlot(EquipmentSlot.MAINHAND, p.getMainHandItem());
            p.getInventory().setItem(1, p.getMainHandItem().copy());
            p.getInventory().setItem(2, new ItemStack(hunter >= 62 ? Items.DIAMOND_SWORD : Items.IRON_SWORD));
            p.getInventory().selected = 1;
            level.setDayTime(who.hour == Rogue.Hour.NIGHT ? 18_000 : 6_000);
            start(false);
        }

        void start(boolean knows) {
            this.knows = knows;
            ticks = swings = took = opens = 0;
            lost = 0;
            fought = false;
            p.removeAllEffects();
            p.setHealth(p.getMaxHealth());
            last = p.getHealth();
            cap().setCurrentAura(cap().getMaxAura()); // los dos combates, con las mismas fuerzas
            if (hand != null) hand.end();
            hand = Hand.aiming(p);
            bare = p.getInventory().selected;
            stand(0, 3);
            if (knows) prepare();
            Dossiers.begin(p, who, true);
            stand(0, 0);
            Dossiers.lure(p);
            check(state().step() == Step.SET, "No se puede poner el cebo");
            stand(0, knows && who == Rogue.VARELA ? 1.5 : 3);
        }

        /** Quien ha estudiado el expediente prepara el sitio. */
        void prepare() {
            if (who == Rogue.OSCOS) for (int x = -12; x <= 12; x += 6) for (int z = -12; z <= 12; z += 6) if (x != 0 || z != 0) level.setBlockAndUpdate(at.offset(x, 0, z), Blocks.LANTERN.defaultBlockState());
            if (who == Rogue.VARELA) for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y < 3; y++) {
                if (Math.max(Math.abs(x), Math.abs(z)) == 3) level.setBlockAndUpdate(at.offset(x, y, z), Blocks.GLASS.defaultBlockState());
            }
        }

        @Override
        void tick() {
            level.setDayTime(who.hour == Rogue.Hour.NIGHT ? 18_000 : 6_000);
            if (p.getHealth() < last - 0.1F) {
                lost += last - p.getHealth();
                took++;
            }
            p.setHealth(p.getMaxHealth());
            last = p.getHealth();
            check(ticks < LONG / 2 - 200, who + (knows ? " sabiendo" : " sin saber") + ": no se acaba nunca. " + how());
            if (!state().isOpen()) {
                over();
                return;
            }
            check(state().step() == Step.SET, who + ": se escapa en mitad del combate");
            if (!(Dossiers.scene(p) instanceof Ambush it) || !it.isFighting() || it.duel() == null || it.duel().foes().isEmpty()) return;
            if (!fought) {
                fought = true;
                ticks = 0; // lo que tarda en llegar no cuenta
                life = it.duel().foes().stream().mapToDouble(CastEntity::getMaxHealth).sum();
            }
            boolean now = it.duel().phase().equals("open");
            if (now && !open) opens++;
            open = now;
            fight(it, it.duel());
        }

        void fight(Ambush it, Duel duel) {
            CastEntity foe = duel.foes().stream().min(Comparator.comparingDouble(f -> f.distanceToSqr(p))).orElseThrow();
            boolean pays = knows && who == Rogue.MERK && ((DebtDuel) duel).owed() < 0.4; // le deja cobrar pronto, que es cuando sale barato
            boolean waits = pays && it.field().isDanger(p.position(), 0); // y le espera ahí quieto: si va tras él, falla, y cada fallo encarece el siguiente
            boolean stays = !knows && who == Rogue.SEGUNDA && swings % 4 < 2; // no cae en que lo que vuelve es su golpe: se come la mitad
            if (!pays && !stays && it.field().isDanger(p.position(), REACT)) {
                step(way(it.field()), 0);
                return;
            }
            if (knows && duel instanceof DoorsDuel doors && !doors.doors().isEmpty()) {
                cap().setGyoActiveTicks(20);
                step(doors.doors().stream().min(Comparator.comparingDouble(d -> d.distanceToSqr(p.position()))).orElseThrow(), 0);
            } else if (knows && who == Rogue.OSCOS && duel.phase().equals("dark")) { // la lleva a la luz
                step(mid, 0);
                return;
            } else if (!waits) close(it.field(), foe.position(), 2);
            p.setSprinting(knows && who == Rogue.ROEN);
            if (!hand.play(foe)) return;
            swings++;
            if (knows && who == Rogue.PELL) p.getInventory().selected = p.getInventory().selected == bare ? 1 : bare; // un puñetazo y un espadazo
        }

        /** Cómo iba la pelea, para cuando no se acaba. */
        String how() {
            StringBuilder s = new StringBuilder(swings + " golpes y " + hand.casts + " Hatsus, con " + p.getMainHandItem() + " (" + Math.round(p.getAttributeValue(Attributes.ATTACK_DAMAGE)) + ") y " + p.getActiveEffects());
            s.append(", en ").append(cap().getActiveTechnique()).append(" con ").append(Math.round(cap().getCurrentAura())).append(" de aura");
            if (Dossiers.scene(p) instanceof Ambush it && it.duel() != null) {
                s.append(", ").append(it.duel().phase());
                for (CastEntity f : it.duel().foes()) s.append(String.format(Locale.ROOT, ", %s con %.0f de %.0f a %.1f bloques", f.cast(), f.getHealth(), f.getMaxHealth(), f.distanceTo(p)));
            }
            return s.toString();
        }

        void over() {
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "EXPEDIENTE %s nivel %d %s: %d s contra %d de vida, %d golpes y %d Hatsus, le deja sin defensa %d veces, le dan %d y le quitan %.1f vidas", who.id(), hunter, knows ? "sabiendo" : "sin saber",
                    ticks / 20, Math.round(life), swings, hand.casts, opens, took, lost / p.getMaxHealth()));
            if (!knows) {
                first = ticks;
                firstLife = life;
                start(true);
                return;
            }
            level.setDayTime(was);
            check(first / firstLife > ticks / life * 1.3, who + ": saber cómo se le gana casi no ayuda (" + first / 20 + " s sin saber, contra " + Math.round(firstLife) + " de vida, y " + ticks / 20 + " sabiendo, contra " + Math.round(life) + ")");
            check(ticks > 15 * 20 && ticks < 120 * 20, who + " dura " + ticks / 20 + " s");
            hand.end();
            finish();
        }
    }
}
