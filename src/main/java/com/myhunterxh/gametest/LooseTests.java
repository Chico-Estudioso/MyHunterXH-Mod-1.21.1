package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.common.registry.ModWorldNpcs.NpcDef;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.events.NenSpawnGate;
import com.myhunterxh.foe.Awakening;
import com.myhunterxh.foe.Bulwark;
import com.myhunterxh.foe.Habits;
import com.myhunterxh.foe.Pursuit;
import com.myhunterxh.foe.Words;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.island.IslandFoes;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.RivalSheet.Verdict;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.nen.system.RivalSheets;
import com.myhunterxh.nen.technique.Hiding;
import com.myhunterxh.nen.technique.KoHandler;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.nen.technique.ZetsuHandler;
import com.myhunterxh.phone.Bestiary;
import com.myhunterxh.squad.Poachers;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.SpeechLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Los que salen sueltos por el mundo: los cinco de la curva D hacen lo suyo, se les puede ganar, no salen antes de tiempo, y cuánto cuesta una pelea
 * entera contra cada uno. Lo que aguantan y pegan golpe a golpe, en {@link FoeTests}.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LooseTests {

    private static final String FLOOR = "test_floor", BATCH = "sueltos", FIGHTS = "sueltos_peleas";
    private static final int FAR = -92_000, APART = 512, LONG = 4_000;

    private LooseTests() {}

    /** Los cinco: suben de nivel a su ritmo. */
    private static Set<String> five() { return NenConfig.COMMON.foeOwnGrowth.keySet(); }

    @SuppressWarnings("unchecked")
    private static EntityType<WorldNpcEntity> type(String id) { return (EntityType<WorldNpcEntity>) BuiltInRegistries.ENTITY_TYPE.get(MyHunterXH.id(id)); }

    // ── Sin pelear ────────────────────────────────────────────────────────────

    /** Están en todas las listas donde tienen que estar, y todo lo que dicen está escrito. */
    @GameTest(template = FLOOR)
    public static void theFiveAreWritten(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        Language texts = Language.getInstance();
        if (five().size() != 5) wrong.add("Son " + five().size());
        for (String id : five()) {
            NpcDef def = ModWorldNpcs.npcDef(id);
            if (def == null || !def.hostile() || def.requiredRank() == null) {
                wrong.add(id + " no es un enemigo con su rango");
                continue;
            }
            if (Bestiary.byId(id) == null) wrong.add(id + " no tiene ficha");
            if (Habits.of(id).isEmpty()) wrong.add(id + " no tiene costumbres");
            if (PreyBook.of(type(id)) == null) wrong.add(id + " no deja nada al cazarlo");
            for (String key : new String[] {"entity.myhunterxh." + id, "item.myhunterxh." + id + "_spawn_egg"}) if (!texts.has(key)) wrong.add("Falta " + key);
        }
        for (String key : new String[] {"foe_wakes", "foe_guard", "foe_guard_broken", "foe_chases", "foe_lost"}) if (!texts.has("combat.myhunterxh." + key)) wrong.add("Falta combat.myhunterxh." + key);
        for (String key : new String[] {"foe_wakes", "foe_guard", "foe_chases"}) if (!texts.has("tutorial.myhunterxh." + key)) wrong.add("Falta tutorial.myhunterxh." + key);
        if (!wrong.isEmpty()) helper.fail(String.join("; ", wrong));
        helper.succeed();
    }

    // ── Con alguien delante ───────────────────────────────────────────────────

    /** Alguien en su llano, a quien no le pasa nada, y uno solo de los cinco, sin sus costumbres: aquí se mira lo que es solo suyo. */
    private abstract static class Scene extends Walker {
        WorldNpcEntity foe;
        int round, t = -1;

        Scene(GameTestHelper helper, int place, int hunter) { super(helper, new BlockPos(FAR, 0, FAR + place * APART), hunter, HunterRole.HUNTER); }

        final void bring(String id, double dz) {
            if (foe != null) foe.discard();
            foe = Objects.requireNonNull(type(id).spawn(level, BlockPos.containing(mid.add(0, 0, dz)), MobSpawnType.COMMAND));
            foe.setPos(mid.add(0, 0, dz));
            foe.setPersistenceRequired();
            foe.mind().only(Set.of());
            FoeGrowth.meet(foe, p);
            foe.setTarget(p);
        }

        /** Lo que le quita un golpe de tanto, y se le devuelve. */
        final float costs(float amount) {
            float had = foe.getHealth();
            hit(foe, amount);
            float lost = had - foe.getHealth();
            foe.setHealth(had);
            return lost;
        }

        final INenCapability its() { return NenCapabilityProvider.get(foe); }

        final void next() {
            round++;
            t = -1;
        }

        @Override
        final void begin() {}

        @Override
        final void tick() {
            t++;
            play();
            p.setHealth(p.getMaxHealth());
        }

        abstract void play();
    }

    /** Lleva el Nen sin encender, se para a la vista de todos para encenderlo, y mientras tanto le entra más. Contra quien empieza, no lo lleva. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void oneWakesInFrontOfYou(GameTestHelper helper) {
        new Scene(helper, 0, 30) {
            int stood;
            float asleep;
            Vec3 where;
            Verdict before;

            @Override
            void play() {
                if (t == 0) {
                    if (round == 1) FoeTests.at(p, 1);
                    stand(0, 0);
                    bring("despierta_contigo", 11);
                    before = RivalSheets.read(p, foe).verdict();
                    check(foe.knack() instanceof Awakening a && a.isAsleep() == (round == 0), "En la vuelta " + round + " no empieza como toca");
                    check(!its().isNenActivated(), "Ya viene con el Nen encendido");
                    return;
                }
                if (round == 1) {
                    check(!its().isNenUnlocked() && !foe.knack().holds(), "Despierta contra alguien de nivel 1");
                    if (t < 100) return;
                    foe.discard();
                    finish();
                    return;
                }
                if (!its().isNenActivated()) {
                    check(t < 200, "No despierta nunca");
                    if (!foe.knack().holds()) return;
                    if (++stood == 5) {
                        where = foe.position();
                        asleep = costs(4);
                    }
                    return;
                }
                int takes = NenConfig.COMMON.knackWakeTicks.get();
                check(Math.abs(stood - takes) <= 2, "Tarda " + stood + " ticks en despertar y tenían que ser " + takes);
                check(its().getActiveTechnique() == NenTechnique.TEN && !foe.knack().holds(), "Despierto, no se pone en Ten");
                check(where.distanceTo(foe.position()) < 2.5, "Anda mientras despierta");
                check(RivalSheets.read(p, foe).verdict() == before, "La Tarjeta decía " + before + " antes de que despertara");
                float awake = costs(4);
                MyHunterXH.LOGGER.info("DESPIERTA a nivel {}: se para {} ticks; un golpe igual le quita {} antes y {} después", FoeGrowth.level(foe), stood, asleep, awake);
                check(asleep > awake * 1.1F, "Despertando le entra lo mismo que después: " + asleep + " y " + awake);
                next();
            }
        }.run();
    }

    /** Lo de su casa lo dice una sola vez a cada cual, y nunca encima de otra cosa que le estén diciendo. La siguiente vez cuenta otra cosa, y ya está. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void hisHomeIsToldOnce(GameTestHelper helper) {
        new Scene(helper, 6, 30) {
            @Override
            void play() {
                if (t != 0) {
                    foe.discard();
                    finish();
                    return;
                }
                for (round = 0; round < 4; round++) {
                    bring("despierta_contigo", 11);
                    if (round == 0) Speech.tell(p, "§6[Netero] §fHola.");
                    else Speech.hurry(p);
                    foe.knack().hurry();
                    check(its().isNenActivated(), "No despierta");
                    long told = times(p, "\"" + Awakening.HOME + "\""), warm = times(p, "\"" + Awakening.WARM + "\"");
                    check(told == (round == 0 ? 0 : 1), round == 0 ? "Habla encima de otra persona" : "En la vuelta " + round + " lo ha dicho " + told + " veces");
                    check(warm == (round < 2 ? 0 : 1), "En la vuelta " + round + " ha dicho " + warm + " veces lo de que estaba caliente");
                    if (round == 3) check(!Speech.isListening(p), "Lo repite");
                }
                SpeechLog.Entry said = cap().speech().entries().stream().filter(e -> e.text().contains(Awakening.HOME)).findFirst().orElseThrow();
                check(said.name().equals("Yango Sergon") && said.face().equals("despierta_contigo") && !said.call(), "No se sabe quién lo dice: " + said);
            }
        }.run();
    }

    private static long times(ServerPlayer p, String text) {
        return NenCapabilityProvider.get(p).speech().entries().stream().filter(e -> e.text().contains(text)).count();
    }

    /** Los otros cuatro cuentan algo de sí al empezar a pelear: una vez, con su nombre y su cara, y nunca encima de otra persona. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theOthersSayWhoTheyAre(GameTestHelper helper) {
        new Scene(helper, 7, 45) {
            @Override
            void play() {
                if (t != 0) {
                    foe.discard();
                    finish();
                    return;
                }
                Set<String> left = new HashSet<>(five());
                left.remove("despierta_contigo");
                check(left.equals(Words.OF.keySet()), "Hablan " + Words.OF.keySet());
                stand(0, 0);
                for (var who : Words.OF.entrySet()) {
                    String key = "\"tutorial.myhunterxh." + who.getValue() + "\"";
                    for (round = 0; round < 3; round++) {
                        bring(who.getKey(), 8);
                        if (round == 0) Speech.tell(p, "§6[Netero] §fHola.");
                        else Speech.hurry(p);
                        for (int i = 0; i < 20; i++) {
                            foe.tickCount++;
                            Words.tick(foe);
                        }
                        check(times(p, key) == (round == 0 ? 0 : 1), who.getKey() + ": en la vuelta " + round + " lo ha dicho " + times(p, key) + " veces");
                        if (round == 2) check(!Speech.isListening(p), who.getKey() + " lo repite");
                    }
                    SpeechLog.Entry said = cap().speech().entries().stream().filter(e -> e.text().contains(key)).findFirst().orElseThrow();
                    check(said.name().equals(foe.getType().getDescription().getString()) && said.face().equals(who.getKey()) && !said.call(), "No se sabe quién lo dice: " + said);
                }
            }
        }.run();
    }

    /** El escudo para lo de delante y no lo de detrás; se rompe a golpes o con un Ko; corriendo se le rodea, y no le dura siempre. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theShieldHasItsWayRound(GameTestHelper helper) {
        new Scene(helper, 1, 45) {
            static final double ROUND = 2.5;
            Bulwark shield;
            float life;

            @Override
            void play() {
                if (foe == null) bring("escudo_nen", 0);
                if (t == 0) {
                    shield = (Bulwark) foe.knack();
                    foe.removeAllEffects();
                    foe.setHealth(foe.getMaxHealth());
                    life = foe.getHealth();
                    stand(0, 3);
                }
                if (round < 5) { // quieto en su sitio: lo que se mira es el escudo
                    foe.setPos(mid);
                    foe.setDeltaMovement(Vec3.ZERO);
                }
                if (t == 0 && round < 5) {
                    foe.setTarget(p);
                    shield.raise(round == 4 ? 40 : 600);
                    if (round == 4) stand(0, 14); // lejos no lanza nada: lo que se mira es cuándo se le cae, no cuándo alza el siguiente
                    check(shield.isUp() && shield.left() == 1, "No levanta el escudo");
                }
                float sword = (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE);
                switch (round) {
                    case 0 -> {
                        hit(foe, 2);
                        check(foe.getHealth() == life && shield.left() < 1 && shield.isUp(), "De frente, el escudo no lo para");
                        stand(0, -3);
                        hit(foe, 2);
                        check(foe.getHealth() < life, "Por la espalda también lo para");
                        next();
                    }
                    case 1 -> {
                        int n = 0;
                        while (shield.isUp() && n < 40) {
                            hit(foe, sword);
                            n++;
                        }
                        check(n >= 2 && n <= 12, "El escudo aguanta " + n + " golpes de espada");
                        check(shield.holds() && foe.hasEffect(ModEffects.EXPOSED), "Roto el escudo, no se queda al descubierto");
                        float open = costs(2);
                        foe.removeAllEffects();
                        float closed = costs(2);
                        MyHunterXH.LOGGER.info("ESCUDO a nivel {}: aguanta {} golpes de espada de alguien de 45, y roto le entra {} en vez de {}", FoeGrowth.level(foe), n, open, closed);
                        check(open > closed, "Al descubierto le entra lo mismo");
                        next();
                    }
                    case 2 -> {
                        if (t < 30) return; // que se recomponga
                        shield.raise(600);
                        KoHandler.arm(p, cap(), 0);
                        hit(foe, 0.05F);
                        check(!shield.isUp() && foe.getHealth() == life, "Un Ko no lo rompe de una: le queda " + shield.left() + " y " + foe.getHealth() + " de vida");
                        check(!cap().isKoArmed(), "El Ko no se gasta");
                        next();
                    }
                    case 3 -> {
                        double turn = t * RUN / ROUND;
                        stand(Math.sin(turn) * ROUND, Math.cos(turn) * ROUND);
                        if (t % 14 == 13) hit(foe, 1);
                        if (foe.getHealth() == life) {
                            check(t < 200, "Corriendo a su alrededor no se le pilla la espalda en diez segundos");
                            return;
                        }
                        MyHunterXH.LOGGER.info("ESCUDO corriendo a su alrededor, el primer golpe le entra a los {} ticks", t);
                        next();
                    }
                    case 4 -> {
                        if (shield.isUp()) {
                            check(t < 45, "No se le acaba");
                            return;
                        }
                        check(t > 38, "Se le cae antes de tiempo: a los " + t + " ticks");
                        check(!foe.hasEffect(ModEffects.EXPOSED), "Al acabarse queda al descubierto");
                        next();
                    }
                    default -> {
                        check(t < 400, "Peleando no lo levanta nunca");
                        if (!shield.isUp()) return;
                        MyHunterXH.LOGGER.info("ESCUDO peleando, lo levanta a los {} ticks", t);
                        foe.discard();
                        finish();
                    }
                }
            }
        }.run();
    }

    /** Llega corriendo desde lejos, pierde a quien apaga el aura a distancia y a quien se va muy lejos, y no vuelve a fijarse en alguien en Zetsu. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theyFollowYourTrail(GameTestHelper helper) {
        new Scene(helper, 2, 45) {
            Pursuit trail;

            @Override
            void play() {
                NenConfig c = NenConfig.COMMON;
                if (t == 0) {
                    stand(0, 0);
                    Stances.enter(p, cap(), NenTechnique.TEN);
                    bring("perseguidor_nen", round == 0 ? 32 : 26);
                    trail = (Pursuit) foe.knack();
                    return;
                }
                if (t == 3) check(p.getUUID().equals(trail.prey()), "No le sigue el rastro a nadie");
                if (t <= 3) return;
                switch (round) {
                    case 0 -> {
                        check(t < 300, "No llega: se queda a " + foe.distanceTo(p));
                        if (foe.distanceTo(p) > c.knackChaseNear.get()) return;
                        double pace = (32 - c.knackChaseNear.get()) / t;
                        MyHunterXH.LOGGER.info("PERSIGUE desde 32 bloques: está encima a los {} ticks, a {} bloques por tick", t, String.format(Locale.ROOT, "%.2f", pace));
                        check(pace > WALK, "Andando se le deja atrás");
                        next();
                    }
                    case 1 -> {
                        if (t == 4) Stances.enter(p, cap(), NenTechnique.ZETSU);
                        int lose = c.knackChaseLose.get();
                        if (t < lose + 9) return;
                        check(trail.prey() == null && foe.getTarget() == null, "En Zetsu y lejos, lo sigue encontrando a " + foe.distanceTo(p) + " bloques");
                        if (t < lose + 80) return;
                        next();
                    }
                    default -> {
                        if (t == 4) stand(0, -c.knackChaseFar.get() - 4);
                        if (t < 8) return;
                        check(trail.prey() == null && foe.getTarget() == null, "Por lejos que se vaya, lo sigue teniendo");
                        foe.discard();
                        finish();
                    }
                }
            }
        }.run();
    }

    /** El Zetsu esconde de los que van sueltos: te pierden y no se fijan, salvo encima, recién pegados o mirando con Gyo. Los que tienen su manera, o son de otra cosa, no cambian. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void zetsuHidesYouFromLooseFoes(GameTestHelper helper) {
        new Scene(helper, 4, 45) {
            static final double AWAY = 12;
            int held;

            private void pin() {
                foe.setPos(mid);
                foe.setDeltaMovement(Vec3.ZERO);
            }

            @Override
            void play() {
                double near = NenConfig.COMMON.zetsuNotice.get();
                if (t == 0) {
                    if (round == 0) whoIsFooled();
                    stand(0, AWAY);
                    Stances.enter(p, cap(), NenTechnique.TEN);
                    bring("mercenario_elite", 0);
                    if (round == 2) foe.mind().only(null); // que pelee como todos: solo así enciende el Gyo
                    held = 0;
                    return;
                }
                pin();
                if (t == 5) {
                    check(foe.getTarget() == p, "En Ten no va a por él");
                    if (round == 1) hit(foe, 1);
                    if (round == 2) Unseen.by(p, () -> hit(foe, 1));
                    check(ZetsuHandler.activate(p, cap()), "No entra en Zetsu"); // como con la tecla: es lo que hace que lo pierdan en el acto
                }
                if (t <= 5) return;
                switch (round) {
                    case 0 -> { // lo pierde, no lo vuelve a ver de lejos y de cerca sí
                        if (t < 80) check(foe.getTarget() == null, "En Zetsu a " + AWAY + " bloques lo sigue viendo a los " + (t - 5) + " ticks");
                        if (t < 80) return;
                        if (t == 80) stand(0, near - 1.5);
                        check(t < 180, "En Zetsu y encima no lo ve");
                        if (foe.getTarget() != p) return;
                        MyHunterXH.LOGGER.info("ZETSU a {} bloques lo pierde en el acto; encima, lo nota a los {} ticks", AWAY, t - 80);
                        next();
                    }
                    case 1, 2 -> { // recién pegado, no se despista; con Gyo, hasta que se le pasa
                        if (foe.getTarget() == p) held++;
                        if (t == 60) check(foe.getTarget() == p, round == 1 ? "Le acaba de pegar y lo pierde igual" : "Mira con Gyo y lo pierde igual");
                        int most = round == 1 ? 100 : Math.max(100, NenConfig.COMMON.tacticGyoTicks.get());
                        if (round == 2 && t == most) check(foe.getTarget() == p, "Lo pierde antes de que se le pase el Gyo");
                        if (t < most + 30) return;
                        check(foe.getTarget() == null, "Pasado el rato, lo sigue viendo");
                        MyHunterXH.LOGGER.info("ZETSU después de {}: tarda {} ticks en perderlo", round == 1 ? "pegarle" : "darle con algo escondido", held);
                        if (round == 1) next();
                        else {
                            foe.discard();
                            finish();
                        }
                    }
                    default -> { }
                }
            }

            /** Quién es de los que se engañan así, por su nombre. */
            private void whoIsFooled() {
                List<String> wrong = new ArrayList<>();
                for (var type : ModWorldNpcs.npcTypes()) {
                    String id = BuiltInRegistries.ENTITY_TYPE.getKey(type.get()).getPath();
                    WorldNpcEntity one = Objects.requireNonNull(type.get().create(level));
                    one.setPos(mid);
                    NpcDef def = ModWorldNpcs.npcDef(id);
                    boolean own = Poachers.kinds().contains(id) || id.equals("perseguidor_nen"), fights = def.hostile() || def.retaliates();
                    if (Hiding.isLoose(one) != (fights && FoeGrowth.isCommon(id) && !own)) wrong.add(id);
                    one.getPersistentData().putString("StoryOwner", p.getUUID().toString());
                    if (Hiding.isLoose(one)) wrong.add(id + ", de la historia");
                    one.discard();
                }
                for (EntityType<?> type : List.of(ModWorldNpcs.JEFE_MAFIOSO.get(), ModWorldNpcs.BUSCADO.get(), ModWorldNpcs.PERSONAJE.get(), ModEntities.CANDIDATE.get(), ModEntities.NETERO.get(), ModEntities.HISOKA.get())) {
                    Entity one = Objects.requireNonNull(type.create(level));
                    if (Hiding.isLoose((LivingEntity) one)) wrong.add(type.toShortString());
                    one.discard();
                }
                check(wrong.isEmpty(), "No tocaba con " + wrong);
            }
        }.run();
    }

    // ── Cuándo salen ──────────────────────────────────────────────────────────

    /** Cada uno, desde su estrella y no antes. Al del todo notorio se le adelantan, al respetado lo evitan, y el de la mafia deja en paz a quien es de los suyos. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 200)
    public static void theyComeWhenTheyShould(GameTestHelper helper) {
        new Scene(helper, 3, 30) {
            boolean comes(String id) {
                WorldNpcEntity it = type(id).spawn(level, BlockPos.containing(mid.add(0, 0, 8)), MobSpawnType.NATURAL);
                if (it == null) return false;
                boolean yes = !it.isSpawnCancelled();
                it.discard();
                return yes;
            }

            @Override
            void play() {
                if (t == 0) stand(0, 0);
                if (t < 5) return;
                NenConfig c = NenConfig.COMMON;
                INenCapability cap = cap();
                int notorious = c.spawnNotoriousThreshold.get(), respected = c.spawnRespectedThreshold.get();
                for (HunterRank rank : HunterRank.values()) {
                    if (rank == HunterRank.NONE) continue;
                    cap.setHunterRank(rank);
                    for (String id : five()) {
                        boolean family = id.equals("veterano_mafia");
                        int needs = ModWorldNpcs.npcDef(id).requiredRank().ordinal(), has = rank.ordinal();
                        for (int fame : new int[] {0, notorious, respected}) {
                            cap.setReputationAssociation(fame);
                            int want = needs + (family || fame == 0 ? 0 : fame == notorious ? -1 : 1);
                            check(comes(id) == has >= want, id + " con " + rank + " y fama " + fame + (has >= want ? " no sale" : " sale"));
                        }
                        cap.setReputationAssociation(0);
                        cap.setReputationMafia(c.spawnMafiaAllyThreshold.get());
                        check(comes(id) == (!family && has >= needs), id + " con " + rank + ", siendo de la familia");
                        cap.setReputationMafia(0);
                    }
                }
                // Y los de la calle se van retirando.
                for (HunterRank rank : List.of(HunterRank.HUNTER, HunterRank.STAR_1, HunterRank.STAR_3, HunterRank.STAR_5)) {
                    cap.setHunterRank(rank);
                    int of = 500, came = 0;
                    for (int i = 0; i < of; i++) if (comes("maton_callejero")) came++;
                    double want = 1 - NenSpawnGate.streetFade(rank);
                    MyHunterXH.LOGGER.info("CALLE con {}: salen {} de cada 100 Matones", rank, Math.round(100.0 * came / of));
                    check(Math.abs(came / (double) of - want) < 0.1, "Con " + rank + " salen " + came + " de " + of);
                }
                cap.setNenUnlocked(false);
                for (String id : five()) check(!comes(id), id + " sale antes de tener Nen");
                finish();
            }
        }.run();
    }

    // ── Una pelea entera ──────────────────────────────────────────────────────

    /** Una pelea contra uno solo de esos, a ese nivel. Se hace varias veces. */
    private static final class Bout {
        static final int TIMES = 3;
        final String id;
        final int hunter;
        int done, time, casts;
        double lost;

        Bout(String id, int hunter) {
            this.id = id;
            this.hunter = hunter;
        }

        String line() { return String.format(Locale.ROOT, "SUELTO %s nivel %d: son 1, dura %.1f s y le quita %d %%, con %.1f Hatsus", id, hunter, time / 20.0 / done, Math.round(100 * lost / done), casts / (double) done); }
    }

    /** Uno tras otro en el mismo llano. Quien pelea es el de {@code SquadTests}: va de frente con los Hatsus que puede tener y los puños ({@link Hand}), y no esquiva ni se cura. */
    private static final class Lane extends Walker {
        static final int START = 12, MOST = 2400;
        final Deque<Bout> todo;
        WorldNpcEntity foe;
        Bout bout;
        Hand hand;
        int time, all;
        double lost;
        boolean met;

        Lane(GameTestHelper helper, int place, Deque<Bout> todo) {
            super(helper, new BlockPos(FAR, 0, FAR + (10 + place) * APART), 5, HunterRole.HUNTER);
            this.todo = todo;
        }

        @Override
        void begin() {}

        private List<WorldNpcEntity> near() { return level.getEntitiesOfClass(WorldNpcEntity.class, foe.getBoundingBox().inflate(40), e -> e.getType() == foe.getType() && e.isAlive()); }

        private void open() {
            bout = todo.poll();
            if (bout == null) {
                done = true;
                p.server.getPlayerList().remove(p);
                return;
            }
            FoeTests.at(p, bout.hunter);
            p.removeAllEffects();
            stand(0, 0);
            foe = Objects.requireNonNull(type(bout.id).spawn(level, BlockPos.containing(mid.add(0, 0, START)), MobSpawnType.COMMAND));
            foe.setPersistenceRequired();
            FoeGrowth.meet(foe, p);
            foe.setTarget(p);
            cap().setCurrentAura(cap().getMaxAura());
            hand = Hand.fighting(p);
            time = all = 0;
            lost = 0;
            met = false;
        }

        @Override
        void tick() {
            if (bout == null) {
                if (ticks > 5) open();
                return;
            }
            double now = p.getLastDamageSource() != null && p.getLastDamageSource().getEntity() instanceof WorldNpcEntity ? Math.max(0, p.getMaxHealth() - p.getHealth()) / p.getMaxHealth() : 0;
            lost += now;
            p.setHealth(p.getMaxHealth());
            WorldNpcEntity next = near().stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
            Vec3 to = next == null ? Vec3.ZERO : next.position().subtract(p.position()).multiply(1, 0, 1);
            met |= to.length() <= 3.5 || now > 0 || hand.casts > 0; // se cuenta desde que empieza, no lo que tarda en encontrarlo
            if (met) time++;
            if (!foe.isAlive() || ++all > MOST) {
                near().forEach(Entity::discard);
                foe.discard();
                hand.end();
                bout.casts += hand.casts;
                bout.done++;
                bout.time += time;
                bout.lost += lost;
                if (bout.done < Bout.TIMES) todo.addLast(bout);
                else MyHunterXH.LOGGER.info(bout.line());
                bout = null;
                return;
            }
            if (next == null) return;
            if (to.length() > 2.5) p.setPos(p.position().add(to.normalize().scale(0.25)));
            hand.play(next);
        }
    }

    /** Lo que cuesta cada uno de los que salen sueltos, en mitad de cada tramo. Son las líneas que lee {@code art_templates/balance/curva.py calibrar}. */
    @GameTest(template = FLOOR, batch = FIGHTS, timeoutTicks = 24_000)
    public static void looseFightsAreBeatable(GameTestHelper helper) {
        List<Bout> all = new ArrayList<>();
        for (var type : ModWorldNpcs.npcTypes()) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(type.get()).getPath();
            NpcDef def = ModWorldNpcs.npcDef(id);
            if (!def.hostile() || !FoeGrowth.isCommon(id) || IslandFoes.isFoe(id)) continue;
            // A los de la calle, solo al principio: después caen de uno o dos golpes.
            for (int level : new int[] {5, 13, 24, 40, 58, 80}) if (level >= FoeGrowth.startLevel(def) && (def.requiredRank() != null || level == 5)) all.add(new Bout(id, level));
        }
        if (all.size() < 30) helper.fail("Solo hay " + all.size() + " peleas");
        Deque<Bout> todo = new ArrayDeque<>(all);
        List<Lane> lanes = new ArrayList<>();
        for (int i = 0; i < 14; i++) lanes.add(new Lane(helper, i, todo));
        lanes.forEach(Walker::run);
        helper.succeedWhen(() -> {
            helper.assertTrue(lanes.stream().allMatch(l -> l.done), "Quedan peleas");
            List<String> wrong = new ArrayList<>();
            for (Bout b : all) if (b.time / b.done > 1200 || b.lost / b.done > 1.5) wrong.add(b.line());
            if (!wrong.isEmpty()) helper.fail(String.join("; ", wrong));
        });
    }
}
