package com.myhunterxh.foe;

import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.nen.in.Prick;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.particle.WaveParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Engaña con In: deja su aura escondida donde está quien pelea con él y la revienta al rato. Se nota la punzada, y hay dos segundos para mirar o quitarse. */
final class Ambush {

    /** Bloques alrededor de donde estaba. */
    static final double WIDE = 2.6;

    private Ambush() {}

    static void lay(Mob foe, ServerPlayer p, float damage) {
        ServerLevel level = (ServerLevel) foe.level();
        Prick.warn(p, foe);
        Vec3 at = p.position();
        int fall = Prick.delay(p);
        MauEffects.add(new MauEffects.Active() {
            private int age;
            /** Lo que ya ha visto lo sigue viendo, aunque se le apague el Gyo. */
            private boolean seen = Unseen.looks(p);

            @Override
            public boolean tick() {
                if (!foe.isAlive() || NenControl.isSilenced(foe)) return false;
                seen |= Unseen.looks(p);
                if (++age % 4 == 1) Unseen.by(seen ? null : foe, () -> ring(level, at));
                if (age < fall) return true;
                level.sendParticles(new WaveParticleOptions(Prick.VEIL, (float) WIDE, true), at.x, at.y + 0.1, at.z, 1, 0, 0, 0, 0);
                level.playSound(null, foe.blockPosition(), ModSounds.vanilla("entity.evoker_fangs.attack"), SoundSource.HOSTILE, 0.9F, 0.8F);
                // Si la pelea ya se ha acabado (un duelo, un combate del Coliseo), no cuenta: podría matar a quien acaba de ganar.
                if (foe.getTarget() != null && p.level() == level && p.position().distanceTo(at) <= WIDE) p.hurt(foe.damageSources().mobAttack(foe), damage);
                return false;
            }
        });
    }

    private static void ring(ServerLevel level, Vec3 at) {
        for (int i = 0; i < 20; i++) {
            double a = Math.PI / 10 * i;
            level.sendParticles(Dust.of(Prick.VEIL, 1.0F), at.x + Math.cos(a) * WIDE, at.y + 0.15, at.z + Math.sin(a) * WIDE, 1, 0, 0, 0, 0);
        }
    }
}
