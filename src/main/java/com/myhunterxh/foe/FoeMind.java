package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.entity.NpcFeat;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.fusion.Stillness;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.clash.Clashes;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.guard.Guard;
import com.myhunterxh.nen.in.Prick;
import com.myhunterxh.nen.system.MobMinds;
import com.myhunterxh.nen.technique.KoHandler;
import com.myhunterxh.story.Tutorial;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.Set;

/**
 * La cabeza de alguien que pelea: mira qué hace quien tiene delante y, según lo que sepa ({@link Habits}), contesta. Vale para un enemigo corriente, para
 * un jefe de la mafia y para un instructor enfadado. Los siete grandes llevan la suya ({@link com.myhunterxh.boss.fight.BossBrain}) y usan de aquí los
 * ojos ({@link Watch}) y la memoria ({@link Memory}). Gasta el mismo turno que su técnica de siempre: saber más no es pegar más veces.
 */
public final class FoeMind {

    private final AbstractNenNpc foe;
    private final Watch watch = new Watch();
    private final Memory memory = new Memory();
    /** Lo que sabe cualquiera. Un instructor, lo suyo, y solo cuando va en serio. */
    private final Tactics tactics;
    /** Para probar: lo único que sabe. */
    private @Nullable Set<Habit> only;

    private @Nullable Move move;
    /** Ticks que le quedan para volver a usar su técnica de siempre. */
    private int tired;
    private boolean fled;
    /** La técnica que está esquivando, y hasta cuándo, en ticks suyos. */
    private String dodged = "";
    private int dodging = -1;
    private boolean woken;

    public FoeMind(AbstractNenNpc foe) {
        this.foe = foe;
        tactics = new Tactics(foe, this);
    }

    /** Cómo pelea, aparte de sus costumbres. */
    public Tactics tactics() { return tactics; }

    // ── Un instructor, o un rival del Coliseo ─────────────────────────────────

    /** Va en serio y pelea así; con nada, se le ha pasado. */
    public void learns(Set<Tactic> some) { tactics.learns(some); }
    /** Sabe pelear, y vale con él todo lo de abrir y parar guardias. */
    public boolean fightsBack() { return tactics.isOn(); }
    /** En qué postura se le ve, o ninguna. */
    public NenTechnique posture() { return tactics.posture(); }
    /** Parte del aura que le queda. */
    public double left() { return tactics.left(); }
    /** Se le cae la guardia. False si no es de los que se abren, o si acaba de pasarle. */
    public boolean opens(ServerPlayer p, int ticks) { return foe.isAlive() && tactics.breaks(p, ticks); }

    public Set<Habit> habits() { return only != null ? only : foe.habits(); }
    private boolean knows(Habit habit) { return habits().contains(habit); }

    /** Está en mitad de algo: ni pega ni lanza otra cosa. */
    public boolean isBusy() { return move != null; }
    /** Acaba de contestar, o está en ello: su técnica de siempre espera. */
    public boolean isSpent() { return move != null || tired > 0; }
    /** Está juntando lo suyo, y ya se puede chocar con él. */
    public boolean isGathering() { return move instanceof Answer a && a.isGathering(); }
    /** Avisando de lo que le ha pedido su combate. */
    public boolean isWarning() { return move instanceof Gather; }
    /** Escondido, curándose. */
    public boolean isHiding() { return move instanceof Retreat r && r.isHidden(); }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    public void tick() {
        if (foe.isTwin()) return;
        if (!woken) {
            woken = true;
            Retreat.recover(foe);
            tactics.recover();
        }
        if (tired > 0) tired--;
        if (Clashes.holds(foe) || Stillness.holds(foe)) return;
        tactics.tick();
        if (isHindered()) {
            stop(false);
            return;
        }
        if (move != null) {
            if (!move.p.isAlive() || move.p.hasDisconnected() || move.p.level() != foe.level()) stop(false);
            else if (!move.tick()) stop(true);
            return;
        }
        if (fled && foe.getHealth() >= foe.getMaxHealth()) fled = false; // otra pelea
        if (!(foe.getTarget() instanceof ServerPlayer p)) return;
        if (!habits().isEmpty()) uses(p);
        if (move == null) tactics.act(p);
    }

    /** Sus costumbres, que van antes que lo que sabe todo el mundo. */
    private void uses(ServerPlayer p) {
        boolean awake = Minds.isAwake(foe);
        if (awake && !fled && knows(Habit.RETREATS) && Retreat.wants(foe)) {
            fled = true;
            begin(new Retreat(foe, p));
            return;
        }
        // A quien no puede hacer nada no le toca: si no, le quitaría el turno a otro.
        if (canAnswer(awake) && watch.notices(foe, p, Minds.level(foe))) react(p, awake);
    }

    /** Quien no tiene Nen no ve el aura y no se entera; un jefe de la mafia sí, que lleva toda la vida viendo pelear. */
    private boolean canAnswer(boolean awake) {
        return knows(Habit.ORDERS) || awake && (knows(Habit.CUTS) || knows(Habit.CLASHES)) && !waits();
    }

