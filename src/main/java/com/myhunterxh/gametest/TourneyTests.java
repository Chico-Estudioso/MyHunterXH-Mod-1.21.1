package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.system.Sparring;
import com.myhunterxh.village.Kin;
import com.myhunterxh.village.Round;
import com.myhunterxh.village.Tourney;
import com.myhunterxh.village.VillageState;
import com.myhunterxh.village.bout.Bout;
import com.myhunterxh.village.bout.CloudBout;
import com.myhunterxh.village.bout.TwinsBout;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** El torneo de una aldea: cada combate dos veces, sin saber su regla y sabiéndola, y lo que pasa al ganar y al perder. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TourneyTests {

    private static final String FLOOR = "test_floor";
    private static final int FAR = 23_000, APART = 512, LONG = 12_000;
    /** Como se llega al tercer acto. */
    private static final int HUNTER = 90;

    private TourneyTests() {}

    @GameTest(template = FLOOR)
    public static void everyRoundIsWritten(GameTestHelper helper) {
        Language texts = Language.getInstance();
        for (Round round : Round.values()) {
            if (!texts.has("village.myhunterxh.tourney.hint." + round.id())) helper.fail("Falta la pista de " + round);
            for (Hollow home : Hollow.values()) for (Kin kin : round.who) if (kin.who(home, 0) == null) helper.fail("No hay quien juegue " + round + " en " + home);
        }
        VillageState mine = new VillageState(), copy = new VillageState();
        mine.set(Hollow.HUMANA, 3);
        copy.load(mine.save());
        if (copy.next(Hollow.HUMANA) != Round.CLOUD || copy.isChief(Hollow.HUMANA)) helper.fail("No se guarda por dónde va");
        mine.set(Hollow.HUMANA, Round.values().length);
        copy.copyFrom(mine);
        if (!copy.isChief(Hollow.HUMANA) || copy.next(Hollow.HUMANA) != null) helper.fail("Con todos ganados no se gana el torneo");
        helper.succeed();
    }

    @GameTest(template = FLOOR, batch = "torneo_cae", timeoutTicks = LONG)
    public static void losingCostsADay(GameTestHelper helper) { new Loser(helper).run(); }

    @GameTest(template = FLOOR, batch = "torneo_esconde", timeoutTicks = LONG)
    public static void theOneWhoHides(GameTestHelper helper) { new Fight(helper, Round.HIDES).run(); }
    @GameTest(template = FLOOR, batch = "torneo_gemelos", timeoutTicks = LONG)
    public static void theTwins(GameTestHelper helper) { new Fight(helper, Round.TWINS).run(); }
    @GameTest(template = FLOOR, batch = "torneo_yunque", timeoutTicks = LONG)
    public static void theAnvil(GameTestHelper helper) { new Fight(helper, Round.ANVIL).run(); }
    @GameTest(template = FLOOR, batch = "torneo_nube", timeoutTicks = LONG)
    public static void theCloud(GameTestHelper helper) { new Fight(helper, Round.CLOUD).run(); }

    /** Quien no se defiende cae, no se muere, y hasta mañana no puede volver. */
    private static final class Loser extends Walker {
        Bout bout;

        Loser(GameTestHelper helper) { super(helper, new BlockPos(FAR, 0, FAR), 20, HunterRole.HUNTER); }

        @Override
        void begin() {
            stand(0, -4);
            bout = Tourney.start(p, Round.ANVIL, Hollow.HUMANA, level, at);
            cap().village().set(Hollow.HUMANA, Round.ANVIL.ordinal());
        }

        @Override
        void tick() {
            check(p.isAlive(), "En el torneo se puede morir");
            check(ticks < 6000, "Quien no se defiende no cae nunca: " + bout.phase());
            if (bout.phase().equals("lost")) {
                check(!Sparring.isSparring(p), "Al caer sigue sin poder morir");
                check(p.getHealth() >= p.getMaxHealth() * 0.45F, "Al caer no se le levanta");
                check(cap().village().wins(Hollow.HUMANA) == Round.ANVIL.ordinal(), "Al perder pierde también lo ganado");
                check(cap().village().isSpent(Hollow.HUMANA, level.getDayTime() / 24_000) && Tourney.refusal(p, Hollow.HUMANA) != null, "Se puede volver a pelear el mismo día");
            } else if (Tourney.of(p) == null) {
                check(ticks > 60, "Se acaba sin pelear");
                check(level.getEntitiesOfClass(CastEntity.class, p.getBoundingBox().inflate(40)).isEmpty(), "El rival se queda ahí");
                finish();
            }
        }
    }

    private static final class Fight extends Walker {
        final Round round;
        Bout bout;
        boolean knows, open;
        int swings, took, opens, first, fought;
        float lost, last;
        /** La vida de quien ha salido: cada vez es otra, así que se compara lo que se tarda por punto de vida. */
        double life, firstLife;
        /** Sin saber cuál de los que vuelan es, acierta las veces que tocan, ni una más: si fuera al azar, un día de suerte mediría como si lo supiera. */
        double luck;
        boolean flying, lucky;
        /** Lo que lanza solo le da a uno: con los que dan a todo lo que hay delante, ni los gemelos ni la nube serían lo que son. */
        Hand hand;

        Fight(GameTestHelper helper, Round round) {
            super(helper, new BlockPos(FAR, 0, FAR + (1 + round.ordinal()) * APART), HUNTER, HunterRole.HUNTER);
            this.round = round;
        }

        @Override
        void begin() { start(false); }

        void start(boolean knows) {
            this.knows = knows;
            ticks = swings = took = opens = fought = 0;
            lost = 0;
            luck = 0.5;
            flying = false;
            p.removeAllEffects();
            p.setHealth(p.getMaxHealth());
            last = p.getHealth();
            cap().setCurrentAura(cap().getMaxAura()); // los dos combates, con las mismas fuerzas
            cap().setGyoActiveTicks(0);
            cap().setGyoCooldownTicks(0);
            cap().village().set(Hollow.HUMANA, round.ordinal());
            if (hand != null) hand.end();
            hand = Hand.aiming(p);
            stand(0, -4);
            bout = Tourney.start(p, round, Hollow.HUMANA, level, at);
        }

        @Override
        void tick() {
            if (p.getHealth() < last - 0.1F) {
                lost += last - p.getHealth();
                took++;
            }
            p.setHealth(p.getMaxHealth());
            last = p.getHealth();
            check(ticks < LONG / 2 - 200, round + (knows ? " sabiendo" : " sin saber") + ": no se acaba nunca. " + how());
            if (Tourney.of(p) == null) {
                over();
                return;
            }
            check(!bout.phase().equals("lost"), round + ": se da por perdido sin haber caído. " + how());
            if (!bout.phase().startsWith("fight")) return;
            if (fought++ == 0) life = bout.foes().stream().mapToDouble(CastEntity::getMaxHealth).sum();
            boolean now = bout.phase().endsWith("open");
            if (now && !open) opens++;
            open = now;
            fight();
        }

        void fight() {
            List<CastEntity> up = bout.standing();
            if (up.isEmpty()) return;
            if (bout.field().isDanger(p.position(), REACT)) {
                step(way(bout.field()), 0);
                return;
            }
            CastEntity foe = pick(up);
            boolean waits = knows && round == Round.ANVIL && !open; // espera a que dé ella, apartado
            if (waits) {
                if (p.position().subtract(mid).horizontalDistance() < 4) step(p.position().add(p.position().subtract(mid).multiply(1, 0, 1).normalize().scale(3)), 0);
                return;
            }
            // El Gyo dura ocho segundos y descansa diez: lo usa al perderla de vista.
            if (knows && round == Round.HIDES && bout.phase().endsWith("hidden") && cap().getGyoActiveTicks() <= 0 && cap().getGyoCooldownTicks() <= 0) {
                cap().setGyoActiveTicks(160);
                cap().setGyoCooldownTicks(360);
            }
            close(bout.field(), foe.position(), 2);
            if (hand.play(foe)) swings++;
        }

        CastEntity pick(List<CastEntity> up) {
            CastEntity near = up.stream().min(Comparator.comparingDouble(f -> f.distanceToSqr(p))).orElseThrow();
            if (bout instanceof TwinsBout twins) {
                CastEntity owed = twins.owing();
                return !knows || owed == null || !up.contains(owed) ? near : owed;
            }
            if (bout instanceof CloudBout cloud) {
                List<CastEntity> flock = cloud.flock();
                CastEntity he = bout.foes().getFirst();
                if (!flying && !flock.isEmpty()) {
                    luck += NenConfig.COMMON.tourneyWrong.get() / (double) flock.size();
                    lucky = luck >= 1;
                    if (lucky) luck--;
                }
                flying = !flock.isEmpty();
                if (flying) return knows || lucky ? he : flock.stream().filter(f -> f != he).min(Comparator.comparingDouble(f -> f.distanceToSqr(p))).orElse(he);
            }
            return near;
        }

        String how() {
            StringBuilder s = new StringBuilder(swings + " golpes y " + hand.casts + " Hatsus, " + bout.phase() + String.format(Locale.ROOT, ", a %.1f del centro", p.position().subtract(mid).horizontalDistance()));
            for (CastEntity f : bout.foes()) s.append(String.format(Locale.ROOT, ", %s con %.0f de %.0f a %.1f bloques", f.cast(), f.getHealth(), f.getMaxHealth(), f.distanceTo(p)));
            return s.toString();
        }

        void over() {
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "TORNEO %s nivel %d %s: %d s contra %d de vida, %d golpes y %d Hatsus, le deja sin defensa %d veces, le dan %d y le quitan %.1f vidas", round.id(), HUNTER, knows ? "sabiendo" : "sin saber",
                    fought / 20, Math.round(life), swings, hand.casts, opens, took, lost / p.getMaxHealth()));
            check(cap().village().wins(Hollow.HUMANA) == round.ordinal() + 1, round + ": ganar no le deja pasar al siguiente");
            if (!knows) {
                first = fought;
                firstLife = life;
                start(true);
                return;
            }
            check(first / firstLife > fought / life * 1.3, round + ": saber su regla casi no ayuda (" + first / 20 + " s sin saber, contra " + Math.round(firstLife) + " de vida, y " + fought / 20 + " sabiendo, contra " + Math.round(life) + ")");
            check(fought > 15 * 20 && fought < 120 * 20, round + " dura " + fought / 20 + " s");
            hand.end();
            finish();
        }
    }
}
