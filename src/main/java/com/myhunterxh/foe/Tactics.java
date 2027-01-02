package com.myhunterxh.foe;

import com.myhunterxh.boss.fight.BossBrain;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.SceneEntity;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.CastAnim;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.particle.SparkParticleOptions;
import com.myhunterxh.story.Tutorial;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Cómo pelea cualquier enemigo corriente, y un instructor o un rival del Coliseo cuando va en serio ({@link Schools}), sepa o no alguna costumbre: cuándo se cubre, cuándo aprieta, cuándo entra y cuándo sale ({@link Tactic}). Mira lo
 * mismo que vería una persona (que has dado al aire, que cargas, que te quedas sin aura), tarda lo que una persona y nunca lee las teclas. Su aura se gasta
 * de verdad: todo esto le cuesta, y cuando se le acaba se queda abierto ({@link Open}). No le da golpes de más: entre uno y otro espera lo mismo que antes.
 *
 * <p>Quien ya tiene su regla propia (los de una escena, la historia, una sala, los ecos, las marionetas) pelea como siempre.</p>
 */
public final class Tactics {

    /** Cada cuántos ticks se mira si esto va con él, y si le toca atacar. */
    private static final int CHECK = 20, TURNS = 10;
    /** Ticks en los que dos golpes cuentan como seguidos, y lo que tarda en olvidarse el ritmo de quien da al aire. */
    private static final int COMBO = 45, FORGETS = 40;
    /** Lo que puede variar el compás de quien pega siempre igual, y los golpes a compás que hacen falta para cogérselo. */
    private static final int EVEN = 2, CATCHES = 2;
    /** Los que tarda en volver a entrar de un brinco: sale un poco antes de poder pegar. */
    private static final int RETURNS = 6;
    private static final double NEAR = 1.9, FAR = 5, REACH = 3.2, CROWD = 16;

    /** Ticks del servidor hasta los que nadie más le hace nada especial a cada cual, y hasta los que no se le da otro consejo. */
    private static final Map<UUID, Integer> CLAIMED = new HashMap<>(), ADVISED = new HashMap<>();

    private final AbstractNenNpc foe;
    /** El mismo, si es un enemigo corriente; null si es un instructor. */
    private final @Nullable WorldNpcEntity npc;
    private final FoeMind mind;
    /** Lo que sabe un instructor ahora mismo: nada hasta que va en serio. Por dentro no lleva el aura encendida, que pegaría más: la parte que le queda y la postura en la que se le ve van aquí. */
    private Set<Tactic> taught = Set.of();
    private double aura = 1;
    private NenTechnique worn = NenTechnique.TEN;
    /** Para probar: con esto o sin esto, diga lo que diga lo demás. */
    private @Nullable Boolean forced;

    private boolean begun, on, turn = true;
    private Set<Tactic> known = Set.of();
    /** Ticks que faltan para volver a hacer cada cosa. */
    private int lunge, cover, hop, rest;
    /** Ticks que le quedan apretando en Ren, y mirando con Gyo. */
    private int press, glare;
    /** Cuándo pegó él, cuándo le pegaron, cuándo dio al aire o no quien pelea con él, y cuándo le dio. En ticks suyos. */
    private int struck = -100, took = -100, swung = -100, hit = -100;
    /** Golpes seguidos que le han dado, espadazos seguidos que ha visto, y lo que lleva esperando el momento. */
    private int blows, rhythm, waited;
    /** Ticks que pasan entre sus dos últimos espadazos: el ritmo que lleva. */
    private int beat;
    /** Espadazos seguidos al mismo compás, y ticks que faltan para poder parar otro y para que se le pueda volver a abrir. */
    private int steady, parry, shut;
    private boolean leaves;
    /** Acaba de salir, y le toca volver a entrar. */
    private boolean out;
    /** Se ha quedado a cero, y aún no lo ha pagado. */
    private boolean dry;
    /** Lo que lleva viendo cargar, o un Ko en la mano, y si ya ha decidido. */
    private int eyed, fist, blind;
    private long charge = -1;
    private boolean judged;

