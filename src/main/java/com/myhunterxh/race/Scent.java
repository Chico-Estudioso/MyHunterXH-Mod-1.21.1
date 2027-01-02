package com.myhunterxh.race;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hunt.Marks;
import com.myhunterxh.hunt.Prey;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.hunt.Trails;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.race.gift.Moon;
import com.myhunterxh.race.piece.Change;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * El olfato de los hombres lobo: agachado, un hilo de olor sale de sus pies hacia cada presa cercana. Dice por dónde, no dónde: para verla
 * a través de una pared hace falta el rastro que enseña Mauro. Solo lo ve quien huele.
 */
public final class Scent {

    private static final int EVERY = 10, MOST = 4;
    /** De dónde a dónde llega cada hilo, en bloques desde quien huele. */
    private static final double FROM = 1.2, TO = 5.0, STEP = 0.55;
    /** Rojo si la ha marcado, claro si le falta por cazar, apagado si ya la conoce. */
    private static final int MARKED = 0xFF6A4A, MISSING = 0xF2D9A0, KNOWN = 0x8A7A66;

    private Scent() {}

    static void tick(ServerPlayer p) {
        if (!(isWolf(p) ? p.isShiftKeyDown() : p.isCrouching()) || p.tickCount % EVERY != 0) return;
        for (LivingEntity e : around(p)) {
            Prey prey = PreyBook.of(e);
            trail(p, e.position(), Dust.of(Marks.isMine(p, e) ? MARKED : Trails.isMissing(p, prey) ? MISSING : KNOWN, 0.7F));
        }
    }

    /** Con la forma de lobo huele más lejos. Con cuatro patas no se agacha: basta con la tecla. */
    private static boolean isWolf(ServerPlayer p) { return Forms.worn(p) == Form.LOBO; }

    /** Las presas que huele: primero las que le faltan, y de esas, las más cercanas. */
    public static List<LivingEntity> around(ServerPlayer p) {
        double reach = NenConfig.COMMON.raceSmell.get() * Moon.smell(p) * (1 + NenCapabilityProvider.get(p).race().worth(Change.OLFATO)) * (isWolf(p) ? NenConfig.COMMON.formWolfSmell.get() : 1);
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(reach, reach / 2, reach),
                        e -> e != p && e.isAlive() && PreyBook.of(e) != null).stream()
                .sorted(Comparator.comparing((LivingEntity e) -> !Trails.isMissing(p, PreyBook.of(e))).thenComparingDouble(p::distanceToSqr))
                .limit(MOST).toList();
    }

    /** Un hilo desde sus pies hacia allí. Solo lo ve él. */
    public static void trail(ServerPlayer p, Vec3 to, ParticleOptions dust) {
        Vec3 from = p.position().add(0, 0.25, 0), way = to.subtract(p.position());
        double far = way.length();
        if (far < FROM) return;
        way = way.scale(1 / far);
        for (double d = FROM; d <= Math.min(TO, far); d += STEP) {
            Vec3 at = from.add(way.scale(d));
            p.serverLevel().sendParticles(p, dust, false, at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0);
        }
    }
}
