package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.gametest.GroundTests.Field;
import com.myhunterxh.heist.Alarm;
import com.myhunterxh.heist.Crew;
import com.myhunterxh.heist.HeistState;
import com.myhunterxh.heist.HeistState.Step;
import com.myhunterxh.heist.Heists;
import com.myhunterxh.heist.Signature;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.nombre.ElNombre;
import com.myhunterxh.squad.Faction;
import com.myhunterxh.squad.Place;
import com.myhunterxh.squad.Stance;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Locale;
import java.util.Objects;

/** Los golpes del Forajido, en un cuartel y una fortaleza de verdad: se ganan sin pelear, se ganan corriendo, se pierden sin que cueste nada y, con el nombre, se olvidan de ti. Mirar las líneas {@code GOLPE} de la CI. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public class HeistTests {

    private static final String FLOOR = "test_floor", BATCH = "golpes";
    private static final int FULL = 45, AWAY = 30;

    private HeistTests() {}

    private static HeistState state(Field f) { return Heists.of(f.cap()); }
    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    /** Un Forajido que ya conoce a la banda. {@code end}: cómo acabó su trama, si la acabó. */
    private static Field field(GameTestHelper helper, int place, Place kind, Faction holder, int end) {
        Field f = new Field(helper, place, FULL, kind, holder);
        f.cap().setHunterRole(HunterRole.OUTLAW);
        f.cap().addJenny(1000);
        Bounties.pin(f.p, meet(f));
        Plots.jump(f.p, Plot.NOMBRE, Plot.CHAPTERS);
        Plots.rest(f.p, Plot.NOMBRE);
        Plot.NOMBRE.state(f.cap()).note(ElNombre.SIGN, 1 + Signature.ESTRELLA.ordinal());
        Plot.NOMBRE.state(f.cap()).note(ElNombre.END, end);
        return f;
    }

    /** Fuera, lejos del borde. Hace de punto de encuentro. */
    private static BlockPos meet(Field f) { return f.piece.at(0, 1, -f.piece.site().reach - AWAY); }
    private static void leave(Field f) { f.p.setPos(Vec3.atBottomCenterOf(meet(f))); }

    private static void rob(Field f) {
        BlockPos chest = Objects.requireNonNull(f.layout.chest());
        f.p.setPos(Vec3.atCenterOf(chest).add(0, 0.6, 0));
        f.click(chest);
        f.p.closeContainer();
    }

    private static void bye(Field f) {
        Bounties.pin(f.p, null);
        f.bye();
    }

    // ── La alarma ─────────────────────────────────────────────────────────────

    /** Cuánto se tarda en que griten, y en que se olviden. Con Magda, más; con el nombre, la mitad. */
    @GameTest(template = FLOOR)
    public static void theAlarmIsFair(GameTestHelper helper) {
        double far = fills(NenConfig.COMMON.heistClose.get() + 2, false, false), near = fills(1, false, false), song = fills(1, true, false), nobody = fills(1, false, true);
        MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "GOLPE alarma: de lejos gritan a los %.1f s, de cerca a los %.1f, con Magda a los %.1f y con el nombre a los %.1f", far, near, song, nobody));
        check(helper, near >= 2 && near < far && song > near && nobody < near, "De cerca " + near + " s, de lejos " + far + ", con Magda " + song + " y con el nombre " + nobody);
        Alarm a = new Alarm();
        a.add(60);
        for (int i = 0; i < 200; i += 5) check(helper, a.tick(5, -1, true, false) == Alarm.Turn.NONE || i == 0, "Sin que nadie lo vea pasa algo");
        check(helper, a.level() == 0 || a.hasSung(), "No baja nunca: " + a.level());
        Alarm b = new Alarm();
        while (!b.isShouting()) b.tick(5, 1, false, true);
        int lost = 0;
        while (b.isShouting() && lost < 400) {
            b.tick(5, -1, false, true);
            lost += 5;
        }
        check(helper, lost <= 80 && b.level() == 0, "Con el nombre tardan " + lost / 20.0 + " s en olvidarse");
        helper.succeed();
    }

    private static double fills(double near, boolean sings, boolean nobody) {
        Alarm a = new Alarm();
        for (int t = 5; t < 2000; t += 5) if (a.tick(5, near, sings, nobody) == Alarm.Turn.FULL) return t / 20.0;
        return 100;
    }

    // ── Sin que griten ────────────────────────────────────────────────────────

    /** En Zetsu se entra, se vacía el cofre con todos dentro y se sale. Con Tino, entero; queda firmado; y cuenta como el de hoy. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 1200)
    public static void nobodyHasToFight(GameTestHelper helper) {
        Field f = field(helper, 10, Place.BARRACKS, Faction.SOLDIERS, 0);
        long day = Bounties.day(f.level);
        int[] had = {0};
        double[] top = {0};
        helper.startSequence().thenWaitUntil(() -> f.ready(f.layout.posts().size())).thenExecute(() -> {
            check(helper, Heists.canPlan(f.cap(), day) && !Heists.canDare(f.cap(), day), "Quien conoce a la banda no puede dar un golpe");
            had[0] = f.cap().getJenny();
            Heists.begin(f.p, f.layout, Crew.TINO.bit() | Crew.MAGDA.bit(), false);
            check(helper, !Heists.canPlan(f.cap(), day) && state(f).is(Step.GOING), "Puede dar dos a la vez");
        }).thenExecuteAfter(20, () -> {
            check(helper, f.people().stance(f.p) == Stance.PAID, "Le piden peaje a quien viene a robar: " + f.people().stance(f.p));
            rob(f);
            check(helper, state(f).hasTaken() && !f.chest().isEmpty(), "No puede vaciar el cofre");
            check(helper, Signature.isOn(f.level, f.layout.chest()), "El cofre no queda firmado");
            top[0] = state(f).alarm().level();
        }).thenExecuteAfter(8, () -> {
            top[0] = Math.max(top[0], state(f).alarm().level());
            leave(f);
        }).thenWaitUntil(() -> helper.assertTrue(!state(f).isOpen(), "Está fuera y no se acaba")).thenExecute(() -> {
            HeistState s = state(f);
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "GOLPE limpio en %s: la alarma llega a %.0f, paga %d y en el cofre había %d", f.layout.place().id, top[0], f.cap().getJenny() - had[0], f.inside()));
            check(helper, s.done() == 1 && s.clean() == 1, "Sale limpio y se apuntan " + s.done() + " y " + s.clean());
            check(helper, f.cap().getJenny() > had[0], "No paga nada");
            check(helper, f.people().standing().size() == f.layout.posts().size(), "Ha caído alguien");
            check(helper, Bounties.day(f.level) != day || !Heists.canPlan(f.cap(), day), "Se pueden dar los que se quiera");
            bye(f);
        }).thenSucceed();
    }

    // ── Con la alarma ─────────────────────────────────────────────────────────

    /** Lo ven. Magda canta una vez; luego gritan, y hay que llegar al punto. Con el cofre vaciado, también cuenta. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 1200)
    public static void beingSeenIsNotTheEnd(GameTestHelper helper) {
        Field f = field(helper, 11, Place.BARRACKS, Faction.SOLDIERS, 0);
        int[] had = {0};
        boolean[] sung = {false};
        helper.startSequence().thenWaitUntil(() -> f.ready(f.layout.posts().size())).thenExecute(() -> {
            f.freeze();
            f.p.setInvulnerable(true);
            had[0] = f.cap().getJenny();
            Heists.begin(f.p, f.layout, Crew.MAGDA.bit() | Crew.OVIDIO.bit(), false);
            Stances.enter(f.p, f.cap(), NenTechnique.TEN);
            f.face();
        }).thenWaitUntil(() -> {
            sung[0] |= state(f).alarm().hasSung();
            helper.assertTrue(state(f).is(Step.FLEEING), "Lo tienen delante y nadie grita: " + state(f).alarm().level());
        }).thenExecuteAfter(12, () -> { // lo que piensan de alguien se mira cada medio segundo
            check(helper, sung[0], "Gritan, y Magda no ha cantado");
            check(helper, f.people().stance(f.p) == Stance.FOE, "Gritan, pero nadie va a por él");
            rob(f);
            check(helper, state(f).hasTaken(), "Con la alarma ya no se puede vaciar el cofre");
            leave(f);
        }).thenWaitUntil(() -> helper.assertTrue(!state(f).isOpen(), "Llega al punto y no se acaba")).thenExecute(() -> {
            MyHunterXH.LOGGER.info("GOLPE con alarma en {}: paga {}", f.layout.place().id, f.cap().getJenny() - had[0]);
            check(helper, state(f).done() == 1 && state(f).clean() == 0 && f.cap().getJenny() > had[0], "Llegar a tiempo no cuenta");
            bye(f);
        }).thenSucceed();
    }

    /** Lo cogen. Ni muere ni pierde nada: aparece en la calle, con lo suyo, y mañana otro. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 1200)
    public static void losingCostsNothing(GameTestHelper helper) {
        Field f = field(helper, 12, Place.FORTRESS, Faction.FAMILY, 2);
        int[] had = {0, 0};
        helper.startSequence().thenWaitUntil(() -> f.ready(f.layout.posts().size())).thenExecute(() -> {
            f.freeze();
            check(helper, Heists.crew(f.cap(), 0) == Crew.ALL && Heists.isCrew(f.cap(), 0), "Quien quemó el nombre no lleva a los tres");
            Heists.begin(f.p, f.layout, Crew.ALL, false);
            had[0] = f.cap().getJenny();
            had[1] = f.held();
            WorldNpcEntity e = f.face();
            f.p.die(f.level.damageSources().mobAttack(e));
        }).thenExecuteAfter(5, () -> {
            check(helper, f.p.isAlive() && f.p.getHealth() > 0, "Muere por un cofre");
            check(helper, !state(f).isOpen() && state(f).done() == 0, "Lo cogen y cuenta como uno bueno");
            check(helper, f.cap().getJenny() == had[0] && f.held() == had[1], "Perder le quita algo");
            check(helper, f.p.blockPosition().closerThan(meet(f), 6), "No lo dejan en la calle: " + f.p.blockPosition());
            MyHunterXH.LOGGER.info("GOLPE perdido en {}: {} de vida y ni una moneda menos", f.layout.place().id, f.p.getHealth());
            bye(f);
        }).thenSucceed();
    }

    /** Solo y con el nombre: gritan enseguida, pero en cuanto lo pierden de vista vuelven a lo suyo. No gasta el de la banda. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 1200)
    public static void theyForgetNobody(GameTestHelper helper) {
        Field f = field(helper, 13, Place.FORTRESS, Faction.FAMILY, 1);
        long day = Bounties.day(f.level);
        helper.startSequence().thenWaitUntil(() -> f.ready(f.layout.posts().size())).thenExecute(() -> {
            f.freeze();
            f.p.setInvulnerable(true);
            check(helper, Heists.canDare(f.cap(), day), "Quien lleva el nombre no puede dar uno imposible");
            Heists.begin(f.p, f.layout, 0, true);
            Stances.enter(f.p, f.cap(), NenTechnique.TEN);
            f.face();
        }).thenWaitUntil(() -> helper.assertTrue(state(f).alarm().isShouting(), "Lo tienen delante y nadie grita")).thenExecuteAfter(12, () -> {
            check(helper, state(f).is(Step.GOING) && f.people().stance(f.p) == Stance.FOE, "Con el nombre se acaba en cuanto gritan");
            Stances.enter(f.p, f.cap(), NenTechnique.ZETSU);
            leave(f);
        }).thenWaitUntil(() -> helper.assertTrue(!state(f).alarm().isShouting(), "No se olvidan de él")).thenExecute(() -> {
            check(helper, state(f).is(Step.GOING) && f.people().stance(f.p) == Stance.PAID && f.people().standing().stream().allMatch(e -> e.getTarget() == null), "Se olvidan, y siguen a por él");
            rob(f);
            leave(f);
        }).thenWaitUntil(() -> helper.assertTrue(!state(f).isOpen(), "Está fuera y no se acaba")).thenExecute(() -> {
            check(helper, state(f).harder() == 1 && !Heists.canDare(f.cap(), day), "No se apunta el imposible");
            check(helper, Heists.canPlan(f.cap(), day), "El imposible gasta el de la banda");
            MyHunterXH.LOGGER.info("GOLPE imposible en {}: se olvidan de él y sale", f.layout.place().id);
            bye(f);
        }).thenSucceed();
    }
}