    Tactics(AbstractNenNpc foe, FoeMind mind) {
        this.foe = foe;
        npc = foe instanceof WorldNpcEntity it ? it : null;
        this.mind = mind;
        lunge = 30 + foe.getRandom().nextInt(30);
    }

    // ── Con quién va ──────────────────────────────────────────────────────────

    /** ¿Pelea así? */
    public boolean isOn() { return on; }
    boolean knows(Tactic what) { return on && known.contains(what); }

    private boolean isMine() {
        if (forced != null) return forced;
        return NenConfig.COMMON.tacticsOn.get() && !mind.isTold() && (npc == null ? !taught.isEmpty() : isFair(npc));
    }

    /** Uno corriente: ni de una escena, ni de la historia, ni de los que saca un jefe. */
    public static boolean isFair(WorldNpcEntity foe) { return !(foe instanceof SceneEntity) && !foe.getPersistentData().getBoolean(BossBrain.MINION) && FoeGrowth.isCommon(foe); }

    /** Va en serio, y así es como pelea. Con nada, se le ha pasado. */
    void learns(Set<Tactic> some) {
        taught = some;
        aura = 1;
        worn = NenTechnique.TEN;
        press = glare = blows = steady = parry = shut = 0;
        dry = out = false;
        look();
    }

    /** En qué postura se le ve a un instructor, o ninguna si no está peleando. */
    NenTechnique posture() { return npc == null && on && foe.getTarget() != null ? worn : NenTechnique.NONE; }

    private void look() {
        begun = true;
        on = isMine();
        known = known();
    }

    /** Lo que sabe ahora mismo, con el nivel que lleva y donde está. */
    public Set<Tactic> known() {
        if (!isMine()) return Set.of();
        if (npc == null) return taught;
        Set<Tactic> out = Tactic.of(foe.getType(), Minds.level(foe), Minds.isAwake(foe), foe.shoots());
        if (npc.squad() != null && npc.squad().isPosted(npc)) out.removeAll(EnumSet.of(Tactic.STEPS, Tactic.LUNGE, Tactic.KO, Tactic.ZETSU)); // de ahí arriba no se baja
        return out;
    }

    /** Para probar: que pelee así, o que no. Con null, lo que le toque. */
    void force(@Nullable Boolean so) {
        forced = so;
        lunge = cover = hop = rest = 0;
        look();
    }

    // ── El aura ───────────────────────────────────────────────────────────────

    private INenCapability cap() { return NenCapabilityProvider.get(foe); }

    /** Parte que le queda. */
    double left() {
        if (npc == null) return aura;
        INenCapability cap = cap();
        return cap.getMaxAura() <= 0 ? 1 : cap.getCurrentAura() / (double) cap.getMaxAura();
    }

    /** Gasta esa parte de la que le cabe. */
    void spend(double share) {
        if (!on) return;
        if (npc == null) {
            aura = Mth.clamp(aura - share, 0, 1);
            return;
        }
        INenCapability cap = cap();
        cap.setCurrentAura((float) (cap.getCurrentAura() - share * cap.getMaxAura()));
    }

    void gain(double share) { spend(-share); }
    boolean isOut() { return dry || left() <= 0; }

    /** Lo ha gastado todo: se tambalea, y todo le duele más. */
    void collapses(ServerPlayer p) { mind.does(Open.spent(foe, p, this)); }

    /** Ya ha pagado haberse quedado sin nada. */
    void revives() {
        dry = false;
        gain(NenConfig.COMMON.tacticSpentBack.get());
    }

    /** Cambia de postura, y se le ve. */
    void stance(NenTechnique which) {
        if (npc == null) worn = which;
        else if (Minds.isAwake(foe)) Stances.enter(foe, cap(), which);
    }

    private NenTechnique stance() { return npc == null ? worn : cap().getActiveTechnique(); }

