package com.myhunterxh.foe;

import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** Castiga un fallo: se agacha y se te echa encima. Va recto a donde estabas al saltar, así que con un paso a un lado pasa de largo, y un golpe lo para en seco. */
final class Lunge extends Move {

    /** Ticks que se le ve agachado, cuándo elige hacia dónde, y los que dura el salto. */
    static final int WINDS = 9, AIMS = 7;
    private static final int FLIES = 8;

    private final Tactics tactics;
    private final float share;
    private Vec3 to;

    Lunge(AbstractNenNpc foe, ServerPlayer p, Tactics tactics, float share) {
        super(foe, p);
        this.tactics = tactics;
        this.share = share;
        foe.triggerAnim("wind_crouch");
        foe.getNavigation().stop();
    }

    @Override
    boolean tick() {
        age++;
        if (age <= AIMS) {
            to = p.position();
            face(p.getEyePosition());
        }
        if (age < WINDS) return true;
        if (age == WINDS) {
            Vec3 way = to.subtract(foe.position()).multiply(1, 0, 1);
            foe.triggerAnim("hit_leap");
            foe.setDeltaMovement(way.normalize().scale(Math.min(0.95, 0.2 + way.length() * 0.2)).add(0, 0.2, 0));
            foe.hurtMarked = true;
            level.playSound(null, foe.blockPosition(), ModSounds.vanilla("entity.player.attack.sweep"), SoundSource.HOSTILE, 0.8F, 0.8F);
            return true;
        }
        if (foe.getBoundingBox().inflate(0.4).intersects(p.getBoundingBox())) {
            if (p.hurt(foe.damageSources().mobAttack(foe), bite(share))) tactics.advise(p, "foe_lunge");
            return false;
        }
        return age < WINDS + FLIES;
    }

    @Override
    void end(boolean done) { if (foe.isAlive()) foe.triggerAnim("neutral"); }

    /** Agachado, cualquier golpe lo para. */
    @Override
    boolean breaks(double share) { return age < WINDS; }
}
