package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.MentorEntity;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.foe.Habit;
import com.myhunterxh.foe.Habits;
import com.myhunterxh.foe.HeadShot;
import com.myhunterxh.foe.Minds;
import com.myhunterxh.foe.Reflex;
import com.myhunterxh.hatsu.CastAnim;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.clash.Clashes;
import com.myhunterxh.hatsu.clash.Rhythm;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.nen.system.Sparring;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/** Los rivales que piensan: cada costumbre pasa de verdad, se le puede ganar, y quien la sabe no pega más que antes. Los siete grandes, en {@link ClashCheck}. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RivalTests {

    private static final String FLOOR = "test_floor", BATCH = "costumbres", BALL = "nen_ball";
    private static final int FAR = -84_000, APART = 512, LONG = 4_000;

    private RivalTests() {}

    // ── Sin pelear ────────────────────────────────────────────────────────────

    /** Lo que sabe cada uno es de alguien que existe, y está escrito. */
    @GameTest(template = FLOOR)
    public static void everyHabitIsWritten(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (String who : Habits.everyone()) if (!BuiltInRegistries.ENTITY_TYPE.containsKey(MyHunterXH.id(who))) wrong.add(who + " no existe");
        Language texts = Language.getInstance();
        for (Habit h : Habit.values()) for (String key : new String[] {"", ".text"}) if (!texts.has("habit.myhunterxh." + h.id + key)) wrong.add("Falta habit.myhunterxh." + h.id + key);
        for (String key : new String[] {"foe_cut", "foe_found", "foe_twin", "foe_learned", "foe_dodged"}) if (!texts.has("combat.myhunterxh." + key)) wrong.add("Falta combat.myhunterxh." + key);
        for (String key : new String[] {"foe_cut", "foe_retreat", "foe_twin", "foe_orders", "foe_learned", "reflex"}) if (!texts.has("tutorial.myhunterxh." + key)) wrong.add("Falta tutorial.myhunterxh." + key);
        for (Habit h : Habit.values()) if (Habits.everyone().stream().noneMatch(w -> Habits.of(w).contains(h))) wrong.add("Nadie sabe " + h.id);
        if (Habit.read(Habit.mask(EnumSet.of(Habit.CUTS, Habit.ORDERS))).size() != 2) wrong.add("No llegan enteras a la pantalla");
        if (!wrong.isEmpty()) helper.fail(String.join("; ", wrong));
        helper.succeed();
    }

    /** Se esquiva solo a quien se saca mucho nivel, nunca del todo, y ni a los de tu talla ni a los de la historia. */
    @GameTest(template = FLOOR)
    public static void weakOnesBarelyTouchYou(GameTestHelper helper) {
        ServerPlayer p = HappeningTests.join(helper, 90);
        if (Reflex.chance(30, 20) != 0 || Reflex.chance(100, 1) != NenConfig.COMMON.reflexMost.get() || Reflex.chance(100, 1) >= 1) helper.fail("Las cuentas de los reflejos no cuadran");
        record Row(EntityType<? extends WorldNpcEntity> type, boolean story) {}
        for (Row row : List.of(new Row(ModWorldNpcs.MATON.get(), false), new Row(ModWorldNpcs.GUARDIA_REAL.get(), false), new Row(ModWorldNpcs.MATON.get(), true))) {
            WorldNpcEntity foe = Objects.requireNonNull(row.type.spawn(helper.getLevel(), helper.absolutePos(new BlockPos(5, 2, 5)), MobSpawnType.EVENT));
            if (row.story) foe.getPersistentData().putString("StoryOwner", p.getUUID().toString());
            FoeGrowth.meet(foe, p);
            int missed = 0, of = 400;
            for (int i = 0; i < of; i++) {
                p.setHealth(p.getMaxHealth());
                p.invulnerableTime = 0;
                if (!p.hurt(p.damageSources().mobAttack(foe), 4)) missed++;
            }
            double want = row.story ? 0 : Reflex.chance(90, FoeGrowth.level(foe)), got = missed / (double) of;
            MyHunterXH.LOGGER.info("REFLEJOS {}{} de nivel {} contra alguien de 90: falla el {} %", row.type.toShortString(), row.story ? " de la historia" : "", FoeGrowth.level(foe), Math.round(100 * got));
            foe.discard();
            if (Math.abs(want - got) > 0.1) helper.fail(row.type.toShortString() + " falla " + got + " y tenía que fallar " + want);
        }
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    /** A la cabeza duele más, y disparar recto a alguien que está a tu altura no cuenta como cabeza. */
    @GameTest(template = FLOOR)
    public static void theHeadHurtsMore(GameTestHelper helper) {
        WorldNpcEntity foe = Objects.requireNonNull(ModWorldNpcs.MATON.get().spawn(helper.getLevel(), helper.absolutePos(new BlockPos(5, 2, 5)), MobSpawnType.EVENT));
        foe.setNoAi(true);
        Vec3 way = new Vec3(1.4, 0, 0), feet = foe.position().add(-0.9, 0, 0);
        boolean legs = HeadShot.hits(foe, feet.add(0, 0.4, 0), way), chest = HeadShot.hits(foe, feet.add(0, 1.37, 0), way), head = HeadShot.hits(foe, feet.add(0, foe.getBbHeight() * 0.93, 0), way);
        if (legs || chest || !head) helper.fail("Cuenta como cabeza: piernas " + legs + ", pecho " + chest + ", cabeza " + head);
        foe.discard();
        helper.succeed();
    }

    // ── Peleando ──────────────────────────────────────────────────────────────

    /** Alguien que carga delante de un rival que solo sabe lo que se le diga. Cada prueba, en su llano. */
    private abstract static class Scene extends Walker {
        final HatsuTechnique ball = Objects.requireNonNull(HatsuRegistry.get(BALL));
        AbstractNenNpc foe;
        int round, t = -1; // tick() suma antes de jugar: así la primera vuelta también pasa por t == 0, que es donde se prepara

        Scene(GameTestHelper helper, int place, int hunter) {
            super(helper, new BlockPos(FAR, 0, FAR + place * APART), hunter, HunterRole.HUNTER);
            cap().setNenType(NenType.EMITTER);
            cap().learnHatsu(BALL);
        }

        final <T extends AbstractNenNpc> T bring(EntityType<T> type, double dx, double dz, Habit... knows) {
            T it = Objects.requireNonNull(type.spawn(level, BlockPos.containing(mid.add(dx, 0, dz)), MobSpawnType.EVENT));
            it.setPos(mid.add(dx, 0, dz));
            it.setPersistenceRequired();
            if (it instanceof WorldNpcEntity npc) FoeGrowth.meet(npc, p);
            it.mind().only(knows.length == 0 ? Set.of() : EnumSet.copyOf(List.of(knows)));
            it.setTarget(p);
            return it;
        }

        final boolean charging() { return !CastAnim.charging(p).isEmpty(); }

        /** Descansado, entero y cargando. */
        final void charge() {
            rest();
            CastAnim.cancelCharge(p);
            CastAnim.beginCharge(p, ball);
        }

        final void rest() {
            cap().getHatsuCooldowns().clear();
            cap().setCurrentAura(cap().getMaxAura());
            p.setHealth(p.getMaxHealth());
            p.invulnerableTime = 0;
            p.removeAllEffects();
            Clashes.rested(p);
        }

        final void look(AbstractNenNpc at) { p.lookAt(EntityAnchorArgument.Anchor.EYES, at.getBoundingBox().getCenter()); }

        final void next() {
            round++;
            t = -1;
        }

        static void say(String text, Object... args) { MyHunterXH.LOGGER.info("COSTUMBRE " + text, args); }

        @Override
        final void tick() {
            t++;
            if (foe != null && foe.isAlive() && foe.getTarget() == null) foe.setTarget(p);
            play();
        }

        abstract void play();
    }

    /** Corta: a quien se queda quieto le tira la carga, de lejos y de cerca. Quien se quita al verle el gesto la conserva. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theyCutYouOff(GameTestHelper helper) {
        new Scene(helper, 0, 30) {
            int busy;

            @Override
            void begin() { foe = bring(ModWorldNpcs.MERCENARIO_ELITE.get(), 0, 12, Habit.CUTS); }

            @Override
            void play() {
                boolean aside = round == 1;
                if (t == 0) {
                    stand(0, 0);
                    foe.setPos(mid.add(0, 0, round == 2 ? 4 : 12));
                    foe.setHealth(foe.getMaxHealth());
                    foe.mind().only(Set.of(Habit.CUTS));
                    busy = 0;
                    charge();
                }
                look(foe);
                if (foe.mind().isBusy()) busy++;
                if (aside && busy > 0) p.setPos(p.position().add(RUN, 0, 0));
                if (aside) {
                    if (busy == 0 || busy > 0 && foe.mind().isBusy() || t < 60) {
                        check(t < 200, "No intenta cortar a quien carga");
                        return;
                    }
                    check(charging(), "Quitándose a tiempo, también se la corta");
                    say("corta, apartándose: la carga sigue");
                } else {
                    if (charging()) {
                        check(t < 200, "A quien se queda quieto no le corta la carga en diez segundos");
                        return;
                    }
                    check(busy >= 9, "Corta sin avisar: se le ve venir " + busy + " ticks");
                    check(cap().getHatsuCooldown(BALL) == 0, "Por una carga cortada hay que esperar");
                    say("corta, {}: la carga cae a los {} ticks, y quita el {} %", round == 0 ? "de lejos" : "de cerca", t, Math.round(100 * (1 - p.getHealth() / p.getMaxHealth())));
                }
                if (round == 2) {
                    foe.discard();
                    finish();
                } else {
                    next();
                }
            }
        }.run();
    }

    /** Choca: si se suelta mientras junta lo suyo, se decide a ritmo; si no, sale en línea recta y se puede esquivar. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theyAnswerWithTheirOwn(GameTestHelper helper) {
        new Scene(helper, 1, 30) {
            Rhythm pace;
            int beat;

            @Override
            void begin() { foe = bring(ModWorldNpcs.CAZADOR_ELITE.get(), 0, 6, Habit.CLASHES); }

            @Override
            void play() {
                boolean clashes = round < 2, wins = round == 0, aside = round == 2;
                if (t == 0) {
                    stand(0, 0);
                    foe.setPos(mid.add(0, 0, 6));
                    foe.setHealth(foe.getMaxHealth());
                    foe.removeAllEffects();
                    foe.mind().only(Set.of(Habit.CLASHES));
                    beat = -1;
                    charge();
                }
                look(foe);
                if (beat < 0) {
                    check(t < 200, "No contesta a quien carga, en la vuelta " + round);
                    if (!foe.mind().isGathering() || t < 24) return;
                    beat = 0;
                    rest();
                    foe.setHealth(foe.getMaxHealth());
                    if (!clashes) return;
                    HatsuTests.press(p, ball, true);
                    check(Clashes.holds(p) && Clashes.holds(foe), "No chocan");
                    pace = new Rhythm(Rhythm.LEAD, (Minds.level(foe) >= 50 ? NenConfig.COMMON.clashFast : NenConfig.COMMON.clashEvery).get(), NenConfig.COMMON.clashBeats.get());
                    return;
                }
                beat++;
                float lost;
                if (!clashes) {
                    if (aside && foe.mind().isBusy()) p.setPos(p.position().add(RUN, 0, 0));
                    if (foe.mind().isBusy()) return;
                    lost = p.getMaxHealth() - p.getHealth();
                    say("choca, sin chocar y {}: quita el {} %", aside ? "apartándose" : "quieto", Math.round(100 * lost / p.getMaxHealth()));
                    check(aside ? lost == 0 : lost > 0 && lost < p.getMaxHealth() * 0.5F, (aside ? "Apartándose" : "Quieto") + " pierde " + lost);
                } else {
                    if (wins && beat == pace.at(pace.nearest(beat))) Clashes.press(p, beat);
                    if (beat < pace.end() + (wins ? 30 : 8)) return;
                    lost = p.getMaxHealth() - p.getHealth();
                    float his = foe.getMaxHealth() - foe.getHealth();
                    say("choca y {}: pierdes el {} % y él el {} %", wins ? "ganas" : "pierdes", Math.round(100 * lost / p.getMaxHealth()), Math.round(100 * his / foe.getMaxHealth()));
                    check(wins ? his > 0 : lost > 0 && lost < p.getMaxHealth() * 0.5F, "Al chocar pierden " + lost + " y " + his);
                    check(!Clashes.holds(p) && !Clashes.holds(foe) && !p.hasEffect(ModEffects.BOUND), "Alguien se queda trabado");
                    if (!foe.isAlive()) foe = bring(ModWorldNpcs.CAZADOR_ELITE.get(), 0, 6, Habit.CLASHES);
                }
                if (round == 3) {
                    foe.discard();
                    finish();
                } else {
                    next();
                }
            }
        }.run();
    }

    /** Se aparta: se esconde y se cura. Con Gyo o de un golpe se lo encuentra; si se le deja, vuelve con más vida, y solo lo hace una vez. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theyBackOffToHeal(GameTestHelper helper) {
        new Scene(helper, 2, 30) {
            boolean hid;

            @Override
            void begin() { foe = bring(ModWorldNpcs.ASESINO_SUELDO.get(), 0, 6, Habit.RETREATS); }

            @Override
            void play() {
                if (t == 0) {
                    stand(0, 0);
                    rest();
                    cap().setGyoActiveTicks(0);
                    foe.setPos(mid.add(0, 0, 4));
                    foe.removeAllEffects();
                    foe.mind().only(Set.of(Habit.RETREATS));
                    foe.setHealth(foe.getMaxHealth() * 0.3F);
                    hid = false;
                }
                p.setHealth(p.getMaxHealth());
                if (!hid) {
                    check(t < 120, "Con poca vida no se esconde");
                    if (!foe.mind().isHiding()) return;
                    hid = true;
                    check(foe.isInvisible() && NenCapabilityProvider.get(foe).getActiveTechnique() == NenTechnique.ZETSU, "Escondido se le ve, o no está en Zetsu");
                    if (round == 0) cap().setGyoActiveTicks(100);
                    if (round == 1) hit(foe, 1);
                    t = 1;
                    return;
                }
                if (foe.mind().isBusy()) {
                    check(t < (round == 2 ? 200 : 20), round == 0 ? "Con Gyo no se le encuentra" : round == 1 ? "Un golpe no lo saca" : "No vuelve nunca");
                    return;
                }
                float life = foe.getHealth() / foe.getMaxHealth();
                check(!foe.isInvisible(), "Ya no se esconde y sigue sin verse");
                check(round != 0 || foe.hasEffect(ModEffects.EXPOSED), "Descubierto, no queda abierto");
                say("se aparta, {}: vuelve a los {} ticks con el {} % de la vida", round == 0 ? "con Gyo" : round == 1 ? "de un golpe" : "si se le deja", t, Math.round(100 * life));
                if (round < 2) {
                    next();
                    return;
                }
                check(life > 0.35F && life <= 0.64F, "Vuelve con " + life + " de su vida");
                foe.setHealth(foe.getMaxHealth() * 0.3F);
                round = 3;
                t = 1;
                foe.discard();
                finish();
            }
        }.run();
    }

    /** Engaña: el doble no hace daño y se deshace al tocarlo, al mirarlo o solo; lo que esconde con In se esquiva andando. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theyDeceive(GameTestHelper helper) {
        new Scene(helper, 3, 30) {
            AbstractNenNpc twin;
            WorldNpcEntity hides;

            @Override
            void begin() {
                foe = bring(ModWorldNpcs.PORPORA_CONJURADOR.get(), 0, 6, Habit.TRICKS);
                hides = bring(ModWorldNpcs.ASESINO_SUELDO.get(), 0, -6, Habit.TRICKS);
                foe.setNoAi(true); // que no dispare mientras se mira
                hides.setNoAi(true);
            }

            @Override
            void play() {
                boolean split = round < 3;
                if (t == 0) {
                    stand(0, 0);
                    rest();
                    cap().setGyoActiveTicks(0);
                    foe.setPos(mid.add(0, 0, 6));
                    foe.setHealth(foe.getMaxHealth());
                    check((split ? foe : hides).mind().show(Habit.TRICKS, p), "No engaña, en la vuelta " + round);
                    if (!split) return;
                    List<AbstractNenNpc> twins = level.getEntitiesOfClass(AbstractNenNpc.class, foe.getBoundingBox().inflate(8), AbstractNenNpc::isTwin);
                    check(twins.size() == 1, "De uno salen " + twins.size() + " dobles");
                    twin = twins.getFirst();
                    check(twin.getMaxHealth() == foe.getMaxHealth() && twin.getHealth() == foe.getHealth(), "La vida delata al doble");
                    twin.invulnerableTime = 0;
                    check(!twin.doHurtTarget(p) && p.getHealth() == p.getMaxHealth(), "El doble hace daño");
                    if (round == 0) hit(twin, 5);
                    if (round == 1) cap().setGyoActiveTicks(100);
                    return;
                }
                if (split) {
                    if (!twin.isRemoved()) {
                        check(t < (round == 0 ? 2 : round == 1 ? 12 : NenConfig.COMMON.mindTwin.get() + 5), "El doble sigue ahí en la vuelta " + round);
                        return;
                    }
                    check(foe.isAlive() && foe.getHealth() == foe.getMaxHealth(), "Lo que se le hace al doble le duele a quien lo ha hecho");
                    say("engaña, doble {}: se deshace a los {} ticks", round == 0 ? "golpeado" : round == 1 ? "mirado con Gyo" : "sin tocar", t);
                } else {
                    if (round == 4) p.setPos(p.position().add(t > 8 ? WALK : 0, 0, 0));
                    if (t < 70) return;
                    float lost = p.getMaxHealth() - p.getHealth();
                    say("engaña, golpe escondido, {}: quita el {} %", round == 4 ? "andando" : "quieto", Math.round(100 * lost / p.getMaxHealth()));
                    check(round == 4 ? lost == 0 : lost > 0 && lost < p.getMaxHealth() * 0.3F, "El golpe escondido quita " + lost);
                }
                if (round == 4) {
                    foe.discard();
                    hides.discard();
                    finish();
                } else {
                    next();
                }
            }
        }.run();
    }

    /** Se cansa: la cuarta vez seguida que se le lanza lo mismo no le da. Cambiando, nunca lo esquiva. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theyCatchOn(GameTestHelper helper) {
        new Scene(helper, 4, 30) {
            final StringBuilder seen = new StringBuilder();

            @Override
            void begin() {
                foe = bring(ModWorldNpcs.MERCENARIO_ELITE.get(), 0, 6, Habit.LEARNS);
                foe.setNoAi(true);
            }

            @Override
            void play() {
                if (t == 0) {
                    stand(0, 0);
                    rest();
                    foe.setPos(mid.add(0, 0, 6));
                    foe.setDeltaMovement(Vec3.ZERO);
                    foe.clearFire(); // la bola quema: si no, lo que le quita la de antes contaría como que esta le ha dado
                    foe.removeAllEffects();
                    foe.setHealth(foe.getMaxHealth());
                    foe.invulnerableTime = 0;
                    look(foe);
                    if (round >= 8) Minds.launching(p, "otra", false); // entre medias, otra cosa
                    HatsuTests.press(p, ball, false);
                }
                if (t < 32) return;
                seen.append(foe.getHealth() < foe.getMaxHealth() ? 'X' : '-');
                if (round < 13) {
                    next();
                    return;
                }
                say("se cansa: {} (X le da, - la esquiva; las seis últimas, alternando)", seen);
                check(seen.toString().equals("XXX-XXX-XXXXXX"), "Esquiva lo que no es: " + seen);
                foe.discard();
                finish();
            }
        }.run();
    }

    /** Manda: un jefe de la mafia, aunque no tenga Nen, envía a uno de los suyos. Solo, no puede. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theBossSendsSomeone(GameTestHelper helper) {
        new Scene(helper, 5, 15) {
            WorldNpcEntity guard;
            boolean sent;

            @Override
            void begin() {
                foe = bring(ModWorldNpcs.JEFE_MAFIOSO.get(), 0, 13, Habit.ORDERS);
                guard = bring(ModWorldNpcs.MAFIA_GUARD.get(), 3, 11);
            }

            @Override
            void play() {
                if (t == 0) {
                    stand(0, 0);
                    foe.setPos(mid.add(0, 0, 13));
                    guard.setPos(mid.add(3, 0, 11));
                    foe.mind().only(Set.of(Habit.ORDERS));
                    sent = false;
                    charge();
                }
                if (round == 0) {
                    guard.setTarget(p);
                    sent |= guard.mind().isBusy();
                    if (charging()) {
                        check(t < 200, sent ? "El guardia va y no corta" : "El jefe no manda a nadie");
                        return;
                    }
                    check(sent, "Alguien corta, y no es el guardia");
                    say("manda: el guardia corta a los {} ticks", t);
                    guard.discard();
                    next();
                    return;
                }
                if (t < 60) return;
                check(charging(), "Sin nadie a su lado también corta");
                foe.discard();
                finish();
            }
        }.run();
    }

    /** Los instructores y los rivales del Coliseo también piensan: unos cortan y otros contestan cargando. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void mentorsThinkToo(GameTestHelper helper) {
        new Scene(helper, 6, 60) {
            @Override
            void begin() {}

            private void bout(EntityType<MentorEntity> who, Habit knows) {
                Sparring.remove(p.getUUID());
                if (foe != null) foe.discard();
                rest();
                stand(0, 0);
                MentorEntity mentor = bring(who, 0, 5, knows);
                check(mentor.startArenaBout(p, 12, 0.3, true), "No empieza el combate");
                foe = mentor;
            }

            @Override
            void play() {
                if (t == 0) bout(round == 0 ? ModEntities.KILLUA.get() : ModEntities.GON.get(), round == 0 ? Habit.CUTS : Habit.CLASHES);
                p.setHealth(p.getMaxHealth());
                if (t == 5) charge();
                if (t <= 5) return;
                look(foe);
                check(t < 300, round == 0 ? "Killua no corta" : "Gon no contesta");
                if (round == 0) {
                    if (charging()) return;
                    say("killua corta a los {} ticks", t - 5);
                    next();
                    return;
                }
                if (!((MentorEntity) foe).isCharging()) return;
                say("gon contesta cargando a los {} ticks", t - 5);
                Sparring.remove(p.getUUID());
                foe.discard();
                finish();
            }
        }.run();
    }

    // ── Cuánto pegan ──────────────────────────────────────────────────────────

    /** El mismo rato delante de alguien que carga sin parar, primero como eran antes y luego sabiendo lo que saben. */
    private static void fair(GameTestHelper helper, int place, int hunter, EntityType<? extends WorldNpcEntity> type) {
        new Scene(helper, 20 + place, hunter) {
            static final int RUNS = 1_500;
            final double[] took = new double[2];
            int cuts, tries;
            boolean was;

            @Override
            void begin() {}

            @Override
            void play() {
                if (t == 0) {
                    if (foe != null) foe.discard();
                    foe = bring(type, 0, 8);
                    if (round == 1) foe.mind().only(Habits.of(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath()));
                    stand(0, 0);
                    rest();
                }
                took[round] += p.getMaxHealth() - p.getHealth();
                p.setHealth(p.getMaxHealth());
                foe.setHealth(foe.getMaxHealth());
                stand(0, 0);
                p.setDeltaMovement(Vec3.ZERO);
                if (was && !charging() && round == 1) cuts++;
                if (t % 50 == 0) {
                    charge();
                    if (round == 1) tries++;
                }
                was = charging();
                if (t < RUNS) return;
                if (round == 0) {
                    CastAnim.cancelCharge(p);
                    was = false;
                    next();
                    return;
                }
                double before = took[0] * 20 / RUNS / p.getMaxHealth(), now = took[1] * 20 / RUNS / p.getMaxHealth();
                say("{} {}: antes quitaba el {} % por segundo y ahora el {} %; corta {} cargas de {}", type.toShortString(), Habits.of(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath()),
                        String.format(Locale.ROOT, "%.1f", 100 * before), String.format(Locale.ROOT, "%.1f", 100 * now), cuts, tries);
                check(now <= before * 1.25 + 0.01, type.toShortString() + " pega más que antes: " + before + " -> " + now);
                foe.discard();
                finish();
            }
        }.run();
    }

    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void fairThug(GameTestHelper helper) { fair(helper, 0, 62, ModWorldNpcs.MATON.get()); }
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void fairMercenary(GameTestHelper helper) { fair(helper, 1, 30, ModWorldNpcs.MERCENARIO_ELITE.get()); }
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void fairElite(GameTestHelper helper) { fair(helper, 2, 30, ModWorldNpcs.CAZADOR_ELITE.get()); }
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void fairGuard(GameTestHelper helper) { fair(helper, 3, 45, ModWorldNpcs.GUARDIA_REAL.get()); }
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void fairKiller(GameTestHelper helper) { fair(helper, 4, 15, ModWorldNpcs.ASESINO_SUELDO.get()); }
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void fairArtery(GameTestHelper helper) { fair(helper, 5, 30, ModWorldNpcs.CARMESI_ARTERIA.get()); }
}