    /** Vuelve a estar como siempre. */
    private void calm() {
        press = 0;
        if (stance() != NenTechnique.REN) return;
        stance(NenTechnique.TEN);
        ModSounds.play(foe, ModSounds.STANCE_OFF, 0.6F, 1.0F);
    }

    /** El terreno se guardó con él cubierto, apretando o sin aura: vuelve como siempre. */
    void recover() {
        if (npc == null) return;
        NenTechnique was = cap().getActiveTechnique();
        if (FoeGrowth.isCommon(npc) && (was == NenTechnique.REN || was == NenTechnique.KEN || was == NenTechnique.ZETSU)) stance(NenTechnique.TEN);
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    /** Lo que pasa esté haciendo lo que esté haciendo. */
    void tick() {
        if (foe.tickCount % CHECK == foe.getId() % CHECK || !begun) look();
        if (!on) {
            if (press > 0) calm();
            turn = true;
            return;
        }
        lunge = Math.max(0, lunge - 1);
        cover = Math.max(0, cover - 1);
        hop = Math.max(0, hop - 1);
        rest = Math.max(0, rest - 1);
        parry = Math.max(0, parry - 1);
        shut = Math.max(0, shut - 1);
        if (glare > 0 && --glare % 12 == 0) eyes();
        if (left() <= 0) dry = true; // antes de que recupere nada
        ServerPlayer p = foe.getTarget() instanceof ServerPlayer it ? it : null;
        breathe(p != null);
        if (p == null) {
            if (press > 0) calm();
            rhythm = blind = blows = beat = steady = 0;
            out = false;
            dry = false;
            turn = true;
            return;
        }
        blind = foe.hasLineOfSight(p) ? 0 : blind + 1;
        // Lo ve todo el mundo: el brazo que baja. Dé o no dé.
        if (p.swinging && p.swingTime <= 1 && foe.tickCount - swung > 4) swings();
        if (foe.tickCount - swung > FORGETS) rhythm = steady = 0;
        if (foe.tickCount % TURNS == foe.getId() % TURNS) turn = takesTurn(p);
    }

    private void swings() {
        int was = beat;
        beat = foe.tickCount - swung > FORGETS ? 0 : foe.tickCount - swung;
        steady = beat > 0 && Math.abs(beat - was) <= EVEN ? steady + 1 : 0;
        swung = foe.tickCount;
        rhythm++;
    }

    private void breathe(boolean fighting) {
        if (!Minds.isAwake(foe)) return;
        NenConfig c = NenConfig.COMMON;
        if (press > 0) {
            spend(c.tacticRenCost.get() / 20);
            if (--press == 0 || isOut()) calm();
        } else if (!mind.isBusy()) {
            gain((fighting ? c.tacticBack : c.tacticCalm).get() / 20);
        }
    }

    // ── De uno en uno ─────────────────────────────────────────────────────────

    /** Van varios sueltos a por la misma persona y aún no le toca: la rodea. Quien va en un grupo ya tiene quien lo diga. */
    boolean waits() { return on && !turn && foe.getTarget() != null; }

    private boolean takesTurn(ServerPlayer p) {
        if (npc == null || npc.squad() != null) return true;
        NenConfig c = NenConfig.COMMON;
        int ahead = 0, most = (foe.shoots() ? c.tacticTurnsRanged : c.tacticTurnsClose).get();
        for (WorldNpcEntity e : foe.level().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(CROWD), e -> e != foe && e.isAlive() && e.getTarget() == p && e.squad() == null && e.shoots() == foe.shoots()))
            if (e.mind().tactics() instanceof Tactics other && other.on && other.isBefore(this, p)) ahead++;
        return ahead < most;
    }

    /** Sigue quien ya estaba; entre los demás, quien esté más cerca. */
    private boolean isBefore(Tactics other, ServerPlayer p) {
        if (turn != other.turn) return turn;
        double mine = foe.distanceToSqr(p), his = other.foe.distanceToSqr(p);
        return turn || mine == his ? foe.getId() < other.foe.getId() : mine < his;
    }

