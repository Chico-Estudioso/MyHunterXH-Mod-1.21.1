package com.myhunterxh.foe;

import com.myhunterxh.boss.fight.BossBrain;
import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.network.BossCuePacket;
import com.myhunterxh.particle.GlowParticleOptions;
import com.myhunterxh.particle.SparkParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Ko: lo junta todo en el puño, parado y a la vista de todos, y da un golpe muy fuerte en línea recta. El suelo marca por dónde va antes de que caiga, y desde
 * entonces ya no gira: con un paso a un lado no da. Si falla, se queda abierto. No usa el Ko de quien juega ({@code KoHandler}), que lo mataría de uno.
 */
final class Smash extends Move {

    static final double LONG = 4.5;
    private static final double WIDE = 1.8;
    /** Ticks que lo prepara, cuándo elige por dónde va, y lo que tarda en recogerse si da. */
    static final int WINDS = 24, LOCKS = 13;
    private static final int SETTLES = 14;
    /** El brillo del puño no dice de qué tipo es: eso solo se sabe mirando con Gyo. */
    private static final int PALE = 0xFFF1C8;

    private final Tactics tactics;
    private final double share;
    private CueArea area;
    private boolean landing, landed;

    Smash(AbstractNenNpc foe, ServerPlayer p, Tactics tactics, double share) {
        super(foe, p);
        this.tactics = tactics;
        this.share = share;
        foe.getNavigation().stop();
        foe.triggerAnim("wind_slam");
        foe.addEffect(new MobEffectInstance(ModEffects.EXPOSED, WINDS, NenConfig.COMMON.tacticOpen.get() - 1));
        ModSounds.play(foe, ModSounds.KO_READY, 1.0F, 0.9F);
        tactics.advise(p, "foe_ko");
    }

    /** Lo que está quitando ahora mismo es esto. */
    boolean isLanding() { return landing; }

    @Override
    boolean tick() {
        age++;
        if (age > WINDS) return age < WINDS + SETTLES;
        if (age < LOCKS) face(p.getEyePosition());
        if (age == LOCKS) {
            area = CueArea.line(foe.position(), BossBrain.yaw(p.position().subtract(foe.position())), LONG, WIDE);
            PacketDistributor.sendToPlayersTrackingEntity(foe, new BossCuePacket(area, WINDS - LOCKS, BossBrain.DANGER, false));
        }
        Vec3 hand = hand().add(0, 0.5, 0);
        level.sendParticles(new GlowParticleOptions(PALE, 0.3F + 0.7F * age / WINDS), hand.x, hand.y, hand.z, 1, 0.03, 0.03, 0.03, 0);
        if (age % 3 == 0) level.sendParticles(new SparkParticleOptions(PALE, 0.35F), hand.x, hand.y, hand.z, 2, 0.4, 0.4, 0.4, 0.02);
        if (age < WINDS) return true;
        return lands();
    }

    /** False si no ha dado a nadie. */
    private boolean lands() {
        Vec3 way = BossBrain.forward(area.yaw());
        foe.triggerAnim("hit_slam");
        foe.setDeltaMovement(way.scale(0.6));
        foe.hurtMarked = true;
        tactics.strikes();
        ModSounds.play(foe, ModSounds.KO_HIT, 1.0F, 0.9F);
        for (double far = 0.8; far <= LONG; far += 0.6) {
            Vec3 at = foe.position().add(way.scale(far)).add(0, 0.7, 0);
            level.sendParticles(new SparkParticleOptions(PALE, 0.5F), at.x, at.y, at.z, 3, 0.3, 0.3, 0.3, 0.08);
        }
        landing = true;
        for (ServerPlayer hit : level.getEntitiesOfClass(ServerPlayer.class, foe.getBoundingBox().inflate(LONG + 1), e -> area.contains(e.position()) && foe.hasLineOfSight(e)))
            landed |= hit.hurt(foe.damageSources().mobAttack(foe), bite(share));
        landing = false;
        return landed;
    }

    @Override
    void end(boolean done) {
        NenConfig c = NenConfig.COMMON;
        if (!done) {
            if (area != null && age < WINDS) PacketDistributor.sendToPlayersTrackingEntity(foe, BossCuePacket.CLEAR);
            if (foe.isAlive()) foe.triggerAnim("stagger");
            return;
        }
        foe.triggerAnim("neutral");
        if (landed) return;
        tactics.spend(c.tacticKoMiss.get());
        if (tactics.isOut()) tactics.collapses(p);
        else foe.mind().does(Open.reels(foe, p, tactics, c.tacticKoOpen.get()));
    }

    /** Solo un golpe de los gordos se lo tira. */
    @Override
    boolean breaks(double share) { return age < WINDS && share >= NenConfig.COMMON.tacticKoSpill.get(); }
}
