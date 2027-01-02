package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.fight.BossBrain;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.NpcFeat;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.foe.Habits;
import com.myhunterxh.foe.Minds;
import com.myhunterxh.foe.Tactic;
import com.myhunterxh.hatsu.CastAnim;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.nen.technique.KoHandler;
import com.myhunterxh.nen.technique.Stances;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Lo que sabe de pelear cualquier enemigo corriente: cada cosa pasa cuando toca, se ve venir y tiene su manera de ganarle. Y lo que importa: el mismo enemigo
 * antes y ahora, contra quien solo pega y contra quien mira. Mirar las líneas {@code TACTICA} antes de tocar un número de {@code minds.tactics}.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TacticTests {

    private static final String FLOOR = "test_floor", BATCH = "tacticas", FIGHTS = "tacticas_peleas", BALL = "nen_ball";
    private static final int FAR = -104_000, APART = 512, LONG = 4_000;

    private TacticTests() {}

    private static void say(String text, Object... args) { MyHunterXH.LOGGER.info("TACTICA " + text, args); }
    private static String id(EntityType<?> type) { return BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath(); }

    // ── Sin pelear ────────────────────────────────────────────────────────────

    /** Está todo escrito, cada cosa se sabe a su nivel, y una línea en los datos basta para cambiársela a uno. */
    @GameTest(template = FLOOR)
    public static void whatEachOneKnows(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        Language texts = Language.getInstance();
        for (String key : new String[] {"foe_spent", "foe_ken", "foe_ken_broken"}) if (!texts.has("combat.myhunterxh." + key)) wrong.add("Falta combat.myhunterxh." + key);
        for (String key : new String[] {"foe_lunge", "foe_ken", "foe_ko", "foe_spent", "foe_ren", "foe_zetsu", "foe_gyo"}) if (!texts.has("tutorial.myhunterxh." + key)) wrong.add("Falta tutorial.myhunterxh." + key);
        EntityType<?> any = ModWorldNpcs.MERCENARIO_ELITE.get();
        for (Tactic t : Tactic.values()) {
            int from = t.usual();
            if (Tactic.byId(t.id) != t) wrong.add(t.id + " no se encuentra por su nombre");
            for (String key : new String[] {"", ".text"}) if (!texts.has("tactic.myhunterxh." + t.id + key)) wrong.add("Falta tactic.myhunterxh." + t.id + key);
            if (from == Tactic.NEVER) { // solo de quien se lo enseñan: un instructor o un luchador del Coliseo
                if (t.isKnown(any, 100, true)) wrong.add(t.id + " lo sabe cualquiera");
                continue;
            }
            if (!t.isKnown(any, from, true) || from > 0 && t.isKnown(any, from - 1, true)) wrong.add(t.id + " no se sabe desde el nivel " + from);
            if (t.isKnown(any, 100, false) == t.needsNen()) wrong.add(t.id + (t.needsNen() ? " lo sabe quien no tiene Nen" : " no lo sabe quien no tiene Nen"));
        }
        if (!Tactic.read(Tactic.mask(Set.of(Tactic.values()))).equals(List.of(Tactic.values()))) wrong.add("No llega entero a la Tarjeta");
        Map<ResourceKey<EntityType<?>>, Map<Tactic, Integer>> own = BuiltInRegistries.ENTITY_TYPE.getDataMap(Tactic.KNOWN);
        if (own.isEmpty()) wrong.add("No se ha leído foe_tactics.json");
        own.forEach((who, levels) -> {
            EntityType<?> type = Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.get(who));
            if (!FoeGrowth.isCommon(id(type))) wrong.add(id(type) + " tiene su línea y no es un enemigo corriente");
            levels.forEach((t, from) -> { if (from == Tactic.NEVER ? t.isKnown(type, 100, true) : !t.isKnown(type, from, true) || from > 0 && t.isKnown(type, from - 1, true)) wrong.add(id(type) + ": no se hace caso a " + t.id); });
            say("{} lleva su propia línea: {}", id(type), levels);
        });
        if (!wrong.isEmpty()) helper.fail(String.join("; ", wrong));
        helper.succeed();
    }

    // ── Con alguien delante ───────────────────────────────────────────────────

    /** Alguien en su llano y uno solo, sin costumbres: aquí se mira lo que sabe cualquiera. */
    private abstract static class Scene extends Walker {
        WorldNpcEntity foe;
        int round, t = -1;

        Scene(GameTestHelper helper, int place, int hunter) { super(helper, new BlockPos(FAR, 0, FAR + place * APART), hunter, HunterRole.HUNTER); }

        final WorldNpcEntity bring(EntityType<WorldNpcEntity> type, double dx, double dz, boolean knows) {
            WorldNpcEntity it = Objects.requireNonNull(type.spawn(level, BlockPos.containing(mid.add(dx, 0, dz)), MobSpawnType.COMMAND));
            it.setPos(mid.add(dx, 0, dz));
            it.setPersistenceRequired();
            FoeGrowth.meet(it, p);
            it.mind().only(Set.of());
            it.mind().trained(knows);
            it.setTarget(p);
            return it;
        }

        /** Uno nuevo, entero, y quien juega descansado. */
        final void open(EntityType<WorldNpcEntity> type, double dz) {
            if (foe != null) foe.discard();
            rest();
            stand(0, 0);
            foe = bring(type, 0, dz, true);
        }

        final void rest() {
            p.removeAllEffects();
            p.setHealth(p.getMaxHealth());
            p.invulnerableTime = 0;
            cap().setCurrentAura(cap().getMaxAura());
            Stances.enter(p, cap(), NenTechnique.TEN);
        }

        final INenCapability its() { return NenCapabilityProvider.get(foe); }
        final double aura() { return its().getCurrentAura() / its().getMaxAura(); }
        final double lost() { return 1 - p.getHealth() / p.getMaxHealth(); }
        final int percent(double share) { return (int) Math.round(100 * share); }

        /** Lo que le quita un golpe de tanto, y se le devuelve. */
        final float costs(float amount) {
            float had = foe.getHealth();
            hit(foe, amount);
            float cost = had - foe.getHealth();
            foe.setHealth(had);
            return cost;
        }

        /** Un paso al lado, sin dejar de mirarlo. */
        final void aside(double speed) {
            Vec3 way = foe.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            p.setPos(p.position().add(way.z * speed, 0, -way.x * speed));
        }

        final void next() {
            round++;
            t = -1;
        }

        @Override
        void begin() {}

        @Override
        final void tick() {
            t++;
            if (foe != null && foe.isAlive() && foe.getTarget() == null) foe.setTarget(p);
            play();
        }

        abstract void play();
    }

    /** Se cubre a la segunda, entonces casi no le entra, le cuesta aura y devuelve el golpe. Un Ko se la rompe, y dejándolo en paz no le dura. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theyCoverUp(GameTestHelper helper) {
        new Scene(helper, 0, 40) {
            float bare, covered;
            double had;
            int since;

            @Override
            void play() {
                if (t == 0) {
                    open(ModWorldNpcs.MERCENARIO_ELITE.get(), 2.4);
                    bare = costs(4);
                    since = -1;
                }
                if (since < 0) {
                    check(t < 200, "Le pegan y no se cubre");
                    p.setHealth(p.getMaxHealth());
                    step(foe.position(), 2.4);
                    if (foe.mind().doing() != Tactic.KEN) {
                        if (t % 14 == 0 && foe.distanceTo(p) < 3.5) hit(foe, 0.5F);
                        return;
                    }
                    since = t;
                    had = aura();
                    check(its().getActiveTechnique() == NenTechnique.KEN, "Se cubre y no está en Ken");
                    if (round == 0) {
                        covered = costs(4);
                        p.invulnerableTime = 0; // que no lo tape un golpe de antes
                        check(covered < bare * 0.5, "Cubierto le entra " + covered + " y sin cubrirse " + bare);
                    } else if (round == 1) {
                        KoHandler.arm(p, cap(), 0);
                        hit(foe, 0.01F);
                        if (!foe.isAlive()) { // a este nivel un Ko puede con él entero, roto o sin romper
                            say("se cubre, y un Ko lo tumba de una");
                            next();
                            return;
                        }
                        check(foe.mind().isOpen() && its().getActiveTechnique() == NenTechnique.TEN && foe.hasEffect(ModEffects.EXPOSED), "Un Ko no le rompe la guardia");
                    }
                    return;
                }
                if (round == 0) {
                    if (foe.mind().doing() == Tactic.KEN) {
                        check(t - since < 20, "Le pegan cubierto y no lo devuelve");
                        return;
                    }
                    check(lost() > 0, "Devuelve el golpe y no da a quien está pegado a él");
                    say("se cubre: un golpe le quita {} en vez de {}, lo devuelve a los {} ticks y quita el {} %", covered, bare, t - since, percent(lost()));
                    next();
                } else if (round == 1) {
                    if (foe.mind().isOpen()) return;
                    say("se cubre, y un Ko le rompe la guardia: abierto {} ticks", t - since);
                    next();
                } else {
                    if (foe.mind().doing() == Tactic.KEN) {
                        check(t - since <= NenConfig.COMMON.tacticKenTicks.get() + 2, "No se destapa nunca");
                        if (foe.distanceTo(p) < 5) p.setPos(p.position().subtract(foe.position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(WALK)));
                        return;
                    }
                    check(aura() < had - 0.2, "Cubrirse no le cuesta aura: tenía " + had + " y le queda " + aura());
                    say("se cubre y se le deja: aguanta {} ticks y pasa del {} % de aura al {} %", t - since, percent(had), percent(aura()));
                    foe.discard();
                    finish();
                }
            }
        }.run();
    }

    /** Su golpe fuerte: se ve venir más de un segundo, duele sin matar, apartándose andando no da, y si falla se queda abierto. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theBigBlowIsSeenComing(GameTestHelper helper) {
        new Scene(helper, 1, 40) {
            @Override
            void play() {
                if (t == 0) {
                    open(ModWorldNpcs.GUARDIA_REAL.get(), 3);
                    return;
                }
                if (t == 1) check(foe.mind().show(Tactic.KO, p), "No lo hace");
                if (round == 0) {
                    stand(0, 0);
                    if (lost() == 0) {
                        check(t < 60, "Quieto, no le da");
                        return;
                    }
                    check(t >= 20, "Da a los " + t + " ticks: no hay quien lo vea");
                    check(lost() <= NenConfig.COMMON.tacticKoMost.get() + 0.01, "Quita de más: " + lost());
                    say("golpe fuerte, quieto: cae a los {} ticks y quita el {} %", t - 1, percent(lost()));
                    next();
                    return;
                }
                if (t > 1 + REACT && foe.mind().doing() == Tactic.KO) aside(WALK);
                if (foe.mind().doing() == Tactic.KO) return;
                check(lost() == 0, "Apartándose andando también le da");
                check(foe.mind().isOpen() && foe.hasEffect(ModEffects.EXPOSED), "Falla y no se queda abierto");
                say("golpe fuerte, apartándose andando: falla y se queda abierto");
                foe.discard();
                finish();
            }
        }.run();
    }

    /** Sin aura se tambalea: no pega, le duele más, y al rato vuelve con una parte. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theyRunDry(GameTestHelper helper) {
        new Scene(helper, 2, 30) {
            int since = -1;
            float whole;

            @Override
            void play() {
                if (t == 0) {
                    open(ModWorldNpcs.MERCENARIO_ELITE.get(), 2);
                    whole = costs(4);
                    its().setCurrentAura(0);
                    return;
                }
                stand(0, 0);
                if (since < 0) {
                    check(t < 20, "Sin aura y sigue como si nada");
                    if (!foe.mind().isOpen()) return;
                    since = t;
                    p.setHealth(p.getMaxHealth());
                    float open = costs(4);
                    check(open > whole * 1.2, "Sin aura le entra lo mismo: " + open + " y " + whole);
                    say("sin aura: un golpe le quita {} en vez de {}", open, whole);
                    return;
                }
                if (foe.mind().isOpen()) {
                    check(lost() == 0, "Tambaleándose también pega");
                    return;
                }
                check(Math.abs(t - since - NenConfig.COMMON.tacticSpent.get()) <= 2, "Se tambalea " + (t - since) + " ticks");
                check(aura() > 0.3, "Vuelve con " + aura() + " de aura");
                say("sin aura: {} ticks tambaleándose, y vuelve con el {} %", t - since, percent(aura()));
                foe.discard();
                finish();
            }
        }.run();
    }

    /** Dar espadazos al aire se paga. Con un paso a un lado, o de un golpe, no. Y a quien se queda quieto sin más no le salta nadie. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void swingingAtAirIsPunished(GameTestHelper helper) {
        new Scene(helper, 3, 30) {
            int since;

            @Override
            void play() {
                if (t == 0) {
                    open(ModWorldNpcs.MERCENARIO_ELITE.get(), 4);
                    Objects.requireNonNull(foe.getAttribute(Attributes.MOVEMENT_SPEED)).setBaseValue(0); // que no llegue andando
                    since = -1;
                }
                if (round == 3) {
                    check(foe.mind().doing() != Tactic.LUNGE, "Salta encima de quien no ha hecho nada");
                    if (t < 120) return;
                    foe.discard();
                    finish();
                    return;
                }
                if (since < 0) {
                    stand(0, 0);
                    if (foe.distanceTo(p) > 4.5 || foe.distanceTo(p) < 3.5) foe.setPos(mid.add(0, 0, 4));
                    if (t % 14 == 0) p.swing(InteractionHand.MAIN_HAND);
                    check(t < 300, "Da al aire y no se lo castiga");
                    if (foe.mind().doing() == Tactic.LUNGE) since = t;
                    return;
                }
                if (foe.mind().doing() == Tactic.LUNGE && lost() == 0) {
                    if (round == 1 && t - since >= REACT) aside(RUN);
                    if (round == 2 && t - since == 4) hit(foe, 0.5F);
                    return;
                }
                if (round == 0) check(lost() > 0 && t - since >= 9, "A quien se queda quieto: quita " + lost() + " a los " + (t - since) + " ticks");
                else check(lost() == 0, (round == 1 ? "Apartándose" : "Pegándole agachado") + " también le da");
                say("castiga un golpe al aire, {}: quita el {} %", round == 0 ? "quieto" : round == 1 ? "apartándose" : "pegándole mientras se agacha", percent(lost()));
                next();
            }
        }.run();
    }

    /** Aprieta a quien ha apagado el aura y no a quien está en Ten; y si le dan con algo escondido, un rato ve lo que se carga con In. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theyPressAndTheyLook(GameTestHelper helper) {
        new Scene(helper, 4, 30) {
            boolean pressed;

            @Override
            void play() {
                if (t == 0) {
                    open(ModWorldNpcs.CAZADOR_RENEGADO.get(), 3);
                    pressed = false;
                    if (round == 1) Stances.off(p, cap());
                }
                p.setHealth(p.getMaxHealth());
                if (round < 2) {
                    boolean ren = its().getActiveTechnique() == NenTechnique.REN;
                    if (ren && !pressed) {
                        pressed = true;
                        check(foe.hasEffect(ModEffects.EXPOSED), "Aprieta sin descuidarse");
                    }
                    if (round == 0) {
                        check(!ren, "Aprieta a quien está cubierto");
                        if (t >= 120) next();
                        return;
                    }
                    check(pressed || t < 120, "Con el aura apagada delante, no aprieta");
                    if (!pressed || ren) {
                        check(t < 300, "No suelta el Ren");
                        return;
                    }
                    say("aprieta con Ren a quien ha apagado el aura, y lo suelta a los {} ticks", t);
                    next();
                    return;
                }
                if (t == 1) {
                    cap().setNenType(NenType.EMITTER);
                    cap().learnHatsu(BALL);
                    cap().setCurrentAura(cap().getMaxAura());
                    cap().setHatsuCooldown(com.myhunterxh.nen.in.InHandler.WINDOW, 400);
                    CastAnim.beginCharge(p, Objects.requireNonNull(HatsuRegistry.get(BALL)));
                    check(!Minds.isCharging(p, foe), "Ve lo que se carga con In sin haber mirado");
                    Unseen.by(p, () -> hit(foe, 0.5F));
                    check(Minds.isCharging(p, foe), "Le dan con algo escondido y no mira");
                }
                if (Minds.isCharging(p, foe)) {
                    check(t < NenConfig.COMMON.tacticGyoTicks.get() + 5, "El Gyo no se le acaba nunca");
                    return;
                }
                say("mira con Gyo {} ticks después de que le den con algo escondido", t - 1);
                CastAnim.cancelCharge(p);
                foe.discard();
                finish();
            }
        }.run();
    }

    /** Con poca aura y lejos la apaga para recuperarse; en cuanto alguien se le planta delante, vuelve a ponerse en guardia. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void theyRestOutOfSight(GameTestHelper helper) {
        new Scene(helper, 5, 30) {
            int since;

            @Override
            void play() {
                if (t == 0) {
                    open(ModWorldNpcs.MERCENARIO_ELITE.get(), 20);
                    its().setCurrentAura(its().getMaxAura() * 0.2F);
                    since = -1;
                    return;
                }
                boolean out = its().getActiveTechnique() == NenTechnique.ZETSU;
                if (since < 0) {
                    check(t < 40, "Con poca aura y lejos, no descansa");
                    if (out) since = t;
                    return;
                }
                if (round == 0) {
                    if (out) return;
                    check(aura() >= 0.6, "Descansa y vuelve con " + aura());
                    say("descansa en Zetsu {} ticks y vuelve con el {} % de aura", t - since, percent(aura()));
                    next();
                    return;
                }
                p.setPos(foe.position().add(0, 0, -5));
                if (out) {
                    check(t - since < 25, "Con alguien delante, sigue sin defensa");
                    return;
                }
                check(its().getActiveTechnique() == NenTechnique.TEN, "Vuelve en " + its().getActiveTechnique());
                say("descansando, lo pillan: tarda {} ticks en volver a ponerse en guardia", t - since);
                foe.discard();
                finish();
            }
        }.run();
    }

    /** Cinco sueltos contra la misma persona: pegan de dos en dos y los demás la rodean. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void looseOnesTakeTurns(GameTestHelper helper) {
        new Scene(helper, 6, 30) {
            final List<WorldNpcEntity> all = new ArrayList<>();
            int most, close;

            @Override
            void play() {
                if (t == 0) {
                    stand(0, 0);
                    for (int i = 0; i < 5; i++) all.add(bring(ModWorldNpcs.MERCENARIO_ELITE.get(), 6 * Math.cos(i * 1.2), 6 * Math.sin(i * 1.2), true));
                }
                p.setHealth(p.getMaxHealth());
                stand(0, 0);
                all.forEach(e -> e.setTarget(p));
                if (t < 60) return;
                int turn = (int) all.stream().filter(e -> !e.mind().waits()).count();
                most = Math.max(most, turn);
                close = Math.max(close, (int) all.stream().filter(e -> e.distanceTo(p) < 2.5).count());
                check(turn >= 1, "Nadie ataca");
                if (t < 300) return;
                say("cinco sueltos a la vez: pegan {} como mucho, y de cerca llega a haber {}", most, close);
                check(most <= NenConfig.COMMON.tacticTurnsClose.get(), "Atacan " + most + " a la vez");
                all.forEach(WorldNpcEntity::discard);
                finish();
            }
        }.run();
    }

    /** Los que ya tienen su regla, y todos si se apaga en los ajustes, pelean como siempre. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void someFightAsAlways(GameTestHelper helper) {
        new Scene(helper, 7, 40) {
            final List<WorldNpcEntity> all = new ArrayList<>();

            private WorldNpcEntity plain(double dx) {
                WorldNpcEntity it = Objects.requireNonNull(ModWorldNpcs.MERCENARIO_ELITE.get().spawn(level, BlockPos.containing(mid.add(dx, 0, 12)), MobSpawnType.COMMAND));
                it.setPersistenceRequired();
                all.add(it);
                return it;
            }

            @Override
            void play() {
                if (t == 0) {
                    stand(0, 0);
                    plain(0);
                    plain(3).setEcho(false);
                    plain(6).getPersistentData().putString("StoryOwner", p.getUUID().toString());
                    plain(-3).getPersistentData().putBoolean(BossBrain.MINION, true);
                    plain(-6).mind().only(Set.of());
                }
                p.setHealth(p.getMaxHealth());
                if (t < 25) return;
                for (int i = 0; i < all.size(); i++) {
                    boolean on = Objects.requireNonNull(all.get(i).mind().tactics()).isOn();
                    check(on == (i == 0), "Sabe pelear quien no toca, o al revés: el " + i);
                }
                all.forEach(WorldNpcEntity::discard);
                finish();
            }
        }.run();
    }

    /** Lo que pide un combate de historia: La Vena se para mientras avisa su carrera. Ni anda ni pega aunque lo tenga al lado, se le puede pegar, y después sigue. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = LONG)
    public static void sheStopsToWarn(GameTestHelper helper) {
        new Scene(helper, 8, 30) {
            Vec3 at;

            @Override
            void play() {
                if (t == 0) {
                    open(ModWorldNpcs.CARMESI_VENA.get(), 8);
                    return;
                }
                if (t < 20) return; // que venga corriendo
                if (t == 20) {
                    p.setPos(foe.position().add(0, 0, -1.5));
                    p.setHealth(p.getMaxHealth());
                    foe.mind().warns(p, NpcFeat.CHARGE);
                    return;
                }
                int into = t - 20;
                if (into == 4) at = foe.position(); // lo que tarda en frenar
                if (into < NpcFeat.CHARGE.ticks) {
                    check(foe.mind().isWarning(), "Deja de avisar a los " + into + " ticks");
                    check(lost() == 0, "Pega mientras avisa");
                    if (at != null) check(foe.position().distanceTo(at) < 0.3, "Anda mientras avisa");
                    return;
                }
                // Puede estar ya con otra cosa de las que sabe: lo que no puede es seguir con el aviso.
                if (into == NpcFeat.CHARGE.ticks + 1) check(!foe.mind().isWarning(), "Se queda parada para siempre");
                check(into < 200, "Después de avisar ya no pelea");
                if (lost() == 0) return;
                say("La Vena avisa parada {} ticks, y después vuelve a pegar", NpcFeat.CHARGE.ticks);
                foe.discard();
                finish();
            }
        }.run();
    }

    // ── El mismo enemigo, antes y ahora ───────────────────────────────────────

    /** Quién pelea con él. */
    private enum Who { BRUTE, LOOKER, STILL }

    /** Lo que ha salido de varias peleas iguales. */
    private static final class Tally {
        int fights, time;
        double lost;
        final Map<Tactic, Integer> did = new EnumMap<>(Tactic.class);
        int open, air;

        double seconds() { return time / 20.0 / Math.max(1, fights); }
        double share() { return lost / Math.max(1, fights); }
        String line() { return String.format(Locale.ROOT, "%.1f s y %d %%", seconds(), Math.round(100 * share())); }
        double per(Tactic t) { return did.getOrDefault(t, 0) / (double) Math.max(1, fights); }
        String what() {
            return String.format(Locale.ROOT, "se cubre %.1f veces, golpes fuertes %.1f, se echa encima %.1f, salta %.1f, abierto %.1f, al aire %.1f", per(Tactic.KEN), per(Tactic.KO), per(Tactic.LUNGE), per(Tactic.STEPS), open / (double) Math.max(1, fights), air / (double) Math.max(1, fights));
        }
    }

    /** Un enemigo a un nivel, peleado de todas las maneras. */
    private static final class Rival {
        final EntityType<WorldNpcEntity> type;
        final int hunter;
        final Map<Who, Tally[]> out = new EnumMap<>(Who.class);

        Rival(EntityType<WorldNpcEntity> type, int hunter) {
            this.type = type;
            this.hunter = hunter;
            for (Who w : Who.values()) out.put(w, new Tally[] {new Tally(), new Tally()});
        }

        Tally of(Who who, boolean now) { return out.get(who)[now ? 1 : 0]; }
        String name() { return id(type) + " nivel " + hunter; }
    }

    private record Bout(Rival rival, Who who, boolean now) {}

    /**
     * Una pelea detrás de otra en el mismo llano. Los dos pelean a puño y en Ten, que es como pelea de cerca quien no lanza nada. Quien solo pega va de frente y da un puñetazo cada medio segundo, llegue o no. Quien mira pega cuando lo tiene a tiro, se
     * aparta al ver un gesto y no le pega a quien está cubierto, todo con el retraso de una persona. Ninguno lanza nada ni se cura.
     */
    private static final class Lane extends Walker {
        static final int START = 12, MOST = 2_400, STANDS = 900, BEAT = 10;
        final Deque<Bout> todo;
        WorldNpcEntity foe;
        Hand hand;
        Bout bout;
        Tally tally;
        int time, all, last, seen;
        double lost;
        boolean met, was;
        Tactic doing;

        Lane(GameTestHelper helper, int place, Deque<Bout> todo) {
            super(helper, new BlockPos(FAR, 0, FAR + (20 + place) * APART), 5, HunterRole.HUNTER);
            this.todo = todo;
        }

        @Override
        void begin() {}

        private void open() {
            bout = todo.poll();
            if (bout == null) {
                done = true;
                p.server.getPlayerList().remove(p);
                return;
            }
            tally = bout.rival.of(bout.who, bout.now);
            FoeTests.at(p, bout.rival.hunter);
            hand = Hand.measuring(p, Hand.Plan.FIST);
            p.removeAllEffects();
            stand(0, 0);
            foe = Objects.requireNonNull(bout.rival.type.spawn(level, BlockPos.containing(mid.add(0, 0, START)), MobSpawnType.COMMAND));
            foe.setPersistenceRequired();
            FoeGrowth.meet(foe, p);
            // Quieto se mide con sus costumbres, las dos veces: es la cuenta de si pega más que antes.
            foe.mind().only(bout.who == Who.STILL ? Habits.staying(id(foe.getType())) : Set.of());
            foe.mind().trained(bout.now);
            foe.setTarget(p);
            time = all = seen = 0;
            last = -100;
            lost = 0;
            met = was = false;
            doing = null;
        }

        private void close() {
            hand.end();
            foe.discard();
            tally.fights++;
            tally.time += time;
            tally.lost += lost;
            bout = null;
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
            cap().setCurrentAura(cap().getMaxAura());
            if (foe.isAlive() && foe.getTarget() == null) foe.setTarget(p);
            Vec3 to = foe.position().subtract(p.position()).multiply(1, 0, 1);
            met |= to.length() <= 3.5 || now > 0;
            if (met) time++;
            Tactic does = foe.mind().doing();
            if (does != doing) seen = 0;
            if (does != doing && does != null) tally.did.merge(does, 1, Integer::sum);
            if (foe.mind().isOpen() && !was) tally.open++;
            was = foe.mind().isOpen();
            doing = does;
            seen++;
            if (!foe.isAlive() || ++all > MOST || bout.who == Who.STILL && time >= STANDS) {
                close();
                return;
            }
            switch (bout.who) {
                case STILL -> {
                    stand(0, 0);
                    p.setDeltaMovement(Vec3.ZERO);
                    foe.setHealth(foe.getMaxHealth());
                }
                case BRUTE -> {
                    if (to.length() > 2.5) p.setPos(p.position().add(to.normalize().scale(0.25)));
                    if (all - last >= BEAT) strike();
                }
                case LOOKER -> looks(to);
            }
        }

        private void strike() {
            last = all;
            if (hand.strike(foe)) return;
            p.swing(InteractionHand.MAIN_HAND);
            if (met) tally.air++;
        }

        private void looks(Vec3 to) {
            boolean sees = doing != null && seen >= REACT;
            Vec3 way = to.normalize();
            if (sees && (doing == Tactic.KO || doing == Tactic.LUNGE)) {
                p.setPos(p.position().add(way.z * RUN, 0, -way.x * RUN));
                return;
            }
            if (sees && doing == Tactic.KEN) {
                if (to.length() < 4.4) p.setPos(p.position().subtract(way.scale(WALK)));
                return;
            }
            if (to.length() > 2.5) p.setPos(p.position().add(way.scale(0.25)));
            if (all - last >= BEAT && to.length() <= 3.2) strike();
        }
    }

    /** Peleas de quien solo pega y de las demás, contra cada uno. Lo que le quitan a quien solo pega cambia mucho de una a otra: con cinco, la media baila cinco puntos ella sola. */
    private static final int MANY = 15, FEW = 5;

    /**
     * Lo que pidió el autor, medido: quien mira lo pasa bastante mejor que quien solo pega, a quien solo pega no le sale más barato que sepan pelear, y a quien se queda quieto no le
     * quitan más que antes. Las líneas dicen cuánto dura y qué parte de la vida cuesta cada pelea. Los de nivel bajo caen antes de hacer nada: con pocas peleas sobra, y en un solo llano.
     */
    @GameTest(template = FLOOR, batch = FIGHTS, timeoutTicks = 24_000)
    public static void lookingPaysOff(GameTestHelper helper) {
        List<Rival> all = List.of(new Rival(ModWorldNpcs.DELINCUENTE_NEN.get(), 13), new Rival(ModWorldNpcs.CAZADOR_RENEGADO.get(), 24), new Rival(ModWorldNpcs.MERCENARIO_ELITE.get(), 24),
                new Rival(ModWorldNpcs.MERCENARIO_ELITE.get(), 45), new Rival(ModWorldNpcs.GUARDIA_REAL.get(), 45), new Rival(ModWorldNpcs.PERSEGUIDOR_NEN.get(), 45), new Rival(ModWorldNpcs.GUARDIA_REAL.get(), 62));
        List<Lane> lanes = new ArrayList<>();
        for (Rival r : all) {
            boolean hard = r.hunter >= 45;
            List<Deque<Bout>> flats = new ArrayList<>();
            for (int i = 0; i < (hard ? 3 : 1); i++) flats.add(new ArrayDeque<>());
            int next = 0;
            for (Who who : Who.values()) for (int n = 0; n < (who == Who.STILL ? 1 : hard && who == Who.BRUTE ? MANY : FEW); n++) for (boolean now : new boolean[] {false, true}) {
                flats.get(next++ % flats.size()).add(new Bout(r, who, now));
            }
            for (Deque<Bout> flat : flats) lanes.add(new Lane(helper, lanes.size(), flat));
        }
        lanes.forEach(Walker::run);
        // Se juzga una vez: si se repitiera en cada tick, lo que sale mal tardaría lo que dura la prueba entera en decirse.
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(lanes.stream().allMatch(l -> l.done), "Quedan peleas por jugar")).thenExecute(() -> {
            double[][] sum = new double[Who.values().length][2];
            List<String> wrong = new ArrayList<>();
            for (Rival r : all) {
                for (Who who : Who.values()) for (int i = 0; i < 2; i++) sum[who.ordinal()][i] += r.out.get(who)[i].share();
                Tally brute = r.of(Who.BRUTE, true), looker = r.of(Who.LOOKER, true), then = r.of(Who.STILL, false), still = r.of(Who.STILL, true);
                say("{}, quien solo pega: antes {}, ahora {} ({})", r.name(), r.of(Who.BRUTE, false).line(), brute.line(), brute.what());
                say("{}, quien mira: antes {}, ahora {} ({})", r.name(), r.of(Who.LOOKER, false).line(), looker.line(), looker.what());
                double was = then.lost / (then.time / 20.0), is = still.lost / (still.time / 20.0);
                say("{}, quieto: antes le quitaba el {} % por segundo y ahora el {} %", r.name(), String.format(Locale.ROOT, "%.1f", 100 * was), String.format(Locale.ROOT, "%.1f", 100 * is));
                if (is > was * 1.25 + 0.01) wrong.add(r.name() + " pega más que antes: " + was + " -> " + is);
                if (brute.seconds() > 45 || looker.seconds() > 45) wrong.add(r.name() + " no cae nunca: " + brute.line() + ", " + looker.line());
                if (brute.share() > 1.5) wrong.add(r.name() + " le quita " + brute.line() + " a quien solo pega");
            }
            double before = sum[Who.BRUTE.ordinal()][0] / all.size(), now = sum[Who.BRUTE.ordinal()][1] / all.size(), eyes = sum[Who.LOOKER.ordinal()][1] / all.size();
            say("de media, quien solo pega pierde el {} % de la vida antes y el {} % ahora; quien mira, ahora, el {} %", Math.round(100 * before), Math.round(100 * now), Math.round(100 * eyes));
            if (now < before * 0.7) wrong.add("A quien solo pega le sale más barato que sepan: " + before + " -> " + now);
            if (eyes > now * 0.8) wrong.add("Mirar no sirve de nada: " + eyes + " frente a " + now);
            if (!wrong.isEmpty()) helper.fail(String.join("; ", wrong));
        }).thenSucceed();
    }
}
