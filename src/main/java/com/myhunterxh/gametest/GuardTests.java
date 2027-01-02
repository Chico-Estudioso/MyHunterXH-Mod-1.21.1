package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.fight.BossBrain;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.MentorEntity;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.foe.Habits;
import com.myhunterxh.foe.Schools;
import com.myhunterxh.foe.Tactic;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.guard.Guard;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.nen.system.HeavensArena;
import com.myhunterxh.nen.system.Sparring;
import com.myhunterxh.nen.technique.KoHandler;
import com.myhunterxh.nen.technique.Mastery;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.network.NenTechniquePacket;
import com.myhunterxh.network.NenTechniquePacket.Action;
import com.myhunterxh.phone.Bestiary;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Abrir y parar guardias, la maestría y cómo pelean los instructores cuando van en serio. Lo que importa: quien mira gana a quien solo pega, nadie quita de un
 * golpe más que antes y ningún duelo se hace eterno. Mirar las líneas {@code MAESTRIA} antes de tocar un número de {@code guard}, {@code craft} o {@code rivals}.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GuardTests {

    private static final String FLOOR = "test_floor", BATCH = "guardias", DUELS = "guardias_duelos";
    private static final int FAR = -116_000, APART = 512;
    /** Las veces que se juega cada duelo. Con una sola, lo que pierde cada cual baila más que la diferencia que se mide. */
    private static final int ROUNDS = 4;

    private GuardTests() {}

    private static void say(String text, Object... args) { MyHunterXH.LOGGER.info("MAESTRIA " + text, args); }

    // ── Sin pelear ────────────────────────────────────────────────────────────

    /** Está todo escrito: los grados, lo que da cada uno, los consejos y los mensajes. */
    @GameTest(template = FLOOR)
    public static void everythingIsSaid(GameTestHelper helper) {
        List<String> missing = new ArrayList<>(), keys = new ArrayList<>(List.of("combat.myhunterxh.parry", "combat.myhunterxh.guard_open", "combat.myhunterxh.foe_parry", "tutorial.myhunterxh.parry",
                "tutorial.myhunterxh.guard_open", "tutorial.myhunterxh.foe_parry", "mastery.myhunterxh.up", "mission.myhunterxh.mastery", "mission.myhunterxh.mastery.text", "mission.myhunterxh.mastery.first"));
        for (Mastery m : Mastery.values()) for (String end : new String[] {"", ".1", ".2", ".3"}) keys.add("mastery.myhunterxh." + m.id() + end);
        for (int grade = 0; grade <= Mastery.DOMINADA; grade++) keys.add("mastery.myhunterxh.grade." + grade);
        for (String key : keys) if (!Language.getInstance().has(key)) missing.add(key);
        if (!missing.isEmpty()) helper.fail("Sin texto: " + missing);
        helper.succeed();
    }

    /** Todos los instructores tienen su manera y alguna costumbre, y cada piso del Coliseo pide un poco más que el de antes sin dar un salto. */
    @GameTest(template = FLOOR)
    public static void everyTeacherHasAWay(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (Bestiary.Entry e : Bestiary.all()) {
            if (ModEntities.mentorDef(e.id()) == null) continue;
            if (Schools.of(e.id()).isEmpty()) wrong.add(e.id() + " no sabe pelear");
            if (Habits.of(e.id()).isEmpty()) wrong.add(e.id() + " no tiene ninguna costumbre");
        }
        for (String id : Schools.everyone()) if (ModEntities.mentorDef(id) == null) wrong.add(id + " no es ningún instructor");
        for (int floor = 2; floor <= NenConfig.COMMON.arenaMaxFloor.get(); floor++) {
            double life = HeavensArena.health(floor) / HeavensArena.health(floor - 1), blow = HeavensArena.blow(floor) / HeavensArena.blow(floor - 1);
            if (life < 1 || life > 1.06 || blow < 1 || blow > 1.06) wrong.add("Del piso " + (floor - 1) + " al " + floor + " la vida va por " + life + " y el golpe por " + blow);
            Set<Tactic> before = Schools.floor(floor - 1, "don_cejon"), now = Schools.floor(floor, "don_cejon");
            if (!now.containsAll(before) || now.size() > before.size() + 1) wrong.add("En el piso " + floor + " saben " + now + " y en el de antes " + before);
        }
        if (!wrong.isEmpty()) helper.fail(String.join("; ", wrong));
        helper.succeed();
    }

    /** Lo practicado se guarda y se manda; pasa al cuerpo nuevo al morir y se pierde al renacer. */
    @GameTest(template = FLOOR)
    public static void masteryIsKeptUntilRebirth(GameTestHelper helper) {
        NenCapability a = new NenCapability(), b = new NenCapability(), c = new NenCapability();
        for (Mastery m : Mastery.values()) a.mastery().set(m, 3 + 7 * m.ordinal());
        var registries = helper.getLevel().registryAccess();
        b.deserializeNBT(registries, a.serializeNBT(registries));
        c.copyFrom(a);
        for (Mastery m : Mastery.values()) if (b.mastery().uses(m) != a.mastery().uses(m) || c.mastery().uses(m) != a.mastery().uses(m)) helper.fail(m + " no se guarda: " + b.mastery().uses(m) + " y " + c.mastery().uses(m));
        if (Rebirth.kept().contains("mastery")) helper.fail("La maestría no se pierde al renacer");
        for (Mastery m : Mastery.values()) {
            a.mastery().set(m, m.needs(Mastery.SUELTA) - 1);
            if (m.grade(a) != 0) helper.fail(m + " sube antes de tiempo");
            for (int grade = Mastery.SUELTA; grade <= Mastery.DOMINADA; grade++) {
                a.mastery().set(m, m.needs(grade));
                if (m.grade(a) != grade) helper.fail(m + " con " + m.needs(grade) + " usos está en " + m.grade(a));
            }
        }
        if (Mastery.next(a) != null) helper.fail("Las domina todas y aún le queda " + Mastery.next(a));
        helper.succeed();
    }

    // ── Entre dos ─────────────────────────────────────────────────────────────

    /** Dos en un llano, y una lista de cosas que pasan una detrás de otra. */
    private abstract static class Scene extends Walker {
        private final List<Supplier<Boolean>> steps = new ArrayList<>();
        private int next;

        Scene(GameTestHelper helper, int place, int hunter) {
            super(helper, new BlockPos(FAR, 0, FAR + place * APART), hunter, HunterRole.HUNTER);
            level.getServer().setPvpAllowed(true);
        }

        final void add(Supplier<Boolean> what) { steps.add(what); }
        final void then(Runnable what) { add(() -> { what.run(); return true; }); }

        final void pause(int ticks) {
            int[] left = {ticks};
            add(() -> left[0]-- <= 0);
        }

        /** Como nuevo, en Ten y sin nada a medias. */
        final void fresh(ServerPlayer who) {
            INenCapability cap = NenCapabilityProvider.get(who);
            who.removeAllEffects();
            who.setHealth(who.getMaxHealth());
            who.invulnerableTime = 0;
            cap.setCurrentAura(cap.getMaxAura());
            cap.setKoArmed(false);
            cap.setKoCooldownTicks(0);
            for (String key : new String[] {Guard.OPEN, Guard.SHUT, Guard.REST}) cap.setHatsuCooldown(key, 0);
            if (cap.getActiveTechnique() != NenTechnique.TEN) Stances.enter(who, cap, NenTechnique.TEN);
        }

        /** Lo que le quita a {@code to} un golpe de {@code from}, que se lo da de cerca. Después vuelve a tener lo que tenía. */
        final float takes(LivingEntity from, LivingEntity to, float amount) {
            float had = to.getHealth();
            to.invulnerableTime = 0;
            to.hurt(from instanceof ServerPlayer s ? s.damageSources().playerAttack(s) : from.damageSources().mobAttack(from), amount);
            float lost = had - to.getHealth();
            to.setHealth(had);
            to.invulnerableTime = 0;
            return lost;
        }

        @Override
        void tick() {
            if (next < steps.size()) {
                if (steps.get(next).get()) next++;
            } else finish();
        }
    }

    private static boolean near(double a, double b, double most) { return Math.abs(a - b) <= most; }

    /** Entre personas: parar quita la mitad y abre, a destiempo no, abierto todo duele más, el Ko parte un Ken y quien lo lleva cargado no se cubre. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 2_000)
    public static void betweenPeople(GameTestHelper helper) {
        new Scene(helper, 0, 60) {
            /** Lo que le pegan a quien se cubre, que va sin nada puesto: una armadura quita más cuanto más flojo es el golpe, y entonces no se mide la parada. */
            static final float BLOW = 12, KO_BLOW = 5;
            ServerPlayer q;
            float ten, ken;

            INenCapability his() { return NenCapabilityProvider.get(q); }

            void both() {
                fresh(p);
                fresh(q);
                stand(0, 0);
                q.setPos(mid.add(0, 0, 2));
            }

            @Override
            void begin() {
                q = HappeningTests.join(helper, 60);
                p.getInventory().armor.clear();
                p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                q.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                pause(5);
                then(() -> {
                    both();
                    ten = takes(q, p, BLOW);
                    Stances.enter(p, cap(), NenTechnique.KEN);
                    ken = takes(q, p, BLOW);
                    check(ten > 0 && ken < ten, "En Ken entra " + ken + " y en Ten " + ten);
                });
                then(() -> {
                    both();
                    cap().setCurrentAura(cap().getMaxAura() * 0.5F);
                    float aura = cap().getCurrentAura();
                    NenTechniquePacket.press(p, Action.KEN);
                    float parried = takes(q, p, BLOW);
                    say("parar con Ken: entra {} en vez de {}; en Ten, {}", parried, ken, ten);
                    check(near(parried, ken * 0.5, ken * 0.15), "Parado entra " + parried + " y en Ken " + ken);
                    check(Guard.isOpen(q) && q.hasEffect(ModEffects.EXPOSED), "A quien se lo han parado no se le abre la guardia");
                    check(cap().getCurrentAura() > aura, "Parar no devuelve aura");
                    check(cap().mastery().uses(Mastery.KEN) == 1, "Parar cuenta " + cap().mastery().uses(Mastery.KEN) + " veces");
                    float open = takes(p, q, 40);
                    fresh(q);
                    float shut = takes(p, q, 40);
                    say("abierto le entra {} en vez de {}", open, shut);
                    check(open > shut * 1.15, "Abierto le entra " + open + " y sin abrir " + shut);
                });
                then(() -> {
                    both();
                    check(Guard.opens(q, p, NenConfig.COMMON.guardOpenTicks.get()), "No se le abre la guardia");
                    check(!Guard.opens(q, p, NenConfig.COMMON.guardOpenTicks.get()), "Se le vuelve a abrir estando abierto");
                    check(takes(q, p, BLOW) < ten * 0.9, "Con la guardia rota sigue pegando con aura");
                });
                pause(1);
                then(() -> check(his().getHatsuCooldown(Guard.SHUT) > his().getHatsuCooldown(Guard.OPEN), "Al cerrarse se le puede volver a abrir sin descanso"));
                // Con Ten entra más, y no abre.
                then(() -> {
                    both();
                    Stances.off(p, cap());
                    NenTechniquePacket.press(p, Action.TEN);
                    float parried = takes(q, p, BLOW);
                    check(near(parried, ten * 0.75, ten * 0.15), "Parado con Ten entra " + parried + " y en Ten " + ten);
                    check(!Guard.isOpen(q), "Parar con Ten también abre");
                });
                // A destiempo no vale, y hay que esperar para volver a probar.
                then(() -> {
                    both();
                    NenTechniquePacket.press(p, Action.KEN);
                });
                pause(NenConfig.COMMON.guardWindow.get() + NenConfig.COMMON.guardPing.get() + 2);
                then(() -> {
                    float late = takes(q, p, BLOW);
                    check(near(late, ken, ken * 0.15) && !Guard.isOpen(q), "Ponerse en Ken mucho antes también para: entra " + late);
                    NenTechniquePacket.press(p, Action.TEN);
                    NenTechniquePacket.press(p, Action.KEN);
                    check(takes(q, p, BLOW) > ken * 0.8, "Aporreando la tecla también se para");
                });
                // El mismo rival no enseña lo mismo más de tres veces por pelea.
                for (int i = 0; i < 5; i++) then(() -> {
                    both();
                    NenTechniquePacket.press(p, Action.KEN);
                    takes(q, p, BLOW);
                });
                then(() -> check(cap().mastery().uses(Mastery.KEN) == NenConfig.COMMON.craftEach.get(), "El mismo rival cuenta " + cap().mastery().uses(Mastery.KEN) + " veces"));
                // El Ko cargado: el cuerpo no tiene defensa, y a su tiempo parte un Ken.
                then(() -> {
                    both();
                    KoHandler.arm(p, cap(), 0);
                    float bare = takes(q, p, KO_BLOW);
                    cap().setKoArmed(false);
                    float covered = takes(q, p, KO_BLOW);
                    say("con el Ko cargado entra {} en vez de {}", bare, covered);
                    check(bare > covered * 1.5, "Con el Ko cargado entra " + bare + " y sin él " + covered);
                });
                then(() -> {
                    both();
                    Stances.enter(q, his(), NenTechnique.KEN);
                    KoHandler.arm(p, cap(), 0);
                    takes(p, q, 1);
                    check(!Guard.isOpen(q), "Un Ko recién cargado ya parte un Ken");
                    check(!cap().isKoArmed(), "El Ko no se gasta");
                    KoHandler.arm(p, cap(), 0);
                });
                pause(NenConfig.COMMON.guardKoFrom.get() + 2);
                then(() -> {
                    check(Guard.splits(cap()), "A los " + Guard.koAge(cap()) + " ticks no parte");
                    takes(p, q, 1);
                    check(Guard.isOpen(q), "El Ko no parte el Ken");
                    say("el Ko parte un Ken a los {} ticks de cargarlo", NenConfig.COMMON.guardKoFrom.get() + 2);
                    p.server.getPlayerList().remove(q);
                    q = null;
                });
            }

            @Override
            void tick() {
                if (q != null) q.doTick();
                super.tick();
            }
        }.run();
    }

    /** A cada cual lo suyo: contra un enemigo corriente se para y nada más; con un jefe o en la historia no cambia nada, pero cuenta; con un instructor en serio, todo. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 2_000)
    public static void againstWhom(GameTestHelper helper) {
        new Scene(helper, 1, 40) {
            WorldNpcEntity foe;
            MentorEntity teacher;

            @Override
            void begin() {
                pause(5);
                then(() -> {
                    fresh(p);
                    stand(0, 0);
                    foe = Objects.requireNonNull(ModWorldNpcs.MERCENARIO_ELITE.get().spawn(level, BlockPos.containing(mid.add(0, 0, 2)), MobSpawnType.COMMAND));
                    foe.setNoAi(true);
                    teacher = Objects.requireNonNull(ModEntities.NOBUNAGA.get().spawn(level, BlockPos.containing(mid.add(3, 0, 3)), MobSpawnType.COMMAND));
                    teacher.setNoAi(true);
                    check(Guard.between(p, foe) == Guard.Reach.PARRY, "Contra un enemigo corriente vale " + Guard.between(p, foe));
                    check(Guard.between(p, teacher) == Guard.Reach.NONE, "A un instructor tranquilo también se le abre");
                    Stances.enter(p, cap(), NenTechnique.KEN);
                    float ken = takes(foe, p, 30);
                    fresh(p);
                    NenTechniquePacket.press(p, Action.KEN);
                    float parried = takes(foe, p, 30);
                    say("parar a un enemigo corriente: entra {} en vez de {}", parried, ken);
                    check(near(parried, ken * 0.5, ken * 0.15), "Parado entra " + parried + " y en Ken " + ken);
                    check(!Guard.isOpen(foe), "A un enemigo corriente también se le abre la guardia");
                    fresh(p);
                    foe.getPersistentData().putBoolean(BossBrain.MINION, true);
                    int uses = cap().mastery().uses(Mastery.KEN);
                    NenTechniquePacket.press(p, Action.KEN);
                    float told = takes(foe, p, 30);
                    check(near(told, ken, ken * 0.15), "Contra los de un jefe también se para: entra " + told);
                    check(cap().mastery().uses(Mastery.KEN) == uses + 1, "Contra los de un jefe no se practica");
                    foe.discard();
                    teacher.setNoAi(false);
                    fresh(p);
                    check(teacher.startDuel(p) && Guard.between(p, teacher) == Guard.Reach.ALL, "En un duelo con un instructor no vale todo");
                });
                pause(5);
                then(() -> {
                    fresh(p);
                    NenTechniquePacket.press(p, Action.KEN);
                    takes(teacher, p, 10);
                    check(Guard.isOpen(teacher) && teacher.mind().isOpen(), "A un instructor se le para y no se le abre la guardia");
                });
                pause(NenConfig.COMMON.guardOpenTicks.get() + 3);
                then(() -> {
                    check(!Guard.isOpen(teacher), "No se recompone nunca");
                    teacher.hurt(p.damageSources().playerAttack(p), 100_000);
                });
                pause(5);
                then(() -> {
                    check(!teacher.isSparring() && !teacher.mind().fightsBack() && Guard.between(p, teacher) == Guard.Reach.NONE, "Acabado el duelo sigue en guardia");
                    check(teacher.toughness() == 1, "Acabado el duelo sigue aguantando de más");
                    teacher.discard();
                });
            }
        }.run();
    }

    // ── Duelos ────────────────────────────────────────────────────────────────

    /** Un duelo de verdad: quien solo pega y quien mira, contra los mismos. */
    private static void duels(GameTestHelper helper, int place, int hunter, List<Supplier<EntityType<MentorEntity>>> who) {
        new Scene(helper, place, hunter) {
            /** Lo que ha costado cada manera de pelear, contando como una vida entera, y lo que le quedaba al otro, cada duelo perdido. */
            final double[] cost = new double[2];
            int longest, t, had;
            float last, lost, worst;
            NenMentor foe;
            Hand hand;
            Eyes eyes;

            @Override
            void begin() {
                pause(5);
                for (int round = 0; round < ROUNDS; round++) for (Supplier<EntityType<MentorEntity>> one : who) for (int way = 0; way < 2; way++) duel(one.get(), way, round);
                then(() -> {
                    for (int way = 0; way < 2; way++) cost[way] /= ROUNDS;
                    say("a nivel {}, {} duelos: quien solo pega pierde {} vidas y quien mira, {}; el más largo, {} s", hunter, who.size(), cents(cost[0]), cents(cost[1]), longest / 20);
                    check(cost[1] < cost[0], "Mirar no sirve: pierde " + cents(cost[1]) + " vidas y quien solo pega " + cents(cost[0]));
                });
            }

            void duel(EntityType<MentorEntity> type, int way, int round) {
                then(() -> {
                    fresh(p);
                    stand(0, 0);
                    cap().setSparCooldownTicks(0);
                    foe = Objects.requireNonNull(type.spawn(level, BlockPos.containing(mid.add(0, 0, 5)), MobSpawnType.COMMAND));
                    had = cap().getSparWins();
                    check(foe.startDuel(p), "No empieza el duelo con " + type);
                    hand = Hand.fighting(p);
                    eyes = new Eyes(p, way == 0 ? 0 : 0.8, 11 + round);
                    t = 0;
                    lost = worst = 0;
                    last = p.getHealth();
                });
                Supplier<Boolean> bout = () -> {
                    if (!foe.isSparring() || t > 2_400) return true;
                    t++;
                    float now = Math.min(last, p.getHealth());
                    lost += last - now;
                    worst = Math.max(worst, (last - now) / p.getMaxHealth());
                    last = p.getHealth();
                    p.getFoodData().setFoodLevel(17); // sin curarse solo
                    Eyes.Now does = way == 0 ? Eyes.Now.GO : eyes.look(foe, hand);
                    if (does == Eyes.Now.HOLD) hand.shoot(foe);
                    if (does != Eyes.Now.GO) return false;
                    step(foe.position(), 2.2);
                    hand.play(foe);
                    return false;
                };
                add(bout);
                then(() -> {
                    boolean won = cap().getSparWins() > had;
                    double left = won ? 0 : foe.getHealth() / foe.getMaxHealth();
                    hand.end();
                    String name = BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
                    say("duelo con {} a nivel {}, {}: {} en {} s, pierde el {} % de la vida y el golpe mayor quita el {} %; {} golpes y {} Hatsus; hace caso a {} avisos de {} y para {} golpes de {}", name, hunter, way == 0 ? "pegando sin más" : "mirando",
                            won ? "gana" : "NO gana", t / 20, Math.round(100 * lost / p.getMaxHealth()), Math.round(100 * worst), hand.blows, hand.casts, eyes.heeded, eyes.told, eyes.parried, eyes.raised);
                    cost[way] += won ? lost / p.getMaxHealth() : 1 + left;
                    longest = Math.max(longest, t);
                    check(t < 1_800, "El duelo con " + name + " dura " + t / 20 + " s");
                    check(worst < NenConfig.COMMON.rivalMost.get() + 0.06, name + " quita de un golpe el " + Math.round(100 * worst) + " %");
                    Sparring.remove(p.getUUID());
                    foe.discard();
                });
            }

            private double cents(double x) { return Math.round(100 * x) / 100.0; }
        }.run();
    }

    @GameTest(template = FLOOR, batch = DUELS, timeoutTicks = 24_000)
    public static void duelsAtThirty(GameTestHelper helper) { duels(helper, 2, 30, List.of(ModEntities.GON, ModEntities.LEORIO, ModEntities.HISOKA, ModEntities.KUIN_LILA)); }

    @GameTest(template = FLOOR, batch = DUELS, timeoutTicks = 32_000)
    public static void duelsAtSixty(GameTestHelper helper) { duels(helper, 3, 60, List.of(ModEntities.NOBUNAGA, ModEntities.BISCUIT, ModEntities.RONOBAN, ModEntities.UVOGIN, ModEntities.GING)); }

    /** Enfadado va a hacer daño, pero ni tumba de un golpe ni se hace eterno, y ningún golpe suyo quita más que antes. */
    @GameTest(template = FLOOR)
    public static void angryIsNotWorse(GameTestHelper helper) {
        for (String id : Schools.everyone()) for (int level : new int[] {12, 30, 60, 100}) {
            var rank = Objects.requireNonNull(ModEntities.mentorDef(id)).rank();
            var prof = ModEntities.combatProfile(id);
            NenMentor.BaseStats was = NenMentor.baseStats(rank, level, prof), now = NenMentor.against(rank, level, prof, true), duel = NenMentor.against(rank, level, prof, false), plain = NenMentor.baseStats(rank, level, ModEntities.CombatProfile.DEFAULT);
            if (now.attack() > was.attack() + 0.01 || duel.attack() > plain.attack() + 0.01) helper.fail(id + " a nivel " + level + " pega más que antes: " + now.attack() + " y " + duel.attack() + ", y eran " + was.attack() + " y " + plain.attack());
            if (now.health() < 1 || duel.health() < plain.health()) helper.fail(id + " a nivel " + level + " cae antes que antes");
        }
        helper.succeed();
    }

    /** A quien pega siempre al mismo compás se lo paran y se queda abierto; quien cambia de compás deja vendido al otro. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 2_000)
    public static void beatsAreCaught(GameTestHelper helper) {
        new Scene(helper, 4, 60) {
            MentorEntity foe;
            int t, round, doing = -1;

            @Override
            void begin() {
                add(() -> {
                    if (t++ == 0) {
                        fresh(p);
                        stand(0, 0);
                        cap().setSparCooldownTicks(0);
                        foe = Objects.requireNonNull(ModEntities.NOBUNAGA.get().spawn(level, BlockPos.containing(mid.add(0, 0, 2)), MobSpawnType.COMMAND));
                        check(foe.startDuel(p), "No empieza el duelo");
                        foe.mind().learns(Set.of(Tactic.PARRY));
                        Objects.requireNonNull(foe.getAttribute(Attributes.MOVEMENT_SPEED)).setBaseValue(0);
                        doing = -1;
                    }
                    check(t < 400, round == 0 ? "Pegando a compás no se lo para nadie" : "Cambiando de compás no se queda vendido");
                    p.setHealth(p.getMaxHealth());
                    foe.setHealth(foe.getMaxHealth());
                    stand(0, 0);
                    foe.setPos(mid.add(0, 0, 2));
                    boolean up = foe.mind().doing() == Tactic.PARRY;
                    if (up && doing < 0) doing = t;
                    if (round == 0 ? t % 14 == 0 : doing < 0 && t % 14 == 0) {
                        p.swing(InteractionHand.MAIN_HAND);
                        hit(foe, 1);
                    }
                    if (round == 0) {
                        if (!Guard.isOpen(p)) return false;
                        say("coge el compás al golpe {} y deja abierto a quien pega", t / 14);
                    } else {
                        if (!foe.mind().isOpen()) return false;
                        check(!Guard.isOpen(p), "Para al aire y aun así abre a quien juega");
                        say("para al aire y se queda vendido {} ticks después", t - doing);
                    }
                    Sparring.remove(p.getUUID());
                    foe.discard();
                    fresh(p);
                    t = 0;
                    return ++round == 2;
                });
            }
        }.run();
    }
}