    /** Solo uno a la vez le hace algo que haya que esquivar. */
    private boolean claims(ServerPlayer p) {
        int now = p.server.getTickCount();
        if (CLAIMED.getOrDefault(p.getUUID(), 0) > now) return false;
        CLAIMED.put(p.getUUID(), now + NenConfig.COMMON.tacticAlone.get());
        return true;
    }

    /** El consejo, una sola vez en la vida y no todos seguidos. */
    void advise(ServerPlayer p, String key) {
        int now = p.server.getTickCount();
        if (ADVISED.getOrDefault(p.getUUID(), 0) > now || !Tutorial.once(p, key, "tutorial.myhunterxh." + key)) return;
        ADVISED.put(p.getUUID(), now + NenConfig.COMMON.tacticAdvice.get());
    }

    static void forget(UUID who) {
        CLAIMED.remove(who);
        ADVISED.remove(who);
    }

    static void clear() {
        CLAIMED.clear();
        ADVISED.clear();
    }

    // ── Lo que hace ───────────────────────────────────────────────────────────

    /** No tiene nada entre manos: a ver qué toca. */
    void act(ServerPlayer p) {
        if (!on) return;
        if (Minds.isAwake(foe) && isOut()) {
            collapses(p);
            return;
        }
        if (mind.waits()) return;
        double far = foe.distanceTo(p);
        if (seesCharge(p, far) || seesKo(p, far) || parries(p, far) || covers(p) || lunges(p, far) || leaves(p, far) || hides(p, far) || enters(p, far)) return;
        presses(p);
    }

    private boolean canCover() { return knows(Tactic.KEN) && cover <= 0 && press <= 0 && left() > 0.2 && foe.onGround() && !(npc != null && npc.knack() instanceof Bulwark shield && shield.isUp()); }

    private boolean cover(ServerPlayer p, boolean waiting) {
        cover = NenConfig.COMMON.tacticKenRest.get();
        blows = 0;
        mind.does(new Cover(foe, p, this, waiting));
        return true;
    }

    /** Te ve cargar y ninguna costumbre suya ha contestado: se cubre, o al menos se quita de en medio. Lo decide una vez por carga. */
    private boolean seesCharge(ServerPlayer p, double far) {
        boolean drawn = p.isUsingItem() && p.getUseItem().getUseAnimation() == UseAnim.BOW;
        if (!drawn && !Minds.isCharging(p, foe) || !foe.hasLineOfSight(p)) {
            eyed = 0;
            judged = false;
            return false;
        }
        if (charge != CastAnim.begun(p)) {
            charge = CastAnim.begun(p);
            eyed = 0;
            judged = false;
        }
        if (judged || ++eyed < Watch.delay(Minds.level(foe)) + NenConfig.COMMON.tacticSecond.get()) return false;
        judged = true;
        if (!drawn && foe.getRandom().nextDouble() < NenConfig.COMMON.tacticKenChance.get() && canCover()) return cover(p, true);
        return knows(Tactic.STEPS) && far < 20 && steps(p, 1.0, 0.1);
    }

    /** Llevas un Ko en la mano y estás a un paso: cubrirse no vale, así que se aparta. */
    private boolean seesKo(ServerPlayer p, double far) {
        if (!NenCapabilityProvider.get(p).isKoArmed() || !knows(Tactic.STEPS) || !Minds.isAwake(foe)) {
            fist = 0;
            return false;
        }
        if (far > REACH + 1 || ++fist != Watch.delay(Minds.level(foe))) return false;
        return foe.getRandom().nextDouble() < NenConfig.COMMON.tacticKoDodge.get() && steps(p, 0.5, 1);
    }

    private boolean covers(ServerPlayer p) { return blows >= NenConfig.COMMON.tacticKenAfter.get() && foe.tickCount - took <= 20 && canCover() && cover(p, false); }

    /** Le ha cogido el compás: levanta la guardia justo antes del golpe que toca. Si no llega, el que se queda vendido es él. */
    private boolean parries(ServerPlayer p, double far) {
        if (!knows(Tactic.PARRY) || parry > 0 || press > 0 || steady < CATCHES || far > REACH + 1 || !foe.onGround() || foe.tickCount - swung != Math.max(1, beat - Parry.AHEAD)) return false;
        parries(p);
        return true;
    }

