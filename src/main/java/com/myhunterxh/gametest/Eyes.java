package com.myhunterxh.gametest;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.foe.Tactic;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.guard.Guard;
import com.myhunterxh.network.NenTechniquePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

/**
 * Quien mira, en las pruebas de pelear. Hace lo que aconseja el juego: se aparta del golpe fuerte, pasa a Ken justo antes de que caiga un Hatsu o la mitad de los
 * golpes, castiga a quien se abre, se retira de quien está cubierto y, a quien coge el compás, se lo cambia. Tarda en reaccionar lo que una persona, falla de vez en
 * cuando y usa las teclas del juego. <b>Mientras no pega no se queda al lado:</b> cada golpe suyo echa atrás al otro, y quien deja de darlos sin dar un paso atrás se
 * lleva los que se estaba ahorrando. Lo demás lo hace {@link Hand}.
 */
final class Eyes {

    /** Qué conviene ahora: a lo suyo; ni pegar ni acercarse, pero sí lanzar; o nada de nada. */
    enum Now { GO, HOLD, AWAY }

    /** Ticks que se adelanta al golpe que espera, los que aguanta en Ken, los que deja pasar para cambiar de compás, y los que se pueden llevar dos golpes suyos y sonar igual. */
    private static final int EARLY = 3, HOLDS = 7, BREAK = 8, EVEN = 2;
    /** Lo cerca que tiene que tenerlo para esperar su golpe, y hasta dónde se retira. */
    private static final double CLOSE = 2.6, CLEAR = 4.4;
    /** De los golpes corrientes, la parte que intenta parar. */
    private static final double BLOWS = 0.5;

    private final ServerPlayer p;
    private final double sure;
    private final RandomSource random;
    private Tactic was;
    private boolean aware;
    private int since, cover, pause, blows;
    /** Su reloj, cuándo le dieron por última vez, y si va a por el siguiente. */
    private int clock, struck = -100, felt;
    private boolean tries;
    /** Cuándo dio su último golpe, y lo que pasó entre los dos de antes. */
    private int gave = -100, beat;
    /** Dónde se puede retirar: en una pista, sin salirse. */
    Predicate<Vec3> room = to -> true;
    /** Lo que ha visto venir y a cuánto de eso ha hecho caso; las veces que ha levantado la guardia y las que ha parado. */
    int told, heeded, raised, parried;

    /** {@code sure}: la parte de las veces que hace lo que toca. */
    Eyes(ServerPlayer p, double sure) { this(p, sure, 11); }

    Eyes(ServerPlayer p, double sure, int seed) {
        this.p = p;
        this.sure = sure;
        random = RandomSource.create(seed);
    }

    private INenCapability cap() { return NenCapabilityProvider.get(p); }

    /** Un tick. Si hay que moverse, lo mueve. */
    Now look(AbstractNenNpc foe, Hand hand) {
        if (pause > 0) pause--;
        if (cover > 0 && (--cover == 0 || Guard.isOpen(foe))) { // ya ha pasado, o lo ha parado y toca darle
            cover = 0;
            if (cap().getActiveTechnique() == NenTechnique.KEN) NenTechniquePacket.press(p, NenTechniquePacket.Action.TEN);
        }
        clock++;
        if (p.getLastHurtByMobTimestamp() != felt) {
            felt = p.getLastHurtByMobTimestamp();
            struck = clock;
            if (Guard.share(p) < 1) parried++;
            tries = random.nextDouble() < Math.min(sure, BLOWS);
        }
        NenMentor casting = foe instanceof NenMentor m && m.isCharging() ? m : null;
        Tactic doing = casting != null ? Tactic.TIMING : foe.mind().doing();
        boolean warns = doing == Tactic.TIMING || doing == Tactic.KO;
        if (doing != was) {
            since = 0;
            if (warns) {
                told++;
                aware = random.nextDouble() < sure;
                if (aware) heeded++;
            }
        }
        was = doing;
        since++;
        if (hand.blows != blows) {
            blows = hand.blows;
            int gap = clock - gave;
            // Dos seguidos al mismo compás: al tercero ya lo tendría cogido.
            if (Math.abs(gap - beat) <= EVEN && foe.mind().tactics().known().contains(Tactic.PARRY)) pause = BREAK;
            beat = gap;
            gave = clock;
        }
        if (warns && aware) {
            if (doing == Tactic.KO) {
                if (since < Walker.REACT) return Now.GO;
                Vec3 way = foe.position().subtract(p.position()).multiply(1, 0, 1).normalize();
                p.setPos(p.position().add(way.z * Walker.WALK, 0, -way.x * Walker.WALK));
                return Now.AWAY;
            }
            int falls = (casting.canClash() ? NenConfig.COMMON.clashRivalWindup : NenConfig.COMMON.rivalWindup).get();
            if (since == falls - EARLY) raise();
        } else if (tries && doing == null && clock - struck >= NenConfig.COMMON.tacticStrikes.get() - EARLY && foe.distanceTo(p) < CLOSE && !Guard.isOpen(foe)) {
            // Entre un golpe suyo y el siguiente pasa siempre lo mismo. Cumplido eso, y con él encima, toca el otro.
            tries = false;
            raise();
        }
        if (sure <= 0) return Now.GO; // solo cuenta lo que avisan
        if (cover > 0) return Now.HOLD; // lo espera a pie firme
        boolean shut = since >= Walker.REACT && (doing == Tactic.KEN || doing == Tactic.PARRY);
        if (pause <= 0 && !shut) return Now.GO;
        back(foe);
        return Now.HOLD;
    }

    private void raise() {
        if (cap().getActiveTechnique() != NenTechnique.TEN) return;
        NenTechniquePacket.press(p, NenTechniquePacket.Action.KEN);
        cover = HOLDS;
        raised++;
    }

    /** Un paso atrás, andando. */
    private void back(AbstractNenNpc foe) {
        Vec3 way = p.position().subtract(foe.position()).multiply(1, 0, 1), to = p.position().add(way.normalize().scale(Walker.WALK));
        if (way.length() < CLEAR && room.test(to)) p.setPos(to);
    }
}
