package com.myhunterxh.gametest;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.foe.Tactic;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.NenTechniquePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * Quien mira, en las pruebas de pelear. Se aparta del golpe fuerte, pasa a Ken justo antes de que caiga un Hatsu, no le da a quien está cubierto y, a quien coge el
 * compás, se lo cambia. Tarda en reaccionar lo que una persona, falla de vez en cuando y usa las teclas del juego. Lo demás lo hace {@link Hand}.
 */
final class Eyes {

    /** Qué conviene ahora: a lo suyo, no pegar, o ni acercarse. */
    enum Now { GO, HOLD, AWAY }

    /** Ticks que se adelanta al golpe que espera, los que aguanta en Ken y los que deja pasar para cambiar de compás. */
    private static final int EARLY = 3, HOLDS = 7, BREAK = 8;

    private final ServerPlayer p;
    private final double sure;
    private final RandomSource random = RandomSource.create(11);
    private Tactic was;
    private boolean aware;
    private int since, cover, pause, blows;
    /** Lo que ha visto venir, y a cuánto de eso ha hecho caso. */
    int told, heeded;

    /** {@code sure}: la parte de las veces que hace lo que toca. */
    Eyes(ServerPlayer p, double sure) {
        this.p = p;
        this.sure = sure;
    }

    private INenCapability cap() { return NenCapabilityProvider.get(p); }

    /** Un tick. Si hay que moverse, lo mueve. */
    Now look(AbstractNenNpc foe, Hand hand) {
        if (pause > 0) pause--;
        if (cover > 0 && --cover == 0 && cap().getActiveTechnique() == NenTechnique.KEN) NenTechniquePacket.press(p, NenTechniquePacket.Action.TEN);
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
            if (blows % 2 == 0 && foe.mind().tactics().known().contains(Tactic.PARRY)) pause = BREAK;
        }
        if (warns && aware) {
            if (doing == Tactic.KO) {
                if (since < Walker.REACT) return Now.GO;
                Vec3 way = foe.position().subtract(p.position()).multiply(1, 0, 1).normalize();
                p.setPos(p.position().add(way.z * Walker.WALK, 0, -way.x * Walker.WALK));
                return Now.AWAY;
            }
            int falls = (casting.canClash() ? NenConfig.COMMON.clashRivalWindup : NenConfig.COMMON.rivalWindup).get();
            if (since == falls - EARLY && cap().getActiveTechnique() == NenTechnique.TEN) {
                NenTechniquePacket.press(p, NenTechniquePacket.Action.KEN);
                cover = HOLDS;
            }
        }
        boolean shut = since >= Walker.REACT && (doing == Tactic.KEN || doing == Tactic.PARRY);
        return cover > 0 || pause > 0 || shut ? Now.HOLD : Now.GO;
    }
}
