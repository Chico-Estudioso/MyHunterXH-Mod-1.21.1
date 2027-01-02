package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.common.registry.ModWorldNpcs.NpcDef;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.foe.LongShot;
import com.myhunterxh.foe.Mending;
import com.myhunterxh.foe.Poacher;
import com.myhunterxh.foe.Riposte;
import com.myhunterxh.foe.Snares;
import com.myhunterxh.foe.Whistle;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.in.Prick;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.nen.technique.KoHandler;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.phone.Bestiary;
import com.myhunterxh.squad.Poachers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Los cazadores furtivos, uno a uno: que lo que hace cada papel se note, que quien reacciona a tiempo no lo pague y que a quien no, no lo mate. Sus campamentos, en
 * {@link SquadTests}; lo que aguantan y pegan, en {@link FoeTests} y {@link LooseTests}.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PoacherTests {

    private static final String FLOOR = "test_floor", BATCH = "furtivos";
    private static final int FAR = 63_000, APART = 512, LONG = 2_000;

    private PoacherTests() {}

    @SuppressWarnings("unchecked")
    private static EntityType<WorldNpcEntity> type(String id) { return (EntityType<WorldNpcEntity>) BuiltInRegistries.ENTITY_TYPE.get(MyHunterXH.id(id)); }

    // ── Sin pelear ────────────────────────────────────────────────────────────

    /** Las veinte caras están, cada papel sale en todas las listas, todo lo que dicen está escrito y ninguno pega más que el de hoy de su nivel. */
    @GameTest(template = FLOOR)
    public static void theyAreWritten(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        Language texts = Language.getInstance();
        Set<String> skins = new HashSet<>();
        Map<String, String> like = Map.of("furtivo_novato", "delincuente_nen", "furtivo_trampero", "asesino_sueldo", "furtivo_rastreador", "asesino_sueldo", "furtivo_tirador", "mercenario_elite",
                "furtivo_medico", "mercenario_elite", "furtivo_duelista", "mercenario_elite", "furtivo_mando", "guardia_real");
        for (String id : Poachers.kinds()) {
            NpcDef def = ModWorldNpcs.npcDef(id);
            if (def == null || !def.hostile() || def.requiredRank() == null || !def.hasNen()) {
                wrong.add(id + " no es un enemigo con Nen y con su rango");
                continue;
            }
            NpcDef today = ModWorldNpcs.npcDef(like.get(id));
            if (def.damage() > today.damage()) wrong.add(id + " pega " + def.damage() + " y " + like.get(id) + ", " + today.damage());
            if (FoeGrowth.startLevel(def) > FoeGrowth.startLevel(today) + 2) wrong.add(id + " sale a otro nivel que " + like.get(id));
            if (Bestiary.byId(id) == null) wrong.add(id + " no tiene ficha");
            if (PreyBook.of(type(id)) == null) wrong.add(id + " no deja nada al cazarlo");
            WorldNpcEntity one = Objects.requireNonNull(type(id).create(helper.getLevel()));
            if (!(one.knack() instanceof Poacher)) wrong.add(id + " no hace nada suyo");
            if (!texts.has("item.myhunterxh." + id + "_spawn_egg") || !texts.has("entity.myhunterxh." + id)) wrong.add("Falta el nombre de " + id);
            List<Poachers.Face> faces = Poachers.faces(id);
            for (int i = 0; i < faces.size(); i++) {
                Poachers.Face face = faces.get(i);
                if (!skins.add(face.skin())) wrong.add("La cara " + face.skin() + " la llevan dos");
                if (PoacherTests.class.getResource("/assets/" + MyHunterXH.MOD_ID + "/" + face.texture().getPath()) == null) wrong.add("Falta la skin " + face.texture());
                if (!texts.has("entity.myhunterxh." + id + face.name())) wrong.add("Falta entity.myhunterxh." + id + face.name());
                one.setFace(i);
                if (!one.getTextureLocation().equals(face.texture())) wrong.add(id + " con la cara " + i + " sale con " + one.getTextureLocation());
            }
            one.discard();
        }
        if (skins.size() != 20) wrong.add("Son " + skins.size() + " caras");
        for (String key : new String[] {"foe_whistles", "foe_snare", "foe_snare_veiled", "foe_snared", "foe_tracks", "foe_aims", "foe_mends", "foe_waits", "foe_net", "foe_netted"})
            for (String where : new String[] {"combat", "tutorial"}) if (!texts.has(where + ".myhunterxh." + key)) wrong.add("Falta " + where + ".myhunterxh." + key);
        for (String key : new String[] {"foe_whistle_cut", "foe_marked", "foe_aim_cut", "foe_mend_cut", "foe_parried", "foe_open", "foe_lost"}) if (!texts.has("combat.myhunterxh." + key)) wrong.add("Falta combat.myhunterxh." + key);
        var woods = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getTag(TagKey.create(Registries.BIOME, MyHunterXH.id("poachers")));
        if (woods.isEmpty() || woods.get().size() < 10) wrong.add("No acampan en ningún sitio: " + woods);
        if (!wrong.isEmpty()) helper.fail(String.join("; ", wrong));
        helper.succeed();
    }

    // ── Con alguien delante ───────────────────────────────────────────────────

    /** Alguien en su llano, a quien se le devuelve la vida en cada tick, y los que le traigan, sin sus costumbres: aquí se mira lo que es solo suyo. */
    private abstract static class Scene extends Walker {
        WorldNpcEntity foe;
        int round, t = -1;
        /** La parte de la vida que le han quitado en este tick, y la de toda la vuelta. */
        double now, lost;

        Scene(GameTestHelper helper, int place, int hunter) { super(helper, new BlockPos(FAR, 0, FAR + place * APART), hunter, HunterRole.HUNTER); }

        final WorldNpcEntity bring(String id, double dx, double dz) {
            WorldNpcEntity e = Objects.requireNonNull(type(id).spawn(level, BlockPos.containing(mid.add(dx, 0, dz)), MobSpawnType.COMMAND));
            e.setPos(mid.add(dx, 0, dz));
            e.setPersistenceRequired();
            e.mind().only(Set.of());
            FoeGrowth.meet(e, p);
            return e;
        }

        /** Quieto en su sitio: lo que se mira es lo suyo, no si llega. */
        final void pin(WorldNpcEntity e, double dx, double dz) {
            e.setPos(mid.add(dx, 0, dz));
            e.setDeltaMovement(Vec3.ZERO);
        }

        final void zetsu(boolean on) { Stances.enter(p, cap(), on ? NenTechnique.ZETSU : NenTechnique.TEN); }

        final void next() {
            round++;
            t = -1;
            lost = 0;
            p.removeAllEffects();
        }

        final void log(String what, Object... with) { MyHunterXH.LOGGER.info("FURTIVO {}", String.format(Locale.ROOT, what, with)); }

        @Override
        final void begin() {}

        @Override
        final void tick() {
            t++;
            now = Math.max(0, p.getMaxHealth() - p.getHealth()) / p.getMaxHealth();
            lost += now;
            play();
            p.setHealth(p.getMaxHealth());
        }

        abstract void play();
    }

    /** Silbando se le corta con un golpe. Si acaba, los demás vienen y el Zetsu no esconde hasta que se pasa. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theWhistleCallsTheOthers(GameTestHelper helper) {
        new Scene(helper, 0, 23) {
            WorldNpcEntity other;
            int blew, called;

            @Override
            void play() {
                NenConfig c = NenConfig.COMMON;
                if (t == 0) {
                    stand(0, 10);
                    zetsu(false);
                    if (foe == null) foe = bring("furtivo_novato", 0, 0);
                    foe.setTarget(p);
                    foe.knack().hurry();
                    blew = called = 0;
                }
                pin(foe, 0, 0);
                if (other != null) pin(other, 0, -5);
                Whistle whistle = (Whistle) foe.knack();
                if (whistle.isBlowing()) blew++;
                if (round == 0) {
                    check(t < 60, "No silba");
                    if (blew == REACT) {
                        hit(foe, 1);
                        foe.setHealth(Math.max(1, foe.getHealth()));
                    }
                    if (blew < REACT || whistle.isBlowing()) return;
                    check(!Whistle.marks(p), "Le cortan el silbido y señala igual");
                    next();
                    return;
                }
                if (blew == 1 && other == null) { // ya con el aura apagada: si va a por alguien es porque se lo han dicho
                    zetsu(true);
                    other = bring("furtivo_trampero", 0, -5);
                }
                if (!Whistle.marks(p) && called == 0) {
                    check(other == null || other.getTarget() == null, "Lo ve en Zetsu a quince bloques");
                    check(t < 80, "No acaba de silbar");
                    return;
                }
                if (++called == 2) check(other.getTarget() == p, "Lo señala y el otro no se entera");
                if (called == c.poachMarkTicks.get() - 10) check(foe.getTarget() == p && other.getTarget() == p, "Señalado, lo pierden de vista");
                if (called < c.poachMarkTicks.get() + c.poachLose.get() + 15) return;
                check(foe.getTarget() == null && other.getTarget() == null, "Se acaba la señal, sigue en Zetsu y van a por él igual");
                log("novato: silba %d ticks, señala %d y en Zetsu lo olvidan %d después", blew, c.poachMarkTicks.get(), c.poachLose.get());
                foe.discard();
                other.discard();
                finish();
            }
        }.run();
    }

    /** El cepo se ve y se esquiva; quien se queda encima, no anda un momento. A quien puede mirar con Gyo se lo esconden, y con la punzada le da tiempo. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void snaresAreForTheCareless(GameTestHelper helper) {
        new Scene(helper, 1, 12) {
            boolean caught;

            @Override
            void play() {
                int after = NenConfig.COMMON.poachSnareArm.get() + Prick.delay(p) + 20;
                if (t == 0) {
                    if (round == 2) FoeTests.at(p, 30);
                    if (foe != null) foe.discard();
                    foe = bring("furtivo_trampero", 0, 0);
                    foe.setNoAi(true); // que ponga solo el que se le diga
                    foe.setTarget(p);
                    stand(0, 3);
                    check(Prick.canAnswer(p) == round >= 2, "Mirando o no mirando, en la vuelta " + round);
                    caught = false;
                    foe.knack().cast(0);
                    check(((Snares) foe.knack()).laid() == 1, "No pone el cepo");
                    return;
                }
                boolean moves = round % 2 == 0;
                caught |= p.hasEffect(ModEffects.BOUND);
                if (moves && t > REACT) step(mid.add(4, 0, 3), 0);
                if (t < after) return;
                check(caught != moves, "En la vuelta " + round + (moves ? " se aparta y lo pilla" : " se queda encima y no lo pilla"));
                check((lost == 0) == moves, "En la vuelta " + round + " le quita " + lost);
                check(lost < 0.15, "Un cepo quita " + lost);
                if (!moves) log("trampero%s: pisar un cepo quita el %.1f %% de la vida a nivel %d", round == 3 ? " con In" : "", 100 * lost, cap().getHunterLevel());
                if (round < 3) {
                    next();
                    return;
                }
                foe.discard();
                finish();
            }
        }.run();
    }

    /** Con el aura apagada sigue a quien anda sin cuidado, avisando antes, y pierde a quien se para. Agachado no lo encuentra nunca. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theTrackerFollowsSteps(GameTestHelper helper) {
        new Scene(helper, 2, 30) {
            double turn;

            private void walk(double speed) {
                turn += speed / 10;
                p.setPos(mid.add(Math.sin(turn) * 10, 0, Math.cos(turn) * 10));
            }

            @Override
            void play() {
                if (foe == null) {
                    walk(0);
                    zetsu(true);
                    foe = bring("furtivo_rastreador", 0, 0);
                }
                pin(foe, 0, 0);
                switch (round) {
                    case 0 -> {
                        p.setShiftKeyDown(true);
                        walk(WALK * 0.3);
                        check(foe.getTarget() == null, "Agachado y en Zetsu, lo encuentra a los " + t + " ticks");
                        if (t < 120) return;
                        p.setShiftKeyDown(false);
                        next();
                    }
                    case 1 -> {
                        walk(WALK);
                        check(t < 60, "Andando sin cuidado, no lo encuentra");
                        if (foe.getTarget() != p) return;
                        check(t > REACT, "Lo encuentra sin que dé tiempo a parar: " + t);
                        log("rastreador: andando en Zetsu lo encuentra a los %d ticks", t);
                        next();
                    }
                    default -> {
                        check(t < 200, "Se queda quieto y no lo pierde");
                        if (foe.getTarget() != null) return;
                        log("rastreador: parándose, lo pierde a los %d ticks", t);
                        foe.discard();
                        finish();
                    }
                }
            }
        }.run();
    }

    /** El tiro: cuando la línea se queda quieta, da tiempo a apartarse. Quien se queda se lo come, pero no lo mata; y pegándole mientras apunta no sale. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theShotGoesWhereItWas(GameTestHelper helper) {
        new Scene(helper, 3, 30) {
            int locked, aimed;

            @Override
            void play() {
                if (t == 0) {
                    stand(0, 12);
                    if (foe == null) foe = bring("furtivo_tirador", 0, 0);
                    foe.setTarget(p);
                    foe.knack().hurry();
                    locked = aimed = 0;
                }
                pin(foe, 0, 0);
                level.getEntitiesOfClass(Projectile.class, foe.getBoundingBox().inflate(20), a -> a.getOwner() == foe).forEach(a -> a.discard()); // las corrientes no cuentan
                LongShot shot = (LongShot) foe.knack();
                if (shot.isAiming()) aimed++;
                if (shot.isLocked()) locked++;
                check(t < 200, "No apunta");
                if (aimed == 0) {
                    lost = 0;
                    return;
                }
                if (round == 1 && locked > REACT) step(mid.add(6, 0, 12), 0);
                if (round == 2 && aimed == REACT) {
                    hit(foe, 1);
                    foe.setHealth(Math.max(1, foe.getHealth()));
                }
                if (shot.isAiming()) return;
                switch (round) {
                    case 0 -> {
                        check(lost > 0, "Quieto, no le da");
                        check(lost < 0.25, "Un tiro quita " + lost);
                        log("tiradora: el tiro quita el %.1f %% de la vida a nivel 30; apunta %d ticks y los últimos %d ya no se mueve", 100 * lost, aimed, locked);
                        next();
                    }
                    case 1 -> {
                        check(lost == 0, "Se aparta a tiempo y le da: " + lost);
                        next();
                    }
                    default -> {
                        check(lost == 0 && locked == 0, "Le pegan mientras apunta y dispara igual");
                        foe.discard();
                        finish();
                    }
                }
            }
        }.run();
    }

    /** La cura se corta pegándole, devuelve lo que dice y solo se hace una vez. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theMedicHealsOnce(GameTestHelper helper) {
        new Scene(helper, 4, 30) {
            WorldNpcEntity friend;
            int mended;

            private void hurt(double to) { friend.setHealth((float) (friend.getMaxHealth() * to)); }
            private double life() { return friend.getHealth() / friend.getMaxHealth(); }

            @Override
            void play() {
                NenConfig c = NenConfig.COMMON;
                if (foe == null) {
                    stand(0, 8);
                    foe = bring("furtivo_medico", 0, 0);
                    friend = bring("furtivo_trampero", 4, 0);
                }
                if (t == 0) {
                    foe.setTarget(p);
                    friend.setTarget(p);
                    hurt(0.3);
                    mended = 0;
                }
                pin(foe, 0, 0);
                pin(friend, 4, 0);
                Mending heal = (Mending) foe.knack();
                if (heal.isMending()) mended++;
                switch (round) {
                    case 0 -> {
                        check(t < 60, "No cura a nadie");
                        if (mended == REACT) hit(foe, 1);
                        if (mended < REACT || heal.isMending()) return;
                        check(!heal.isSpent() && life() < 0.35, "Le cortan la cura y cura igual: " + life());
                        next();
                    }
                    case 1 -> {
                        check(t < c.poachMendRest.get() + c.poachMendTicks.get() + 40, "No lo vuelve a intentar");
                        if (!heal.isSpent()) return;
                        check(Math.abs(life() - 0.3 - c.poachMendHeals.get()) < 0.05, "Le devuelve " + (life() - 0.3));
                        log("médico: tarda %d ticks y le devuelve el %.0f %% de la vida", mended, 100 * (life() - 0.3));
                        next();
                    }
                    default -> {
                        check(mended == 0, "Cura dos veces en la misma pelea");
                        if (t < 200) return;
                        foe.discard();
                        friend.discard();
                        finish();
                    }
                }
            }
        }.run();
    }

    /** En guardia para el golpe y lo devuelve, y un paso atrás basta. Si no caes se queda al descubierto. Ni un Hatsu ni un Ko se paran. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theDuelistWantsYourBlow(GameTestHelper helper) {
        new Scene(helper, 5, 30) {
            int answered;

            @Override
            void play() {
                if (foe == null) foe = bring("furtivo_duelista", 0, 0);
                pin(foe, 0, 0);
                Riposte guard = (Riposte) foe.knack();
                if (t == 0) {
                    foe.removeAllEffects();
                    foe.setHealth(foe.getMaxHealth());
                    foe.setTarget(p);
                    stand(0, 2);
                    guard.raise();
                    answered = 0;
                    return;
                }
                if (t == 1) lost = 0;
                float full = foe.getMaxHealth();
                switch (round) {
                    case 0, 1 -> { // pegarle: la primera vez se aparta, la segunda no
                        if (t == 5) {
                            hit(foe, 2);
                            check(foe.getHealth() == full && guard.isAnswering() && !guard.isUp(), "En guardia, el golpe le entra");
                        }
                        if (t < 5) return;
                        answered++;
                        if (round == 0 && answered > REACT) step(mid.add(0, 0, 8), 0);
                        if (guard.isAnswering()) return;
                        check(t < 60 && (lost > 0) == (round == 1), (round == 0 ? "Se aparta y le da: " : "Se queda y no le da: ") + lost);
                        check(lost < 0.25, "Devuelto quita " + lost);
                        if (round == 1) log("duelista: devuelto, quita el %.1f %% de la vida a nivel 30 y avisa %d ticks antes", 100 * lost, NenConfig.COMMON.poachAnswerTicks.get());
                        next();
                    }
                    case 2 -> {
                        check(t <= NenConfig.COMMON.poachGuardTicks.get() + 5, "No baja la guardia");
                        if (guard.isUp()) return;
                        check(foe.hasEffect(ModEffects.EXPOSED), "No le pegan y no se queda al descubierto");
                        float had = foe.getHealth();
                        hit(foe, 2);
                        float open = had - foe.getHealth();
                        foe.removeAllEffects();
                        foe.setHealth(full);
                        hit(foe, 2);
                        check(open > full - foe.getHealth(), "Al descubierto le entra lo mismo");
                        log("duelista: al descubierto un golpe le quita %.2f en vez de %.2f", open, full - foe.getHealth());
                        next();
                    }
                    case 3 -> {
                        HatsuTechnique.asHatsu(() -> hit(foe, 2));
                        check(foe.getHealth() < full && !guard.isAnswering(), "Para un Hatsu");
                        next();
                    }
                    default -> {
                        KoHandler.arm(p, cap(), 0);
                        hit(foe, 1);
                        check(foe.getHealth() < full && !guard.isUp() && !guard.isAnswering() && foe.hasEffect(ModEffects.EXPOSED), "Un Ko no le rompe la guardia");
                        foe.discard();
                        finish();
                    }
                }
            }
        }.run();
    }

    /** De la red se sale andando deprisa, también de las dos de la jefa; a quien se queda lo frena, y no le quita nada. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theNetCanBeLeft(GameTestHelper helper) {
        new Scene(helper, 6, 45) {
            boolean caught;

            @Override
            void play() {
                if (t == 0) {
                    if (foe != null) foe.discard();
                    foe = bring("furtivo_mando", 0, 0);
                    if (round == 2) foe.setFace(Poachers.faces("furtivo_mando").size() - 1);
                    check(Poachers.isBoss(foe) == (round == 2), "La jefa no es quien tiene que ser");
                    foe.setTarget(p);
                    stand(0, 6);
                    foe.knack().cast(0);
                    caught = false;
                }
                pin(foe, 0, 0);
                caught |= p.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
                if (round > 0 && t > REACT) step(mid.add(0, 0, 60), 0);
                if (t < NenConfig.COMMON.poachNetTicks.get() * 2 + 20) return;
                check(caught == (round == 0), round == 0 ? "Se queda y no lo pilla" : "Corre y lo pilla, en la vuelta " + round);
                if (round < 2) {
                    next();
                    return;
                }
                foe.discard();
                finish();
            }
        }.run();
    }
}
