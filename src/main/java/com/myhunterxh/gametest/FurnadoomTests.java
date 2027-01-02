package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.caldera.FurnadoomEntity;
import com.myhunterxh.caldera.FurnadoomEntity.Mood;
import com.myhunterxh.caldera.FurnadoomFight;
import com.myhunterxh.caldera.Towns;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.gametest.TownTests.Visit;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.system.RivalSheets;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryEncounters;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.site.CalderaPlans;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Furnadoom, en su nave: que cada golpe dure lo que su animación, que quien se queda quieto pierda, que se le gane esquivando aunque no se sepa por dónde le entra, que
 * sabiéndolo cueste bastante menos, y que no muera nunca y se quede de aliada.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FurnadoomTests {

    private static final String FLOOR = "test_floor";
    /** Para el nivel que dice la Tarjeta. */
    private static final int HUNTER = 40;
    /** Lo que se tarda en ver algo y moverse, y lo que se anda por tick. Igual que en {@link GiantTests}. */
    private static final int REACT = 7;
    private static final double RUN = 0.25;
    /** Los golpes que se le perdonan a quien lo hace bien. */
    private static final int DODGED = 2;
    /** Entre qué segundos tiene que quedar sabiéndolo, y cuánto más tiene que costar sin saberlo. */
    private static final int SHORT = 20, LONG = 150;
    private static final double WORTH = 1.25;
    /** A qué distancia se le pega: dentro de su pala, con sitio para apartarse. */
    private static final double ARM = 2.3;

    private FurnadoomTests() {}

    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    /** Lo que dice {@link FurnadoomEntity.Act} es lo que dura su animación, y están todas las posturas. */
    @GameTest(template = FLOOR)
    public static void gesturesMatchTheModel(GameTestHelper helper) throws Exception {
        String base = "/assets/" + MyHunterXH.MOD_ID + "/", body = FurnadoomEntity.BODY;
        for (String file : new String[] {"geo/entity/" + body + ".geo.json", "textures/entity/" + body + ".png", "textures/entity/" + body + "_glowmask.png"}) {
            check(helper, FurnadoomTests.class.getResource(base + file) != null, "Falta " + file);
        }
        JsonObject clips;
        try (var in = new InputStreamReader(FurnadoomTests.class.getResourceAsStream(base + "animations/entity/" + body + ".animation.json"), StandardCharsets.UTF_8)) {
            clips = JsonParser.parseReader(in).getAsJsonObject().getAsJsonObject("animations");
        }
        for (String still : new String[] {"idle", "walk", "sit", "kneel"}) check(helper, clips.has(still), "Furnadoom no sabe hacer " + still);
        for (FurnadoomEntity.Act act : FurnadoomEntity.Act.values()) {
            check(helper, clips.has(act.clip), "Furnadoom no sabe hacer " + act.clip);
            long ticks = Math.round(clips.getAsJsonObject(act.clip).get("animation_length").getAsDouble() * 20);
            check(helper, act.length == ticks && act.hit < ticks, act + ": dura " + act.length + " y en su animación, " + ticks);
        }
        helper.succeed();
    }

    /** El combate entero, tres veces seguidas, y lo que pasa después. */
    @GameTest(template = FLOOR, batch = "towns_furnadoom", timeoutTicks = 16_000)
    public static void fromSleepToFriend(GameTestHelper helper) {
        Bout bout = new Bout(helper);
        helper.onEachTick(bout::tick);
    }

    /** Cómo se juega cada vez. */
    private enum Play {
        /** No se mueve. */
        STILL("quieto"),
        /** Esquiva, y pega siempre desde atrás: sin darse cuenta de nada. */
        BEHIND("por detrás"),
        /** Esquiva, se pone delante y guarda los Hatsus para cuando abre el horno. */
        AHEAD("por delante");

        final String says;

        Play(String says) { this.says = says; }
    }

    private static final class Bout {
        final GameTestHelper helper;
        final Visit v;
        final ServerPlayer p;
        final double floor;
        Play play = Play.STILL;
        FurnadoomFight fight;
        Hand hand;
        int ticks, hits, waited, blind;
        float last, low, life;
        boolean after, reopened, done;
        final StringBuilder blows = new StringBuilder();
        /** Lo que ha durado cada vez. */
        final int[] spent = new int[Play.values().length];

        Bout(GameTestHelper helper) {
            this.helper = helper;
            v = new Visit(helper, Calderas.Kind.DARK, HUNTER);
            p = v.p;
            floor = v.at(CalderaPlans.WATCH).getY();
            v.stand(CalderaPlans.WATCH[0], CalderaPlans.WATCH[1], CalderaPlans.WATCH[2] + 4);
        }

        Vec3 home() { return Vec3.atBottomCenterOf(v.at(CalderaPlans.WATCH)); }

        void tick() {
            if (done) return;
            p.doTick(); // sin conexión real nadie le hace avanzar
            p.getFoodData().setFoodLevel(18);
            for (EquipmentSlot slot : EquipmentSlot.values()) p.getItemBySlot(slot).setDamageValue(0);
            FurnadoomEntity it = Towns.furnadoom();
            if (after) befriend(it);
            else if (fight == null) begin(it);
            else fights(it);
        }

        /** La espera dormida y en su sitio, la toca y se levanta. */
        void begin(FurnadoomEntity it) {
            if (it == null || it.isRemoved() || it.mood() != Mood.ASLEEP || StoryEncounters.current(p) != null) {
                check(helper, ++waited < 600, "Furnadoom no está dormida en su sitio: " + (it == null ? "no sale" : it.mood() + " en " + it.position()));
                return;
            }
            check(helper, it.position().distanceTo(home()) < 0.1, "Está a " + it.position().distanceTo(home()) + " bloques de su sitio");
            check(helper, v.level.noCollision(it), "No cabe donde está sentada");
            check(helper, !it.shouldBeSaved() && !Boss.is(it) && Aim.friend(p, it), "Dormida se guarda, cuenta como jefa o se le apunta");
            check(helper, !it.hurt(v.level.damageSources().magic(), 50) && it.getHealth() == it.getMaxHealth(), "Dormida le entra el daño");
            waited = ticks = hits = blind = 0;
            blows.setLength(0);
            p.removeAllEffects();
            p.setHealth(p.getMaxHealth());
            v.cap().setCurrentAura(v.cap().getMaxAura());
            Stances.enter(p, v.cap(), NenTechnique.TEN);
            v.stand(CalderaPlans.WATCH[0], CalderaPlans.WATCH[1], CalderaPlans.WATCH[2] + 4);
            p.interactOn(it, InteractionHand.MAIN_HAND);
            check(helper, StoryEncounters.current(p) instanceof FurnadoomFight, "Al tocarla no se despierta");
            fight = (FurnadoomFight) StoryEncounters.current(p);
            check(helper, fight.machine() == it && it.isFighting() && Boss.is(it) && !Aim.friend(p, it), "Al despertar cambia de cuerpo, no cuenta como jefa o no se le puede apuntar");
            check(helper, v.cap().getBestiaryDiscovered().contains(FurnadoomEntity.ID) && RivalSheets.read(p, it).type() == null, "No entra en el Bestiario, o tiene tipo de Nen");
            last = low = p.getHealth();
            life = 1;
        }

        void fights(FurnadoomEntity it) {
            ticks++;
            float now = p.getHealth();
            if (now < last - 0.5F) {
                hits++;
                blows.append(String.format(Locale.ROOT, " [t%d: %.0f %% a %.1f]", ticks, (last - now) * 100 / p.getMaxHealth(), p.position().distanceTo(fight.machine().position())));
            }
            last = now;
            low = Math.min(low, now);
            check(helper, it == fight.machine() && it.isAlive(), "Furnadoom muere, o la cambian por otra");
            if (fight.isWon() || StoryEncounters.current(p) != fight) {
                end(it);
                return;
            }
            life = it.getHealth() / it.getMaxHealth();
            check(helper, ticks < 20 * 300, play + ": no acaba nunca (le queda un " + Math.round(life * 100) + " %)");
            if (play == Play.STILL) {
                p.setPos(p.getX(), floor, p.getZ());
                return;
            }
            NenTechnique want = play == Play.AHEAD && fight.isOpen() ? NenTechnique.REN : NenTechnique.TEN;
            if (v.cap().getActiveTechnique() != want) Stances.enter(p, v.cap(), want);
            walk(it);
            if (!fight.isOn()) return;
            if (hand == null) hand = Hand.fighting(p);
            hand.strike(it);
            if (play == Play.BEHIND || fight.isOpen()) hand.shoot(it);
        }

        /** Se aparta de lo que va a caer por el camino más corto; si no hay nada, se pone donde le quiere pegar, dando la vuelta sin cruzarse con ella. */
        void walk(FurnadoomEntity it) {
            Vec3 from = new Vec3(p.getX(), floor, p.getZ()), to = from, c = new Vec3(it.getX(), floor, it.getZ());
            if (fight.field().isDanger(from, REACT)) to = way(from);
            else {
                double want = Math.toRadians(it.getYRot() + (play == Play.AHEAD ? 0 : 180)), now = Math.atan2(c.x - from.x, from.z - c.z); // hacia dónde está desde ella
                double off = Math.atan2(Math.sin(want - now), Math.cos(want - now)), turn = Math.clamp(off, -0.5, 0.5);
                Vec3 spot = c.add(-Math.sin(now + turn) * ARM, 0, Math.cos(now + turn) * ARM), way = spot.subtract(from);
                if (way.length() > 0.1) {
                    Vec3 near = from.add(way.normalize().scale(Math.min(RUN, way.length())));
                    if (!fight.field().isDanger(near, REACT) && fits(near)) to = near;
                }
            }
            p.setPos(to.x, floor, to.z);
            p.setDeltaMovement(Vec3.ZERO);
        }

        Vec3 way(Vec3 from) {
            Vec3 best = null;
            for (int i = 0; i < 32; i++) {
                Vec3 step = new Vec3(Math.cos(i * Math.PI / 16), 0, Math.sin(i * Math.PI / 16));
                for (double d = 0.5; d < 9; d += 0.5) {
                    Vec3 to = from.add(step.scale(d));
                    if (!fits(to)) break;
                    if (fight.field().isDanger(to, REACT) || !fight.field().isSafeWalk(from, step, d, RUN, REACT) || best != null && best.distanceTo(from) <= d) continue;
                    best = to;
                    break;
                }
            }
            if (best == null) {
                blind++;
                return from;
            }
            return from.add(best.subtract(from).normalize().scale(Math.min(RUN, best.distanceTo(from))));
        }

        boolean fits(Vec3 at) { return v.level.noCollision(p, p.getDimensions(p.getPose()).makeBoundingBox(at).deflate(0.01)); }

        void end(FurnadoomEntity it) {
            boolean won = fight.isWon();
            int paid = fight.paid(), blowsGiven = hand == null ? 0 : hand.blows, casts = hand == null ? 0 : hand.casts;
            if (hand != null) hand.end();
            hand = null;
            spent[play.ordinal()] = ticks;
            MyHunterXH.LOGGER.info("FURNADOOM nivel {} {}: {} en {} s, {} golpes, baja a {} % de vida; abre el horno {} veces, {} golpes y {} Hatsus suyos, y le queda un {} %", HUNTER, play.says,
                    won ? "gana" : "pierde", ticks / 20, hits, Math.round(low * 100 / p.getMaxHealth()), fight.opened(), blowsGiven, casts, Math.round(life * 100));
            if (play != Play.STILL && hits > 0) MyHunterXH.LOGGER.info("FURNADOOM golpes {}:{} ({} ticks sin salida)", play.says, blows, blind);
            check(helper, p.isAlive(), "Furnadoom mata a quien pierde");
            fight = null;
            switch (play) {
                case STILL -> {
                    check(helper, !won && hits > 2 && !Towns.isFriend(v.level), "Quien se queda quieto no pierde");
                    check(helper, it.mood() == Mood.LEAVING, "Al ganar no vuelve a su sitio");
                    play = Play.BEHIND; // y antes de empezar otra vez, que llegue andando y se siente
                }
                case BEHIND -> {
                    check(helper, won, "No se le gana por detrás aunque se esquive (le queda un " + Math.round(life * 100) + " %)");
                    check(helper, Towns.isFriend(v.level) && it.mood() == Mood.BEATEN, "Vencida no hinca la rodilla, o no se guarda");
                    check(helper, paid > 0, "Ganarle no da experiencia");
                    Towns.watch(v.level, false);
                    play = Play.AHEAD;
                }
                case AHEAD -> {
                    check(helper, won, "No se le gana sabiendo cómo (le queda un " + Math.round(life * 100) + " %)");
                    check(helper, hits <= DODGED, "Da " + hits + " golpes a quien los esquiva todos:" + blows);
                    check(helper, ticks / 20 >= SHORT && ticks / 20 <= LONG, "Dura " + ticks / 20 + " s");
                    check(helper, spent[Play.BEHIND.ordinal()] >= ticks * WORTH, "Saberlo casi no ayuda: " + spent[Play.BEHIND.ordinal()] / 20 + " s sin saberlo y " + ticks / 20 + " sabiéndolo");
                    check(helper, it.mood() == Mood.BEATEN, "No hinca la rodilla");
                    after = true;
                    waited = 0;
                }
            }
        }

        /** Habla, se levanta y se queda. Y al volver a entrar, ahí sigue. */
        void befriend(FurnadoomEntity it) {
            if (it != null) check(helper, it.isAlive() && !it.isFighting() && it.mood() != Mood.ASLEEP && it.mood() != Mood.LEAVING, "De aliada no se queda: " + it.mood());
            if (StoryEncounters.current(p) != null || it == null || it.mood() != Mood.FRIEND || Speech.isListening(p)) {
                check(helper, ++waited < 1200, "No llega a ser de los tuyos: " + (it == null ? "no sale" : it.mood()));
                return;
            }
            waited = 0;
            check(helper, Towns.isFriend(v.level) && !Towns.isWatched(p), "Vencida, la misión sigue abierta");
            check(helper, !it.hurt(v.level.damageSources().playerAttack(p), 50) && it.getHealth() == it.getMaxHealth(), "De aliada se le puede hacer daño");
            check(helper, Aim.friend(p, it) && !Boss.is(it) && it.getTarget() == null, "De aliada se le apunta, cuenta como jefa o va a por alguien");
            p.interactOn(it, InteractionHand.MAIN_HAND);
            check(helper, StoryEncounters.current(p) == null && Speech.isListening(p), "Al hablarle no contesta, o vuelve a pelear");
            if (!reopened) {
                reopened = true;
                Towns.reload(v.level, v.spot);
                check(helper, Towns.furnadoom() == null && it.isRemoved(), "Al cerrar la partida se queda una suelta");
                return;
            }
            done = true;
            MyHunterXH.LOGGER.info("FURNADOOM de aliada: sigue ahí al volver a abrir la partida, a {} bloques de su sitio", String.format(Locale.ROOT, "%.1f", it.position().distanceTo(home())));
            v.bye();
            check(helper, it.isRemoved(), "Se queda suelta al irse todo el mundo");
            helper.succeed();
        }
    }

    /** Lo que se aprende mirando tiene que notarse, y la Tarjeta, decir el nivel que aquí se juega. */
    @GameTest(template = FLOOR)
    public static void itsRuleIsWorthIt(GameTestHelper helper) {
        NenConfig c = NenConfig.COMMON;
        check(helper, c.furnadoomWide.get() > 2 * c.furnadoomShut.get(), "Con el horno abierto casi le entra lo mismo que cerrado");
        check(helper, c.furnadoomLevel.get() == HUNTER, "La Tarjeta dice que es para otro nivel que el que se juega aquí");
        helper.succeed();
    }
}
