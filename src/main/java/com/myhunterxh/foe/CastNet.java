package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.particle.WaveParticleOptions;
import com.myhunterxh.squad.Poachers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

/**
 * Quien manda. Lanza una red: se ve en el suelo dónde va a caer, y a quien siga dentro lo deja casi sin andar, a merced de los demás. Saliendo del círculo no pasa nada, y no hace
 * daño. La jefa lanza dos seguidas: la segunda, hacia donde te hayas apartado.
 */
public final class CastNet extends Poacher {

    private static final int DRAWS = 3, THREADS = 4, AGAIN = 14;

    private int again;

    CastNet(WorldNpcEntity foe) { super(foe); }

    @Override
    void act() {
        if (again > 0 && --again == 0 && prey() != null && isFree()) throwAt(prey());
    }

    @Override
    public boolean cast(int ticks) {
        if (prey() == null) return true;
        throwAt(prey());
        if (Poachers.isBoss(foe)) again = AGAIN;
        return true;
    }

    private void throwAt(ServerPlayer p) {
        foe.triggerAnim("hit_throw");
        level().playSound(null, foe.blockPosition(), ModSounds.vanilla("entity.fishing_bobber.throw"), SoundSource.HOSTILE, 1.4F, 0.5F);
        tell(p, "foe_net");
        Vec3 at = p.position();
        int falls = NenConfig.COMMON.poachNetTicks.get();
        double wide = NenConfig.COMMON.poachNetRadius.get();
        MauEffects.add(new MauEffects.Active() {
            private int age;

            @Override
            public boolean tick() {
                if (!foe.isAlive() || foe.isRemoved() || NenControl.isSilenced(foe)) return false;
                if (age++ % DRAWS == 0) draw(at, wide, (double) age / falls);
                if (age < falls) return true;
                lands(at, wide);
                return false;
            }
        });
    }

    /** El borde, que no se mueve, y la malla, que se va cerrando según cae. */
    private void draw(Vec3 at, double wide, double part) {
        int color = Minds.color(foe), n = (int) (wide * 8);
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            level().sendParticles(Dust.of(color, 1.1F), at.x + Math.cos(a) * wide, at.y + 0.1, at.z + Math.sin(a) * wide, 1, 0, 0, 0, 0);
        }
        double high = at.y + 3 * (1 - part);
        for (int i = -THREADS; i <= THREADS; i++) {
            double off = wide * i / THREADS, half = Math.sqrt(Math.max(0, wide * wide - off * off));
            for (double d = -half; d <= half; d += 0.8) {
                level().sendParticles(Dust.of(color, 0.6F), at.x + off, high, at.z + d, 1, 0, 0, 0, 0);
                level().sendParticles(Dust.of(color, 0.6F), at.x + d, high, at.z + off, 1, 0, 0, 0, 0);
            }
        }
    }

    private void lands(Vec3 at, double wide) {
        level().playSound(null, at.x, at.y, at.z, ModSounds.vanilla("block.cobweb.place"), SoundSource.HOSTILE, 1.5F, 0.7F);
        level().sendParticles(new WaveParticleOptions(Minds.color(foe), (float) wide, true), at.x, at.y + 0.1, at.z, 1, 0, 0, 0, 0);
        for (ServerPlayer p : level().players()) {
            Vec3 off = p.position().subtract(at);
            if (!p.isAlive() || p.isCreative() || p.isSpectator() || Math.abs(off.y) > 2.5 || off.horizontalDistance() > wide) continue;
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, NenConfig.COMMON.poachNetHold.get(), 3), foe);
            level().sendParticles(ParticleTypes.ITEM_COBWEB, p.getX(), p.getY(0.5), p.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
            tell(p, "foe_netted");
        }
    }
}