    private void parries(ServerPlayer p) {
        parry = NenConfig.COMMON.guardOpenRest.get();
        steady = 0;
        mind.does(new Parry(foe, p, this));
    }

    /** Se le cae la guardia. False si acaba de pasarle. */
    boolean breaks(ServerPlayer p, int ticks) {
        if (!on || shut > 0) return false;
        shut = ticks + NenConfig.COMMON.guardOpenRest.get();
        if (press > 0) calm();
        mind.does(Open.reels(foe, p, this, ticks));
        return true;
    }

    /** Ha dado al aire, o está comiendo. Quien da espadazos sin parar lleva un ritmo, y a ese lo coge antes. */
    private boolean lunges(ServerPlayer p, double far) {
        if (!knows(Tactic.LUNGE) || lunge > 0 || far < NEAR || far > FAR || !foe.onGround() || !foe.hasLineOfSight(p)) return false;
        NenConfig c = NenConfig.COMMON;
        int since = foe.tickCount - swung, slow = Watch.delay(Minds.level(foe));
        boolean missed = hit < swung - 1 && (rhythm >= c.tacticRhythm.get() ? since >= 2 && since <= slow : since == slow);
        boolean eats = p.isUsingItem() && p.getTicksUsingItem() >= slow && (p.getUseItem().getUseAnimation() == UseAnim.EAT || p.getUseItem().getUseAnimation() == UseAnim.DRINK);
        if (!missed && !eats || !claims(p)) return false;
        lunge = Mth.lerpInt(grown(), c.tacticLungeRest.get(), c.tacticLungeRestBest.get());
        if (Minds.isAwake(foe)) spend(c.tacticLungeCost.get());
        mind.does(new Lunge(foe, p, this, Mth.lerp(grown(), c.tacticLungeHit.get().floatValue(), c.tacticLungeHitBest.get().floatValue())));
        return true;
    }

    /** Lo suelto que está, de 0 a 1: los del principio se lo piensan más y dan más flojo. */
    private float grown() { return Mth.clamp(Minds.level(foe) / 30F, 0, 1); }

    /** Sale: después de dar, cuando le caen dos seguidas sin saber cubrirse, o si tira de lejos y se le ha pegado alguien. Por lo que le caiga, solo si entre tanto no le tocaba pegar: apartarse no puede salirle más caro que quedarse. */
    private boolean leaves(ServerPlayer p, double far) {
        if (!knows(Tactic.STEPS) || hop > 0 || !foe.onGround()) return false;
        boolean after = leaves && foe.tickCount - struck < 10, beaten = !known.contains(Tactic.KEN) && blows >= 2 && foe.tickCount - took <= 20 && foe.tickCount - struck <= NenConfig.COMMON.tacticStrikes.get() - Skip.LASTS, crowded = foe.shoots() && far < 4.5;
        leaves = false;
        if (!after && !beaten && !crowded || far > FAR || !after && !crowded && !isTime()) return false;
        blows = 0;
        out = steps(p, 0.45, 1) && !foe.shoots();
        return out;
    }

    /** Quien ya sabe esperar no salta al tuntún: le coge el ritmo a quien pega siempre igual y se quita justo antes del siguiente, que da al aire. */
    private boolean isTime() { return !knows(Tactic.TIMING) || beat == 0 || foe.tickCount - swung >= beat - NenConfig.COMMON.tacticAhead.get(); }

    /** Y entra: vuelve de un brinco en cuanto puede pegar otra vez. Si volviera andando, cada salto le costaría un golpe. */
    private boolean enters(ServerPlayer p, double far) {
        if (!out || !foe.onGround() || foe.tickCount - struck < NenConfig.COMMON.tacticStrikes.get() - RETURNS) return false;
        out = false;
        Vec3 way = p.position().subtract(foe.position()).multiply(1, 0, 1).normalize();
        if (far < NEAR || far > FAR + 1 || NenCapabilityProvider.get(p).isKoArmed() || !Skip.hasRoom(foe, way)) return false;
        foe.setDeltaMovement(way.scale(Math.min(0.6, 0.15 * far)).add(0, 0.2, 0));
        foe.hurtMarked = true;
        return true;
    }

