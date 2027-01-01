package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.Dust;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.UUID;

/**
 * El rastreador. No te busca el aura, te busca las pisadas: aunque te quites de su vista o la apagues, mientras andes cerca de él te sigue, y tus huellas se ven
 * en el suelo. Agachado o quieto, te pierde.
 */
public final class Tracks extends Poacher {

    private static final int LOOKS = 5;
    /** Lo que hay que moverse en ese rato para dejar huella: agachado no se llega. */
    private static final double STEP = 0.5;

    private @Nullable UUID quarry;
    private Vec3 was = Vec3.ZERO;
    /** Lo claro que tiene el rastro, en ticks. */
    private int trail;
    private boolean foot, told;

    Tracks(WorldNpcEntity foe) { super(foe); }

    /** Lo busca por el suelo: no lo ve, pero anda cerca. */
    @Override
    boolean isHidden(ServerPlayer p) { return super.isHidden(p) || !foe.hasLineOfSight(p); }

    @Override
    public boolean follows(ServerPlayer p) { return super.follows(p) || p.getUUID().equals(quarry) && trail >= NenConfig.COMMON.poachTrackTicks.get(); }

    private boolean isNear(ServerPlayer p) { return p.isAlive() && !p.isCreative() && !p.isSpectator() && foe.distanceTo(p) < NenConfig.COMMON.poachTrackRange.get(); }

    /** A quien iba siguiendo, o a quien pase cerca con el aura apagada. */
    private @Nullable ServerPlayer near() {
        if (prey() != null) return prey();
        if (quarry != null && level().getPlayerByUUID(quarry) instanceof ServerPlayer p && isNear(p)) return p;
        return level().players().stream().filter(p -> isNear(p) && isHushed(p)).min(Comparator.comparingDouble(foe::distanceToSqr)).orElse(null);
    }

    @Override
    void act() {
        if (foe.tickCount % LOOKS != 0) return;
        ServerPlayer p = near();
        if (p == null || !isFree()) {
            forget();
            return;
        }
        if (!p.getUUID().equals(quarry)) {
            forget();
            quarry = p.getUUID();
            was = p.position();
            return;
        }
        double gone = p.position().subtract(was).horizontalDistance();
        was = p.position();
        if (!isHidden(p) || !isNear(p)) {
            trail = 0;
            return;
        }
        int clear = NenConfig.COMMON.poachTrackTicks.get();
        if (p.isCrouching() || gone < STEP) {
            trail = Math.max(0, trail - LOOKS);
            return;
        }
        trail = Math.min(clear * 2, trail + LOOKS);
        print(p);
        if (trail >= clear && foe.squad() == null && foe.getTarget() == null) foe.setTarget(p);
    }

    /** La huella, y el aviso: se ve antes de que tenga claro por dónde vas. */
    private void print(ServerPlayer p) {
        foot = !foot;
        Vec3 side = Vec3.directionFromRotation(0, p.getYRot() + 90).scale(foot ? 0.18 : -0.18);
        level().sendParticles(Dust.of(Minds.color(foe), 1.3F), p.getX() + side.x, p.getY() + 0.05, p.getZ() + side.z, 3, 0.05, 0, 0.05, 0);
        if (told) return;
        told = true;
        level().playSound(null, foe.blockPosition(), ModSounds.vanilla("entity.fox.sniff"), SoundSource.HOSTILE, 1.5F, 0.6F);
        tell(p, "foe_tracks");
    }

    private void forget() {
        quarry = null;
        trail = 0;
        told = false;
    }
}
