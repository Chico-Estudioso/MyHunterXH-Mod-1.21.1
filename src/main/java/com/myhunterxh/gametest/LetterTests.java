package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hunt.game.Recording;
import com.myhunterxh.letter.Glyph;
import com.myhunterxh.letter.Glyph.Surface;
import com.myhunterxh.letter.Ink;
import com.myhunterxh.letter.LetterStrike;
import com.myhunterxh.letter.Letters;
import com.myhunterxh.letter.Sealing;
import com.myhunterxh.letter.TraceGame;
import com.myhunterxh.letter.Traps;
import com.myhunterxh.letter.Written;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.network.LetterResultPacket;
import com.myhunterxh.party.Parties;
import net.minecraft.Util;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.TreeMap;

/** Las letras de Nen: la nota, lo que se aprende, lo que hace cada una y que nada se pierda. Las técnicas escritas las lanza una a una {@code HatsuTests.everyScrollWorks}. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LetterTests {

    private static final String FLOOR = "test_floor";
    /** Entre golpe y golpe: lo que tarda en cargarse una espada, y de sobra. */
    private static final int BLOW = 30;

    private LetterTests() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }

    private static void say(String text, Object... args) { MyHunterXH.LOGGER.info("LETRA " + text, args); }

    private static String one(double v) { return String.format(Locale.ROOT, "%.1f", v); }

    /** Cada cosa, a tantos ticks de la anterior. */
    private static void play(GameTestHelper helper, int every, Runnable... steps) { for (int i = 0; i < steps.length; i++) helper.runAfterDelay(2 + (long) i * every, steps[i]); }

    /** Como la traza alguien a quien le tiembla la mano eso, en píxeles. */
    private static int[] trace(Glyph g, double shake) {
        Recording play = new Recording(new TraceGame(g));
        TraceGame game = (TraceGame) play.game();
        for (int i = 0; i < Recording.MAX && !game.isOver(); i++) {
            double[] at = game.ideal();
            play.step(at[0] + Math.sin(i * 0.7) * shake, at[1] + Math.cos(i * 0.45) * shake, at[2] > 0);
        }
        return play.samples();
    }

    private static int note(Glyph g, int[] samples) { return Recording.replay(new TraceGame(g), samples); }

    /** Con el pincel en la mano, papel y el aura entera. */
    private static MatterTests.Spot writer(GameTestHelper helper) {
        MatterTests.Spot s = MatterTests.Spot.of(helper);
        s.p().setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.NEN_BRUSH.get()));
        s.p().getInventory().add(new ItemStack(Items.PAPER, 64));
        s.cap().setCurrentAura(s.cap().getMaxAura());
        return s;
    }

    private static LetterResultPacket write(MatterTests.Spot s, Glyph g, Surface where, String technique, int note, boolean copies, BlockPos ground, boolean hidden) {
        s.cap().setCurrentAura(s.cap().getMaxAura());
        return Letters.write(s.p(), g, where, technique, note, copies, ground, hidden);
    }

    /** Un enemigo que aguanta lo que le echen y no se defiende. */
    private static Mob husk(MatterTests.Spot s, double x, double z) {
        Mob mob = s.put(EntityType.HUSK, s.at(x, 0, z));
        Objects.requireNonNull(mob.getAttribute(Attributes.ARMOR)).setBaseValue(0);
        Objects.requireNonNull(mob.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(1000);
        mob.setHealth(1000);
        return mob;
    }

    /** Con Nen, y el aura entera. */
    private static <T extends Mob> T user(T mob) {
        INenCapability his = NenCapabilityProvider.get(mob);
        his.setNenUnlocked(true);
        his.setNenActivated(true);
        his.setHunterXP(NenProgression.xpForLevel(40));
        NenProgression.recalculate(his);
        his.setCurrentAura(his.getMaxAura());
        return mob;
    }

    private static int lasts(LivingEntity e) { return e.getEffect(MobEffects.MOVEMENT_SLOWDOWN) == null ? 0 : Objects.requireNonNull(e.getEffect(MobEffects.MOVEMENT_SLOWDOWN)).getDuration(); }

    // ── La nota ───────────────────────────────────────────────────────────────

    /** Trazada bien, un cien; con la mano temblando, algo menos; mal, no vale. Y lo que mande un cliente que miente, tampoco. */
    @GameTest(template = FLOOR)
    public static void theNoteComesFromTheTrace(GameTestHelper helper) {
        int learn = cfg().letterLearn.get(), perfect = cfg().letterPerfect.get();
        List<String> wrong = new ArrayList<>();
        int[] junk = new int[Recording.MAX], far = new int[5000];
        Random random = new Random(3);
        for (int i = 0; i < junk.length; i++) junk[i] = random.nextInt();
        for (Glyph g : Glyph.values()) {
            int[] clean = trace(g, 0);
            int best = note(g, clean), shaky = note(g, trace(g, 4)), bad = note(g, trace(g, 12));
            say("{} | {} trazos | limpia {} | temblando {} | mal {} | en {} s", g.id, g.strokes(), best, shaky, bad, one(clean.length * Recording.STEP));
            if (best < perfect || shaky < learn || shaky >= perfect || bad >= learn) wrong.add(g.id + " saca " + best + ", " + shaky + " y " + bad);
            if (note(g, clean) != best) wrong.add(g.id + " no saca dos veces lo mismo");
            for (int[] lie : List.of(new int[0], Arrays.copyOf(clean, clean.length / 2), new int[Recording.MAX], junk, far)) if (note(g, lie) >= learn) wrong.add(g.id + " se aprende sin trazarla");
            if (g.fits(Surface.WEAPON) != g.fits(Surface.GROUND) || g.fits(Surface.SCROLL) != g.isScroll() || g.fits(Surface.WEAPON) == g.isScroll()) wrong.add(g.id + " no dice bien dónde va");
        }
        for (int n = learn; n < 100; n++) if (Letters.quality(n) > Letters.quality(n + 1) || Letters.copyNote(n) > n || Letters.copyNote(n) < learn || Letters.copyNote(n + 1) >= perfect) wrong.add("con un " + n + " las cuentas no salen");
        helper.assertTrue(wrong.isEmpty(), String.join("; ", wrong));
        helper.succeed();
    }

    /** Mal hecha solo gasta el papel; bien, se aprende para siempre. Copiarla pide sabérsela y sale algo peor que la mejor. */
    @GameTest(template = FLOOR, batch = "letras_aprender")
    public static void aLetterIsLearnedOnce(GameTestHelper helper) {
        MatterTests.Spot s = writer(helper);
        s.check("unknown".equals(write(s, Glyph.BURST, Surface.WEAPON, "", 72, true, null, false).why()), "Se copia una que no se sabe");
        LetterResultPacket bad = write(s, Glyph.BURST, Surface.WEAPON, "", cfg().letterLearn.get() - 1, false, null, false);
        s.check(!bad.written() && !s.cap().letters().knows(Glyph.BURST), "Se aprende con mala nota");
        s.check(s.count(Items.PAPER) == 64 - cfg().letterPaper.get() && s.cap().getCurrentAura() == s.cap().getMaxAura(), "Una que sale mal no gasta el papel, o gasta aura");

        LetterResultPacket first = write(s, Glyph.BURST, Surface.WEAPON, "", 80, false, null, false);
        s.check(first.written() && first.learned() && first.best() == 80, "No se aprende con un 80: " + first);
        s.check(Math.abs(s.cap().getMaxAura() - s.cap().getCurrentAura() - cfg().letterAura.get()) < 0.01, "No cuesta su aura");
        s.check(s.count(ModItems.LETTER_TALISMAN.get()) == 1, "No da el talismán");
        LetterResultPacket copy = write(s, Glyph.BURST, Surface.WEAPON, "", Letters.copyNote(80), true, null, false);
        s.check(copy.written() && !copy.learned() && copy.note() < 80 && copy.best() == 80, "La copia sale como no es: " + copy);
        s.check(write(s, Glyph.BURST, Surface.WEAPON, "", 96, false, null, false).improved() && !write(s, Glyph.BURST, Surface.WEAPON, "", 70, false, null, false).improved(), "No guarda la mejor nota");
        s.check(s.cap().letters().best(Glyph.BURST) == 96, "La mejor es " + s.cap().letters().best(Glyph.BURST));

        s.check("unknown".equals(write(s, Glyph.BURST, Surface.SCROLL, "", 90, false, null, false).why()), "Estallar cabe en un pergamino");
        s.check("no_ground".equals(write(s, Glyph.BURST, Surface.GROUND, "", 90, false, null, false).why()), "Se escribe en el suelo sin mirarlo");
        s.check("no_technique".equals(write(s, Glyph.ART, Surface.SCROLL, "nen_ball", 90, false, null, false).why()), "Se escribe una técnica que no se sabe");
        s.cap().setCurrentAura(1);
        s.check("no_aura".equals(Letters.write(s.p(), Glyph.BURST, Surface.WEAPON, "", 90, false, null, false).why()), "Se escribe sin aura");
        s.p().getInventory().clearOrCountMatchingItems(i -> i.is(Items.PAPER), -1, s.p().inventoryMenu.getCraftSlots());
        s.check("no_paper".equals(write(s, Glyph.BURST, Surface.WEAPON, "", 90, false, null, false).why()), "Se escribe sin papel");
        s.p().setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        s.check("no_brush".equals(write(s, Glyph.BURST, Surface.WEAPON, "", 90, false, null, false).why()), "Se escribe sin pincel");

        // Se guarda con la partida y pasa al renacer.
        var registries = s.p().registryAccess();
        CompoundTag saved = ((NenCapability) s.cap()).serializeNBT(registries);
        for (CompoundTag tag : List.of(saved, Rebirth.reborn(saved, "", 0.5, registries))) {
            NenCapability after = new NenCapability();
            after.deserializeNBT(registries, tag);
            s.check(after.letters().best(Glyph.BURST) == 96 && after.letters().known() == 1, "Se pierde lo aprendido, al salir o al renacer");
        }
        s.done();
    }

    /** Lo que llega de la pantalla: sin haberla abierto, o más deprisa de lo que se tarda, no se escribe nada. */
    @GameTest(template = FLOOR, batch = "letras_red", timeoutTicks = 200_000)
    public static void theServerWritesIt(GameTestHelper helper) {
        MatterTests.Spot s = writer(helper);
        int[] clean = trace(Glyph.BURST, 0);
        Letters.write(s.p(), "burst", 0, "", clean);
        Letters.open(s.p(), null);
        Letters.write(s.p(), "burst", 0, "", clean);
        Letters.write(s.p(), "nada", 0, "", clean);
        s.check(!s.cap().letters().knows(Glyph.BURST) && s.count(Items.PAPER) == 64, "Se escribe sin abrir la pantalla, o en menos de lo que se tarda");
        long from = Util.getMillis(), takes = Math.round(clean.length * Recording.STEP * 1000);
        boolean[] done = {false};
        helper.onEachTick(() -> {
            if (done[0] || Util.getMillis() - from < takes) return;
            done[0] = true;
            Letters.write(s.p(), "burst", 0, "", clean);
            s.check(s.cap().letters().best(Glyph.BURST) >= cfg().letterPerfect.get() && s.count(ModItems.LETTER_TALISMAN.get()) == 1, "El trazo bien hecho no llega: " + s.cap().letters().best(Glyph.BURST));
            s.done();
        });
    }

    // ── En un arma ────────────────────────────────────────────────────────────

    /** Cada letra hace lo suyo, gasta una carga por golpe cargado, y a los tuyos no les toca. Entre las tres cargas no pegan más que un Hatsu corriente. */
    @GameTest(template = FLOOR, batch = "letras_arma", timeoutTicks = 800)
    public static void aTalismanOnAWeapon(GameTestHelper helper) {
        MatterTests.Spot s = MatterTests.Spot.of(helper);
        ServerPlayer p = s.p();
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        p.setItemInHand(InteractionHand.OFF_HAND, sword);
        p.setItemInHand(InteractionHand.MAIN_HAND, new Ink(Glyph.BURST, 100, 0).write(new ItemStack(ModItems.LETTER_TALISMAN.get())));
        p.getMainHandItem().use(s.level(), p, InteractionHand.MAIN_HAND);
        s.check(p.getMainHandItem().isEmpty() && Ink.on(sword) instanceof Ink on && on.left() == cfg().letterCharges.get(), "El talismán no se pega al arma");
        Ink.wipe(sword);
        p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        p.setItemInHand(InteractionHand.MAIN_HAND, sword);

        // Separados lo justo: a quien esté pegado le llega además el barrido de la espada, que es de Minecraft y no mira de quién es.
        Mob foe = husk(s, 0, 2), near = husk(s, 1.9, 2.4), his = user(husk(s, -2, 2));
        Wolf pet = s.pet(s.at(0.3, 0, 4));
        float[] lost = new float[4], was = new float[2];
        Runnable hit = () -> {
            foe.setHealth(1000);
            p.attack(foe);
        };
        play(helper, BLOW,
                () -> {}, // que le dé tiempo a cargar el primero
                hit,
                () -> {
                    lost[0] = 1000 - foe.getHealth();
                    new Ink(Glyph.BURST, 100, 3).write(sword);
                    was[0] = near.getHealth();
                    was[1] = pet.getHealth();
                    hit.run();
                    p.attack(foe); // otro al momento, sin cargar
                },
                () -> {
                    lost[1] = 1000 - foe.getHealth() - lost[0];
                    lost[2] = was[0] - near.getHealth();
                    s.check(lost[1] > 0 && lost[2] > 0 && lost[2] < lost[1], "No estalla: " + lost[1] + " y al lado " + lost[2]);
                    s.check(pet.getHealth() == was[1], "Le da a tu mascota");
                    s.check(Ink.on(sword) instanceof Ink ink && ink.left() == 2, "Gasta carga un golpe sin cargar, o no la gasta uno cargado");
                    new Ink(Glyph.SLOW, 100, 1).write(sword);
                    hit.run();
                },
                () -> {
                    s.check(lasts(foe) > 0 && Ink.on(sword) == null, "No frena, o la letra no se borra al acabarse");
                    new Ink(Glyph.CUT, 100, 2).write(sword);
                    hit.run(); // este no tiene Nen que cortar
                },
                () -> {
                    s.check(Ink.on(sword) instanceof Ink ink && ink.left() == 2, "Cortar se gasta con quien no tiene Nen");
                    p.attack(his);
                },
                () -> {
                    s.check(his.hasEffect(ModEffects.FORCED_ZETSU) && Ink.on(sword) instanceof Ink ink && ink.left() == 1, "No corta el Nen");
                    p.attack(his);
                },
                () -> {
                    s.check(Ink.on(sword) instanceof Ink ink && ink.left() == 1, "Se puede cortar una vez detrás de otra");
                    s.look(foe.getBoundingBox().getCenter());
                    foe.setHealth(1000);
                    s.cap().setNenType(NenType.EMITTER);
                    s.cap().learnHatsu("nen_ball");
                    s.cap().setCurrentAura(s.cap().getMaxAura());
                    HatsuTests.press(p, Objects.requireNonNull(HatsuRegistry.get("nen_ball")), false);
                },
                () -> {
                    lost[3] = 1000 - foe.getHealth();
                    say("arma | golpe de espada de hierro {} | estallar suma {} y {} al lado, entre las tres {} | nen_ball {}",
                            one(lost[0]), one(lost[1]), one(lost[2]), one(lost[1] * cfg().letterCharges.get()), one(lost[3]));
                    s.check(lost[1] * cfg().letterCharges.get() <= lost[3] * 1.2F, "Un talismán entero pega más que una Bola de Nen");
                    s.done();
                });
    }

    /** La marca es para el puño: el siguiente puñetazo cargado entra más, y solo ese. */
    @GameTest(template = FLOOR, batch = "letras_marca", timeoutTicks = 400)
    public static void aMarkIsForTheFist(GameTestHelper helper) {
        MatterTests.Spot s = MatterTests.Spot.of(helper);
        Mob foe = husk(s, 0, 2);
        float[] lost = new float[2];
        Runnable punch = () -> {
            foe.setHealth(1000);
            s.cap().setCurrentAura(s.cap().getMaxAura());
            say("puño | cargado al {} %, postura {}, daño base {}, cae {}", one(s.p().getAttackStrengthScale(0.5F) * 100), s.cap().getActiveTechnique(), one((float) s.p().getAttributeValue(Attributes.ATTACK_DAMAGE)), one(s.p().fallDistance));
            s.p().attack(foe);
        };
        play(helper, BLOW, () -> {}, punch, // el que abre la pelea no cuenta: se compara con uno de en medio
                () -> {
                    say("puño | el que abre la pelea {}", one(1000 - foe.getHealth()));
                    punch.run();
                },
                () -> {
                    lost[0] = 1000 - foe.getHealth();
                    LetterStrike.blow(s.p(), Glyph.MARK, 100, foe);
                    s.check(LetterStrike.isMarked(s.p(), foe) && foe.hasEffect(MobEffects.GLOWING), "No lo marca");
                    punch.run();
                },
                () -> {
                    lost[1] = 1000 - foe.getHealth();
                    s.check(!LetterStrike.isMarked(s.p(), foe), "La marca no se gasta");
                    punch.run();
                },
                () -> {
                    float after = 1000 - foe.getHealth(), more = lost[1] / lost[0] - 1;
                    say("marca | puñetazo {} | con marca {} (+{} %) | el siguiente {}", one(lost[0]), one(lost[1]), one(more * 100), one(after));
                    s.check(Math.abs(more - cfg().letterMarkFist.get()) < 0.1, "La marca suma " + more);
                    s.check(Math.abs(after / lost[0] - 1) < 0.1, "Sigue sumando después: " + after);
                    s.done();
                });
    }

    /** A un jefe no se le corta el Nen, y lo demás le hace mucho menos. */
    @GameTest(template = FLOOR, batch = "letras_jefe", timeoutTicks = 200)
    public static void aBossHardlyNotices(GameTestHelper helper) {
        MatterTests.Spot s = MatterTests.Spot.of(helper);
        Mob foe = user(husk(s, -1.5, 2));
        NenMentor boss = user(s.put(ModEntities.NEFERPITOU.get(), s.at(1.5, 0, 2)));
        boss.setAuraGuard(100);
        s.check(boss.isBoss(), "No pelea como jefe");
        INenCapability his = NenCapabilityProvider.get(foe), its = NenCapabilityProvider.get(boss);
        float a = his.getCurrentAura(), b = its.getCurrentAura();
        for (Glyph g : List.of(Glyph.SLOW, Glyph.CUT)) for (LivingEntity e : List.of(foe, boss)) LetterStrike.blow(s.p(), g, 100, e);
        float takes = a - his.getCurrentAura(), less = b - its.getCurrentAura();
        say("jefe | frenar {} ticks, y a un jefe {} | cortar {} de aura, y a un jefe {}", lasts(foe), lasts(boss), one(takes), one(less));
        s.check(foe.hasEffect(ModEffects.FORCED_ZETSU) && !boss.hasEffect(ModEffects.FORCED_ZETSU), "A un jefe se le corta el Nen, o a los demás no");
        double part = cfg().hatsuBossControl.get() + 0.05;
        s.check(lasts(foe) > 0 && lasts(boss) <= lasts(foe) * part && takes > 0 && less <= takes * part, "A un jefe le hace lo mismo que a los demás");
        s.done();
    }

    // ── En el suelo ───────────────────────────────────────────────────────────

    /** Salta con el primer enemigo, una vez, y no con los tuyos. Hay un tope, se borra con el suelo, se guarda con el mundo y espera a quien la puso. */
    @GameTest(template = FLOOR, batch = "letras_trampa", timeoutTicks = 400)
    public static void aTrapWaitsForAnEnemy(GameTestHelper helper) {
        MatterTests.Spot s = writer(helper);
        ServerPlayer p = s.p();
        s.level().getServer().setPvpAllowed(true);
        Traps traps = Traps.of(p.server);
        BlockPos at = s.pos(0, 0.1, 2);
        ServerPlayer mate = HappeningTests.join(helper, 40);
        Parties.of(p.server).invite(p, mate);
        Parties.of(p.server).accept(mate);
        s.check(write(s, Glyph.SLOW, Surface.GROUND, "", 100, false, at, false).written() && traps.count(p.getUUID()) == 1, "No se escribe en el suelo");
        Wolf pet = s.pet(Vec3.atBottomCenterOf(at));
        mate.setPos(Vec3.atBottomCenterOf(at));
        float[] lost = new float[2];
        Mob[] foe = new Mob[3];
        play(helper, 8,
                () -> {
                    s.check(traps.count(p.getUUID()) == 1 && lasts(pet) == 0 && lasts(mate) == 0, "Salta con los tuyos");
                    pet.discard();
                    mate.setPos(s.at(0, 0, -1));
                    foe[0] = husk(s, 0, 2);
                },
                () -> {
                    s.check(traps.count(p.getUUID()) == 0 && lasts(foe[0]) > 0 && foe[0].hasEffect(ModEffects.BOUND), "No salta con un enemigo, o no lo clava");
                    foe[0].discard();
                    write(s, Glyph.BURST, Surface.GROUND, "", 100, false, at, false);
                    foe[0] = husk(s, 0, 2);
                },
                () -> {
                    lost[0] = 1000 - foe[0].getHealth();
                    foe[0].setHealth(1000);
                    LetterStrike.blow(p, Glyph.BURST, 100, foe[0]);
                    lost[1] = 1000 - foe[0].getHealth();
                    say("suelo | estallar {} y en un arma {}", one(lost[0]), one(lost[1]));
                    s.check(Math.abs(lost[0] / lost[1] - cfg().letterTrapPower.get()) < 0.1, "En el suelo no hace lo que dice el ajuste");
                    foe[0].discard();
                    // Quien tiene Nen la ve venir, menos si va con In.
                    write(s, Glyph.SLOW, Surface.GROUND, "", 100, false, at, false);
                    foe[1] = user(s.put(ModWorldNpcs.ASESINO_SUELDO.get(), Vec3.atBottomCenterOf(at)));
                },
                () -> {
                    lost[0] = lasts(foe[1]);
                    foe[1].discard();
                    write(s, Glyph.SLOW, Surface.GROUND, "", 100, false, at, true);
                    foe[2] = user(s.put(ModWorldNpcs.ASESINO_SUELDO.get(), Vec3.atBottomCenterOf(at)));
                },
                () -> {
                    lost[1] = lasts(foe[2]);
                    say("suelo | frenar a quien tiene Nen: a la vista {} ticks, con In {}", one(lost[0]), one(lost[1]));
                    s.check(lost[0] > 0 && lost[1] > lost[0] * 1.5, "Con In no le hace más");
                    foe[2].discard();
                    for (int i = 0; i <= cfg().letterTraps.get(); i++) write(s, Glyph.BURST, Surface.GROUND, "", 100, false, s.pos(i - 2, 0.1, 1), false);
                    s.check(traps.count(p.getUUID()) == cfg().letterTraps.get(), "Se pueden tener " + traps.count(p.getUUID()));
                    Traps again = Traps.load(traps.save(new CompoundTag(), p.registryAccess()), p.registryAccess());
                    s.check(again.count(p.getUUID()) == traps.count(p.getUUID()), "No se guardan con el mundo");
                    s.level().setBlockAndUpdate(s.pos(0, 0.1, 1), Blocks.STONE.defaultBlockState());
                },
                () -> {
                    s.check(traps.count(p.getUUID()) == cfg().letterTraps.get() - 1, "Taparla no la borra");
                    s.level().removeBlock(s.pos(0, 0.1, 1), false);
                    traps.clear(p.getUUID());
                    write(s, Glyph.BURST, Surface.GROUND, "", 100, false, at, false);
                    Parties.of(p.server).leave(mate);
                    p.server.getPlayerList().remove(mate);
                    p.server.getPlayerList().remove(p);
                    foe[0] = husk(s, 0, 2);
                },
                () -> {
                    s.check(foe[0].getHealth() == 1000 && traps.count(p.getUUID()) == 1, "Salta sin quien la puso");
                    traps.clear(p.getUUID());
                    s.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(24)).forEach(Mob::discard);
                    helper.succeed();
                });
    }

    // ── El pergamino de guardar ───────────────────────────────────────────────

    /** Cuánto hay de cada cosa entre todo eso. */
    private static Map<String, Integer> sum(List<Container> chests, ItemStack... scrolls) {
        Map<String, Integer> out = new TreeMap<>();
        List<ItemStack> all = new ArrayList<>();
        for (Container c : chests) for (int i = 0; i < c.getContainerSize(); i++) all.add(c.getItem(i));
        for (ItemStack s : scrolls) all.addAll(Sealing.inside(s));
        for (ItemStack i : all) if (!i.isEmpty()) out.merge(i.getHoverName().getString() + i.getDamageValue() + i.has(DataComponents.CONTAINER), i.getCount(), Integer::sum);
        return out;
    }

    private static ItemStack scroll(int note) { return new Ink(Glyph.STORE, note, 0).write(new ItemStack(ModItems.STORAGE_SCROLL.get())); }

    private static ChestBlockEntity chest(MatterTests.Spot s, BlockPos pos, ChestType type) {
        BlockState state = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.TYPE, type);
        s.level().setBlock(pos, state, 2 | 16); // sin avisar a los de al lado: el doble se pone entero
        return (ChestBlockEntity) Objects.requireNonNull(s.level().getBlockEntity(pos));
    }

    /** Lo que entra sale, ni más ni menos: a medio llenar, con cofres dobles, con alguien mirando, sin abrir y roto en el suelo. */
    @GameTest(template = FLOOR, batch = "letras_guardar", timeoutTicks = 200)
    public static void aScrollLosesNothing(GameTestHelper helper) {
        MatterTests.Spot s = MatterTests.Spot.of(helper);
        ServerPlayer p = s.p();
        ChestBlockEntity from = chest(s, s.pos(-2, 0.1, 2), ChestType.SINGLE), to = chest(s, s.pos(0, 0.1, 2), ChestType.SINGLE);
        for (int i = 0; i < 18; i++) from.setItem(i, new ItemStack(i % 2 == 0 ? Items.COBBLESTONE : Items.DIRT, 64));
        ItemStack worn = new ItemStack(Items.DIAMOND_SWORD), box = new ItemStack(Items.SHULKER_BOX);
        worn.setDamageValue(77);
        worn.set(DataComponents.CUSTOM_NAME, Component.literal("la mía"));
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND, 3))));
        from.setItem(0, worn);
        from.setItem(1, box);
        from.setItem(2, scroll(100));
        Map<String, Integer> all = sum(List.of(from, to));

        // Con un clic, como quien juega: se lo lleva sin abrir el cofre.
        int room = Sealing.rows(60) * Sealing.ROW;
        p.setItemInHand(InteractionHand.MAIN_HAND, scroll(60));
        ItemStack held = p.getMainHandItem();
        Vec3 top = Vec3.atCenterOf(from.getBlockPos());
        p.gameMode.useItemOn(p, s.level(), held, InteractionHand.MAIN_HAND, new BlockHitResult(top, Direction.UP, from.getBlockPos(), false));
        s.check(p.containerMenu == p.inventoryMenu, "Se abre el cofre");
        s.check(Sealing.inside(held).size() == room, "Con un 60 caben " + room + " y guarda " + Sealing.inside(held).size());
        s.check(sum(List.of(from, to), held).equals(all), "Al guardar cambia lo que hay");
        s.check(from.getItem(1).is(Items.SHULKER_BOX) && Ink.on(from.getItem(2)) != null, "Guarda una caja de shulker u otro pergamino");
        s.check(!held.getItem().canFitInsideContainerItems(), "Cabe en un saco o en una caja de shulker");

        // El otro, a medio llenar: lo que no cabe sigue en el pergamino.
        for (int i = 0; i < 27; i++) if (i > 3) to.setItem(i, new ItemStack(Items.STICK, 64));
        all = sum(List.of(from, to), held);
        s.check(Sealing.use(p, held, to.getBlockPos()) && Sealing.isFull(held), "No deja nada en un cofre a medio llenar");
        s.check(sum(List.of(from, to), held).equals(all), "Al dejarlo a medias cambia lo que hay");
        s.check(!Sealing.use(p, held, to.getBlockPos()) && sum(List.of(from, to), held).equals(all), "Con el cofre lleno cambia algo");
        for (int i = 4; i < 27; i++) to.setItem(i, ItemStack.EMPTY);
        all = sum(List.of(from, to), held);
        s.check(Sealing.use(p, held, to.getBlockPos()) && held.isEmpty() && sum(List.of(from, to)).equals(all), "Al acabar no está todo fuera, o no se gasta");

        // Con alguien mirando, y sin abrir todavía.
        ItemStack perfect = scroll(100);
        ServerPlayer other = HappeningTests.join(helper, 40);
        other.setPos(s.at(0, 0, 1));
        other.openMenu(to);
        s.check(!Sealing.use(p, perfect, to.getBlockPos()) && !Sealing.isFull(perfect), "Se vacía con alguien mirando");
        other.closeContainer();
        p.server.getPlayerList().remove(other);
        from.setLootTable(BuiltInLootTables.SIMPLE_DUNGEON, 7);
        s.check(!Sealing.use(p, perfect, from.getBlockPos()) && from.getLootTable() != null, "Se lleva lo de un cofre que nadie ha abierto");
        from.setLootTable(null, 0);

        // Uno doble, entero, con una letra casi perfecta: le cabe todo y no se gasta.
        from.clearContent();
        to.clearContent();
        s.level().removeBlock(from.getBlockPos(), false);
        s.level().removeBlock(to.getBlockPos(), false);
        ChestBlockEntity right = chest(s, s.pos(0, 0.1, 2), ChestType.RIGHT);
        BlockPos beside = right.getBlockPos().relative(ChestBlock.getConnectedDirection(right.getBlockState()));
        ChestBlockEntity left = chest(s, beside, ChestType.LEFT);
        for (ChestBlockEntity half : List.of(right, left)) for (int i = 0; i < 27; i++) half.setItem(i, new ItemStack(half == right ? Items.COBBLESTONE : Items.DIRT, 1 + i));
        all = sum(List.of(right, left));
        s.check(Sealing.use(p, perfect, beside) && Sealing.inside(perfect).size() == 54 && right.isEmpty() && left.isEmpty(), "No le cabe un cofre doble: " + Sealing.inside(perfect).size());
        // Guardado con la partida y vuelto a cargar.
        ItemStack loaded = ItemStack.parseOptional(p.registryAccess(), (CompoundTag) perfect.save(p.registryAccess()));
        s.check(sum(List.of(), loaded).equals(all), "Se pierde algo al guardar la partida");

        // Roto en el suelo, suelta lo que llevaba.
        ItemEntity fallen = new ItemEntity(s.level(), s.at(0, 1, 0).x, s.at(0, 1, 0).y, s.at(0, 1, 0).z, loaded);
        s.check(fallen.lifespan > 100_000, "Lleno, desaparece con el tiempo");
        loaded.onDestroyed(fallen);
        Map<String, Integer> out = new TreeMap<>();
        for (ItemEntity e : s.level().getEntitiesOfClass(ItemEntity.class, new AABB(s.at(0, 1, 0), s.at(0, 1, 0)).inflate(4))) {
            out.merge(e.getItem().getHoverName().getString() + 0 + false, e.getItem().getCount(), Integer::sum);
            e.discard();
        }
        s.check(out.equals(all), "Al romperse suelta " + out + " y llevaba " + all);

        s.check(Sealing.use(p, perfect, right.getBlockPos()) && !perfect.isEmpty() && !Sealing.isFull(perfect), "Casi perfecto, se gasta");
        s.check(sum(List.of(right, left)).equals(all), "En el doble no vuelve todo");
        say("guardar | huecos con un 60: {}, con un 80: {}, con un {}: {}", room, Sealing.rows(80) * Sealing.ROW, cfg().letterPerfect.get(), Sealing.rows(cfg().letterPerfect.get()) * Sealing.ROW);
        for (ChestBlockEntity half : List.of(right, left)) {
            half.clearContent();
            s.level().removeBlock(half.getBlockPos(), false);
        }
        s.done();
    }

    // ── El pergamino de técnica ───────────────────────────────────────────────

    /** Lo paga quien lo escribe y lo lanza cualquiera con rango. Después hay que esperar para abrir otro, y el casi perfecto lo recarga quien sepa la técnica. */
    @GameTest(template = FLOOR, batch = "letras_tecnica", timeoutTicks = 200)
    public static void aScrollIsPaidOnce(GameTestHelper helper) {
        MatterTests.Spot s = writer(helper);
        ServerPlayer p = s.p();
        INenCapability cap = s.cap();
        HatsuTechnique ball = Objects.requireNonNull(HatsuRegistry.get("nen_ball"));
        cap.setHunterXP(NenProgression.xpForLevel(100));
        NenProgression.recalculate(cap);
        for (String no : List.of("bungee_pull", "medical_nen", "nen_copy", "rayo_vital", "fake_double", "", "nada")) s.check(Written.writable(no) == null, "Se puede escribir «" + no + "»");
        s.check(Written.writable("nen_ball") == ball, "No se puede escribir una Bola de Nen");

        cap.learnHatsu("nen_ball");
        s.check(write(s, Glyph.ART, Surface.SCROLL, "nen_ball", 80, false, null, false).written(), "No se escribe una técnica sabida");
        float paid = cap.getMaxAura() - cap.getCurrentAura();
        s.check(Math.abs(paid - ball.usualCost(cap)) < 0.01 && cap.getHatsuCooldown("nen_ball") > 0, "No se paga su aura y su recarga: " + paid);
        s.check("resting".equals(write(s, Glyph.ART, Surface.SCROLL, "nen_ball", 80, false, null, false).why()), "Se escribe otra vez en plena recarga");
        ItemStack mine = p.getInventory().items.stream().filter(i -> i.is(ModItems.ART_SCROLL.get())).findFirst().orElse(ItemStack.EMPTY);
        s.check(Written.Spell.on(mine) instanceof Written.Spell spell && spell.full() && spell.technique().equals("nen_ball"), "El pergamino no lleva la técnica");

        Mob foe = husk(s, 0, 3);
        ServerPlayer other = HappeningTests.join(helper, 1);
        INenCapability his = NenCapabilityProvider.get(other);
        other.setPos(s.at(1, 0, 0));
        s.check(!Written.use(other, mine) && Written.Spell.on(mine) instanceof Written.Spell still && still.full(), "Lo abre quien no tiene rango");
        his.setHunterXP(NenProgression.xpForLevel(100));
        NenProgression.recalculate(his);
        his.setCurrentAura(his.getMaxAura());
        other.lookAt(EntityAnchorArgument.Anchor.EYES, foe.getBoundingBox().getCenter());
        s.check(Written.use(other, mine) && mine.isEmpty(), "No lo lanza quien no sabe la técnica, o no se gasta");
        s.check(his.getCurrentAura() == his.getMaxAura() && his.getHatsuCooldown("nen_ball") == 0, "Le cuesta algo a quien lo abre");
        s.check(his.getHatsuCooldown(Written.REST) >= cfg().letterScrollRest.get(), "No hay que esperar para abrir otro");

        ItemStack perfect = Written.scroll("nen_ball", 100, 1, "prueba");
        s.check(!Written.use(other, perfect), "Se abren dos seguidos");
        his.setHatsuCooldown(Written.REST, 0);
        s.check(Written.use(other, perfect) && !perfect.isEmpty() && Written.Spell.on(perfect) instanceof Written.Spell empty && !empty.full(), "Casi perfecto, se gasta o sigue lleno");
        his.setHatsuCooldown(Written.REST, 0);
        s.check(!Written.use(other, perfect), "Lo recarga quien no sabe la técnica");
        cap.setHatsuCooldown("nen_ball", 0);
        cap.setCurrentAura(cap.getMaxAura());
        s.check(Written.use(p, perfect) && Written.Spell.on(perfect) instanceof Written.Spell again && again.full() && cap.getCurrentAura() < cap.getMaxAura() && cap.getHatsuCooldown("nen_ball") > 0, "No lo recarga quien la sabe, o le sale gratis");
        helper.runAfterDelay(30, () -> {
            s.check(foe.getHealth() < 1000, "La Bola de Nen del pergamino no llega");
            p.server.getPlayerList().remove(other);
            s.done();
        });
    }

    // ── Los textos ────────────────────────────────────────────────────────────

    /** Cada letra dice cómo se llama y qué hace en cada sitio donde se escribe, en los dos idiomas, y cada pega tiene su explicación. */
    @GameTest(template = FLOOR)
    public static void everyLetterHasItsTexts(GameTestHelper helper) throws java.io.IOException {
        List<String> keys = new ArrayList<>(), wrong = new ArrayList<>();
        for (Glyph g : Glyph.values()) {
            keys.add(g.key());
            for (Surface where : Surface.values()) if (g.fits(where)) keys.add(g.key() + "." + where.name().toLowerCase(Locale.ROOT));
        }
        for (String why : List.of("no_nen", "no_brush", "unknown", "no_aura", "no_ground", "no_paper", "no_technique", "resting", "faded", "no_weapon", "same", "rank", "scroll_rest", "refilled")) keys.add("letter.myhunterxh.why." + why);
        for (String said : List.of("not_here", "unopened", "watched", "blocked", "wont_fit", "empty_chest", "sealed", "sealed_some", "no_room", "opened", "opened_some", "opened_keeps")) keys.add("letter.myhunterxh.store." + said);
        for (String lang : List.of("es_es", "en_us")) {
            try (var in = Objects.requireNonNull(LetterTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/lang/" + lang + ".json"))) {
                JsonObject texts = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (String key : keys) if (!texts.has(key)) wrong.add(lang + " " + key);
            }
        }
        helper.assertTrue(wrong.isEmpty(), "Faltan textos: " + String.join(", ", wrong));
        helper.succeed();
    }
}