    /** Un salto corto: {@code side} hacia un lado, {@code back} hacia atrás. False si no tiene adónde. */
    private boolean steps(ServerPlayer p, double side, double back) {
        if (hop > 0 || !foe.onGround()) return false;
        Vec3 away = foe.position().subtract(p.position()).multiply(1, 0, 1).normalize(), across = new Vec3(away.z, 0, -away.x).scale(foe.getRandom().nextBoolean() ? side : -side);
        for (Vec3 way : new Vec3[] {away.scale(back).add(across), away.scale(back).subtract(across)}) {
            if (way.lengthSqr() < 0.01 || !Skip.hasRoom(foe, way.normalize())) continue;
            hop = NenConfig.COMMON.tacticHop.get();
            mind.does(new Skip(foe, p, way.normalize()));
            return true;
        }
        return false;
    }

    /** Le queda poca aura y no hay nadie mirando: la apaga para recuperarse. */
    private boolean hides(ServerPlayer p, double far) {
        if (!knows(Tactic.ZETSU) || rest > 0 || press > 0 || left() >= NenConfig.COMMON.tacticZetsuBelow.get() || blind < 20 && far < 16) return false;
        rest = NenConfig.COMMON.tacticRenRest.get();
        mind.does(new Breather(foe, p, this));
        return true;
    }

