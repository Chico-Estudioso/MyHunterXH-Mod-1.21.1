package com.myhunterxh.foe;

import com.myhunterxh.boss.fight.BossBrain;
import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.BossCuePacket;
import com.myhunterxh.particle.GlowParticleOptions;
import com.myhunterxh.particle.SparkParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Choca: junta su propia energía mientras tú juntas la tuya. Si la sueltas delante de él, se traban y se decide a ritmo
 * ({@link com.myhunterxh.hatsu.clash.Clashes}); si no, la suelta él en línea recta, y avisa de por dónde va.
 */
final class Answer extends Move {

    /** Desde cuándo se puede chocar con él, cuándo marca por dónde va y cuándo la suelta. */
    private static final int READY = 6, MARKS = 32, FIRES = 46;
    private static final double LONG = 11, WIDE = 2.2;

    private CueArea area;

    Answer(AbstractNenNpc foe, ServerPlayer p) {
        super(foe, p);
        foe.triggerAnim("wind_gather");
    }

    boolean isGathering() { return age >= READY; }

    @Override
    boolean tick() {
        age++;
        if (age <= MARKS) face(p.getEyePosition());
        if (age % 3 == 0) {
            Vec3 hand = hand();
            level.sendParticles(new GlowParticleOptions(Minds.color(foe), 0.3F + 0.5F * age / FIRES), hand.x, hand.y, hand.z, 1, 0.04, 0.04, 0.04, 0);
            level.sendParticles(new SparkParticleOptions(Minds.color(foe), 0.3F), hand.x, hand.y, hand.z, 2, 0.3, 0.3, 0.3, 0.02);
        }
        if (age == MARKS) {
            area = CueArea.line(foe.position(), BossBrain.yaw(p.position().subtract(foe.position())), LONG, WIDE);
            PacketDistributor.sendToPlayersTrackingEntity(foe, new BossCuePacket(area, FIRES - MARKS, BossBrain.DANGER, false));
        }
        if (age < FIRES) return true;
        fire();
        return false;
    }

    private void fire() {
        foe.triggerAnim("hit_release");
        level.playSound(null, foe.blockPosition(), ModSounds.cast(NenCapabilityProvider.get(foe).getNenType()), SoundSource.HOSTILE, 1.0F, 0.85F);
        Vec3 from = hand(), way = BossBrain.forward(area.yaw());
        for (double far = 0; far < LONG; far += 0.8) {
            Vec3 at = from.add(way.scale(far));
            level.sendParticles(new GlowParticleOptions(Minds.color(foe), 1.1F), at.x, at.y, at.z, 1, 0.1, 0.1, 0.1, 0);
            level.sendParticles(new SparkParticleOptions(Minds.color(foe), 0.5F), at.x, at.y, at.z, 3, 0.4, 0.4, 0.4, 0.1);
        }
        for (ServerPlayer hit : level.getEntitiesOfClass(ServerPlayer.class, foe.getBoundingBox().inflate(LONG), e -> area.contains(e.position()) && foe.hasLineOfSight(e))) {
            if (hit.hurt(foe.damageSources().mobAttack(foe), bite(NenConfig.COMMON.mindAnswerHit.get()))) Minds.cut(hit, foe);
        }
    }

    /** Ya no va a salir: o ha chocado o se le ha ido. Lo que hubiera marcado se borra. */
    void unmark() {
        if (area != null) PacketDistributor.sendToPlayersTrackingEntity(foe, BossCuePacket.CLEAR);
        area = null;
    }

    @Override
    void end(boolean done) {
        if (done) return;
        unmark();
        if (foe.isAlive()) foe.triggerAnim("stagger");
    }

    /** Un golpe de verdad se la tira: lo mismo que te hace él a ti. */
    @Override
    boolean breaks(double share) { return share >= NenConfig.COMMON.mindSpill.get(); }
}
