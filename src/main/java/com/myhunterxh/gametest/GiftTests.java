package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.nen.HunterAttribute;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.QuickUse;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.nen.system.HunterAttributes;
import com.myhunterxh.nen.system.NenAttributes;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.system.NenRegeneration;
import com.myhunterxh.network.SetLoadoutPacket;
import com.myhunterxh.party.Parties;
import com.myhunterxh.race.Flesh;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.Scent;
import com.myhunterxh.race.birth.BirthHatsu;
import com.myhunterxh.race.gift.BloodDebt;
import com.myhunterxh.race.gift.Debt;
import com.myhunterxh.race.gift.Gifts;
import com.myhunterxh.race.gift.Moon;
import com.myhunterxh.race.gift.Puddles;
import com.myhunterxh.race.gift.Taste;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * La ventaja de cada raza, usándola como quien juega, y sus atributos mejores y peores: que lo que dan no haga pegar más fuerte a nadie. Deja una línea
 * {@code RAZA} por cada una.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GiftTests {

    private static final String FLOOR = "test_floor";
    private static final long DAY = 24_000, NOON = 6_000, NIGHT = 18_000;

    private GiftTests() {}

    // ── Lo que comparten ──────────────────────────────────────────────────────

    private static INenCapability cap(ServerPlayer p) { return NenCapabilityProvider.get(p); }

    private static ServerPlayer player(GameTestHelper helper, Race race, Vec3 at) {
        ServerPlayer p = HatsuTests.player(helper);
        p.moveTo(helper.absoluteVec(at));
        Races.become(p, race, HunterClan.NONE);
        cap(p).setCurrentAura(cap(p).getMaxAura());
        return p;
    }

    private static void bye(ServerPlayer... all) { for (ServerPlayer p : all) p.server.getPlayerList().remove(p); }

    private static void ticks(ServerPlayer p, int many) {
        for (int i = 0; i < many; i++) {
            p.tickCount++;
            p.doTick();
        }
    }

    /** Hace algo a esa hora y deja el reloj como estaba. */
    private static void at(ServerLevel level, long time, Runnable what) {
        long was = level.getDayTime();
        level.setDayTime(time);
        try {
            what.run();
        } finally {
            level.setDayTime(was);
        }
    }

    private static boolean near(double a, double b) { return Math.abs(a - b) < 0.01; }

    private static String two(double v) { return String.format(Locale.ROOT, "%.2f", v); }

    /** Un enemigo que ni se mueve ni se cae, con vida de sobra. */
    private static Mob dummy(ServerLevel level, EntityType<? extends Mob> type, Vec3 at) {
        Mob mob = Objects.requireNonNull(type.create(level));
        mob.setPos(at);
        mob.setNoAi(true);
        mob.setNoGravity(true);
        level.addFreshEntity(mob);
        Objects.requireNonNull(mob.getAttribute(Attributes.ARMOR)).setBaseValue(0);
        Objects.requireNonNull(mob.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(1000);
        mob.setHealth(1000);
        return mob;
    }

    /**
     * Lo que pierde con eso. A un jugador se le quita antes la armadura que da el Nen: solo llega con su primer tick, así que de dos que se comparan podía llevarla uno solo.
     * Y quita más parte cuanto más flojo es el golpe, con lo que un 15 % de menos parecía más.
     */
    private static float lost(LivingEntity who, Runnable what) {
        if (who instanceof ServerPlayer) NenAttributes.clear(who);
        who.setHealth(who.getMaxHealth());
        who.invulnerableTime = 0;
        float had = who.getHealth();
        what.run();
        return had - who.getHealth();
    }

    // ── Los atributos ─────────────────────────────────────────────────────────

    /** Todos a {@code value}: lo que se pueda entrenado y el resto en puntos. */
    private static void train(INenCapability cap, int value) {
        int trained = Math.min(value, NenConfig.COMMON.attrTrainedMax.get());
        for (HunterAttribute a : HunterAttribute.values()) {
            cap.setAttributeEffort(a, HunterAttributes.effortFor(trained));
            cap.setAttributePoints(a, value - trained);
        }
        NenProgression.recalculate(cap);
    }

    /** Lo que da su raza se suma sin pasar de cien ni bajar de cero, y se va con ella. */
    @GameTest(template = FLOOR)
    public static void attributesComeWithTheRace(GameTestHelper helper) {
        NenConfig c = NenConfig.COMMON;
        ServerPlayer p = player(helper, Race.HUMANA, new Vec3(2, 30, 2));
        INenCapability cap = cap(p);
        for (int value : new int[] {0, 4, 50, 97, 100}) for (Race race : Race.values()) {
            Races.become(p, race, HunterClan.NONE);
            train(cap, value);
            for (HunterAttribute a : HunterAttribute.values()) {
                int want = race.better.contains(a) ? Math.min(100, value + c.raceBetter.get()) : a == race.worse ? Math.max(0, value - c.raceWorse.get()) : value;
                if (HunterAttributes.value(cap, a) != want) helper.fail(race.id + " con " + value + " de " + a + " se queda en " + HunterAttributes.value(cap, a) + ", y tocaba " + want);
            }
            if (race != Race.HUMANA && (race.better.size() != 2 || race.worse == null || race.better.contains(race.worse))) helper.fail(race.id + " no tiene dos mejores y uno peor");
        }
        // Al cambiar de raza, el aura y la vida son ya las de la nueva.
        train(cap, 50);
        Races.become(p, Race.AGUA, HunterClan.NONE);
        float water = cap.getMaxAura();
        cap.setCurrentAura(water);
        Races.become(p, Race.AUTOMATA, HunterClan.NONE);
        float metal = p.getMaxHealth();
        if (cap.getMaxAura() >= water || cap.getCurrentAura() > cap.getMaxAura()) helper.fail("Al dejar la gente del agua se queda con su aura");
        Races.become(p, Race.VAMPIRO, HunterClan.NONE);
        double hearts = c.attrEnduranceHealth.get() * (c.raceBetter.get() + c.raceWorse.get()) / 100;
        if (!near(metal - p.getMaxHealth(), hearts)) helper.fail("De autómata a vampiro cambia la vida en " + (metal - p.getMaxHealth()) + ", y tocaba " + hearts);
        bye(p);
        helper.succeed();
    }

    /** Lo que se mide de alguien de una raza. {@code aura}: la que tiene para lanzar en un minuto de pelea, entre lo que le cuesta cada cosa. */
    private record Power(double blow, double hatsu, double speed, double health, double aura) {}

    private static Power power(GameTestHelper helper, Race race, int value) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, race, new Vec3(2, 30, 2));
        INenCapability cap = cap(p);
        train(cap, value);
        p.setNoGravity(true);
        ticks(p, 60); // el brazo arriba y el cuerpo con lo que le toca
        train(cap, value);
        HunterAttributes.apply(p, cap);
        Mob foe = dummy(level, EntityType.HUSK, p.position().add(0, 0, 1.6));
        p.lookAt(EntityAnchorArgument.Anchor.EYES, foe.getEyePosition());
        float blow = lost(foe, () -> p.attack(foe));
        HatsuTechnique rock = Objects.requireNonNull(HatsuRegistry.get("jajanken_rock"));
        cap.learnHatsu(rock.id());
        cap.setHatsuCooldown(rock.id(), 0);
        cap.setCurrentAura(cap.getMaxAura());
        float hatsu = lost(foe, () -> HatsuTests.press(p, rock, false));
        cap.race().setWet(0);
        NenConfig c = NenConfig.COMMON;
        double cheap = HunterAttributes.has(cap, HunterAttribute.CONTROL, 2) ? 1 - (1 - c.attrCheapFactor.get()) / c.attrCheapEvery.get() : 1; // uno de cada cinco, a mitad de precio
        double minute = (cap.getMaxAura() + 1200 * NenRegeneration.computeAuraDeltaPerTick(p, cap)) / HunterAttributes.costMult(cap) / cheap;
        Power out = new Power(blow, hatsu, p.getAttributeValue(Attributes.ATTACK_SPEED), p.getMaxHealth(), minute);
        foe.discard();
        bye(p);
        return out;
    }

    /** Con el Nen abierto y los mismos atributos entrenados, ni un golpe, ni un Hatsu, ni el brazo de nadie van más que los de una persona. */
    @GameTest(template = FLOOR, batch = "razas_golpes", timeoutTicks = 200)
    public static void whatTheRaceGivesHitsNoHarder(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<String> wrong = new ArrayList<>();
        at(helper.getLevel(), DAY + NIGHT, () -> {
                // A 50 y a 85, diez puntos más cruzan un tramo de los atributos. A 100 ya no cabe nada.
            for (int value : new int[] {50, 85, 100}) {
                Power human = power(helper, Race.HUMANA, value);
                if (human.blow <= 0 || human.hatsu <= 0) wrong.add("la persona no pega: " + human);
                for (Race race : Race.values()) {
                    Power one = race == Race.HUMANA ? human : power(helper, race, value);
                    MyHunterXH.LOGGER.info("RAZA {} con {}: golpe {}, Hatsu {}, golpes por segundo {}, vida {} | aura para un minuto de Hatsus x{}", race.id, value,
                            two(one.blow), two(one.hatsu), two(one.speed), two(one.health), two(one.aura / human.aura));
                    if (one.blow > human.blow + 0.01 || one.hatsu > human.hatsu + 0.01 || one.speed > human.speed + 0.001) wrong.add(race.id + " con " + value + " pega más: " + one + " y una persona " + human);
                    if (Math.abs(one.health - human.health) > 1.01) wrong.add(race.id + " con " + value + " tiene " + one.health + " de vida");
                    if (one.aura > human.aura * 1.10) wrong.add(race.id + " con " + value + " tiene aura para x" + two(one.aura / human.aura) + " Hatsus");
                    if (race == Race.AGUA && one.blow >= human.blow) wrong.add("a la gente del agua la Fuerza de menos no se le nota");
                }
            }
        });
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong));
        helper.succeed();
    }

    /** El crítico tras esquivar y el Hatsu a mitad de precio se abren con lo suyo: la raza no los adelanta. Los demás tramos, sí. */
    @GameTest(template = FLOOR)
    public static void someBonusesAreEarned(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.HUMANA, new Vec3(2, 30, 2));
        INenCapability cap = cap(p);
        for (Race race : Race.values()) {
            Races.become(p, race, HunterClan.NONE);
            for (HunterAttribute a : HunterAttribute.values()) for (int tier = 1; tier <= 3; tier++) {
                int need = HunterAttributes.tierValue(tier);
                boolean earned = a == HunterAttribute.AGILIDAD && tier == 3 || a == HunterAttribute.CONTROL && tier == 2;
                train(cap, need - 1);
                if (HunterAttributes.has(cap, a, tier) != (race.better.contains(a) && !earned)) helper.fail(race.id + " con " + (need - 1) + " de " + a + (earned ? " ya tiene" : " no cuenta bien") + " el tramo " + tier);
                train(cap, need);
                if (HunterAttributes.has(cap, a, tier) == (a == race.worse)) helper.fail(race.id + " con " + need + " de " + a + " no cuenta bien el tramo " + tier);
            }
        }
        bye(p);
        helper.succeed();
    }

    // ── Nueve Hatsus ──────────────────────────────────────────────────────────

    /** Un autómata lleva uno más: se pone, se guarda, llega a su pantalla y se lanza desde ahí. Si deja de serlo sale de la barra, y lo sigue sabiendo. */
    @GameTest(template = FLOOR)
    public static void automatonsCarryNine(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.HUMANA, new Vec3(2, 30, 2));
        INenCapability cap = cap(p);
        HatsuTechnique rock = Objects.requireNonNull(HatsuRegistry.get("jajanken_rock"));
        List<String> nine = new ArrayList<>(HatsuRegistry.all().stream().filter(t -> !(t instanceof BirthHatsu) && t != rock && !cap.hasLearnedHatsu(t.id())).map(HatsuTechnique::id).limit(Loadout.USUAL).toList());
        cap.setEquippedHatsus(List.of());
        nine.forEach(id -> Loadout.learn(cap, id));
        List<String> eight = List.copyOf(nine);
        Loadout.learn(cap, rock.id());
        nine.add(rock.id());
        if (!cap.getEquippedHatsus().equals(eight) || !cap.hasLearnedHatsu(rock.id())) helper.fail("A una persona no le caben ocho: " + cap.getEquippedHatsus());
        SetLoadoutPacket.handleServer(new SetLoadoutPacket(nine), HatsuTests.from(p));
        if (!cap.getEquippedHatsus().equals(eight)) helper.fail("Una persona se pone nueve: " + cap.getEquippedHatsus());
        if (Gifts.need(cap) != 0 || !Loadout.mauKey(cap, "x").equals("x")) helper.fail("Una persona lanza la Mau con la 9");

        Races.become(p, Race.AUTOMATA, HunterClan.NONE);
        if (cap.getEquippedHatsus().size() != Loadout.MOST || !cap.getEquippedHatsus().getLast().isEmpty()) helper.fail("La novena de un autómata no empieza vacía: " + cap.getEquippedHatsus());
        SetLoadoutPacket.handleServer(new SetLoadoutPacket(nine), HatsuTests.from(p));
        if (!cap.getEquippedHatsus().equals(nine) || Loadout.slot(cap, rock.id()) != Loadout.USUAL) helper.fail("A un autómata no le caben nueve: " + cap.getEquippedHatsus());

        // Guardado, copiado al morir y en su pantalla, a donde la barra puede llegar antes que la raza.
        var registries = helper.getLevel().registryAccess();
        NenCapability loaded = new NenCapability(), copied = new NenCapability(), screen = new NenCapability();
        loaded.deserializeNBT(registries, ((NenCapability) cap).serializeNBT(registries));
        copied.copyFrom(cap);
        screen.setEquippedHatsus(new ArrayList<>(cap.getEquippedHatsus()));
        if (!screen.getEquippedHatsus().equals(eight)) helper.fail("Sin saber la raza enseña nueve: " + screen.getEquippedHatsus());
        screen.race().setRace(Race.AUTOMATA);
        for (NenCapability after : List.of(loaded, copied, screen)) if (!after.getEquippedHatsus().equals(nine)) helper.fail("Se pierde el noveno: " + after.getEquippedHatsus());

        // La Memoria de combate guarda los nueve.
        cap.setEquippedHatsus(cap.prestige().swap(cap.getEquippedHatsus(), 1));
        if (cap.getEquippedHatsus().size() != Loadout.MOST || cap.getEquippedHatsus().contains(rock.id())) helper.fail("La otra barra no está vacía: " + cap.getEquippedHatsus());
        cap.setEquippedHatsus(cap.prestige().swap(cap.getEquippedHatsus(), 0));
        if (!cap.getEquippedHatsus().equals(nine)) helper.fail("La Memoria de combate pierde el noveno: " + cap.getEquippedHatsus());

        // Su misión: lanzar el de la novena. Con otro no vale.
        if (Gifts.need(cap) != 1 || Gifts.have(cap) != 0) helper.fail("Su ventaja no se puede probar");
        Gifts.cast(cap, nine.getFirst());
        if (Gifts.have(cap) != 0) helper.fail("Cualquier Hatsu vale por el noveno");
        p.setNoGravity(true);
        cap.setCurrentAura(cap.getMaxAura());
        Mob foe = dummy(helper.getLevel(), EntityType.HUSK, p.position().add(0, 0, 1.6));
        p.lookAt(EntityAnchorArgument.Anchor.EYES, foe.getEyePosition());
        HatsuTests.press(p, rock, false);
        foe.discard();
        if (Gifts.have(cap) != 1) helper.fail("Lanzado el noveno, la misión no se entera");

        // Su Mau sale solo con el gesto, y todo lo que lo explica lo dice.
        for (String key : List.of("guide.myhunterxh.you.text", "guide.myhunterxh.mau_shu.how", "mission.myhunterxh.maus.text", "tutorial.myhunterxh.mau", "quick.myhunterxh.mau.off", "quick.myhunterxh.mau.what",
                "screen.myhunterxh.mau_select.use", "screen.myhunterxh.mau_select.use_both", "screen.myhunterxh.mau_select.with_key", "screen.myhunterxh.mau_select.with_gesture", "screen.myhunterxh.mau_select.chosen", "screen.myhunterxh.mau_select.choose")) {
            String hand = Loadout.mauKey(cap, key);
            if (hand.equals(key) || !Language.getInstance().has(hand)) helper.fail("A un autómata no se le explica " + key);
        }

        Races.become(p, Race.LOBO, HunterClan.NONE);
        if (!cap.getEquippedHatsus().equals(eight) || !cap.hasLearnedHatsu(rock.id())) helper.fail("Al dejar de ser un autómata: " + cap.getEquippedHatsus() + ", y el noveno " + (cap.hasLearnedHatsu(rock.id()) ? "lo sabe" : "se olvida"));
        Races.become(p, Race.AUTOMATA, HunterClan.NONE);
        if (!cap.getEquippedHatsus().getLast().isEmpty()) helper.fail("El noveno vuelve solo: " + cap.getEquippedHatsus());
        bye(p);
        helper.succeed();
    }

    /**
     * Un minuto de pelea de cada tipo, con ocho y siendo una persona, y con nueve y siendo un autómata. Se lanza más a menudo, no más fuerte: lo que se acaba es el
     * aura, así que de media no pasa de un diez por ciento. De uno en uno se deja un poco más, porque hay Hatsus que no quitan siempre lo mismo.
     */
    private static void nineAgainstEight(GameTestHelper helper, int level) {
        List<WeightTests.Run> runs = new ArrayList<>();
        for (NenType type : NenType.hexagon()) for (Race race : new Race[] {Race.HUMANA, Race.AUTOMATA}) runs.add(new WeightTests.Run(Hand.Plan.ALL, NenTechnique.TEN, type, true, race));
        WeightTests.Bench bench = new WeightTests.Bench(helper, level, runs);
        boolean[] told = {false};
        helper.onEachTick(() -> {
            if (told[0] || !bench.tick()) return;
            told[0] = true;
            List<String> wrong = new ArrayList<>();
            double all = 0;
            for (int i = 0; i < runs.size(); i += 2) {
                WeightTests.Out eight = bench.out.get(runs.get(i).key()), nine = bench.out.get(runs.get(i + 1).key());
                double more = nine.whole(true) / eight.whole(true);
                all += more / (runs.size() / 2.0);
                MyHunterXH.LOGGER.info("RAZA automata a nivel {}, {}: en un minuto quita {} por segundo con nueve Hatsus, y una persona {} con ocho: x{} | en 15 s, x{} | lanza {} y {} | le quedan {} y {} de aura | {}", level, runs.get(i).type().getSerialName(),
                        two(nine.whole(true)), two(eight.whole(true)), two(more), two(nine.whole(false) / eight.whole(false)), nine.casts(), eight.casts(), Math.round(nine.aura()), Math.round(eight.aura()), nine.bar());
                if (more > 1.15) wrong.add(runs.get(i).type().getSerialName() + " x" + two(more));
            }
            MyHunterXH.LOGGER.info("RAZA automata a nivel {}, de media: x{} en un minuto", level, two(all));
            if (all > 1.10) wrong.add("de media x" + two(all));
            if (wrong.isEmpty()) helper.succeed();
            else helper.fail("A nivel " + level + ", nueve Hatsus dan para más de la cuenta: " + String.join("; ", wrong));
        });
    }

    /** Con 55 de Control, los diez de la raza pasarían del 60: es donde más se notaría. */
    @GameTest(template = FLOOR, batch = "peso", skyAccess = true, timeoutTicks = 40_000)
    public static void nineAgainstEightHalfway(GameTestHelper helper) { nineAgainstEight(helper, 55); }

    @GameTest(template = FLOOR, batch = "peso", skyAccess = true, timeoutTicks = 40_000)
    public static void nineAgainstEightAtTheTop(GameTestHelper helper) { nineAgainstEight(helper, 100); }

    // ── Deuda de sangre ───────────────────────────────────────────────────────

    /** Las motas de hilo que le han llegado a su pantalla. */
    private static long threads(ServerPlayer p) {
        return ((EmbeddedChannel) p.connection.getConnection().channel()).outboundMessages().stream()
                .filter(o -> o instanceof ClientboundLevelParticlesPacket sent && sent.getParticle() instanceof DustParticleOptions dust && dust.getColor().equals(Dust.of(BloodDebt.RED, 0.9F).getColor())).count();
    }

    /** Agachado medio segundo; devuelve cuánto hilo ve cada uno de los dos. */
    private static long[] crouch(ServerPlayer p, ServerPlayer other) {
        for (ServerPlayer who : List.of(p, other)) ((EmbeddedChannel) who.connection.getConnection().channel()).outboundMessages().clear();
        p.setShiftKeyDown(true);
        ticks(p, 20);
        p.setShiftKeyDown(false);
        ticks(p, 1);
        return new long[] {threads(p), threads(other)};
    }

    /** Hiere a alguien, el otro se esconde y se va lejos, y se le sigue sabiendo el sitio. Nadie más lo sabe, y con quien va en tu grupo no vale. */
    @GameTest(template = FLOOR, timeoutTicks = 100)
    public static void bloodDebtFollowsTheWounded(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, Race.VAMPIRO, new Vec3(2.5, 2, 2.5)), prey = player(helper, Race.HUMANA, new Vec3(4.5, 2, 2.5)), other = player(helper, Race.VAMPIRO, new Vec3(3.5, 2, 4.5));
        RaceState s = cap(p).race();
        prey.hurt(p.damageSources().playerAttack(p), 3);
        Debt owed = s.debt(prey.getUUID());
        if (owed == null || !owed.person()) {
            helper.fail("Herir a alguien no deja deuda");
            return;
        }
        if (owed.until() - level.getGameTime() != NenConfig.COMMON.raceDebtTicks.get()) helper.fail("La deuda dura " + (owed.until() - level.getGameTime()) + " ticks");

        // Se esconde de las dos maneras y se va.
        prey.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 2000));
        cap(prey).setActiveTechnique(NenTechnique.ZETSU);
        prey.setNoGravity(true);
        prey.setPos(prey.position().add(5, 40, 0));
        long[] seen = crouch(p, other);
        if (!Objects.requireNonNull(s.debt(prey.getUUID())).at().equals(prey.blockPosition())) helper.fail("No se sabe a dónde ha ido: " + s.debts());
        if (seen[0] == 0) helper.fail("Agachado no ve el hilo");
        if (seen[1] != 0) helper.fail("El hilo lo ve también quien está al lado");
        if (Gifts.have(cap(p)) != Gifts.need(cap(p))) helper.fail("Haberla visto no cuenta para la misión");
        if (s.look().contains("debts") || !s.own().contains("debts")) helper.fail("Las deudas las sabe quien no debe");
        if (!cap(prey).race().debts().isEmpty() || !cap(other).race().debts().isEmpty()) helper.fail("Lo sabe alguien más que quien hirió");

        // En el mismo grupo ya no se pueden hacer daño: se perdona, y no vuelve a salir.
        Parties parties = Parties.of(p.server);
        parties.invite(p, prey);
        parties.accept(prey);
        ticks(p, 20);
        if (!s.debts().isEmpty()) helper.fail("Con alguien de su grupo sigue la deuda");
        BloodDebt.wound(p, prey);
        if (!s.debts().isEmpty()) helper.fail("Alguien de su grupo le debe sangre");
        parties.leave(prey);

        // Ni quien no sangra, ni los de la historia. Y quien no es vampiro no cobra.
        LivingEntity golem = Objects.requireNonNull(EntityType.IRON_GOLEM.create(level)), told = Objects.requireNonNull(EntityType.HUSK.create(level));
        told.getPersistentData().putString("StoryOwner", prey.getStringUUID());
        Races.become(prey, Race.AUTOMATA, HunterClan.NONE);
        for (LivingEntity who : List.of(golem, told, prey, p)) BloodDebt.wound(p, who);
        if (!s.debts().isEmpty()) helper.fail("Le debe sangre quien no puede: " + s.debts());

        // Caben cinco, la que se cumple se va, y la de quien muere también.
        List<Mob> foes = new ArrayList<>();
        int most = NenConfig.COMMON.raceDebtMost.get();
        for (int i = 0; i <= most; i++) {
            Mob foe = dummy(level, EntityType.HUSK, p.position().add(0, 3, 0));
            foes.add(foe);
            foe.hurt(p.damageSources().playerAttack(p), 2);
        }
        if (s.debts().size() != most || s.debt(foes.getFirst().getUUID()) != null) helper.fail("Con " + (most + 1) + " heridos le deben " + s.debts().size());
        Mob last = foes.getLast();
        last.hurt(p.damageSources().playerAttack(p), 100_000);
        last.invulnerableTime = 0;
        last.hurt(p.damageSources().playerAttack(p), 100_000);
        if (last.isAlive() || s.debt(last.getUUID()) != null) helper.fail("Un muerto sigue debiendo");
        Debt old = s.debts().getLast();
        s.owe(new Debt(old.who(), old.name(), old.person(), old.where(), old.at(), level.getGameTime()), most);
        ticks(p, 20);
        if (s.debt(old.who()) != null) helper.fail("La deuda no se acaba");
        int left = s.debts().size();
        Races.become(p, Race.HUMANA, HunterClan.NONE);
        foes.get(1).invulnerableTime = 0;
        foes.get(1).hurt(p.damageSources().playerAttack(p), 2);
        if (!s.debts().isEmpty()) helper.fail("Al cambiar de raza se queda con las deudas");
        MyHunterXH.LOGGER.info("RAZA vampiro: {} motas de hilo en un segundo, y {} el vampiro de al lado | caben {} deudas y quedaban {}", seen[0], seen[1], most, left);
        for (Mob foe : foes) foe.discard();
        bye(p, prey, other);
        helper.succeed();
    }

    // ── El agua ───────────────────────────────────────────────────────────────

    /** Echa a andar hacia el este hasta pasar de ahí, tres segundos como mucho. */
    private static void walk(ServerPlayer p, double x) {
        p.setYRot(-90);
        p.setXRot(0);
        for (int i = 0; i < 60 && p.getX() < x; i++) {
            p.zza = 1;
            ticks(p, 1);
        }
        p.zza = 0;
    }

    /** Anda por encima del agua, se hunde si se agacha, sale si nada hacia arriba y cae encima sin hacerse daño. Los demás se hunden. Sin techo: cae desde doce bloques, y la sala lo lleva a seis. */
    @GameTest(template = FLOOR, skyAccess = true, timeoutTicks = 100)
    public static void waterFolkWalkOnWater(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Map<BlockPos, BlockState> floor = pool(helper, 3, 5, 1, 3);
        Vec3 start = helper.absoluteVec(new Vec3(1.5, 2, 2.5)), middle = helper.absoluteVec(new Vec3(4.5, 2, 2.5));
        double top = start.y - 1 + 8 / 9.0;
        ServerPlayer p = player(helper, Race.AGUA, new Vec3(1.5, 2, 2.5)), human = player(helper, Race.HUMANA, new Vec3(1.5, 2, 2.5));
        for (ServerPlayer who : List.of(p, human)) who.setDeltaMovement(Vec3.ZERO);
        walk(human, middle.x);
        if (human.getY() > top - 0.1 || !human.isInWater()) helper.fail("Una persona anda por encima del agua: " + (human.getY() - top));
        human.setPos(start.add(0, 30, 0));
        human.setNoGravity(true);
        walk(p, middle.x);
        ticks(p, 20);
        double on = p.getY() - top;
        if (p.getX() < middle.x - 0.1 || on < 0 || on > 0.05 || p.isInWater()) helper.fail("La gente del agua no anda por encima: está a " + on + " del agua, y ha avanzado " + (p.getX() - start.x));
        if (cap(p).race().wet() < RaceState.SOAKED - 1) helper.fail("Andar por encima no la moja");

        p.setShiftKeyDown(true);
        ticks(p, 20);
        double under = p.getY() - top;
        if (under > -0.3 || !p.isInWater()) helper.fail("Agachada no se hunde: está a " + under);
        p.setShiftKeyDown(false);
        ticks(p, 5);
        if (!p.isInWater()) helper.fail("Al levantarse el agua la echa fuera");
        p.setPos(middle.x, top - 0.5, middle.z);
        p.move(MoverType.SELF, new Vec3(0, 1.2, 0));
        if (p.getY() < top + 0.6) helper.fail("El agua no la deja salir");

        // Desde doce bloques.
        p.setPos(middle.add(0, 12, 0));
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
        for (int i = 0; i < 60 && !p.onGround(); i++) ticks(p, 1);
        if (!p.onGround() || p.getY() < top || p.getY() > top + 0.05) helper.fail("Al caer no se queda encima: a " + (p.getY() - top));
        if (lost(p, () -> p.causeFallDamage(12, 1, p.damageSources().fall())) != 0) helper.fail("Cae al agua y se hace daño");
        p.setPos(start);
        ticks(p, 1);
        if (lost(p, () -> p.causeFallDamage(12, 1, p.damageSources().fall())) == 0) helper.fail("En tierra firme tampoco se hace daño");
        MyHunterXH.LOGGER.info("RAZA agua: de pie a {} del agua, y agachada un segundo a {}", two(on), two(under));
        floor.forEach((pos, was) -> level.setBlock(pos, was, 2));
        bye(p, human);
        helper.succeed();
    }

    /** Cambia el suelo de ahí por agua, y devuelve lo que había. */
    private static Map<BlockPos, BlockState> pool(GameTestHelper helper, int x0, int x1, int z0, int z1) {
        Map<BlockPos, BlockState> had = new LinkedHashMap<>();
        for (BlockPos rel : BlockPos.betweenClosed(x0, 1, z0, x1, 1, z1)) {
            BlockPos at = helper.absolutePos(rel.immutable());
            had.put(at, helper.getLevel().getBlockState(at));
            helper.getLevel().setBlock(at, Blocks.WATER.defaultBlockState(), 2);
        }
        return had;
    }

    /** Marca dos charcos con el gesto, se agacha en uno y sale por el otro. Un golpe lo corta, cuesta aura, tiene su espera y no se vuelve sin levantarse. */
    @GameTest(template = FLOOR, timeoutTicks = 100)
    public static void fromPuddleToPuddle(GameTestHelper helper) {
        NenConfig c = NenConfig.COMMON;
        ServerLevel level = helper.getLevel();
        Map<BlockPos, BlockState> floor = pool(helper, 1, 1, 2, 2);
        floor.putAll(pool(helper, 6, 6, 2, 2));
        BlockPos first = helper.absolutePos(new BlockPos(1, 1, 2)), second = helper.absolutePos(new BlockPos(6, 1, 2));
        ServerPlayer p = player(helper, Race.AGUA, new Vec3(2.6, 2, 2.5));
        INenCapability cap = cap(p);
        RaceState s = cap.race();
        p.getInventory().clearContent();
        p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(first));
        if (Puddles.aimed(p) != null) helper.fail("De pie ya marca");
        p.setShiftKeyDown(true);
        QuickUse.PUDDLE.set(cap, true);
        if (Puddles.aimed(p) != null) helper.fail("Con el gesto apagado sigue marcando");
        QuickUse.PUDDLE.set(cap, false);
        p.getInventory().setItem(p.getInventory().selected, new ItemStack(Items.STICK));
        if (Puddles.aimed(p) != null) helper.fail("Con algo en la mano marca");
        p.getInventory().clearContent();
        Puddles.mark(p);
        if (!s.puddles().equals(List.of(GlobalPos.of(level.dimension(), first)))) helper.fail("El primero queda en " + s.puddles());
        if (Puddles.aimed(p) != null) helper.fail("El que ya tiene se come el clic de la Mau");
        p.setPos(helper.absoluteVec(new Vec3(5.4, 2, 2.5)));
        p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(second));
        Puddles.mark(p);
        if (s.puddles().size() != 2 || !s.puddles().getLast().pos().equals(second)) helper.fail("El segundo queda en " + s.puddles());

        // Dentro del primero, agachado. Un golpe a media espera lo corta.
        Vec3 in = Vec3.atBottomCenterOf(first).add(0, 0.2, 0);
        int hold = c.racePuddleHold.get();
        p.setPos(in);
        p.setNoGravity(true);
        p.setDeltaMovement(Vec3.ZERO);
        ticks(p, hold / 2);
        p.invulnerableTime = 0;
        p.hurt(p.damageSources().generic(), 1);
        ticks(p, hold - 2);
        if (p.distanceToSqr(in) > 4) helper.fail("Con un golpe viaja igual");
        cap.setCurrentAura(cap.getMaxAura());
        ticks(p, hold + 12);
        double off = Math.hypot(p.getX() - second.getX() - 0.5, p.getZ() - second.getZ() - 0.5);
        float paid = 1 - cap.getCurrentAura() / cap.getMaxAura();
        if (off > 0.5) helper.fail("No sale por el otro: está en " + p.position() + ", y el otro en " + second);
        if (Math.abs(paid - c.racePuddleCost.get()) > 0.03) helper.fail("El viaje cuesta " + paid + " del aura");
        if (Gifts.have(cap) != 1) helper.fail("Viajar no cuenta para la misión");

        // Sigue agachado: no vuelve. Se levanta y se agacha: todavía no toca. Y cuando toca, vuelve.
        Vec3 out = Vec3.atBottomCenterOf(second).add(0, 0.2, 0);
        s.restPuddles(0);
        p.setPos(out);
        ticks(p, 2 * hold);
        if (p.distanceToSqr(out) > 4) helper.fail("Sin levantarse, va y viene");
        s.restPuddles(level.getGameTime() + 100);
        again(p, out, hold);
        if (p.distanceToSqr(out) > 4) helper.fail("No espera entre un viaje y otro");
        s.restPuddles(0);
        again(p, out, hold);
        if (p.distanceToSqr(in) > 4) helper.fail("Pasada la espera, no vuelve: está en " + p.position());

        // Si al otro lado ya no hay agua, ese se pierde. Y uno demasiado lejos hace olvidar el otro.
        level.setBlock(second, Blocks.STONE.defaultBlockState(), 2);
        s.restPuddles(0);
        again(p, in, hold);
        if (p.distanceToSqr(in) > 4 || s.puddles().size() != 1) helper.fail("Viaja a un charco seco: " + s.puddles());
        Puddles.mark(p, first.offset((int) Math.round(c.racePuddleFar.get()) + 10, 0, 0));
        if (s.puddles().size() != 1 || s.puddles().getFirst().pos().equals(first)) helper.fail("Se acuerda de uno demasiado lejos: " + s.puddles());
        Races.become(p, Race.HUMANA, HunterClan.NONE);
        if (!s.puddles().isEmpty()) helper.fail("Al cambiar de raza se queda con los charcos");
        MyHunterXH.LOGGER.info("RAZA agua: de un charco a otro en {} s, por {} % del aura", two(hold / 20.0), Math.round(paid * 100));
        floor.forEach((pos, was) -> level.setBlock(pos, was, 2));
        bye(p);
        helper.succeed();
    }

    /** Se levanta, se mete ahí y se vuelve a agachar. */
    private static void again(ServerPlayer p, Vec3 where, int hold) {
        p.setShiftKeyDown(false);
        p.setPos(where);
        ticks(p, 1);
        p.setPos(where);
        p.hurtTime = 0;
        p.setShiftKeyDown(true);
        ticks(p, hold + 2);
    }

    // ── La luna ───────────────────────────────────────────────────────────────

    /** Cada luna da una cosa y solo una, y se nota: lo que quita un golpe, lo que corre, lo lejos que huele y desde dónde lo ven. */
    @GameTest(template = FLOOR, batch = "razas_luna", timeoutTicks = 100)
    public static void theMoonRulesTheWolves(GameTestHelper helper) {
        NenConfig c = NenConfig.COMMON;
        ServerLevel level = helper.getLevel();
        ServerPlayer wolf = player(helper, Race.LOBO, new Vec3(2.5, 30, 2.5)), human = player(helper, Race.HUMANA, new Vec3(4.5, 30, 2.5));
        // A la altura a la que solo huele con la media luna.
        wolf.setNoGravity(true);
        // Solo huele a las cuatro más cercanas: que no quede nadie de otra prueba.
        for (Mob old : level.getEntitiesOfClass(Mob.class, wolf.getBoundingBox().inflate(70))) old.discard();
        Mob sheep = dummy(level, EntityType.SHEEP, wolf.position().add(0, c.raceSmell.get() * 0.75, 0));
        Mob foe = dummy(level, EntityType.ZOMBIE, wolf.position().add(0, 0, 3));
        for (int phase = 0; phase < 8; phase++) {
            int night = phase;
            at(level, phase * DAY + NOON, () -> {
                Moon now = Moon.of(level);
                if (now == null || now != Moon.ofPhase(night)) {
                    helper.fail("La noche " + night + " manda " + now);
                    return;
                }
                wolf.tickCount = 19;
                ticks(wolf, 1);
                Races.refresh(wolf);
                float hurt = lost(wolf, () -> wolf.hurt(wolf.damageSources().mobAttack(foe), 8)) / lost(human, () -> human.hurt(human.damageSources().mobAttack(foe), 8));
                double run = wolf.getAttributeValue(Attributes.MOVEMENT_SPEED) / human.getAttributeValue(Attributes.MOVEMENT_SPEED);
                boolean smells = Scent.around(wolf).contains(sheep);
                double seen = wolf.getVisibilityPercent(foe) / human.getVisibilityPercent(foe);
                MyHunterXH.LOGGER.info("RAZA lobo, luna {} ({}): los golpes x{}, corre x{}, huele la oveja {}, lo notan x{}", night, now, two(hurt), two(run), smells ? "sí" : "no", two(seen));
                if (!near(hurt, now == Moon.AGUANTE ? 1 - c.raceMoonHurt.get() : 1)) helper.fail("Con " + now + " los golpes le quitan x" + hurt);
                // Corre además lo que le da su Agilidad.
                double legs = (1 + agility(cap(wolf)) + c.raceStride.get() + (now == Moon.VELOCIDAD ? c.raceMoonStride.get() : 0)) / (1 + agility(cap(human)));
                if (!near(run, legs)) helper.fail("Con " + now + " corre x" + run + ", y tocaba x" + legs);
                if (smells != (now == Moon.OLFATO)) helper.fail("Con " + now + (smells ? " huele" : " no huele") + " la oveja");
                if (!near(seen, now == Moon.SIGILO ? 1 - c.raceMoonHush.get() : 1)) helper.fail("Con " + now + " lo notan x" + seen);
            });
        }
        if (Gifts.have(cap(wolf)) != Gifts.need(cap(wolf))) helper.fail("Las cuatro lunas no cuentan para la misión: " + Gifts.have(cap(wolf)));
        ServerLevel nether = level.getServer().getLevel(Level.NETHER);
        if (nether != null && Moon.of(nether) != null) helper.fail("En el Nether hay luna");
        sheep.discard();
        foe.discard();
        bye(wolf, human);
        helper.succeed();
    }

    private static double agility(INenCapability cap) { return NenConfig.COMMON.attrAgilitySpeed.get() * HunterAttributes.value(cap, HunterAttribute.AGILIDAD) / 100; }

    // ── Lo que comes ──────────────────────────────────────────────────────────

    /** Lo que le quita una explosión. */
    private static float blast(ServerPlayer p) { return lost(p, () -> p.hurt(p.damageSources().explosion(null, null), 10)); }

    /** Lo que se le nota de cada una. {@code blast}: lo que le quitaba una explosión sin haber comido. */
    private static Set<Taste> noticed(ServerPlayer p, float blast) {
        INenCapability cap = cap(p);
        Set<Taste> out = EnumSet.noneOf(Taste.class);
        p.tickCount = 0; // un tick en el que se mira todo
        Races.refresh(p);
        if (lost(p, () -> p.hurt(p.damageSources().inFire(), 4)) == 0) out.add(Taste.FUEGO);
        if (NeoForge.EVENT_BUS.post(new LivingBreatheEvent(p, false, 1, 4)).canBreathe()) out.add(Taste.AGUA);
        p.setDeltaMovement(0, -0.2, 0);
        p.horizontalCollision = true;
        NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(p));
        if (p.getDeltaMovement().y > 0) out.add(Taste.TREPAR);
        p.horizontalCollision = false;
        if (!p.addEffect(new MobEffectInstance(MobEffects.POISON, 100))) out.add(Taste.VENENO);
        p.removeEffect(MobEffects.POISON);
        p.setHealth(p.getMaxHealth());
        p.invulnerableTime = 0;
        p.causeFallDamage(12, 1, p.damageSources().fall());
        if (p.getHealth() == p.getMaxHealth()) out.add(Taste.CAIDA);
        if (p.hasEffect(MobEffects.NIGHT_VISION)) out.add(Taste.NOCHE);
        if (Math.abs(blast(p) / blast - NenConfig.COMMON.raceMealBlast.get()) < 0.05) out.add(Taste.EXPLOSION);
        p.setDeltaMovement(Vec3.ZERO);
        p.knockback(1, 1, 0);
        if (p.getDeltaMovement().horizontalDistance() < 1.0E-4) out.add(Taste.FIRMEZA);
        if (near(Races.auraFactor(p, cap), NenConfig.COMMON.raceMealAura.get())) out.add(Taste.AURA);
        double legs = p.getAttributeValue(Attributes.MOVEMENT_SPEED) / p.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) - agility(cap);
        if (near(legs, 1 + NenConfig.COMMON.raceMealStride.get())) out.add(Taste.LIGERO);
        p.getFoodData().setExhaustion(0);
        p.causeFoodExhaustion(1);
        if (near(p.getFoodData().getExhaustionLevel(), NenConfig.COMMON.raceMealHunger.get())) out.add(Taste.HAMBRE);
        return out;
    }

    /** Cada carne presta lo que dice y nada más, la última es la que cuenta, y toda criatura de la que se come presta algo. */
    @GameTest(template = FLOOR, timeoutTicks = 100)
    public static void youAreWhatYouEat(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        level.getServer().setDifficulty(Difficulty.NORMAL, true);
        ServerPlayer p = player(helper, Race.CANIBAL, new Vec3(2.5, 30, 2.5));
        INenCapability cap = cap(p);
        p.setNoGravity(true);
        float blast = blast(p);
        Map<Taste, Integer> givers = new EnumMap<>(Taste.class);
        Flesh.all().forEach((who, kind) -> givers.merge(Taste.of(who, kind), 1, Integer::sum));
        if (givers.size() != Taste.values().length) helper.fail("Hay algo que no presta nadie: " + givers);
        if (!noticed(p, blast).isEmpty()) helper.fail("Sin comer ya tiene algo: " + noticed(p, blast));
        int worst = NenConfig.COMMON.raceMealWorst.get(), best = NenConfig.COMMON.raceMealBest.get();
        if (Taste.ticks(Grade.D) != worst * 20 || Taste.ticks(Grade.SS) != best * 20 || Taste.ticks(null) != worst * 20) helper.fail("Una D dura " + Taste.ticks(Grade.D) + " y una SS " + Taste.ticks(Grade.SS));
        for (Taste t : Taste.values()) {
            p.getFoodData().setFoodLevel(5);
            ItemStack piece = t.sample(Grade.B);
            piece.finishUsingItem(level, p);
            MobEffectInstance lent = p.getEffect(t.effect());
            if (Taste.on(p) != t || lent == null || lent.getDuration() != Taste.ticks(Grade.B)) {
                helper.fail("La carne de " + t + " presta " + Taste.on(p));
                return;
            }
            Set<Taste> got = noticed(p, blast);
            if (!got.equals(EnumSet.of(t))) helper.fail("Con " + t + " se le nota " + got);
        }
        if (Gifts.have(cap) != Gifts.need(cap)) helper.fail("Probarlas todas no cuenta para la misión: " + Gifts.have(cap) + " de " + Gifts.need(cap));
        Races.become(p, Race.HUMANA, HunterClan.NONE);
        if (Taste.on(p) != null) helper.fail("Al cambiar de raza se queda con " + Taste.on(p));
        MyHunterXH.LOGGER.info("RAZA caníbal: de {} criaturas, cuántas prestan cada cosa {} | dura de {} a {} s", Flesh.all().size(), givers, worst, best);
        bye(p);
        helper.succeed();
    }

    // ── Guardarlo ─────────────────────────────────────────────────────────────

    /** Las deudas y los charcos siguen al salir, al morir y al renacer. */
    @GameTest(template = FLOOR)
    public static void giftsAreKept(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        NenCapability before = new NenCapability();
        before.race().setRace(Race.AGUA);
        Debt debt = new Debt(UUID.randomUUID(), "entity.minecraft.husk", false, Level.NETHER, new BlockPos(3, 70, -9), 1234);
        GlobalPos puddle = GlobalPos.of(Level.OVERWORLD, new BlockPos(-20, 62, 31));
        before.race().owe(debt, 5);
        before.race().addPuddle(puddle);
        before.race().restPuddles(777);
        before.race().tryOut(1);
        CompoundTag saved = before.serializeNBT(registries);
        NenCapability loaded = new NenCapability(), reborn = new NenCapability(), copied = new NenCapability();
        loaded.deserializeNBT(registries, saved);
        reborn.deserializeNBT(registries, Rebirth.reborn(saved, Rebirth.survivor(before, ""), 0.5, registries));
        copied.copyFrom(before);
        for (NenCapability after : List.of(loaded, reborn, copied)) {
            RaceState s = after.race();
            if (!s.debts().equals(List.of(debt)) || !s.puddles().equals(List.of(puddle)) || s.puddleWait(700) != 77 || s.tried() != 1) helper.fail("Se pierde algo: " + s.debts() + ", " + s.puddles() + ", " + s.puddleWait(700));
        }
        loaded.race().setRace(Race.LOBO);
        if (!loaded.race().debts().isEmpty() || !loaded.race().puddles().isEmpty() || loaded.race().tried() != 0) helper.fail("Otra raza se queda con lo de la anterior");
        helper.succeed();
    }
}
