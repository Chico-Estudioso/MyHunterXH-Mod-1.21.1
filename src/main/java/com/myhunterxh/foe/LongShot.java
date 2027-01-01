package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.Dust;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

/**
 * La tiradora. Además de sus flechas, de vez en cuando se para y te apunta con una línea de aura que se ve. La línea te sigue, se pone roja y se queda quieta: ese es el
 * momento de apartarse, porque el tiro sale por ahí. También vale ponerse detrás de algo o pegarle mientras apunta.
 */
public final class LongShot extends Poacher {

    /** De cerca no le da tiempo. */
    private static final double CLOSE = 4, EVERY = 0.7;
    private static final int LOCKED = 0xFF3030;

    private int left, rest = 60;
    private Vec3 way = Vec3.ZERO;

    LongShot(WorldNpcEntity foe) { super(foe); }

    public boolean isAiming() { return left > 0; }
    /** Ya no la mueve. */
    public boolean isLocked() { return left > 0 && left <= NenConfig.COMMON.poachShotLock.get(); }

    @Override
    public boolean holds() { return left > 0; }

    @Override
    void act() {
        ServerPlayer p = prey();
        if (left > 0) {
            aims(p);
            return;
        }
        if (rest > 0) rest--;
        if (rest > 0 || p == null || !isFree() || !hasTurn() || foe.distanceTo(p) < CLOSE || foe.distanceTo(p) > NenConfig.COMMON.poachShotRange.get() || !foe.hasLineOfSight(p)) return;
        left = NenConfig.COMMON.poachShotAim.get();
        starts();
        foe.triggerAnim("wind_aim");
        level().playSound(null, foe.blockPosition(), ModSounds.vanilla("item.crossbow.loading_middle"), SoundSource.HOSTILE, 1.3F, 0.7F);
        tell(p, "foe_aims");
    }

    private Vec3 eye() { return foe.getEyePosition().subtract(0, 0.25, 0); }

    private void aims(ServerPlayer p) {
        if (p == null || isCut()) {
            over("stagger");
            if (p != null) p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_aim_cut", foe.getDisplayName()), true);
            return;
        }
        int lock = NenConfig.COMMON.poachShotLock.get();
        if (left > lock) {
            way = p.position().add(0, p.getBbHeight() * 0.6, 0).subtract(eye()).normalize();
            foe.getLookControl().setLookAt(p, 30, 30);
        } else if (left == lock) level().playSound(null, foe.blockPosition(), ModSounds.vanilla("item.crossbow.loading_end"), SoundSource.HOSTILE, 1.5F, 1.4F);
        if (left % 2 == 0) line(left <= lock ? LOCKED : Minds.color(foe), left <= lock ? 1.0F : 0.6F);
        if (--left == 0) fires();
    }

    /** Hasta donde llega, o hasta lo que tenga en medio. */
    private Vec3 end() {
        Vec3 to = eye().add(way.scale(NenConfig.COMMON.poachShotRange.get()));
        return level().clip(new ClipContext(eye(), to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, foe)).getLocation();
    }

    private void line(int color, float size) {
        Vec3 from = eye();
        double far = end().distanceTo(from);
        for (double d = 1; d < far; d += EVERY) level().sendParticles(Dust.of(color, size), from.x + way.x * d, from.y + way.y * d, from.z + way.z * d, 1, 0, 0, 0, 0);
    }

    private void fires() {
        Vec3 from = eye(), to = end();
        over("hit_release");
        level().playSound(null, foe.blockPosition(), ModSounds.vanilla("item.crossbow.shoot"), SoundSource.HOSTILE, 1.6F, 0.6F);
        double far = to.distanceTo(from);
        for (double d = 1; d < far; d += 1.5) level().sendParticles(ParticleTypes.CRIT, from.x + way.x * d, from.y + way.y * d, from.z + way.z * d, 1, 0, 0, 0, 0);
        for (ServerPlayer p : level().players()) if (p.isAlive() && !p.isSpectator() && p.getBoundingBox().inflate(0.15).clip(from, to).isPresent())
            p.hurt(foe.damageSources().mobAttack(foe), blow() * NenConfig.COMMON.poachShotHit.get().floatValue());
    }

    private void over(String anim) {
        left = 0;
        rest = NenConfig.COMMON.poachShotRest.get();
        foe.triggerAnim(anim);
    }

    @Override
    public void hurry() { rest = 0; }
}