    /** Quien tiene el aura por los suelos, la lleva apagada o se ha quedado sin postura. A quien aún no tiene Nen no se le pide que se cubra. */
    private static boolean isOpen(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!cap.isNenUnlocked()) return false;
        return !cap.isNenActivated() || cap.getActiveTechnique() == NenTechnique.NONE || cap.getActiveTechnique() == NenTechnique.ZETSU || cap.getCurrentAura() < cap.getMaxAura() * NenConfig.COMMON.tacticRenBelow.get();
    }

    private void presses(ServerPlayer p) {
        if (!knows(Tactic.REN) || press > 0 || rest > 0 || left() < 0.5 || foe.distanceTo(p) > 8 || !isOpen(p)) return;
        NenConfig c = NenConfig.COMMON;
        press = c.tacticRenTicks.get();
        rest = press + c.tacticRenRest.get();
        stance(NenTechnique.REN);
        foe.addEffect(new MobEffectInstance(ModEffects.EXPOSED, press, 0)); // atacar así es descuidarse
        ModSounds.play(foe, ModSounds.REN, 0.8F, 1.0F);
        advise(p, "foe_ren");
    }

    // ── Su técnica ────────────────────────────────────────────────────────────

    /** Le toca usarla. ¿La guarda un poco, porque ahora no le serviría? Nunca mucho rato. */
    boolean bides(ServerPlayer p, NenType type) {
        if (!knows(Tactic.TIMING)) return false;
        double far = foe.distanceTo(p);
        if (type == NenType.EMITTER && far > 7) return true; // su onda no llega: la tiraría al aire
        if (++waited > NenConfig.COMMON.tacticWait.get() / 2) return false; // se pregunta un tick sí y otro no
        boolean good = switch (type) {
            case ENHANCER, TRANSMUTER, SPECIALIST -> far < 4.5 && NenCapabilityProvider.get(p).getActiveTechnique() != NenTechnique.KEN;
            case CONJURER -> foe.tickCount - took < COMBO || foe.getHealth() < foe.getMaxHealth() * 0.6 || Minds.isCharging(p, foe);
            case MANIPULATOR -> far > 4 || p.isUsingItem() || Minds.isCharging(p, foe);
            default -> true;
        };
        return !good;
    }

    /** En lugar de la técnica de siempre, un Ko. */
    boolean smashes(ServerPlayer p, NenType type) {
        NenConfig c = NenConfig.COMMON;
        if (!knows(Tactic.KO) || press > 0 || !foe.onGround() || foe.distanceTo(p) > Smash.LONG + 1 || left() < c.tacticKoCost.get() / 2 || !foe.hasLineOfSight(p)
                || foe.getRandom().nextDouble() >= c.tacticKoChance.get() || !claims(p)) return false;
        waited = 0;
        spend(c.tacticKoCost.get());
        boolean strong = type == NenType.ENHANCER || type == NenType.TRANSMUTER || type == NenType.SPECIALIST;
        mind.does(new Smash(foe, p, this, (strong ? c.tacticKoFury : c.tacticKoHit).get()));
        return true;
    }

    /** Ha usado la de siempre: también cuesta. */
    void casts() {
        waited = 0;
        if (Minds.isAwake(foe)) spend(NenConfig.COMMON.tacticTechnique.get());
    }

    // ── Golpes ────────────────────────────────────────────────────────────────

    /** Entre un golpe suyo y el siguiente pasa siempre lo mismo, haga lo que haga en medio. */
    boolean mayStrike() { return foe.tickCount - struck >= NenConfig.COMMON.tacticStrikes.get(); }

    /** Acaba de tirar un golpe. */
    void strikes() { struck = foe.tickCount; }

    /** Y ha dado. */
    void landed() {
        struck = foe.tickCount;
        if (on) leaves = foe.getRandom().nextDouble() < NenConfig.COMMON.tacticLeaves.get();
    }

    /** Le acaban de dar. */
    void hurt(DamageSource source) {
        if (!on || !(source.getEntity() instanceof ServerPlayer p)) return;
        int now = foe.tickCount;
        if (Unseen.surprises(foe) && knows(Tactic.GYO) && glare <= 0 && left() > 0.15) glares(p);
        if (source.getDirectEntity() == p) {
            if (now - swung > 4) swings();
            hit = now;
        }
        blows = now - took > COMBO ? 1 : blows + 1;
        took = now;
    }

    // ── Gyo ───────────────────────────────────────────────────────────────────

    /** Le han dado con algo que no ha visto: un rato, ve también lo que se carga con In. */
    private void glares(ServerPlayer p) {
        glare = NenConfig.COMMON.tacticGyoTicks.get();
        spend(NenConfig.COMMON.tacticGyoCost.get());
        ModSounds.play(foe, ModSounds.GYO, 0.9F, 1.0F);
        eyes();
        advise(p, "foe_gyo");
    }

    /** Ve lo que se esconde. */
    boolean sees() { return on && glare > 0; }

    private void eyes() {
        Vec3 at = foe.getEyePosition().add(Vec3.directionFromRotation(0, foe.getYHeadRot()).scale(0.3));
        ((ServerLevel) foe.level()).sendParticles(new SparkParticleOptions(0xFFFFFF, 0.3F), at.x, at.y, at.z, 3, 0.12, 0.03, 0.12, 0.01);
    }

    // ── Para probar ───────────────────────────────────────────────────────────

    /** Lo hace ya, le toque o no. False si no tiene sitio. */
    boolean show(Tactic what, ServerPlayer p) {
        NenConfig c = NenConfig.COMMON;
        if (!on) force(true);
        switch (what) {
            case STEPS -> {
                hop = 0;
                return steps(p, 0.45, 1);
            }
            case LUNGE -> mind.does(new Lunge(foe, p, this, c.tacticLungeHitBest.get().floatValue()));
            case TIMING -> { return false; } // se ve peleando
            case REN -> {
                press = c.tacticRenTicks.get();
                stance(NenTechnique.REN);
            }
            case GYO -> glares(p);
            case ZETSU -> mind.does(new Breather(foe, p, this));
            case KEN -> cover(p, false);
            case KO -> mind.does(new Smash(foe, p, this, c.tacticKoHit.get()));
            case PARRY -> parries(p);
        }
        return true;
    }
}