    /** Son varios y aún no le toca a él. */
    public boolean waits() { return foe instanceof WorldNpcEntity npc && (npc.squad() != null ? npc.squad().waits(npc) : tactics.waits()); }

    /** Clavado, sin Nen o en manos de otro: no puede hacer nada de esto. */
    private boolean isHindered() { return !foe.isAlive() || Knack.holds(foe) || NenControl.isSilenced(foe) || MobMinds.isHeld(foe) || foe.hasEffect(ModEffects.BOUND); }

    /** Lo ha visto cargar. */
    private void react(ServerPlayer p, boolean awake) {
        if (knows(Habit.ORDERS) && order(p)) {
            watch.rest();
            return;
        }
        if (!awake || waits()) return;
        if (knows(Habit.CLASHES) && Minds.canClash(p, foe) && (!knows(Habit.CUTS) || foe.getRandom().nextBoolean()) && answer(p)) return;
        if (knows(Habit.CUTS)) begin(new Cut(foe, p));
    }

    private boolean answer(ServerPlayer p) {
        if (foe instanceof NenMentor mentor) {
            // Un instructor ya sabe cargar: lo hace a su manera.
            if (!mentor.answer(p)) return false;
            spend();
            return true;
        }
        begin(new Answer(foe, p));
        return true;
    }

    /** Manda a uno de los suyos: al que esté más cerca de quien carga, le toque pelear y no tenga nada entre manos. */
    private boolean order(ServerPlayer p) {
        WorldNpcEntity sent = foe.level().getEntitiesOfClass(WorldNpcEntity.class, foe.getBoundingBox().inflate(20), e -> e != foe && e.isAlive() && !e.isTwin() && !e.habits().isEmpty()
                        && !e.isNoAi() && e.getTarget() == p && !e.mind().isBusy() && !e.mind().waits() && !e.mind().isHindered() && !e.mind().knows(Habit.ORDERS) && e.hasLineOfSight(p))
                .stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
        if (sent == null) return false;
        foe.triggerAnim("hit_aim");
        foe.level().playSound(null, foe.blockPosition(), ModSounds.VOICE.get(), SoundSource.HOSTILE, 1.4F, 0.7F);
        sent.mind().begin(new Cut(sent, p));
        Tutorial.once(p, "foe_orders", "tutorial.myhunterxh.foe_orders");
        return true;
    }

    private void begin(Move next) {
        stop(false);
        move = next;
        spend();
    }

    /** Algo de lo que sabe cualquiera: eso no gasta el turno de su técnica. */
    void does(Move next) {
        stop(false);
        move = next;
    }

    /** Lo pide su combate: se para y avisa de lo que viene, lo que dura ese gesto. Deja a medias lo que estuviera haciendo. */
    public void warns(ServerPlayer p, NpcFeat feat) { does(new Gather(foe, p, feat)); }

    private void spend() {
        watch.rest();
        tired = NenConfig.COMMON.mindTired.get();
    }

    /** Deja lo que esté haciendo. */
    public void stop(boolean done) {
        Move was = move;
        move = null;
        if (was != null) was.end(done);
    }

    /** Se ha trabado en un choque: lo que había marcado ya no va a caer. */
    public void clashes() { if (move instanceof Answer a) a.unmark(); }

    /** Le han quitado esa parte de su vida. Quien cae ya no llega a su siguiente tick: lo que hubiera dejado a medias se recoge aquí. */
    void hurt(DamageSource source, double share) {
        tactics.hurt(source);
        if (move instanceof Cover guard && source.getEntity() instanceof ServerPlayer p) guard.takes(p, source.getDirectEntity() == p);
        if (move instanceof Parry guard && source.getEntity() == guard.p) guard.takes(source.getDirectEntity() == guard.p);
        if (move != null && (foe.isDeadOrDying() || move.breaks(share))) stop(false);
    }

    /** Antes de contar nada de un golpe: un Ko le rompe la guardia, y entonces ya le entra como siempre. */
    public void braces(DamageSource source) {
        if (!(move instanceof Cover) || !(source.getEntity() instanceof ServerPlayer p) || !KoHandler.isBlow(p, source)) return;
        if (Guard.splits(NenCapabilityProvider.get(p))) Guard.split(p); // en su momento justo, además, le vuelve aura
        does(Open.reels(foe, p, tactics, NenConfig.COMMON.tacticKenOpen.get()));
        p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_ken_broken", foe.getDisplayName()), true);
    }

    /** Con los pies plantados no se le empuja. */
    public boolean isPlanted() { return move instanceof Cover || move instanceof Smash || move instanceof Parry; }
    /** Está dando su golpe fuerte ahora mismo. */
    boolean isSmashing() { return move instanceof Smash it && it.isLanding(); }
    /** Ve también lo que se carga con In. */
    public boolean sees() { return tactics.sees(); }

    // ── Su golpe y su técnica ─────────────────────────────────────────────────

