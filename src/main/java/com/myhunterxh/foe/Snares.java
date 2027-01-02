package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.nen.in.Prick;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.mau.MauEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * El trampero. Conjura cepos en el suelo: a tus pies si estás cerca, a medio camino si no. Tardan en abrirse, así que basta con moverse, y se ven. A quien ya puede mirar con
 * Gyo se los esconde con In, y entonces se nota la punzada. Pisar uno te deja clavado un momento y quita poco.
 */
public final class Snares extends Poacher {

    /** Lo que mide, lo que se ve cada cuánto y a qué distancia te lo pone encima. */
    private static final double WIDE = 0.8, CLOSE = 5;
    private static final int DRAWS = 5, TEETH = 10;

    private final List<Snare> laid = new ArrayList<>();

    Snares(WorldNpcEntity foe) { super(foe); }

    public int laid() { return laid.size(); }

    @Override
    void act() {}

    @Override
    public boolean cast(int ticks) {
        ServerPlayer p = prey();
        if (p == null || laid.size() >= NenConfig.COMMON.poachSnareMost.get()) return true;
        Vec3 at = foe.distanceTo(p) < CLOSE ? p.position() : foe.position().lerp(p.position(), 0.6);
        Snare s = new Snare(at, p);
        laid.add(s);
        MauEffects.add(s);
        foe.triggerAnim("cast");
        level().playSound(null, foe.blockPosition(), ModSounds.vanilla("block.chain.place"), SoundSource.HOSTILE, 1.0F, 0.7F);
        tell(p, s.veiled ? "foe_snare_veiled" : "foe_snare");
        return true;
    }

    private final class Snare implements MauEffects.Active {
        final Vec3 at;
        final boolean veiled;
        private final ServerPlayer from;
        private final int opens;
        private int age;
        /** Lo que ya ha visto lo sigue viendo, aunque se le apague el Gyo. */
        private boolean seen;

        Snare(Vec3 at, ServerPlayer p) {
            this.at = at;
            from = p;
            // A quien no puede destaparlo no se le esconde nada.
            veiled = Prick.canAnswer(p) && !Unseen.looks(p);
            if (veiled) Prick.warn(p, foe);
            opens = Math.max(NenConfig.COMMON.poachSnareArm.get(), veiled ? Prick.delay(p) : 0);
        }

        @Override
        public boolean tick() {
            if (!foe.isAlive() || foe.isRemoved() || NenControl.isSilenced(foe) || ++age > opens + NenConfig.COMMON.poachSnareTicks.get()) return gone();
            seen |= !veiled || Unseen.looks(from);
            if (age % DRAWS == 1) Unseen.by(seen ? null : foe, this::draw);
            if (age == opens) level().playSound(null, at.x, at.y, at.z, ModSounds.vanilla("block.iron_trapdoor.open"), SoundSource.HOSTILE, 0.7F, 1.3F);
            if (age < opens || foe.getTarget() == null) return true; // sin pelea no muerde: podría matar a quien ya se ha ido
            for (ServerPlayer p : level().players()) {
                Vec3 off = p.position().subtract(at);
                if (!p.isAlive() || p.isCreative() || p.isSpectator() || Math.abs(off.y) > 1 || off.multiply(1, 0, 1).length() > WIDE) continue;
                snaps(p);
                return gone();
            }
            return true;
        }

        private boolean gone() {
            laid.remove(this);
            return false;
        }

        private void snaps(ServerPlayer p) {
            NenConfig c = NenConfig.COMMON;
            level().sendParticles(ParticleTypes.CRIT, at.x, at.y + 0.3, at.z, 14, 0.3, 0.2, 0.3, 0.2);
            level().playSound(null, p.blockPosition(), ModSounds.vanilla("entity.evoker_fangs.attack"), SoundSource.HOSTILE, 1.0F, 1.2F);
            p.hurt(foe.damageSources().mobAttack(foe), blow() * c.poachSnareHit.get().floatValue());
            NenControl.bind(p, c.poachSnareHold.get());
            tell(p, "foe_snared");
        }

        /** Dos hileras de dientes: cerradas mientras se abre, y del todo cuando ya muerde. */
        private void draw() {
            int color = veiled ? Prick.VEIL : Minds.color(foe);
            double wide = WIDE * Math.min(1, (double) age / opens);
            for (int i = 0; i < TEETH; i++) {
                double a = 2 * Math.PI * i / TEETH;
                level().sendParticles(Dust.of(color, age < opens ? 0.7F : 1.1F), at.x + Math.cos(a) * wide, at.y + 0.1 + (i % 2) * 0.15, at.z + Math.sin(a) * wide, 1, 0, 0, 0, 0);
            }
        }
    }
}
