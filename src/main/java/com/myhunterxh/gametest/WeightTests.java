package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.gametest.Hand.Plan;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.hunt.HuntForge;
import com.myhunterxh.hunt.Prey;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.hunt.alpha.AlphaEntity;
import com.myhunterxh.hunt.alpha.AlphaKind;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.NenAttributes;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.system.Weight;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.Races;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * La escala de las peleas, medida: primero los Hatsus, después el puño con aura y al final las armas. Cada nivel juega un minuto de cada manera, con el equipo que
 * llevaría, contra un muñeco que domina el Nen y contra otro que no lo usa. Lo que sale va en las líneas {@code PESO}.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WeightTests {

    private static final String FLOOR = "test_floor";
    /** Una pelea corta y una larga, en ticks. Entre dos se recoge lo que siga en marcha. */
    private static final int SHORT = 300, LONG = 1_200, REST = 120;

    private WeightTests() {}

    /** Una manera de pelear. {@code stance}: si no lanza nada, en Ten y en Ren. {@code type}: quien no es del tipo de siempre. {@code race}: ni de la raza de siempre. */
    record Run(Plan plan, NenTechnique stance, NenType type, boolean nen, Race race) {
        Run(Plan plan, NenTechnique stance, NenType type, boolean nen) { this(plan, stance, type, nen, Race.HUMANA); }

        String key() { return plan + "/" + stance + "/" + type + "/" + nen + "/" + race; }
    }

    /** Lo que quita por segundo: los Hatsus y los golpes, en la corta y en la larga. */
    record Out(double hatsuShort, double handShort, double hatsuLong, double handLong, int casts, int blows, float aura, String bar) {
        double whole(boolean isLong) { return isLong ? hatsuLong + handLong : hatsuShort + handShort; }
        double share(boolean isLong) { return (isLong ? hatsuLong : hatsuShort) / Math.max(0.001, whole(isLong)); }
    }

    private static double one(double n) { return Math.round(n * 10) / 10.0; }

    // ── La medida ─────────────────────────────────────────────────────────────

    static final class Bench {
        final GameTestHelper helper;
        final ServerLevel level;
        final int hunter;
        final Vec3 spot;
        final List<Run> runs;
        final Map<String, Out> out = new HashMap<>();
        ServerPlayer p;
        Mob foe;
        Hand hand;
        double lost;
        double[] early = new double[2];
        int now, t;

        Bench(GameTestHelper helper, int hunter, List<Run> runs) {
            this.helper = helper;
            this.hunter = hunter;
            this.runs = runs;
            level = helper.getLevel();
            spot = helper.absoluteVec(new Vec3(3.5, 2, 1.5));
        }

        Bench(GameTestHelper helper, int hunter) {
            this(helper, hunter, new ArrayList<>());
            for (boolean nen : new boolean[] {true, false}) for (Plan plan : Plan.values()) runs.add(new Run(plan, NenTechnique.TEN, NenType.EMITTER, nen));
            for (NenType type : NenType.hexagon()) if (type != NenType.EMITTER) runs.add(new Run(Plan.ALL, NenTechnique.TEN, type, true));
            runs.add(new Run(Plan.FIST, NenTechnique.REN, NenType.EMITTER, true));
            runs.add(new Run(Plan.ARM, NenTechnique.REN, NenType.EMITTER, true));
        }

        INenCapability cap() { return NenCapabilityProvider.get(p); }

        /** Alguien nuevo cada vez: lo que se aprende y lo que se entrena en una no cuenta para la siguiente. */
        private void begin(Run run) {
            p = HappeningTests.join(helper, hunter);
            cap().setNenType(run.type);
            if (run.race != Race.HUMANA) Races.become(p, run.race, HunterClan.NONE);
            cap().setCurrentAura(cap().getMaxAura());
            Stances.enter(p, cap(), run.stance);
            p.setPos(spot);
            foe = dummy(level, spot.add(0, 0, 2.6), run.nen ? hunter : 0);
            hand = Hand.measuring(p, run.plan);
            lost = 0;
            early = new double[2];
        }

        private void end(Run run) {
            double melee = hand.byHand;
            out.put(run.key(), new Out(early[0] * 20 / SHORT, early[1] * 20 / SHORT, (lost - melee) * 20 / LONG, melee * 20 / LONG, hand.casts, hand.blows, cap().getCurrentAura(), hand.names()));
        }

        private void leave() {
            hand.end();
            foe.discard();
            p.server.getPlayerList().remove(p);
        }

        /** True cuando se han jugado todas. */
        boolean tick() {
            if (now >= runs.size()) return true;
            Run run = runs.get(now);
            if (t == 0) begin(run);
            if (t < LONG) {
                p.setPos(spot);
                p.setDeltaMovement(Vec3.ZERO);
                p.setOnGround(true);
                p.setHealth(p.getMaxHealth());
                p.getFoodData().setFoodLevel(18);
                p.getMainHandItem().setDamageValue(0);
                foe.setPos(spot.add(0, 0, 2.6));
                if (run.nen) cover(foe);
                hand.play(foe);
            }
            p.doTick(); // sin conexión real nadie le hace avanzar
            if (t < LONG) {
                lost += foe.getMaxHealth() - foe.getHealth();
                foe.setHealth(foe.getMaxHealth());
            }
            t++;
            if (t == SHORT) early = new double[] {lost - hand.byHand, hand.byHand};
            if (t == LONG) end(run);
            if (t >= LONG + REST) {
                leave();
                now++;
                t = 0;
            }
            return false;
        }

        Out of(Plan plan, boolean nen) { return out.get(new Run(plan, NenTechnique.TEN, NenType.EMITTER, nen).key()); }
        Out of(Plan plan, NenTechnique stance) { return out.get(new Run(plan, stance, NenType.EMITTER, true).key()); }
    }

    /** No se mueve ni se defiende. Con nivel, lleva el aura encendida y está en Ten; con 0, no sabe lo que es. */
    private static Mob dummy(ServerLevel level, Vec3 at, int nen) { return dummy(level, at, nen, EntityType.HUSK); }

    private static Mob dummy(ServerLevel level, Vec3 at, int nen, EntityType<? extends Mob> who) {
        Mob mob = Objects.requireNonNull(who.create(level));
        mob.setPos(at);
        level.addFreshEntity(mob);
        mob.setNoAi(true);
        mob.setPersistenceRequired();
        Objects.requireNonNull(mob.getAttribute(Attributes.ARMOR)).setBaseValue(0);
        Objects.requireNonNull(mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE)).setBaseValue(1);
        Objects.requireNonNull(mob.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(1024);
        mob.setHealth(1024);
        if (nen <= 0) return mob;
        INenCapability cap = NenCapabilityProvider.get(mob);
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.ENHANCER);
        cap.setHunterXP(NenProgression.xpForLevel(nen));
        NenProgression.recalculate(cap);
        cap.setCurrentAura(cap.getMaxAura());
        cap.setNenActivated(true);
        Stances.enter(mob, cap, NenTechnique.TEN);
        return mob;
    }

    /** El aura, siempre entera y encendida: aquí se mide lo que pesa cada cosa, no lo que tarda en quedarse sin ella. */
    private static void cover(Mob foe) {
        INenCapability cap = NenCapabilityProvider.get(foe);
        cap.setCurrentAura(cap.getMaxAura());
        foe.removeEffect(ModEffects.FORCED_ZETSU);
        if (!cap.isNenActivated() || cap.getActiveTechnique() != NenTechnique.TEN) Stances.enter(foe, cap, NenTechnique.TEN);
    }

    private static void play(GameTestHelper helper, int hunter) {
        Bench b = new Bench(helper, hunter);
        boolean[] told = {false};
        helper.onEachTick(() -> {
            if (told[0] || !b.tick()) return;
            told[0] = true;
            List<String> wrong = report(b);
            if (wrong.isEmpty()) helper.succeed();
            else helper.fail("A nivel " + hunter + ": " + String.join("; ", wrong));
        });
    }

    private static List<String> report(Bench b) {
        int n = b.hunter;
        for (Run run : b.runs) {
            Out o = b.out.get(run.key());
            MyHunterXH.LOGGER.info("PESO nivel {} contra {} | {} en {}, {} | 15 s: {} por segundo, {} % de los Hatsus | un minuto: {} por segundo, {} % de los Hatsus | {} Hatsus y {} golpes, le quedan {} de aura | {}",
                    n, run.nen ? "quien domina el Nen" : "quien no lo usa", run.plan, run.stance, run.type.getSerialName(), one(o.whole(false)), Math.round(100 * o.share(false)), one(o.whole(true)), Math.round(100 * o.share(true)),
                    o.casts, o.blows, Math.round(o.aura), o.bar);
        }
        List<String> wrong = new ArrayList<>();
        Out all = b.of(Plan.ALL, true), hatsu = b.of(Plan.HATSU, true), fist = b.of(Plan.FIST, true), shu = b.of(Plan.SHU, true), arm = b.of(Plan.ARM, true);
        // A nivel 20 solo hay dos o tres Hatsus de principiante y poca aura: no llegan a la mitad, pero sí a un tercio.
        double least = n < 40 ? 0.33 : 0.5;
        for (Run run : b.runs) {
            if (run.plan != Plan.ALL || !run.nen) continue;
            Out o = b.out.get(run.key());
            if (o.share(false) < least || o.share(true) < least) wrong.add("los Hatsus de " + run.type.getSerialName() + " hacen el " + Math.round(100 * o.share(false)) + " % en la corta y el " + Math.round(100 * o.share(true)) + " % en la larga");
        }
        for (boolean isLong : new boolean[] {false, true}) {
            String when = isLong ? " en un minuto" : " en 15 s";
            if (all.whole(isLong) <= Math.max(hatsu.whole(isLong), fist.whole(isLong))) wrong.add("jugar con todo no compensa" + when);
            if (fist.whole(isLong) <= shu.whole(isLong)) wrong.add("un arma con Shu hace " + one(shu.whole(isLong)) + " y el puño " + one(fist.whole(isLong)) + when);
            if (shu.whole(isLong) <= arm.whole(isLong)) wrong.add("el Shu no se nota" + when);
            Out fists = b.of(Plan.FIST, NenTechnique.REN), blade = b.of(Plan.ARM, NenTechnique.REN);
            if (fists.whole(isLong) <= blade.whole(isLong)) wrong.add("en Ren, el arma hace " + one(blade.whole(isLong)) + " y el puño " + one(fists.whole(isLong)) + when);
        }
        // Sin pegar no vuelve aura: quien solo lanza gana de largo en una pelea corta y, hasta que tiene mucha aura, se queda seco en una larga.
        if (n >= 40 && hatsu.whole(false) <= fist.whole(false)) wrong.add("solo con Hatsus hace " + one(hatsu.whole(false)) + " en 15 s, y a puño " + one(fist.whole(false)));
        if (n >= 100 && hatsu.whole(true) <= fist.whole(true)) wrong.add("solo con Hatsus hace " + one(hatsu.whole(true)) + " en un minuto, y a puño " + one(fist.whole(true)));
        return wrong;
    }

    @GameTest(template = FLOOR, batch = "peso", skyAccess = true, timeoutTicks = 40_000)
    public static void weightAtTwenty(GameTestHelper helper) { play(helper, 20); }

    @GameTest(template = FLOOR, batch = "peso", skyAccess = true, timeoutTicks = 40_000)
    public static void weightAtForty(GameTestHelper helper) { play(helper, 40); }

    @GameTest(template = FLOOR, batch = "peso", skyAccess = true, timeoutTicks = 40_000)
    public static void weightAtSixty(GameTestHelper helper) { play(helper, 60); }

    @GameTest(template = FLOOR, batch = "peso", skyAccess = true, timeoutTicks = 40_000)
    public static void weightAtTheTop(GameTestHelper helper) { play(helper, 100); }

    // ── Las reglas ────────────────────────────────────────────────────────────

    /** Lo que le quita de un golpe entero, sin esperar a que se reponga del anterior. */
    private static float blow(ServerPlayer p, LivingEntity foe) {
        ready(p);
        foe.invulnerableTime = 0;
        foe.setHealth(foe.getMaxHealth());
        p.attack(foe);
        return foe.getMaxHealth() - foe.getHealth();
    }

    /** Lo mismo, cayéndole encima desde treinta bloques. */
    private static float fall(ServerPlayer p, LivingEntity foe) {
        ready(p);
        foe.invulnerableTime = 0;
        foe.setHealth(foe.getMaxHealth());
        p.setOnGround(false);
        p.fallDistance = 30;
        p.attack(foe);
        p.fallDistance = 0;
        p.setOnGround(true);
        return foe.getMaxHealth() - foe.getHealth();
    }

    /** El aura que le vuelve de un golpe entero, sin contar la que entra sola. */
    private static float back(ServerPlayer p, LivingEntity foe) {
        ready(p);
        INenCapability cap = NenCapabilityProvider.get(p);
        foe.invulnerableTime = 0;
        cap.setCurrentAura(cap.getMaxAura() / 2);
        float had = cap.getCurrentAura();
        p.attack(foe);
        return cap.getCurrentAura() - had;
    }

    /** El brazo entero, y lo que lleva en la mano ya se le nota. */
    private static void ready(ServerPlayer p) {
        for (int i = 0; i < 20; i++) p.doTick();
        NenAttributes.update(p, NenCapabilityProvider.get(p));
    }

    private static void hold(ServerPlayer p, ItemStack what) { p.getInventory().setItem(p.getInventory().selected, what); }

    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    /** A quién le pesa y con qué. */
    @GameTest(template = FLOOR, batch = "peso_reglas", timeoutTicks = 200)
    public static void theScaleFollowsItsRules(GameTestHelper helper) {
        NenConfig cfg = NenConfig.COMMON;
        check(helper, Weight.mastery(cfg.weightFrom.get()) == 0 && Weight.mastery(cfg.weightFull.get()) == 1, "No crece con el nivel del otro");
        float hatsu = Weight.factor(Weight.Kind.HATSU, 1.0F), fist = Weight.factor(Weight.Kind.FIST, 1.0F), shu = Weight.factor(Weight.Kind.SHU, 1.0F), arm = Weight.factor(Weight.Kind.ARM, 1.0F);
        check(helper, hatsu == 1 && hatsu > fist && fist > shu && shu > arm && arm > 0, "La escala no es la que es: " + hatsu + ", " + fist + ", " + shu + ", " + arm);

        ServerPlayer p = HappeningTests.join(helper, 40);
        INenCapability cap = NenCapabilityProvider.get(p);
        Vec3 by = p.position();
        Mob none = dummy(helper.getLevel(), by.add(0, 0, 2), 0), novice = dummy(helper.getLevel(), by.add(1, 0, 2), cfg.weightFrom.get()), master = dummy(helper.getLevel(), by.add(2, 0, 2), 60);
        check(helper, Weight.mastery(none) == 0 && Weight.mastery(novice) == 0 && Weight.mastery(master) == 1, "No distingue quién domina el Nen");

        // Lo mismo, con la escala y sin ella: solo cambia contra quien domina el Nen.
        float[] now = {blow(p, none), blow(p, novice), blow(p, master)};
        double weight = cfg.weightArm.get();
        int from = cfg.weightFrom.get(), full = cfg.weightFull.get();
        cfg.weightFrom.set(99);
        cfg.weightFull.set(100);
        float[] before = {blow(p, none), blow(p, novice), blow(p, master)};
        cfg.weightFrom.set(from);
        cfg.weightFull.set(full);
        check(helper, now[0] > 5 && Math.abs(now[0] - before[0]) < 0.02 * before[0] && Math.abs(now[1] - before[1]) < 0.02 * before[1], "Una espada ya no le hace lo de siempre a quien no domina el Nen: " + now[0] + " y " + now[1] + ", y antes " + before[0] + " y " + before[1]);
        check(helper, Math.abs(now[2] - before[2] * weight) < 0.05 * before[2], "A quien lo domina, una espada le quita " + now[2] + ", y antes " + before[2]);
        NenCapabilityProvider.get(master).setNenActivated(false);
        check(helper, Weight.mastery(master) == 0, "Con el aura apagada le protege igual");
        NenCapabilityProvider.get(master).setNenActivated(true);

        // Ni encantada ni cayendo desde lo alto: de una vez, un arma no le quita más que un puñetazo.
        ItemStack best = new ItemStack(Items.NETHERITE_SWORD), heavy = new ItemStack(Items.MACE), held = p.getMainHandItem();
        best.enchant(helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SHARPNESS), 5);
        hold(p, best);
        float sharp = blow(p, master);
        hold(p, heavy);
        float smash = fall(p, master), anyone = fall(p, none);
        hold(p, ItemStack.EMPTY);
        float punch = blow(p, master);
        check(helper, sharp > 0 && sharp <= punch * 1.02F && smash > 0 && smash <= punch * 1.02F, "De una vez, Filo V le quita " + sharp + " y una maza desde lo alto " + smash + ", y un puñetazo " + punch);
        check(helper, anyone > 5 * smash, "Contra quien no usa el Nen, la maza desde lo alto también se queda en " + anyone);
        hold(p, held);
        ready(p);

        // Una flecha y el corte de la katana son armas. Un Hatsu, no, se lleve lo que se lleve en la mano.
        Arrow arrow = new Arrow(helper.getLevel(), p, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
        check(helper, Weight.of(p, p.damageSources().arrow(arrow, p)) == Weight.Kind.ARM, "Una flecha no cuenta como arma");
        HatsuTechnique.asHatsu(() -> check(helper, Weight.of(p, p.damageSources().playerAttack(p)) == Weight.Kind.HATSU, "Un Hatsu cuenta como golpe"));
        HatsuTechnique.asHatsu(() -> Weight.with(p.getMainHandItem(), () -> check(helper, Weight.of(p, p.damageSources().playerAttack(p)) == Weight.Kind.ARM, "El corte de la katana no cuenta como arma")));

        // El puño lleva aura en Ten; en Ken, no: ahí todo va a la defensa.
        hold(p, ItemStack.EMPTY);
        ready(p);
        double bare = p.getAttributeValue(Attributes.ATTACK_DAMAGE);
        check(helper, Weight.inHand(p) == Weight.Kind.FIST && bare > Weight.fist(40), "A puño pega " + bare);
        Stances.enter(p, cap, NenTechnique.KEN);
        ready(p);
        check(helper, Weight.inHand(p) == Weight.Kind.ARM && Math.abs(bare - p.getAttributeValue(Attributes.ATTACK_DAMAGE) - Weight.fist(40)) < 0.5, "En Ken el puño sigue llevando aura");
        for (LivingEntity e : List.of(none, novice, master)) e.discard();
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    /** Un arma de caza entra entera contra lo que se caza, lleve el aura que lleve. Contra una persona o un jefe pesa como cualquier otra, y una espada no caza. */
    @GameTest(template = FLOOR, batch = "peso_reglas", timeoutTicks = 200)
    public static void huntingWeaponsAreForHunting(GameTestHelper helper) {
        ServerPlayer p = HappeningTests.join(helper, 60);
        // Una persona: un zombi del desierto se caza, y a él un arma de caza también le entra entera.
        Mob master = dummy(helper.getLevel(), p.position().add(0, 0, 2), 60, ModWorldNpcs.GUARDIA_REAL.get());
        check(helper, PreyBook.of(master) instanceof Prey it && it.kind() == Prey.Kind.PERSON, "El de la prueba no es una persona");
        AlphaEntity alpha = Objects.requireNonNull(ModEntities.ALPHAS.get(AlphaKind.WOLF).get().create(helper.getLevel()));
        alpha.setPos(p.position().add(3, 0, 2));
        alpha.setNoAi(true);
        helper.getLevel().addFreshEntity(alpha);
        alpha.setTarget(p);
        Stances.enter(p, NenCapabilityProvider.get(p), NenTechnique.TEN);
        check(helper, Weight.mastery(alpha) == 1, "La alfa no domina el Nen: " + Weight.mastery(alpha));
        for (boolean hunting : new boolean[] {true, false}) {
            hold(p, hunting ? HuntForge.finish(new ItemStack(ModItems.HUNT_WEAPONS.get("claw_blade").get()), Grade.SS) : new ItemStack(Items.DIAMOND_SWORD));
            ready(p);
            DamageSource blow = p.damageSources().playerAttack(p);
            float prey = Weight.factorNow(p, alpha), person = Weight.factorNow(p, master);
            check(helper, person == Weight.factor(Weight.Kind.ARM, 1.0F), "Contra quien domina el Nen no pesa como un arma: " + person);
            check(helper, prey == (hunting ? 1.0F : person), (hunting ? "El arma de caza" : "La espada") + " le entra a la alfa en un " + Math.round(100 * prey) + " %");
            Weight.with(p.getMainHandItem(), () -> check(helper, hunting == (Weight.lands(p, alpha, blow, 1_000) == 1_000), "De mil, a la alfa le entran " + Weight.lands(p, alpha, blow, 1_000)));
        }
        alpha.discard();
        master.discard();
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    /** Cada golpe que llega devuelve aura: más a puño que con un arma, una vez cada medio segundo, y nunca de quien no pelea. */
    @GameTest(template = FLOOR, batch = "peso_reglas", timeoutTicks = 400)
    public static void blowsGiveAuraBack(GameTestHelper helper) {
        ServerPlayer p = HappeningTests.join(helper, 40);
        INenCapability cap = NenCapabilityProvider.get(p);
        Mob master = dummy(helper.getLevel(), p.position().add(0, 0, 2), 60);
        LivingEntity cow = Objects.requireNonNull(EntityType.COW.create(helper.getLevel()));
        cow.setPos(p.position().add(2, 0, 2));
        helper.getLevel().addFreshEntity(cow);
        float whole = NenConfig.COMMON.weightAura.get().floatValue();
        float[] fist = {0};
        ready(p); // al entrar le dan la Mesa de Alquimia, y con la mano vacía se le quedaría en ella
        hold(p, ItemStack.EMPTY);
        ready(p);
        check(helper, p.getMainHandItem().isEmpty(), "No va a puño: lleva " + p.getMainHandItem());
        helper.startSequence()
                .thenExecute(() -> {
                    fist[0] = back(p, master);
                    check(helper, Math.abs(fist[0] - whole * Weight.pace(p)) < 0.1, "Un puñetazo devuelve " + fist[0] + " de aura");
                    float again = back(p, master);
                    check(helper, again == 0, "Dos golpes seguidos devuelven aura los dos: " + again);
                })
                .thenIdle(20)
                .thenExecute(() -> check(helper, back(p, cow) == 0, "Se carga pegándole a una vaca"))
                .thenIdle(20)
                .thenExecute(() -> {
                    Stances.enter(p, cap, NenTechnique.REN);
                    float ren = back(p, master);
                    check(helper, ren > 0 && ren < fist[0], "En Ren, un puñetazo devuelve " + ren + " de aura, y en Ten " + fist[0]);
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    // Más rápido por su linaje o su reliquia: a puño, la misma parte más de aura. Y más despacio, menos.
                    Stances.enter(p, cap, NenTechnique.TEN);
                    AttributeInstance speed = Objects.requireNonNull(p.getAttribute(Attributes.ATTACK_SPEED));
                    double was = Weight.pace(p);
                    for (double more : new double[] {0.25, -0.13}) {
                        speed.addTransientModifier(new AttributeModifier(MyHunterXH.id("test_pace"), more, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                        float auras = Weight.auraBack(p, cap);
                        speed.removeModifier(MyHunterXH.id("test_pace"));
                        check(helper, Math.abs(auras - whole * (was + more)) < 0.1, "Con " + more + " de velocidad, un puñetazo devuelve " + auras + " de aura, y sin ella " + whole * was);
                    }
                    hold(p, new ItemStack(Items.DIAMOND_SWORD));
                    float cut = back(p, master);
                    check(helper, cut > 0 && cut < fist[0] / 2, "Un espadazo devuelve " + cut + " de aura, y un puñetazo " + fist[0]);
                    master.discard();
                    cow.discard();
                    p.server.getPlayerList().remove(p);
                })
                .thenSucceed();
    }
}