    /** ¿Ha pasado ya lo que tiene que pasar entre un golpe y otro? */
    public boolean mayStrike() { return !isWarning() && (!tactics.isOn() || move == null && tactics.mayStrike()); }
    /** Acaba de tirar uno. */
    public void strikes() { tactics.strikes(); }
    /** Y ha dado. */
    void landed() { tactics.landed(); }
    /** Le toca su técnica y prefiere esperar un poco. */
    public boolean bides(LivingEntity at, NenType type) { return at instanceof ServerPlayer p && tactics.bides(p, type); }
    /** En su lugar da un golpe fuerte. */
    public boolean smashes(ServerPlayer p, NenType type) { return tactics.smashes(p, type); }
    /** La ha usado: le cuesta aura. */
    public void casts() { tactics.casts(); }

    // ── Engañar ───────────────────────────────────────────────────────────────

    /** Le toca usar su técnica: de vez en cuando, engaña. Solo a quien podría destaparlo. True si lo ha hecho. */
    public boolean tricks(ServerPlayer p) {
        NenConfig c = NenConfig.COMMON;
        if (!knows(Habit.TRICKS) || foe.getRandom().nextDouble() >= c.inFoeChance.get() || !Prick.canAnswer(p)) return false;
        return trick(p);
    }

    private boolean trick(ServerPlayer p) {
        if (Minds.type(foe) == NenType.CONJURER && Twin.split(foe, p)) return true;
        Ambush.lay(foe, p, (float) (foe.getAttributeValue(Attributes.ATTACK_DAMAGE) * NenConfig.COMMON.inFoeHit.get()));
        return true;
    }

    // ── Cansarse de lo mismo ──────────────────────────────────────────────────

    /** Ve cómo le lanzan eso, justo antes de que salga. */
    void watched(ServerPlayer p, String techniqueId) {
        if (foe.isTwin() || !knows(Habit.LEARNS) || !Minds.isAwake(foe)) return;
        switch (memory.sees(techniqueId)) {
            case KNOWS -> Minds.learned(foe, p);
            case DODGES -> {
                if (isHindered() || Clashes.holds(foe)) return;
                memory.forget();
                dodged = techniqueId;
                dodging = foe.tickCount + NenConfig.COMMON.mindDodge.get();
                Vec3 way = foe.position().subtract(p.position()).multiply(1, 0, 1).normalize();
                double side = foe.getRandom().nextBoolean() ? 0.55 : -0.55;
                foe.setDeltaMovement(way.z * side, 0.28, -way.x * side);
                foe.hurtMarked = true;
                Minds.sidestep(foe, p);
            }
            case NOTHING -> {}
        }
    }

    /** Eso no ha llegado a salir. */
    void unsaw(String techniqueId) { memory.unsee(techniqueId); }

    /** ¿Se ha quitado de eso? */
    boolean dodges(String techniqueId) { return foe.tickCount <= dodging && dodged.equals(techniqueId); }

    // ── Para probar ───────────────────────────────────────────────────────────

    /** Le han dicho lo que sabe: lo demás, no. */
    boolean isTold() { return only != null; }

    /** Que pelee como cualquiera que sabe, o como antes de que supieran. */
    public void trained(boolean so) { tactics.force(so); }

    /** Lo hace ya. */
    public boolean show(Tactic what, ServerPlayer p) { return tactics.show(what, p); }
    /** Cuál de las cosas que sabe cualquiera está haciendo, o null. */
    public @Nullable Tactic doing() {
        return switch (move) {
            case Lunge it -> Tactic.LUNGE;
            case Cover it -> Tactic.KEN;
            case Smash it -> Tactic.KO;
            case Parry it -> Tactic.PARRY;
            case Skip it -> Tactic.STEPS;
            case Breather it -> Tactic.ZETSU;
            case null, default -> null;
        };
    }
    /** Tambaleándose: es el momento de darle. */
    public boolean isOpen() { return move instanceof Open; }

    /** Solo sabe esto, no espera y vuelve a estar como al principio. */
    public void only(Set<Habit> some) {
        only = some;
        fled = false;
        tired = 0;
        watch.wake();
        memory.forget();
    }

    /** Lo hace ya, si se puede hacer sin que nadie cargue nada. */
    public boolean show(Habit habit, ServerPlayer p) {
        switch (habit) {
            case CUTS -> begin(new Cut(foe, p));
            case CLASHES -> { return answer(p); }
            case RETREATS -> begin(new Retreat(foe, p));
            case TRICKS -> { return trick(p); }
            case LEARNS -> Minds.learned(foe, p);
            case ORDERS -> { return order(p); }
        }
        return true;
    }

    /** Mientras hace algo de esto, ni anda ni mira a otro lado por su cuenta. */
    public static final class Hold extends Goal {
        private final AbstractNenNpc foe;

        public Hold(AbstractNenNpc foe) {
            this.foe = foe;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() { return foe.mind().isBusy() || Knack.holds(foe); }
        @Override
        public boolean isInterruptable() { return false; }
    }
}
