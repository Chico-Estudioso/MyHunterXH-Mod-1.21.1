package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.entity.WorldNpcEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Corta: le tira algo rápido a quien está cargando, o salta encima si lo tiene cerca. Si le da, la carga se pierde. */
final class Cut extends Move {

    /** Ticks que se le ve venir, y los que dura el salto. */
    static final int WINDS = 10;
    private static final int FLIES = 14;
    private static final double LEAP = 6.5, SPEED = 1.4;

    private final boolean leaps;

    Cut(AbstractNenNpc foe, ServerPlayer p) {
        super(foe, p);
        leaps = !foe.shoots() && foe.distanceTo(p) < LEAP && !(foe instanceof WorldNpcEntity npc && npc.squad() != null && npc.squad().isPosted(npc));
        foe.triggerAnim(leaps ? "wind_crouch" : "wind_throw");
    }

    private float damage() { return bite(NenConfig.COMMON.mindCutHit.get()); }

    @Override
    boolean tick() {
        face(p.getEyePosition());
        if (++age < WINDS) return true;
        if (age == WINDS) {
            foe.triggerAnim(leaps ? "hit_leap" : "hit_throw");
            if (leaps) leap();
            else toss();
            return leaps;
        }
        if (foe.getBoundingBox().inflate(0.4).intersects(p.getBoundingBox())) {
            if (p.hurt(foe.damageSources().mobAttack(foe), damage())) Minds.cut(p, foe);
            return false;
        }
        return age < WINDS + FLIES;
    }

    private void leap() {
        Vec3 way = p.position().subtract(foe.position()).multiply(1, 0, 1);
        foe.setDeltaMovement(way.normalize().scale(Math.min(1.1, 0.25 + way.length() * 0.16)).add(0, 0.34, 0));
        foe.hurtMarked = true;
    }

    /** Recto a donde está ahora: quien se mueve a tiempo la ve pasar. */
    private void toss() {
        Vec3 from = hand();
        NenProjectile[] shot = {null};
        shot[0] = NenProjectile.bossShot(foe, from, p.getBoundingBox().getCenter().subtract(from).normalize().scale(SPEED), damage(), Minds.color(foe)).onStrike(hit -> {
            // Si la pelea se ha acabado con esto en el aire (un duelo, un combate del Coliseo), ya no cuenta: podría matar a quien acaba de ganar.
            if (foe.getTarget() != null && hit instanceof ServerPlayer who && who.hurt(foe.damageSources().mobProjectile(shot[0], foe), damage())) Minds.cut(who, foe);
        });
    }
}
